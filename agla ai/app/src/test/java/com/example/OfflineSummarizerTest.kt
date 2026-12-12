package com.example

import com.example.domain.AiEngineMode
import com.example.domain.LectureRecord
import com.example.domain.MarkdownExporter
import com.example.domain.OfflineSummarizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.system.measureTimeMillis

class OfflineSummarizerTest {

    @Test
    fun `TC-UNIT-01 analyzes Uyghur lecture into summary key points and keywords offline`() {
        val sampleUyghurLecture = """
            بۈگۈنكى دەرىستە شەرقىي تۈركىستان تارىخىدىكى مۇھىم مەدەنىيەت مەركەزلىرىنى مۇھاكىمە قىلىمىز.
            قەشقەر ۋە بالاساغۇن شەھەرلىرى ئىلىم-پەن، ئەدەبىيات ۋە پەلسەپە جەھەتتە ناھايىتى گۈللەنگەن مەركەزلەر ئىدى.
            يۈسۈپ خاس ھاجىپ يازغان قۇتادغۇبىلىك ئەسىرى دۆلەت باشقۇرۇش، ئادالەت ۋە بىلىمنىڭ قىممىتىنى بايان قىلىدۇ.
            مەھمۇد قەشقىرىنىڭ دىۋانۇ لۇغەتىت تۈرك ئەسىرى تىلشۇناسلىق تارىخىدىكى ئەڭ ئاساسىي قىممەتلىك مەنبە ھېسابلىنىدۇ.
            خۇلاسە قىلغاندا، تارىخىي مىراسنى قوغداش ۋە زامانىۋى بىلىم بىلەن بىرلەشتۈرۈش كېلەچەك ئۈچۈن ھەل قىلغۇچ ئەھمىيەتكە ئىگە.
        """.trimIndent()

        val result = OfflineSummarizer.analyze(
            rawTranscript = sampleUyghurLecture,
            topic = "تارىخ",
            durationSeconds = 360
        )

        assertEquals(AiEngineMode.OFFLINE_LOCAL, result.engineUsed)
        assertTrue(result.summary.isNotBlank())
        assertTrue("Expected at least 3 key points", result.keyPoints.size >= 3)
        assertTrue("Expected topic included in keywords", result.keywords.contains("تارىخ"))
        assertFalse("Stopwords should not dominate keywords", result.keywords.contains("ۋە"))
    }

    @Test
    fun `TC-UNIT-02 handles blank transcript gracefully with Uyghur local audio note`() {
        val result = OfflineSummarizer.analyze(
            rawTranscript = "   ",
            topic = "پەلسەپە",
            durationSeconds = 125
        )

        assertTrue(result.summary.contains("02:05"))
        assertTrue(result.summary.contains("پەلسەپە"))
        assertTrue(result.keyPoints.isNotEmpty())
        assertTrue(result.keywords.contains("پەلسەپە"))
    }

    @Test
    fun `TC-UNIT-03 exports valid Markdown and Plain Text with Uyghur paragraph indent`() {
        val record = LectureRecord(
            id = 7L,
            title = "قۇتادغۇبىلىك دەرىسى",
            topic = "ئەدەبىيات",
            createdAtMillis = 1764840000000L,
            durationSeconds = 420L,
            audioFilePath = null,
            transcript = "بىلىم بىلەن كىشى ئۇلۇغ بولۇر.",
            summary = "قۇتادغۇبىلىك ئادالەت، دۆلەت، ئەقىل ۋە قانائەتنى تەسۋىرلەيدۇ.",
            keyPoints = listOf("ئادالەت جەمئىيەتنىڭ ئاساسى.", "بىلىم ئىنساننى يۈكسەلدۈرىدۇ."),
            keywords = listOf("قۇتادغۇبىلىك", "ئادالەت", "بىلىم")
        )

        val md = MarkdownExporter.toMarkdown(record)
        val txt = MarkdownExporter.toPlainText(record)

        assertTrue(md.contains("# قۇتادغۇبىلىك دەرىسى"))
        assertTrue(md.contains("\u2003\u2003قۇتادغۇبىلىك ئادالەت"))
        assertTrue(md.contains("UyghurAI دەرىس"))
        assertTrue(txt.contains("【قىسقىچە خۇلاسە】"))
        assertTrue(txt.contains("1. ئادالەت جەمئىيەتنىڭ ئاساسى."))
    }

    @Test
    fun `TC-UNIT-04 JSON backup export and import roundtrip preserves all records`() {
        val original = listOf(
            LectureRecord(
                id = 1L,
                title = "تىلشۇناسلىق ئاساسلىرى",
                topic = "تىل-ئەدەبىيات",
                createdAtMillis = 1764840000000L,
                durationSeconds = 90L,
                audioFilePath = null,
                transcript = "ئۇيغۇر تىلى باي ئەدەبىي تىل.",
                summary = "ئۇيغۇر تىلىنىڭ قۇرۇلمىسى ۋە گۈزەللىكى.",
                keyPoints = listOf("ئۇيغۇر تىلى باي ئەدەبىي تىل."),
                keywords = listOf("ئۇيغۇر", "تىلشۇناسلىق")
            )
        )

        val json = MarkdownExporter.exportBackupJson(original)
        val restored = MarkdownExporter.importBackupJson(json)
        assertTrue(restored.isSuccess)
        assertEquals(1, restored.getOrThrow().size)
        assertEquals("تىلشۇناسلىق ئاساسلىرى", restored.getOrThrow().first().title)

        val invalid = MarkdownExporter.importBackupJson("{not valid json")
        assertTrue(invalid.isFailure)
    }

    @Test
    fun `TC-PERF-01 summarizes large lecture transcript under 250ms`() {
        val baseSentence = "شەرقىي تۈركىستان مەدەنىيىتى، بىلىم، تارىخ ۋە زامانىۋى پەن-تېخنىكا تەرەققىياتى ئىنتايىن مۇھىم. "
        val largeTranscript = baseSentence.repeat(250)

        val elapsedMs = measureTimeMillis {
            val res = OfflineSummarizer.analyze(largeTranscript, topic = "تارىخ")
            assertTrue(res.summary.isNotBlank())
            assertTrue(res.keyPoints.isNotEmpty())
        }

        assertTrue("Offline summarization took too long: ${elapsedMs}ms", elapsedMs < 250L)
    }
}
