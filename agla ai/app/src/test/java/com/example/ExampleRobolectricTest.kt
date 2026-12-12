package com.example

import com.example.domain.AiEngineMode
import com.example.domain.AppThemeMode
import com.example.domain.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Localization, Cultural Identity, Default Theme, Local Bundled Assets, and Packaging Tests
 * (TC-LOC-01 & TC-E2E-01 deterministic offline checks).
 */
class ExampleRobolectricTest {

    private fun resolveProjectRoot(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").absoluteFile
        if (dir.name == "app") dir = dir.parentFile ?: dir
        return dir
    }

    @Test
    fun `TC-LOC-01 verifies Uyghur strings Kutadgu Bilig wisdom and metadata sync`() {
        val root = resolveProjectRoot()
        val stringsFile = File(root, "app/src/main/res/values/strings.xml")
        assertTrue(stringsFile.exists())

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stringsFile)
        val nodes = doc.getElementsByTagName("string")
        val map = mutableMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val el = nodes.item(i)
            val key = el.attributes?.getNamedItem("name")?.nodeValue ?: continue
            map[key] = el.textContent.orEmpty()
        }

        assertEquals("UyghurAI دەرىس", map["app_name"])
        assertTrue(map["wisdom_quote"].orEmpty().contains("بىلىم"))
        assertTrue(map["wisdom_source"].orEmpty().contains("قۇتادغۇبىلىك"))
        assertFalse(map.values.any { it.contains("My Application") })

        val metadata = File(root, "metadata.json").readText(Charsets.UTF_8)
        assertTrue("metadata.json must match app_name", metadata.contains("\"name\": \"UyghurAI دەرىس\""))
    }

    @Test
    fun `TC-LOC-02 verifies local bundled Uyghur fonts and custom adaptive launcher icons`() {
        val root = resolveProjectRoot()

        val naskh = File(root, "app/src/main/res/font/noto_naskh_arabic.ttf")
        val sans = File(root, "app/src/main/res/font/noto_sans_arabic.ttf")
        assertTrue("Local Noto Naskh Arabic font must exist", naskh.exists() && naskh.length() > 10_000L)
        assertTrue("Local Noto Sans Arabic font must exist", sans.exists() && sans.length() > 10_000L)

        // Verify all 5 mipmap densities have valid PNG launcher icons & zero legacy .webp files
        val pngMagic = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)
        for (density in listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")) {
            val dir = File(root, "app/src/main/res/mipmap-$density")
            val sq = File(dir, "ic_launcher.png")
            val rd = File(dir, "ic_launcher_round.png")
            assertTrue("$density square PNG missing", sq.exists() && sq.readBytes().take(4).toByteArray().contentEquals(pngMagic))
            assertTrue("$density round PNG missing", rd.exists() && rd.readBytes().take(4).toByteArray().contentEquals(pngMagic))
            assertFalse("$density legacy webp should be deleted", File(dir, "ic_launcher.webp").exists())
            assertFalse("$density legacy round webp should be deleted", File(dir, "ic_launcher_round.webp").exists())
        }
    }

    @Test
    fun `TC-E2E-01 verifies immutable Light default theme Offline default engine and SDD docs`() {
        val defaults = UserPreferences()
        assertEquals("UyghurAI default theme must be LIGHT", AppThemeMode.LIGHT, defaults.themeMode)
        assertEquals("UyghurAI default engine must be OFFLINE_LOCAL", AiEngineMode.OFFLINE_LOCAL, defaults.aiEngineMode)
        assertFalse(defaults.hasOpenAiKey)
        assertFalse(defaults.hasGeminiKey)

        val root = resolveProjectRoot()
        assertTrue(File(root, "README.md").exists())
        assertTrue(File(root, "CHANGELOG.md").exists())
        assertTrue(File(root, "sdd/prd.md").exists())
        assertTrue(File(root, "sdd/spec.md").exists())
        assertTrue(File(root, "sdd/adr.md").exists())
        assertTrue(File(root, "tests/test-plan.md").exists())
        assertTrue(File(root, "tests/test-cases.md").exists())
    }
}
