package com.example.audio

import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class PlaybackState(
    val activePath: String? = null,
    val isPlaying: Boolean = false,
    val currentMs: Int = 0,
    val durationMs: Int = 0
)

class AudioPlayerController(private val scope: CoroutineScope) {

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var player: MediaPlayer? = null
    private var progressJob: Job? = null

    fun togglePlay(filePath: String) {
        val current = _state.value
        if (current.activePath == filePath && player != null) {
            if (current.isPlaying) {
                pause()
            } else {
                resume()
            }
            return
        }
        startNew(filePath)
    }

    private fun startNew(filePath: String) {
        stop()
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) return

        runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    progressJob?.cancel()
                    _state.update { it.copy(isPlaying = false, currentMs = 0) }
                }
                start()
            }
            player = mp
            _state.value = PlaybackState(
                activePath = filePath,
                isPlaying = true,
                currentMs = 0,
                durationMs = mp.duration.coerceAtLeast(1)
            )
            startProgressTicker()
        }.onFailure {
            stop()
        }
    }

    fun pause() {
        runCatching {
            player?.pause()
            progressJob?.cancel()
            _state.update { it.copy(isPlaying = false) }
        }
    }

    private fun resume() {
        runCatching {
            player?.start()
            _state.update { it.copy(isPlaying = true) }
            startProgressTicker()
        }
    }

    fun seekTo(positionMs: Int) {
        runCatching {
            val mp = player ?: return
            val clamped = positionMs.coerceIn(0, mp.duration.coerceAtLeast(0))
            mp.seekTo(clamped)
            _state.update { it.copy(currentMs = clamped) }
        }
    }

    fun stop() {
        progressJob?.cancel()
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
        _state.value = PlaybackState()
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main.immediate) {
            while (isActive) {
                val mp = player ?: break
                val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                _state.update { it.copy(currentMs = pos) }
                delay(200L)
            }
        }
    }
}
