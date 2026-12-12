package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerController
import com.example.audio.AudioRecordingService
import com.example.audio.LiveDictationHelper
import com.example.audio.PlaybackState
import com.example.audio.RecordingSessionBus
import com.example.audio.RecordingSnapshot
import com.example.data.local.LectureDatabase
import com.example.data.local.PreferencesStore
import com.example.data.repository.LectureRepository
import com.example.domain.AiEngineMode
import com.example.domain.AppTab
import com.example.domain.AppThemeMode
import com.example.domain.DashboardMetrics
import com.example.domain.DashboardMetricsCalculator
import com.example.domain.LectureRecord
import com.example.domain.MarkdownExporter
import com.example.domain.OfflineSummarizer
import com.example.domain.RecordingPhase
import com.example.domain.UiStylePreset
import com.example.domain.UserPreferences
import com.example.logging.LocalSecureLogger
import com.example.network.UserApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class MainUiState(
    val activeTab: AppTab = AppTab.RECORD,
    val selectedLectureId: Long? = null,
    val draftTitle: String = "",
    val draftTopic: String = "ئومۇمىي دەرىس",
    val draftTranscript: String = "",
    val partialDictation: String = "",
    val searchQuery: String = "",
    val selectedTopicFilter: String = "",
    val isAnalyzing: Boolean = false,
    val statusBanner: String? = null,
    val showAboutDialog: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = LectureDatabase.getInstance(appContext)
    private val repository = LectureRepository(database.lectureDao())
    private val preferencesStore = PreferencesStore(appContext)
    private val logger = LocalSecureLogger(appContext.filesDir)
    private val userApiService = UserApiService(logger)
    private val playerController = AudioPlayerController(viewModelScope)

    private var dictationHelper: LiveDictationHelper? = null

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val recordingState: StateFlow<RecordingSnapshot> = RecordingSessionBus.state

    val playbackState: StateFlow<PlaybackState> = playerController.state

    val preferences: StateFlow<UserPreferences> = preferencesStore.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val dashboardMetrics: StateFlow<DashboardMetrics> = repository.allLectures
        .map { DashboardMetricsCalculator.calculate(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardMetrics()
        )

    val recentLectures: StateFlow<List<LectureRecord>> = repository.allLectures
        .map { it.take(3) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val lectures: StateFlow<List<LectureRecord>> = combine(
        repository.allLectures,
        _uiState
    ) { all, ui ->
        val query = ui.searchQuery.trim().lowercase()
        val topicFilter = ui.selectedTopicFilter.trim()
        all.filter { item ->
            val matchesTopic = topicFilter.isEmpty() || item.topic == topicFilter
            val matchesQuery = query.isEmpty() ||
                item.title.lowercase().contains(query) ||
                item.topic.lowercase().contains(query) ||
                item.summary.lowercase().contains(query) ||
                item.transcript.lowercase().contains(query) ||
                item.keywords.any { it.lowercase().contains(query) }
            matchesTopic && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val availableTopics: StateFlow<List<String>> = repository.allLectures
        .combine(_uiState) { all, _ ->
            all.map { it.topic }.filter { it.isNotBlank() }.distinct()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedLecture: StateFlow<LectureRecord?> = combine(
        repository.allLectures,
        _uiState
    ) { all, ui ->
        ui.selectedLectureId?.let { id -> all.firstOrNull { it.id == id } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    init {
        viewModelScope.launch {
            RecordingSessionBus.state.collect { snap ->
                val completedPath = snap.lastCompletedFilePath
                if (completedPath != null) {
                    val dur = snap.lastCompletedDurationSec
                    RecordingSessionBus.resetLastCompleted()
                    finalizeAndSaveLecture(audioPath = completedPath, durationSec = dur)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        playerController.stop()
        _uiState.update { it.copy(activeTab = tab, selectedLectureId = null) }
    }

    fun openLecture(id: Long) {
        playerController.stop()
        _uiState.update { it.copy(selectedLectureId = id) }
    }

    fun closeLectureDetail() {
        playerController.stop()
        _uiState.update { it.copy(selectedLectureId = null) }
    }

    fun updateDraftTitle(title: String) {
        _uiState.update { it.copy(draftTitle = title) }
    }

    fun updateDraftTopic(topic: String) {
        _uiState.update { it.copy(draftTopic = topic) }
    }

    fun updateDraftTranscript(text: String) {
        _uiState.update { it.copy(draftTranscript = text) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateTopicFilter(topic: String) {
        _uiState.update { it.copy(selectedTopicFilter = topic) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
        RecordingSessionBus.clearError()
    }

    fun setAboutDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAboutDialog = visible) }
    }

    fun startRecording() {
        playerController.stop()
        AudioRecordingService.sendAction(appContext, AudioRecordingService.ACTION_START)
        if (preferences.value.liveDictationEnabled) {
            startLiveDictation()
        }
        logger.info("MainViewModel", "User started live lecture capture")
    }

    fun pauseRecording() {
        AudioRecordingService.sendAction(appContext, AudioRecordingService.ACTION_PAUSE)
        stopLiveDictation()
    }

    fun resumeRecording() {
        AudioRecordingService.sendAction(appContext, AudioRecordingService.ACTION_RESUME)
        if (preferences.value.liveDictationEnabled) {
            startLiveDictation()
        }
    }

    fun stopRecordingAndAnalyze() {
        stopLiveDictation()
        AudioRecordingService.sendAction(appContext, AudioRecordingService.ACTION_STOP)
    }

    fun analyzeTextDraftDirectly() {
        val transcript = _uiState.value.draftTranscript.trim()
        if (transcript.isBlank()) {
            _uiState.update { it.copy(statusBanner = "ئاۋۋال دەرىس تېكىستىنى كىرگۈزۈڭ ياكى ئۈنگە ئېلىشنى باشلاڭ.") }
            return
        }
        finalizeAndSaveLecture(audioPath = null, durationSec = 0L)
    }

    private fun finalizeAndSaveLecture(audioPath: String?, durationSec: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, statusBanner = null) }
            val state = _uiState.value
            val prefs = preferences.value
            val topic = state.draftTopic.trim().ifBlank { "ئومۇمىي دەرىس" }
            val combinedTranscript = buildString {
                append(state.draftTranscript.trim())
                if (state.partialDictation.isNotBlank()) {
                    if (isNotEmpty()) append(" ")
                    append(state.partialDictation.trim())
                }
            }.trim()

            val audioFile = audioPath?.let { File(it) }
            val apiKey = if (prefs.aiEngineMode != AiEngineMode.OFFLINE_LOCAL) {
                preferencesStore.readApiKey(prefs.aiEngineMode)
            } else {
                ""
            }

            val result = userApiService.processWithUserKey(
                mode = prefs.aiEngineMode,
                apiKey = apiKey,
                audioFile = audioFile,
                existingTranscript = combinedTranscript,
                topic = topic,
                durationSeconds = durationSec
            )

            val finalTranscript: String
            val analysis = if (result.isSuccess) {
                val ok = result.getOrThrow()
                finalTranscript = ok.transcript
                ok.analysis
            } else {
                finalTranscript = combinedTranscript
                val errMsg = result.exceptionOrNull()?.message
                _uiState.update {
                    it.copy(statusBanner = errMsg ?: "تورسىز ماتور بىلەن خۇلاسىلەندى.")
                }
                OfflineSummarizer.analyze(combinedTranscript, topic, durationSec)
            }

            val autoTitle = state.draftTitle.trim().ifBlank {
                val dateTag = MarkdownExporter.formatDate(System.currentTimeMillis()).substring(0, 10)
                "$topic — $dateTag"
            }

            val record = LectureRecord(
                title = autoTitle,
                topic = topic,
                createdAtMillis = System.currentTimeMillis(),
                durationSeconds = durationSec,
                audioFilePath = audioPath,
                transcript = finalTranscript,
                summary = analysis.summary,
                keyPoints = analysis.keyPoints,
                keywords = analysis.keywords,
                engineUsed = analysis.engineUsed.displayNameUg
            )

            val insertedId = repository.insert(record)
            logger.info("MainViewModel", "Saved lecture id=$insertedId engine=${analysis.engineUsed.name}")

            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    draftTitle = "",
                    draftTranscript = "",
                    partialDictation = "",
                    activeTab = AppTab.ARCHIVE,
                    selectedLectureId = insertedId,
                    statusBanner = it.statusBanner ?: "دەرىس مۇۋەپپەقىيەتلىك ساقلاندى ۋە خۇلاسىلەندى."
                )
            }
        }
    }

    fun updateAndReanalyzeLecture(lecture: LectureRecord, editedTranscript: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            val prefs = preferences.value
            val apiKey = if (prefs.aiEngineMode != AiEngineMode.OFFLINE_LOCAL) {
                preferencesStore.readApiKey(prefs.aiEngineMode)
            } else {
                ""
            }
            val audioFile = lecture.audioFilePath?.let { File(it) }
            val result = userApiService.processWithUserKey(
                mode = prefs.aiEngineMode,
                apiKey = apiKey,
                audioFile = audioFile,
                existingTranscript = editedTranscript,
                topic = lecture.topic,
                durationSeconds = lecture.durationSeconds
            )
            val analysis = result.getOrNull()?.analysis
                ?: OfflineSummarizer.analyze(editedTranscript, lecture.topic, lecture.durationSeconds)
            val updated = lecture.copy(
                transcript = result.getOrNull()?.transcript ?: editedTranscript,
                summary = analysis.summary,
                keyPoints = analysis.keyPoints,
                keywords = analysis.keywords,
                engineUsed = analysis.engineUsed.displayNameUg
            )
            repository.update(updated)
            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    statusBanner = "خۇلاسە ۋە مۇھىم نۇقتىلار يېڭىلاندى."
                )
            }
        }
    }

    fun deleteLecture(lecture: LectureRecord) {
        viewModelScope.launch {
            playerController.stop()
            repository.deleteLecture(lecture)
            _uiState.update {
                it.copy(
                    selectedLectureId = null,
                    statusBanner = "دەرىس ئۈسكۈنىدىن پاكىز ئۆچۈرۈلدى."
                )
            }
        }
    }

    fun toggleAudioPlayback(filePath: String) {
        playerController.togglePlay(filePath)
    }

    fun seekAudio(positionMs: Int) {
        playerController.seekTo(positionMs)
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesStore.setThemeMode(mode) }
    }

    fun setStylePreset(preset: UiStylePreset) {
        viewModelScope.launch {
            preferencesStore.setStylePreset(preset)
            if (preset == UiStylePreset.MIDNIGHT_LAPIS) {
                preferencesStore.setThemeMode(AppThemeMode.DARK)
            } else if (preferences.value.themeMode == AppThemeMode.DARK && preset == UiStylePreset.UYGHUR_GLASS_DAY) {
                preferencesStore.setThemeMode(AppThemeMode.LIGHT)
            }
        }
    }

    fun toggleLightDarkQuick() {
        val next = if (preferences.value.themeMode == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
        setThemeMode(next)
    }

    fun setAiEngineMode(mode: AiEngineMode) {
        viewModelScope.launch { preferencesStore.setAiEngineMode(mode) }
    }

    fun setLiveDictationEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setLiveDictationEnabled(enabled) }
    }

    fun saveUserApiKey(mode: AiEngineMode, plainKey: String) {
        viewModelScope.launch {
            if (plainKey.isBlank()) {
                _uiState.update { it.copy(statusBanner = "ئاچقۇچ بوش بولماسلىقى كېرەك.") }
                return@launch
            }
            preferencesStore.saveApiKey(mode, plainKey)
            _uiState.update { it.copy(statusBanner = "شەخسىي API ئاچقۇچى AES-256 بىلەن يەرلىك شىفىرلىنىپ ساقلاندى.") }
        }
    }

    fun clearUserApiKey(mode: AiEngineMode) {
        viewModelScope.launch {
            preferencesStore.clearApiKey(mode)
            _uiState.update { it.copy(statusBanner = "ساقلانغان API ئاچقۇچى پاكىز ئۆچۈرۈلدى.") }
        }
    }

    suspend fun buildFullJsonBackup(): String {
        val all = repository.getSnapshot()
        return MarkdownExporter.exportBackupJson(all)
    }

    fun importFullJsonBackup(jsonText: String) {
        viewModelScope.launch {
            val parsed = MarkdownExporter.importBackupJson(jsonText)
            if (parsed.isSuccess) {
                val items = parsed.getOrThrow()
                repository.importLectures(items)
                _uiState.update {
                    it.copy(statusBanner = "${items.size} دانە دەرىس مۇۋەپپەقىيەتلىك ئەسلىگە كەلتۈرۈلدى.")
                }
            } else {
                _uiState.update {
                    it.copy(statusBanner = "زاپاس ھۆججەتنى ئوقۇش مەغلۇپ بولدى. JSON فورماتىنى تەكشۈرۈڭ.")
                }
            }
        }
    }

    fun cleanWipeAllData() {
        viewModelScope.launch {
            playerController.stop()
            stopLiveDictation()
            if (recordingState.value.phase != RecordingPhase.IDLE) {
                AudioRecordingService.sendAction(appContext, AudioRecordingService.ACTION_STOP)
            }
            repository.wipeAllLectures(File(appContext.filesDir, "recordings"))
            preferencesStore.clearAll()
            logger.clearLogs()
            _uiState.update {
                MainUiState(
                    activeTab = AppTab.SETTINGS,
                    statusBanner = "بارلىق سانلىق مەلۇمات، ئاۋاز ۋە ئاچقۇچلار پاكىز ئۆچۈرۈلدى."
                )
            }
        }
    }

    private fun startLiveDictation() {
        stopLiveDictation()
        val helper = LiveDictationHelper(
            context = appContext,
            onPartialText = { partial ->
                _uiState.update { it.copy(partialDictation = partial) }
            },
            onFinalSegment = { segment ->
                _uiState.update { ui ->
                    val appended = if (ui.draftTranscript.isBlank()) segment else "${ui.draftTranscript.trim()} $segment"
                    ui.copy(draftTranscript = appended, partialDictation = "")
                }
            }
        )
        dictationHelper = helper
        helper.start()
    }

    private fun stopLiveDictation() {
        dictationHelper?.stop()
        dictationHelper = null
    }

    override fun onCleared() {
        playerController.stop()
        stopLiveDictation()
        super.onCleared()
    }
}
