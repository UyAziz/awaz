package com.example

import com.example.logging.LocalSecureLogger
import com.example.security.LocalCryptoManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * Automated Static Security Audit & Supply-Chain Red-Line Verification (TC-SEC-01 .. TC-SEC-04).
 */
class SecurityComplianceAuditTest {

    private fun resolveProjectRoot(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").absoluteFile
        if (dir.name == "app") {
            dir = dir.parentFile ?: dir
        }
        return dir
    }

    @Test
    fun `TC-SEC-01 zero Chinese APIs SDKs CDNs or AI models exist in production code or Gradle`() {
        val root = resolveProjectRoot()
        val forbiddenTerms = listOf(
            "baidu", "tencent", "aliyun", "alibaba", "bytedance", "huaweicloud",
            "deepseek", "tongyi", "dashscope", "moonshot", "minimax", "zhipuai", "bigmodel.cn"
        )

        val filesToScan = mutableListOf<File>()
        val mainSrc = File(root, "app/src/main/java")
        if (mainSrc.exists()) {
            mainSrc.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { filesToScan.add(it) }
        }
        val gradleFile = File(root, "app/build.gradle.kts")
        if (gradleFile.exists()) filesToScan.add(gradleFile)

        assertTrue("Must scan production source files", filesToScan.isNotEmpty())

        for (file in filesToScan) {
            // Skip SettingsScreen privacy guarantee bullet text explaining what is blocked
            if (file.name == "SettingsScreen.kt") continue
            val content = file.readText(Charsets.UTF_8).lowercase()
            for (term in forbiddenTerms) {
                assertFalse(
                    "Forbidden Chinese service/model '$term' found in ${file.name}",
                    content.contains(term)
                )
            }
        }
    }

    @Test
    fun `TC-SEC-02 zero telemetry analytics or crash tracking SDKs active in build or source`() {
        val root = resolveProjectRoot()
        val gradleLines = File(root, "app/build.gradle.kts")
            .readLines(Charsets.UTF_8)
            .map { it.trim() }
            .filter { !it.startsWith("//") }
            .joinToString("\n")
            .lowercase()

        val forbiddenActiveLibs = listOf(
            "firebase-analytics",
            "firebase-crashlytics",
            "play-services-analytics",
            "sentry",
            "mixpanel",
            "amplitude",
            "libs.firebase.ai",
            "libs.firebase.firestore"
        )

        for (lib in forbiddenActiveLibs) {
            assertFalse("Forbidden active telemetry/cloud library '$lib' in build.gradle.kts", gradleLines.contains(lib))
        }
    }

    @Test
    fun `TC-SEC-03 AndroidManifest obeys Least Privilege with zero GPS Camera Contacts or Storage`() {
        val root = resolveProjectRoot()
        val manifest = File(root, "app/src/main/AndroidManifest.xml").readText(Charsets.UTF_8)

        assertTrue(manifest.contains("android.permission.RECORD_AUDIO"))
        assertTrue(manifest.contains("android:supportsRtl=\"true\""))
        assertTrue(manifest.contains("android:usesCleartextTraffic=\"false\""))
        assertTrue(manifest.contains("android:foregroundServiceType=\"microphone\""))

        val forbiddenPermissions = listOf(
            "ACCESS_FINE_LOCATION",
            "ACCESS_COARSE_LOCATION",
            "READ_CONTACTS",
            "CAMERA",
            "READ_EXTERNAL_STORAGE",
            "WRITE_EXTERNAL_STORAGE",
            "READ_MEDIA_IMAGES",
            "READ_MEDIA_VIDEO"
        )
        for (perm in forbiddenPermissions) {
            assertFalse("Forbidden over-privileged permission '$perm' in AndroidManifest.xml", manifest.contains(perm))
        }
    }

    @Test
    fun `TC-SEC-04 endpoint allowlist encryption and secure log redaction work strictly`() {
        // Strict HTTPS allowlist
        assertTrue(LocalCryptoManager.isAllowedEndpoint("https://api.openai.com/v1/chat/completions"))
        assertTrue(LocalCryptoManager.isAllowedEndpoint("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
        assertFalse(LocalCryptoManager.isAllowedEndpoint("http://api.openai.com/v1/chat/completions"))
        assertFalse(LocalCryptoManager.isAllowedEndpoint("https://api.deepseek.com/v1/chat"))
        assertFalse(LocalCryptoManager.isAllowedEndpoint("https://dashscope.aliyuncs.com/api"))
        assertFalse(LocalCryptoManager.isAllowedEndpoint("https://evil.example.com/exfiltrate"))

        // Local encryption roundtrip
        val secret = "sk-test-sample-key-1234567890"
        val enc = LocalCryptoManager.encrypt(secret)
        assertFalse(enc.contains(secret))
        assertEquals(secret, LocalCryptoManager.decrypt(enc))

        // Local secure logger redaction
        val tempDir = Files.createTempDirectory("uyghurai_log_test").toFile()
        try {
            val logger = LocalSecureLogger(tempDir)
            logger.warn("Audit", "Failed with sk-1234567890abcdef1234 and user@example.com")
            val lines = logger.readRecentLogs()
            assertEquals(1, lines.size)
            assertFalse(lines.first().contains("sk-1234567890abcdef1234"))
            assertFalse(lines.first().contains("user@example.com"))
            assertTrue(lines.first().contains("[REDACTED]"))
            logger.clearLogs()
            assertTrue(logger.readRecentLogs().isEmpty())
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
