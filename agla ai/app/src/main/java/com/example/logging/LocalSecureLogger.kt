package com.example.logging

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Structured local-only logger writing sanitized JSONL events to filesDir/logs/app.log.
 * Never transmits logs off-device. Automatically redacts API keys, tokens, and emails.
 */
class LocalSecureLogger(private val baseDir: File) {

    private val logsDir: File = File(baseDir, "logs")
    private val logFile: File = File(logsDir, "app.log")
    private val maxLogBytes: Long = 256L * 1024L

    @Synchronized
    fun log(level: String, tag: String, message: String) {
        runCatching {
            if (!logsDir.exists()) logsDir.mkdirs()
            if (logFile.exists() && logFile.length() > maxLogBytes) {
                val backup = File(logsDir, "app.log.1")
                if (backup.exists()) backup.delete()
                logFile.renameTo(backup)
            }
            val timestamp = isoTimestamp()
            val cleanMsg = sanitize(message).replace("\"", "\\\"").replace("\n", " ")
            val cleanTag = sanitize(tag).replace("\"", "\\\"")
            val entry = """{"ts":"$timestamp","level":"$level","tag":"$cleanTag","msg":"$cleanMsg"}"""
            logFile.appendText(entry + "\n", Charsets.UTF_8)
        }
    }

    fun info(tag: String, message: String) = log("INFO", tag, message)
    fun warn(tag: String, message: String) = log("WARN", tag, message)
    fun error(tag: String, message: String) = log("ERROR", tag, message)

    fun readRecentLogs(maxLines: Int = 50): List<String> {
        return runCatching {
            if (!logFile.exists()) emptyList()
            else logFile.readLines(Charsets.UTF_8).takeLast(maxLines)
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun clearLogs() {
        runCatching {
            if (logsDir.exists()) {
                logsDir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    companion object {
        private val SECRET_PATTERNS = listOf(
            Regex("""sk-[A-Za-z0-9_\-]{12,}"""),
            Regex("""AIza[0-9A-Za-z\-_]{20,}"""),
            Regex("""(?i)bearer\s+[A-Za-z0-9\-._~+/]+=*"""),
            Regex("""[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}""")
        )

        fun sanitize(input: String): String {
            var sanitized = input
            for (pattern in SECRET_PATTERNS) {
                sanitized = pattern.replace(sanitized, "[REDACTED]")
            }
            return sanitized
        }

        private fun isoTimestamp(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            return fmt.format(Date())
        }
    }
}
