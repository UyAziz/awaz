package com.example.domain

import com.squareup.moshi.JsonClass

enum class AppThemeMode {
    LIGHT,   // UyghurAI Immutable Default (Day Mode)
    DARK,    // Luxury Night Mode
    SYSTEM   // Follow OS setting
}

enum class UiStylePreset(
    val titleUg: String,
    val subtitleUg: String
) {
    CLAY_SLATE("يۇمشاق 3D تاختا", "سۈزۈك تاختا ۋە 3D قاپارتما ئۇسلۇب"),
    UYGHUR_GLASS_DAY("ئۇيغۇر ئەينەك", "كۆك-ئاق ئەينەك ۋە ئالتۇن نەقىش"),
    MIDNIGHT_LAPIS("كېچە ياقۇت كۆك", "سۈرلۈك كېچىلىك ياقۇت ۋە تۇركۇزا"),
    ATLAS_SILK("ئەتلەس يىپەك", "ئەنئەنىۋى ئەتلەس ئىللىق رەڭ تۈسى"),
    EMERALD_OASIS("بوستان يېشىل", "تۇرپان-خوتەن يېشىل بوستان تۈسى"),
    MINIMAL_INK("پاكىز قەغەز", "ئەڭ ساددا ۋە يۇقىرى ئېنىقلىق")
}

enum class AiEngineMode(val displayNameUg: String) {
    OFFLINE_LOCAL("يەرلىك تورسىز ماتور"),
    USER_OPENAI("شەخسىي OpenAI API"),
    USER_GEMINI("شەخسىي Google Gemini API")
}

enum class AppTab {
    RECORD,
    ARCHIVE,
    SETTINGS
}

enum class RecordingPhase {
    IDLE,
    RECORDING,
    PAUSED,
    ANALYZING
}

data class AnalysisResult(
    val summary: String,
    val keyPoints: List<String>,
    val keywords: List<String>,
    val engineUsed: AiEngineMode
)

@JsonClass(generateAdapter = true)
data class LectureRecord(
    val id: Long = 0L,
    val title: String,
    val topic: String,
    val createdAtMillis: Long,
    val durationSeconds: Long,
    val audioFilePath: String?,
    val transcript: String,
    val summary: String,
    val keyPoints: List<String>,
    val keywords: List<String>,
    val engineUsed: String = AiEngineMode.OFFLINE_LOCAL.name
)

@JsonClass(generateAdapter = true)
data class LectureBackupEnvelope(
    val formatVersion: Int = 1,
    val appName: String = "UyghurAI Deris",
    val exportedAtMillis: Long,
    val lectures: List<LectureRecord>
)

data class DashboardMetrics(
    val totalLectures: Int = 0,
    val totalMinutes: Int = 0,
    val totalKeyPoints: Int = 0,
    val streakDays: Int = 0,
    val weeklyDayCounts: List<Int> = List(7) { 0 },
    val topicDistribution: List<Pair<String, Int>> = emptyList()
)

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val stylePreset: UiStylePreset = UiStylePreset.CLAY_SLATE,
    val aiEngineMode: AiEngineMode = AiEngineMode.OFFLINE_LOCAL,
    val hasOpenAiKey: Boolean = false,
    val hasGeminiKey: Boolean = false,
    val liveDictationEnabled: Boolean = true
)
