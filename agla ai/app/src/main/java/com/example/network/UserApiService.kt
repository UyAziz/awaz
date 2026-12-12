package com.example.network

import android.util.Base64
import com.example.domain.AiEngineMode
import com.example.domain.AnalysisResult
import com.example.domain.OfflineSummarizer
import com.example.logging.LocalSecureLogger
import com.example.security.LocalCryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Optional, strictly user-initiated API integration for users who supply their OWN
 * OpenAI or Google Gemini API key in Settings.
 * - Zero background calls.
 * - Zero calls when Offline mode is selected (default).
 * - Strict HTTPS host allowlist enforced via LocalCryptoManager.isAllowedEndpoint().
 */
class UserApiService(private val logger: LocalSecureLogger) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    data class CloudProcessingResult(
        val transcript: String,
        val analysis: AnalysisResult
    )

    suspend fun processWithUserKey(
        mode: AiEngineMode,
        apiKey: String,
        audioFile: File?,
        existingTranscript: String,
        topic: String,
        durationSeconds: Long
    ): Result<CloudProcessingResult> = withContext(Dispatchers.IO) {
        if (mode == AiEngineMode.OFFLINE_LOCAL) {
            val offline = OfflineSummarizer.analyze(existingTranscript, topic, durationSeconds)
            return@withContext Result.success(CloudProcessingResult(existingTranscript, offline))
        }
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("شەخسىي API ئاچقۇچى كىرگۈزۈلمىگەن. تەڭشەكلەردىن ئاچقۇچ قوشۇڭ ياكى تورسىز ھالەتنى تاللاڭ.")
            )
        }

        runCatching {
            when (mode) {
                AiEngineMode.USER_OPENAI -> processViaOpenAi(apiKey, audioFile, existingTranscript, topic)
                AiEngineMode.USER_GEMINI -> processViaGemini(apiKey, audioFile, existingTranscript, topic)
                AiEngineMode.OFFLINE_LOCAL -> error("Unreachable")
            }
        }.onFailure { err ->
            logger.error("UserApiService", "User API call failed: ${err.message}")
        }
    }

    private fun processViaOpenAi(
        apiKey: String,
        audioFile: File?,
        existingTranscript: String,
        topic: String
    ): CloudProcessingResult {
        var transcript = existingTranscript.trim()
        if (transcript.isBlank() && audioFile != null && audioFile.exists() && audioFile.length() > 0L) {
            val whisperUrl = "https://api.openai.com/v1/audio/transcriptions"
            requireAllowed(whisperUrl)
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("model", "whisper-1")
                .addFormDataPart(
                    "file",
                    audioFile.name,
                    audioFile.asRequestBody("audio/mp4".toMediaType())
                )
                .build()
            val req = Request.Builder()
                .url(whisperUrl)
                .header("Authorization", "Bearer $apiKey")
                .post(multipart)
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("OpenAI ئاۋاز تونۇش مەغلۇپ بولدى (كود: ${resp.code}). API ئاچقۇچىڭىزنى تەكشۈرۈڭ.")
                }
                transcript = JSONObject(body).optString("text", "").trim()
            }
        }

        val chatUrl = "https://api.openai.com/v1/chat/completions"
        requireAllowed(chatUrl)

        val prompt = buildUyghurSummaryPrompt(transcript, topic)
        val payload = JSONObject().apply {
            put("model", "gpt-4o-mini")
            put("response_format", JSONObject().put("type", "json_object"))
            put(
                "messages",
                JSONArray().apply {
                    put(
                        JSONObject()
                            .put("role", "system")
                            .put("content", "سەن ئەدەبىي ئۇيغۇر تىلىدا دەرىس خۇلاسىلەيدىغان ياردەمچىسەن. پەقەت JSON قايتۇر.")
                    )
                    put(JSONObject().put("role", "user").put("content", prompt))
                }
            )
        }

        val req = Request.Builder()
            .url(chatUrl)
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("OpenAI خۇلاسىلەش مەغلۇپ بولدى (كود: ${resp.code}). تور ياكى API ئاچقۇچىنى تەكشۈرۈڭ.")
            }
            val content = JSONObject(body)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
            val analysis = parseStructuredJson(content, AiEngineMode.USER_OPENAI, transcript, topic)
            return CloudProcessingResult(transcript = transcript, analysis = analysis)
        }
    }

    private fun processViaGemini(
        apiKey: String,
        audioFile: File?,
        existingTranscript: String,
        topic: String
    ): CloudProcessingResult {
        val geminiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
        requireAllowed(geminiUrl)

        val parts = JSONArray()
        val hasAudio = existingTranscript.isBlank() && audioFile != null && audioFile.exists() && audioFile.length() in 1L..(12L * 1024L * 1024L)
        if (hasAudio && audioFile != null) {
            val base64Audio = Base64.encodeToString(audioFile.readBytes(), Base64.NO_WRAP)
            parts.put(
                JSONObject().put(
                    "inline_data",
                    JSONObject()
                        .put("mime_type", "audio/mp4")
                        .put("data", base64Audio)
                )
            )
            parts.put(
                JSONObject().put(
                    "text",
                    """
                    بۇ دەرىس ئاۋازىنى ئاڭلاپ، ئۇيغۇر تىلىدا تۆۋەندىكى JSON قۇرۇلمىسىدا جاۋاب قايتۇر:
                    {"transcript":"تولۇق تېكىست","summary":"ئەدەبىي ئۇيغۇرچە قىسقىچە خۇلاسە","key_points":["نۇقتا 1","نۇقتا 2"],"keywords":["ئاتالغۇ 1","ئاتالغۇ 2"]}
                    تېما: ${topic.ifBlank { "ئومۇمىي دەرىس" }}
                    """.trimIndent()
                )
            )
        } else {
            parts.put(JSONObject().put("text", buildUyghurSummaryPrompt(existingTranscript, topic)))
        }

        val payload = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().put("parts", parts)))
            put(
                "generationConfig",
                JSONObject().put("responseMimeType", "application/json")
            )
        }

        val req = Request.Builder()
            .url(geminiUrl)
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Gemini API چاقىرىقى مەغلۇپ بولدى (كود: ${resp.code}). ئاچقۇچىڭىزنى تەكشۈرۈڭ.")
            }
            val text = JSONObject(body)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            val parsedObj = runCatching { JSONObject(cleanJsonFence(text)) }.getOrNull()
            val finalTranscript = parsedObj?.optString("transcript", "")?.takeIf { it.isNotBlank() }
                ?: existingTranscript
            val analysis = parseStructuredJson(text, AiEngineMode.USER_GEMINI, finalTranscript, topic)
            return CloudProcessingResult(transcript = finalTranscript, analysis = analysis)
        }
    }

    private fun buildUyghurSummaryPrompt(transcript: String, topic: String): String {
        return """
            تۆۋەندىكى دەرىس مەزمۇنىنى ساپ، ئەدەبىي ئۇيغۇر تىلىدا تەھلىل قىلىپ، پەقەت تۆۋەندىكى JSON فورماتىدا قايتۇر:
            {"summary":"2-4 جۈملە قىسقىچە خۇلاسە","key_points":["مۇھىم نۇقتا 1","مۇھىم نۇقتا 2","مۇھىم نۇقتا 3"],"keywords":["ئاتالغۇ 1","ئاتالغۇ 2","ئاتالغۇ 3"]}
            تېما: ${topic.ifBlank { "ئومۇمىي دەرىس" }}
            دەرىس تېكىستى:
            $transcript
        """.trimIndent()
    }

    private fun parseStructuredJson(
        rawJson: String,
        engine: AiEngineMode,
        fallbackTranscript: String,
        topic: String
    ): AnalysisResult {
        return runCatching {
            val obj = JSONObject(cleanJsonFence(rawJson))
            val summary = obj.optString("summary", "").trim()
            val points = jsonArrayToList(obj.optJSONArray("key_points"))
            val keywords = jsonArrayToList(obj.optJSONArray("keywords"))
            if (summary.isBlank()) error("Empty summary")
            AnalysisResult(
                summary = summary,
                keyPoints = points.ifEmpty { listOf(summary) },
                keywords = keywords.ifEmpty { listOf(topic.ifBlank { "دەرىس" }) },
                engineUsed = engine
            )
        }.getOrElse {
            OfflineSummarizer.analyze(fallbackTranscript, topic)
        }
    }

    private fun cleanJsonFence(raw: String): String {
        return raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun jsonArrayToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val value = arr.optString(i).trim()
                if (value.isNotBlank()) add(value)
            }
        }
    }

    private fun requireAllowed(url: String) {
        if (!LocalCryptoManager.isAllowedEndpoint(url)) {
            throw SecurityException("بىخەتەرلىك قائىدىسى بويىچە بۇ تور ئادرېسى چەكلەنگەن.")
        }
    }
}
