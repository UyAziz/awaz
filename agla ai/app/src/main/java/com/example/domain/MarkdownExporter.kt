package com.example.domain

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Handles Data Sovereignty: Markdown (.md), Plain Text (.txt), and full JSON backup export/import.
 */
object MarkdownExporter {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(LectureBackupEnvelope::class.java).indent("  ")

    fun toMarkdown(lecture: LectureRecord): String {
        val dateStr = formatDate(lecture.createdAtMillis)
        val durationStr = OfflineSummarizer.formatDurationUyghur(lecture.durationSeconds)
        val sb = StringBuilder()
        sb.appendLine("# ${lecture.title}")
        sb.appendLine()
        sb.appendLine("- **تېما:** ${lecture.topic.ifBlank { "ئومۇمىي دەرىس" }}")
        sb.appendLine("- **چېسلا:** $dateStr")
        sb.appendLine("- **ئۇزۇنلۇقى:** $durationStr")
        sb.appendLine("- **خۇلاسىلەش ماتورى:** ${lecture.engineUsed}")
        sb.appendLine()
        sb.appendLine("## 1. قىسقىچە خۇلاسە")
        sb.appendLine()
        lecture.summary.split("\n").filter { it.isNotBlank() }.forEach { para ->
            sb.appendLine("\u2003\u2003${para.trim()}")
            sb.appendLine()
        }
        sb.appendLine("## 2. مۇھىم نۇقتىلار")
        sb.appendLine()
        lecture.keyPoints.forEach { point ->
            sb.appendLine("- $point")
        }
        sb.appendLine()
        sb.appendLine("## 3. ئاچقۇچلۇق ئاتالغۇلار")
        sb.appendLine()
        sb.appendLine(lecture.keywords.joinToString(" ، ") { "`$it`" })
        sb.appendLine()
        sb.appendLine("## 4. تولۇق دەرىس تېكىستى")
        sb.appendLine()
        if (lecture.transcript.isBlank()) {
            sb.appendLine("_تېكىست كىرگۈزۈلمىگەن (پەقەت يەرلىك ئاۋاز ساقلانغان)._")
        } else {
            lecture.transcript.split("\n").filter { it.isNotBlank() }.forEach { para ->
                sb.appendLine("\u2003\u2003${para.trim()}")
                sb.appendLine()
            }
        }
        sb.appendLine("---")
        sb.appendLine("_UyghurAI دەرىس (v1.0.0) ئارقىلىق تورسىز چىقىرىلدى • نۆل ئىز قوغلاش_")
        return sb.toString()
    }

    fun toPlainText(lecture: LectureRecord): String {
        val dateStr = formatDate(lecture.createdAtMillis)
        val durationStr = OfflineSummarizer.formatDurationUyghur(lecture.durationSeconds)
        return buildString {
            appendLine(lecture.title)
            appendLine("=".repeat(36))
            appendLine("تېما: ${lecture.topic.ifBlank { "ئومۇمىي دەرىس" }} | چېسلا: $dateStr | ئۇزۇنلۇقى: $durationStr")
            appendLine()
            appendLine("【قىسقىچە خۇلاسە】")
            lecture.summary.split("\n").filter { it.isNotBlank() }.forEach { para ->
                appendLine("  ${para.trim()}")
            }
            appendLine()
            appendLine("【مۇھىم نۇقتىلار】")
            lecture.keyPoints.forEachIndexed { idx, point ->
                appendLine("${idx + 1}. $point")
            }
            appendLine()
            appendLine("【ئاچقۇچلۇق ئاتالغۇلار】")
            appendLine(lecture.keywords.joinToString("، "))
            appendLine()
            appendLine("【تولۇق دەرىس تېكىستى】")
            appendLine(lecture.transcript.ifBlank { "(تېكىست يوق)" })
        }
    }

    fun exportBackupJson(lectures: List<LectureRecord>): String {
        val envelope = LectureBackupEnvelope(
            formatVersion = 1,
            appName = "UyghurAI Deris",
            exportedAtMillis = System.currentTimeMillis(),
            lectures = lectures
        )
        return backupAdapter.toJson(envelope)
    }

    fun importBackupJson(json: String): Result<List<LectureRecord>> {
        return runCatching {
            val envelope = backupAdapter.fromJson(json)
                ?: throw IllegalArgumentException("زاپاس ھۆججەت فورماتى توغرا ئەمەس.")
            envelope.lectures
        }
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }
}
