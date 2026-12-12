package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.RecordingPhase
import com.example.logging.LocalSecureLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import kotlin.math.sqrt

data class RecordingSnapshot(
    val phase: RecordingPhase = RecordingPhase.IDLE,
    val elapsedSeconds: Long = 0L,
    val amplitudes: List<Float> = List(44) { 0.08f },
    val activeFilePath: String? = null,
    val lastCompletedFilePath: String? = null,
    val lastCompletedDurationSec: Long = 0L,
    val errorMessage: String? = null
)

object RecordingSessionBus {
    private val _state = MutableStateFlow(RecordingSnapshot())
    val state: StateFlow<RecordingSnapshot> = _state.asStateFlow()

    internal fun update(transform: (RecordingSnapshot) -> RecordingSnapshot) {
        _state.update(transform)
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun resetLastCompleted() {
        _state.update { it.copy(lastCompletedFilePath = null, lastCompletedDurationSec = 0L) }
    }
}

/**
 * Foreground Service keeping microphone capture alive even when the screen turns off.
 * Stores recordings strictly inside private local app storage (filesDir/recordings/).
 */
class AudioRecordingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var mediaRecorder: MediaRecorder? = null
    private var tickerJob: Job? = null
    private var currentFile: File? = null
    private var startElapsedMs: Long = 0L
    private var accumulatedMs: Long = 0L
    private lateinit var logger: LocalSecureLogger

    override fun onCreate() {
        super.onCreate()
        logger = LocalSecureLogger(filesDir)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startRecording()
            ACTION_PAUSE -> pauseRecording()
            ACTION_RESUME -> resumeRecording()
            ACTION_STOP -> stopRecording()
        }
        return START_NOT_STICKY
    }

    private fun startRecording() {
        if (RecordingSessionBus.state.value.phase == RecordingPhase.RECORDING) return
        runCatching {
            val recordingsDir = File(filesDir, "recordings").apply { if (!exists()) mkdirs() }
            val outFile = File(recordingsDir, "deris_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.m4a")
            currentFile = outFile

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            accumulatedMs = 0L
            startElapsedMs = System.currentTimeMillis()

            val notification = buildNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }

            RecordingSessionBus.update {
                it.copy(
                    phase = RecordingPhase.RECORDING,
                    elapsedSeconds = 0L,
                    amplitudes = List(44) { 0.1f },
                    activeFilePath = outFile.absolutePath,
                    errorMessage = null
                )
            }
            logger.info("AudioRecordingService", "Started local background recording")
            startMeterTicker()
        }.onFailure { err ->
            logger.error("AudioRecordingService", "Failed to start recording: ${err.message}")
            releaseRecorder()
            RecordingSessionBus.update {
                it.copy(
                    phase = RecordingPhase.IDLE,
                    errorMessage = "ئاۋاز ئېلىشنى باشلاش مەغلۇپ بولدى. مىكروفون باشقا پروگرامما تەرىپىدىن ئىشلىتىلىۋاتقان بولۇشى مۇمكىن."
                )
            }
            stopSelf()
        }
    }

    private fun pauseRecording() {
        val recorder = mediaRecorder ?: return
        if (RecordingSessionBus.state.value.phase != RecordingPhase.RECORDING) return
        runCatching {
            recorder.pause()
            accumulatedMs += (System.currentTimeMillis() - startElapsedMs)
            tickerJob?.cancel()
            RecordingSessionBus.update { it.copy(phase = RecordingPhase.PAUSED) }
            logger.info("AudioRecordingService", "Paused local recording")
        }.onFailure { err ->
            logger.warn("AudioRecordingService", "Pause failed: ${err.message}")
        }
    }

    private fun resumeRecording() {
        val recorder = mediaRecorder ?: return
        if (RecordingSessionBus.state.value.phase != RecordingPhase.PAUSED) return
        runCatching {
            recorder.resume()
            startElapsedMs = System.currentTimeMillis()
            RecordingSessionBus.update { it.copy(phase = RecordingPhase.RECORDING) }
            startMeterTicker()
            logger.info("AudioRecordingService", "Resumed local recording")
        }.onFailure { err ->
            logger.warn("AudioRecordingService", "Resume failed: ${err.message}")
        }
    }

    private fun stopRecording() {
        tickerJob?.cancel()
        val currentPhase = RecordingSessionBus.state.value.phase
        val totalMs = if (currentPhase == RecordingPhase.RECORDING) {
            accumulatedMs + (System.currentTimeMillis() - startElapsedMs)
        } else {
            accumulatedMs
        }
        val durationSec = (totalMs / 1000L).coerceAtLeast(1L)
        val completedPath = currentFile?.absolutePath

        runCatching {
            mediaRecorder?.stop()
        }.onFailure { err ->
            logger.warn("AudioRecordingService", "Recorder stop warning: ${err.message}")
        }
        releaseRecorder()

        RecordingSessionBus.update {
            it.copy(
                phase = RecordingPhase.IDLE,
                elapsedSeconds = 0L,
                amplitudes = List(44) { 0.08f },
                activeFilePath = null,
                lastCompletedFilePath = completedPath,
                lastCompletedDurationSec = durationSec
            )
        }
        logger.info("AudioRecordingService", "Stopped local recording (${durationSec}s)")
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startMeterTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (isActive) {
                val rawAmp = runCatching { mediaRecorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                val normalized = sqrt((rawAmp / 32767.0).coerceIn(0.0, 1.0)).toFloat().coerceIn(0.08f, 1.0f)
                val totalSec = (accumulatedMs + (System.currentTimeMillis() - startElapsedMs)) / 1000L
                RecordingSessionBus.update { snap ->
                    val nextBars = (snap.amplitudes.drop(1) + normalized)
                    snap.copy(
                        elapsedSeconds = totalSec.coerceAtLeast(0L),
                        amplitudes = nextBars
                    )
                }
                delay(85L)
            }
        }
    }

    private fun releaseRecorder() {
        runCatching { mediaRecorder?.reset() }
        runCatching { mediaRecorder?.release() }
        mediaRecorder = null
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notif_recording_title))
            .setContentText(getString(R.string.notif_recording_text))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        releaseRecorder()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.audio.ACTION_START"
        const val ACTION_PAUSE = "com.example.audio.ACTION_PAUSE"
        const val ACTION_RESUME = "com.example.audio.ACTION_RESUME"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        private const val CHANNEL_ID = "uyghurai_deris_recording_channel"
        private const val NOTIFICATION_ID = 4101

        fun sendAction(context: Context, action: String) {
            val intent = Intent(context, AudioRecordingService::class.java).apply {
                this.action = action
            }
            if (action == ACTION_START && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
