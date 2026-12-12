package com.example.domain

import kotlin.math.min

/**
 * 100% Offline, zero-network Uyghur & multilingual extractive summarizer.
 * Extracts:
 * 1) Concise Summary (قىسقىچە خۇلاسە)
 * 2) Key Points List (مۇھىم نۇقتىلار)
 * 3) Key Terms / Concepts (ئاچقۇچلۇق ئاتالغۇلار)
 */
object OfflineSummarizer {

    private val UYGHUR_STOPWORDS = setOf(
        "ۋە", "بىلەن", "ئۈچۈن", "بۇ", "شۇ", "ئۇ", "بىر", "ھەم", "ياكى", "ئەمما",
        "لېكىن", "چۈنكى", "ئەگەر", "دەپ", "بولۇپ", "بولىدۇ", "بولغان", "بولسا",
        "ئىدى", "ئىكەن", "قاتارلىق", "ئىچىدە", "ئۈستىدە", "تەرەپتىن", "ئارقىلىق",
        "بويىچە", "ھەققىدە", "قارىغاندا", "تېخى", "يەنە", "پەقەت", "بەك", "ناھايىتى",
        "ھەر", "بارلىق", "بەزى", "نۇرغۇن", "ئاز", "كۆپ", "مەن", "سەن", "بىز", "ئۇلار",
        "قىلىش", "قىلىپ", "قىلدى", "قىلىدۇ", "ئېلىش", "بېرىش", "تۇرۇش", "كېرەك",
        "مۇمكىن", "زۆرۈر", "ئەمەس", "بار", "يوق", "شۇنداقلا", "شۇڭا", "ئاندىن",
        "كېيىن", "بۇرۇن", "ھازىر", "ئەڭ", "خىل", "دېگەن", "بىلەنلا", "ئۆز", "ئۆزى",
        "the", "and", "for", "that", "with", "this", "from", "are", "was", "were",
        "have", "has", "been", "will", "not", "but", "can", "all", "into", "about"
    )

    private val SENTENCE_SPLIT_REGEX = Regex("""(?<=[.!?؟۔؛\n])\s+""")
    private val TOKEN_REGEX = Regex("""[\p{L}\p{N}ʼ']+""")

    fun analyze(
        rawTranscript: String,
        topic: String = "",
        durationSeconds: Long = 0L
    ): AnalysisResult {
        val cleaned = rawTranscript
            .replace("\r\n", "\n")
            .replace(Regex("[ \t]+"), " ")
            .trim()

        if (cleaned.isBlank()) {
            val durationLabel = formatDurationUyghur(durationSeconds)
            val topicSuffix = if (topic.isNotBlank()) "«$topic» تېمىسىدىكى " else ""
            val fallbackSummary = "${topicSuffix}دەرىس ئاۋازى ($durationLabel) تېلېفونىڭىزدا مەخپىي ۋە يەرلىك ھالدا ساقلاندى. ئاۋازنى قايتا ئاڭلاپ تېكىست قوشسىڭىز ياكى تەڭشەكلەردىن شەخسىي API تاللىسىڭىز، تولۇق خۇلاسە ۋە ئاچقۇچلۇق ئاتالغۇلار دەرھال چىقىرىلىدۇ."
            val fallbackKeywords = buildList {
                if (topic.isNotBlank()) add(topic.trim())
                add("يەرلىك ئاۋاز")
                add("تورسىز ساقلاش")
            }
            return AnalysisResult(
                summary = fallbackSummary,
                keyPoints = listOf(
                    "ئاۋاز ھۆججىتى يەرلىك ئۈسكۈنىدە تولۇق ساقلاندى ($durationLabel).",
                    "دەرىس تېكىستىنى تەھرىرلەپ «قايتا خۇلاسىلەش» كۇنۇپكىسىنى باسسىڭىز خۇلاسە يېڭىلىنىدۇ."
                ),
                keywords = fallbackKeywords,
                engineUsed = AiEngineMode.OFFLINE_LOCAL
            )
        }

        val sentences = extractSentences(cleaned)
        val wordFrequencies = computeWordFrequencies(cleaned)
        val keywords = extractKeywords(wordFrequencies, topic)

        if (sentences.size <= 2) {
            return AnalysisResult(
                summary = cleaned,
                keyPoints = sentences.map { normalizeSentence(it) }.ifEmpty { listOf(cleaned) },
                keywords = keywords,
                engineUsed = AiEngineMode.OFFLINE_LOCAL
            )
        }

        val scored = sentences.mapIndexed { idx, sentence ->
            val tokens = tokenize(sentence)
            val contentTokens = tokens.filter { it.length >= 2 && it !in UYGHUR_STOPWORDS }
            val tfScore = contentTokens.sumOf { wordFrequencies[it] ?: 0 }.toDouble() /
                (contentTokens.size.coerceAtLeast(1))
            val positionBonus = when {
                idx == 0 -> 1.35
                idx == sentences.lastIndex -> 1.15
                idx < sentences.size / 3 -> 1.10
                else -> 1.0
            }
            val lengthBonus = if (tokens.size in 6..32) 1.15 else 0.9
            val indicatorBonus = if (hasInsightMarker(sentence)) 1.25 else 1.0
            ScoredSentence(
                index = idx,
                text = normalizeSentence(sentence),
                score = tfScore * positionBonus * lengthBonus * indicatorBonus
            )
        }

        val summaryCount = when {
            sentences.size <= 4 -> 2
            sentences.size <= 8 -> 3
            else -> 4
        }

        val summarySentences = scored
            .sortedByDescending { it.score }
            .take(summaryCount)
            .sortedBy { it.index }
            .map { it.text }

        val summaryText = if (summarySentences.size >= 4) {
            val mid = summarySentences.size / 2
            summarySentences.take(mid).joinToString(" ") + "\n" +
                summarySentences.drop(mid).joinToString(" ")
        } else {
            summarySentences.joinToString(" ")
        }

        val keyPointsCount = min(5, sentences.size.coerceAtLeast(2))
        val keyPoints = scored
            .sortedByDescending { it.score }
            .distinctBy { it.text.lowercase() }
            .take(keyPointsCount)
            .sortedBy { it.index }
            .map { it.text }

        return AnalysisResult(
            summary = summaryText,
            keyPoints = keyPoints,
            keywords = keywords,
            engineUsed = AiEngineMode.OFFLINE_LOCAL
        )
    }

    fun formatDurationUyghur(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }

    private fun extractSentences(text: String): List<String> {
        val rawParts = text.split(SENTENCE_SPLIT_REGEX)
            .flatMap { it.split("\n") }
            .map { it.trim() }
            .filter { it.length >= 6 }
        return if (rawParts.isNotEmpty()) rawParts else listOf(text)
    }

    private fun tokenize(text: String): List<String> {
        return TOKEN_REGEX.findAll(text)
            .map { it.value.lowercase().trim('ʼ', '\'') }
            .filter { it.isNotEmpty() }
            .toList()
    }

    private fun computeWordFrequencies(text: String): Map<String, Int> {
        val freq = mutableMapOf<String, Int>()
        for (token in tokenize(text)) {
            if (token.length >= 3 && token !in UYGHUR_STOPWORDS && !token.all { it.isDigit() }) {
                freq[token] = (freq[token] ?: 0) + 1
            }
        }
        return freq
    }

    private fun extractKeywords(freq: Map<String, Int>, topic: String): List<String> {
        val sorted = freq.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenByDescending { it.key.length })
            .map { it.key }
            .take(8)
            .toMutableList()

        val cleanTopic = topic.trim()
        if (cleanTopic.isNotBlank() && sorted.none { it.equals(cleanTopic, ignoreCase = true) }) {
            sorted.add(0, cleanTopic)
        }
        return sorted.take(8).ifEmpty { listOf("دەرىس خاتىرىسى") }
    }

    private fun hasInsightMarker(sentence: String): Boolean {
        val markers = listOf(
            "مۇھىم", "ئاساسىي", "خۇلاسە", "نەتىجە", "قائىدە", "پرىنسىپ",
            "سەۋەب", "مەقسەت", "تارىخ", "قاراش", "ئىدىيە", "ئۇقۇم",
            "important", "summary", "conclusion", "principle", "key"
        )
        val lower = sentence.lowercase()
        return markers.any { lower.contains(it) }
    }

    private fun normalizeSentence(sentence: String): String {
        val trimmed = sentence.trim().trimStart('•', '-', '*', '—', ' ')
        return if (trimmed.endsWith(".") || trimmed.endsWith("۔") || trimmed.endsWith("؟") || trimmed.endsWith("!")) {
            trimmed
        } else {
            "$trimmed."
        }
    }

    private data class ScoredSentence(
        val index: Int,
        val text: String,
        val score: Double
    )
}
