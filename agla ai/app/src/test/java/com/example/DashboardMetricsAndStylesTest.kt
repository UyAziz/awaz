package com.example

import com.example.domain.AppThemeMode
import com.example.domain.DashboardMetricsCalculator
import com.example.domain.LectureRecord
import com.example.domain.UiStylePreset
import com.example.domain.UserPreferences
import com.example.ui.theme.previewSwatchColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class DashboardMetricsAndStylesTest {

    @Test
    fun `TC-UNIT-05 calculates KPI metrics 7-day bars streak and topic distribution accurately`() {
        val now = 1764840000000L
        val oneDay = TimeUnit.DAYS.toMillis(1)

        val empty = DashboardMetricsCalculator.calculate(emptyList(), now)
        assertEquals(0, empty.totalLectures)
        assertEquals(7, empty.weeklyDayCounts.size)

        val records = listOf(
            LectureRecord(
                id = 1, title = "تارىخ 1", topic = "تارىخ",
                createdAtMillis = now, durationSeconds = 300,
                audioFilePath = null, transcript = "تېكىست", summary = "خۇلاسە",
                keyPoints = listOf("نۇقتا 1", "نۇقتا 2"), keywords = listOf("تارىخ")
            ),
            LectureRecord(
                id = 2, title = "تارىخ 2", topic = "تارىخ",
                createdAtMillis = now - oneDay, durationSeconds = 600,
                audioFilePath = null, transcript = "تېكىست", summary = "خۇلاسە",
                keyPoints = listOf("نۇقتا 3"), keywords = listOf("قەشقەر")
            ),
            LectureRecord(
                id = 3, title = "پەن 1", topic = "پەن-تېخنىكا",
                createdAtMillis = now - oneDay * 2, durationSeconds = 300,
                audioFilePath = null, transcript = "تېكىست", summary = "خۇلاسە",
                keyPoints = listOf("نۇقتا 4", "نۇقتا 5"), keywords = listOf("پەن")
            )
        )

        val metrics = DashboardMetricsCalculator.calculate(records, now)
        assertEquals(3, metrics.totalLectures)
        assertEquals(20, metrics.totalMinutes)
        assertEquals(5, metrics.totalKeyPoints)
        assertEquals(3, metrics.streakDays)
        assertEquals(3, metrics.weeklyDayCounts.sum())
        assertEquals("تارىخ", metrics.topicDistribution.first().first)
        assertEquals(2, metrics.topicDistribution.first().second)
    }

    @Test
    fun `TC-UNIT-06 validates all 6 selectable visual style presets and Light Clay default`() {
        val defaults = UserPreferences()
        assertEquals(AppThemeMode.LIGHT, defaults.themeMode)
        assertEquals(UiStylePreset.CLAY_SLATE, defaults.stylePreset)

        assertEquals(6, UiStylePreset.entries.size)
        UiStylePreset.entries.forEach { preset ->
            assertTrue("Preset title must not be blank", preset.titleUg.isNotBlank())
            assertTrue("Preset subtitle must not be blank", preset.subtitleUg.isNotBlank())
            assertEquals("Each preset must expose 4 swatch colors", 4, previewSwatchColors(preset).size)
        }
    }

    @Test
    fun `TC-UI-07 enforces style picker in Settings and Angla brand logo without human portrait`() {
        var root = java.io.File(System.getProperty("user.dir") ?: ".").absoluteFile
        if (root.name == "app") root = root.parentFile ?: root

        val homeCode = java.io.File(root, "app/src/main/java/com/example/ui/screens/RecordScreen.kt").readText(Charsets.UTF_8)
        val mainCode = java.io.File(root, "app/src/main/java/com/example/MainActivity.kt").readText(Charsets.UTF_8)
        val settingsCode = java.io.File(root, "app/src/main/java/com/example/ui/screens/SettingsScreen.kt").readText(Charsets.UTF_8)
        val stringsXml = java.io.File(root, "app/src/main/res/values/strings.xml").readText(Charsets.UTF_8)
        val oldPortraitFile = java.io.File(root, "app/src/main/res/drawable/img_deris_hero_mascot_1796390737674.jpg")
        val anglaLogoFile = java.io.File(root, "app/src/main/res/drawable/img_angla_logo_1796391837993.jpg")

        assertTrue("Home screen must not contain style picker strip", !homeCode.contains("StylePresetPickerRow"))
        assertTrue("Home screen must not contain style picker toggle", !homeCode.contains("toggle_style_picker_button"))
        assertTrue("Human portrait drawable must be deleted", !oldPortraitFile.exists())
        assertTrue("Home screen must not reference old portrait", !homeCode.contains("img_deris_hero_mascot"))
        assertTrue("Sidebar must not reference old portrait", !mainCode.contains("img_deris_hero_mascot"))

        assertTrue("Bundled Angla 3D brand logo drawable must exist", anglaLogoFile.exists() && anglaLogoFile.length() > 1024)
        assertTrue("Home screen must showcase Angla brand logo", homeCode.contains("img_angla_logo_1796391837993"))
        assertTrue("Home screen must include angla_brand_logo tag", homeCode.contains("angla_brand_logo"))
        assertTrue("Sidebar must showcase Angla brand logo", mainCode.contains("img_angla_logo_1796391837993"))
        assertTrue("Strings must include ئاڭلا brand resource", stringsXml.contains(">ئاڭلا<"))

        assertTrue("Settings screen must house the style picker section", settingsCode.contains("settings_style_picker_section"))
        assertTrue("Settings screen must render all UiStylePreset tiles", settingsCode.contains("UiStylePreset.entries"))
    }
}
