package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.AppThemeMode
import com.example.domain.UiStylePreset

@Immutable
data class UyghurStyleTokens(
    val preset: UiStylePreset,
    val isDark: Boolean,
    val isClaymorphic: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val glassSurface: Color,
    val cardSurfaceBottom: Color,
    val bevelHighlight: Color,
    val bevelShadow: Color,
    val goldHairline: Color,
    val ornamentStroke: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val heroText: Color,
    val sidebarTop: Color,
    val sidebarBottom: Color,
    val pillAccentTop: Color,
    val pillAccentBottom: Color,
    val kpiTiles: List<Color>,
    val chartColors: List<Color>,
    val recordCrimson: Color
)

private val DefaultStyleTokens = UyghurStyleTokens(
    preset = UiStylePreset.CLAY_SLATE,
    isDark = false,
    isClaymorphic = true,
    bgTop = ClaySlateBgTop,
    bgBottom = ClaySlateBgBottom,
    glassSurface = Color(0xFFCBD8E3),
    cardSurfaceBottom = Color(0xFFB8C9D8),
    bevelHighlight = Color(0xB8FFFFFF),
    bevelShadow = Color(0x47213952),
    goldHairline = Color(0x55FFFFFF),
    ornamentStroke = Color(0x141A334B),
    heroTop = ClaySlateHeroTop,
    heroBottom = ClaySlateHeroBottom,
    heroText = Color(0xFFF3F8FC),
    sidebarTop = ClaySlateSidebarTop,
    sidebarBottom = ClaySlateSidebarBottom,
    pillAccentTop = ClaySlateTealPill,
    pillAccentBottom = ClaySlateTealPillDeep,
    kpiTiles = listOf(ClayKpiMint, ClayKpiSlateMist, ClayKpiIceBlue, ClayKpiLavender),
    chartColors = listOf(
        ChartIceWhite, ChartAqua, ChartTeal, ChartDeepTeal,
        ChartSkyBlue, ChartSlateBlue, ChartIndigo
    ),
    recordCrimson = RecordCrimsonLight
)

val LocalUyghurGlass = staticCompositionLocalOf { DefaultStyleTokens }

private val UyghurShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

fun previewSwatchColors(preset: UiStylePreset): List<Color> = when (preset) {
    UiStylePreset.CLAY_SLATE -> listOf(ClaySlateBgTop, ClaySlateHeroTop, ClayKpiMint, ClayKpiLavender)
    UiStylePreset.UYGHUR_GLASS_DAY -> listOf(UyghurBgLightTop, UyghurSkyPrimaryLight, UyghurTurquoiseSecondaryLight, UyghurGoldTertiaryLight)
    UiStylePreset.MIDNIGHT_LAPIS -> listOf(UyghurBgDarkTop, UyghurSkyPrimaryDark, UyghurTurquoiseSecondaryDark, UyghurGoldTertiaryDark)
    UiStylePreset.ATLAS_SILK -> listOf(AtlasBgTop, AtlasPrimary, AtlasSecondary, AtlasTertiary)
    UiStylePreset.EMERALD_OASIS -> listOf(OasisBgTop, OasisPrimary, OasisSecondary, OasisTertiary)
    UiStylePreset.MINIMAL_INK -> listOf(MinimalBgTop, MinimalPrimary, MinimalSecondary, MinimalTertiary)
}

private fun resolvePalette(preset: UiStylePreset, useDark: Boolean): Pair<ColorScheme, UyghurStyleTokens> {
    val effectiveDark = useDark || preset == UiStylePreset.MIDNIGHT_LAPIS

    if (effectiveDark) {
        val scheme = when (preset) {
            UiStylePreset.CLAY_SLATE -> darkColorScheme(
                primary = Color(0xFF6BC4D2),
                onPrimary = Color(0xFF072830),
                primaryContainer = Color(0xFF1F4255),
                onPrimaryContainer = Color(0xFFD2F3F8),
                secondary = Color(0xFF8FB8D8),
                onSecondary = Color(0xFF0C2236),
                secondaryContainer = Color(0xFF243B52),
                onSecondaryContainer = Color(0xFFDCEBF8),
                tertiary = Color(0xFFB4B6E6),
                onTertiary = Color(0xFF1C1D42),
                tertiaryContainer = Color(0xFF33365E),
                onTertiaryContainer = Color(0xFFE7E8FF),
                background = Color(0xFF152230),
                onBackground = Color(0xFFEBF4FB),
                surface = Color(0xFF1D2F42),
                onSurface = Color(0xFFEBF4FB),
                surfaceVariant = Color(0xFF263D55),
                onSurfaceVariant = Color(0xFFA8C0D6),
                outline = Color(0xFF3B5A78),
                error = RecordCrimsonDark
            )
            UiStylePreset.ATLAS_SILK -> darkColorScheme(
                primary = Color(0xFFF59E0B),
                onPrimary = Color(0xFF2D1602),
                primaryContainer = Color(0xFF522A0E),
                onPrimaryContainer = Color(0xFFFFE7C2),
                secondary = Color(0xFF2DD4BF),
                onSecondary = Color(0xFF042B26),
                secondaryContainer = Color(0xFF12413B),
                onSecondaryContainer = Color(0xFFC4F8F0),
                tertiary = Color(0xFFFB7185),
                onTertiary = Color(0xFF3D0714),
                tertiaryContainer = Color(0xFF5B1425),
                onTertiaryContainer = Color(0xFFFFD9DF),
                background = Color(0xFF18110E),
                onBackground = Color(0xFFFAF1E8),
                surface = Color(0xFF241A16),
                onSurface = Color(0xFFFAF1E8),
                surfaceVariant = Color(0xFF342620),
                onSurfaceVariant = Color(0xFFD4BEB0),
                outline = Color(0xFF5C4337),
                error = RecordCrimsonDark
            )
            UiStylePreset.EMERALD_OASIS -> darkColorScheme(
                primary = Color(0xFF34D399),
                onPrimary = Color(0xFF042B1E),
                primaryContainer = Color(0xFF0E4537),
                onPrimaryContainer = Color(0xFFC5F9E4),
                secondary = Color(0xFF5EEAD4),
                onSecondary = Color(0xFF042D28),
                secondaryContainer = Color(0xFF134842),
                onSecondaryContainer = Color(0xFFCCFBF4),
                tertiary = Color(0xFFE6B84C),
                onTertiary = Color(0xFF332303),
                tertiaryContainer = Color(0xFF4D370A),
                onTertiaryContainer = Color(0xFFFFECC4),
                background = Color(0xFF081B18),
                onBackground = Color(0xFFE8FAF5),
                surface = Color(0xFF102A26),
                onSurface = Color(0xFFE8FAF5),
                surfaceVariant = Color(0xFF193C36),
                onSurfaceVariant = Color(0xFFA0C8BF),
                outline = Color(0xFF2E5C54),
                error = RecordCrimsonDark
            )
            else -> darkColorScheme(
                primary = UyghurSkyPrimaryDark,
                onPrimary = UyghurOnPrimaryDark,
                primaryContainer = UyghurSkyContainerDark,
                onPrimaryContainer = UyghurOnSkyContainerDark,
                secondary = UyghurTurquoiseSecondaryDark,
                onSecondary = UyghurOnSecondaryDark,
                secondaryContainer = UyghurTurquoiseContainerDark,
                onSecondaryContainer = UyghurOnTurquoiseContainerDark,
                tertiary = UyghurGoldTertiaryDark,
                onTertiary = UyghurOnTertiaryDark,
                tertiaryContainer = UyghurGoldContainerDark,
                onTertiaryContainer = UyghurOnGoldContainerDark,
                background = UyghurBgDarkTop,
                onBackground = UyghurOnSurfaceDark,
                surface = UyghurSurfaceDark,
                onSurface = UyghurOnSurfaceDark,
                surfaceVariant = UyghurSurfaceVariantDark,
                onSurfaceVariant = UyghurOnSurfaceVariantDark,
                outline = UyghurOutlineDark,
                error = RecordCrimsonDark
            )
        }

        val tokens = UyghurStyleTokens(
            preset = preset,
            isDark = true,
            isClaymorphic = preset == UiStylePreset.CLAY_SLATE || preset == UiStylePreset.EMERALD_OASIS,
            bgTop = scheme.background,
            bgBottom = scheme.surfaceVariant,
            glassSurface = scheme.surface.copy(alpha = 0.88f),
            cardSurfaceBottom = scheme.surfaceVariant.copy(alpha = 0.80f),
            bevelHighlight = Color(0x38FFFFFF),
            bevelShadow = Color(0x70020810),
            goldHairline = UyghurGoldHairlineDark,
            ornamentStroke = scheme.tertiary.copy(alpha = 0.14f),
            heroTop = scheme.surfaceVariant,
            heroBottom = scheme.background,
            heroText = scheme.onSurface,
            sidebarTop = scheme.surface,
            sidebarBottom = scheme.background,
            pillAccentTop = scheme.primary,
            pillAccentBottom = scheme.secondary,
            kpiTiles = listOf(
                Color(0xFF234D54),
                Color(0xFF23394F),
                Color(0xFF1F425B),
                Color(0xFF33375E)
            ),
            chartColors = listOf(
                ChartIceWhite, ChartAqua, ChartTeal, ChartDeepTeal,
                ChartSkyBlue, ChartSlateBlue, ChartIndigo
            ),
            recordCrimson = RecordCrimsonDark
        )
        return scheme to tokens
    }

    // --- Light (Day) Palettes ---
    return when (preset) {
        UiStylePreset.CLAY_SLATE -> {
            val scheme = lightColorScheme(
                primary = ClaySlateTealPillDeep,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFCDE6EC),
                onPrimaryContainer = Color(0xFF10333D),
                secondary = Color(0xFF3A607D),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD5E3EF),
                onSecondaryContainer = Color(0xFF162C40),
                tertiary = Color(0xFF5D5B9C),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFDFE0F7),
                onTertiaryContainer = Color(0xFF232252),
                background = ClaySlateBgTop,
                onBackground = ClaySlateInk,
                surface = ClaySlateSurfaceLight,
                onSurface = ClaySlateInk,
                surfaceVariant = Color(0xFFD4E0EA),
                onSurfaceVariant = ClaySlateMutedInk,
                outline = Color(0xFF8AA1B5),
                error = RecordCrimsonLight
            )
            scheme to DefaultStyleTokens
        }

        UiStylePreset.ATLAS_SILK -> {
            val scheme = lightColorScheme(
                primary = AtlasPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFDE8CC),
                onPrimaryContainer = Color(0xFF451E03),
                secondary = AtlasSecondary,
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFCCF2EE),
                onSecondaryContainer = Color(0xFF063B36),
                tertiary = AtlasTertiary,
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFFCE0E7),
                onTertiaryContainer = Color(0xFF4C0819),
                background = AtlasBgTop,
                onBackground = Color(0xFF2B1B14),
                surface = Color(0xFFFFFBF6),
                onSurface = Color(0xFF2B1B14),
                surfaceVariant = Color(0xFFF3E7D8),
                onSurfaceVariant = Color(0xFF6B4F40),
                outline = Color(0xFFD9BEA3),
                error = RecordCrimsonLight
            )
            scheme to UyghurStyleTokens(
                preset = preset,
                isDark = false,
                isClaymorphic = true,
                bgTop = AtlasBgTop,
                bgBottom = AtlasBgBottom,
                glassSurface = Color(0xE8FFFBF6),
                cardSurfaceBottom = Color(0xFFEFE1D0),
                bevelHighlight = Color(0xCCFFFFFF),
                bevelShadow = Color(0x36432318),
                goldHairline = Color(0x88C89B3C),
                ornamentStroke = Color(0x18B45309),
                heroTop = AtlasHeroTop,
                heroBottom = AtlasHeroBottom,
                heroText = Color(0xFFFFF8EE),
                sidebarTop = AtlasHeroTop,
                sidebarBottom = AtlasHeroBottom,
                pillAccentTop = Color(0xFFD97706),
                pillAccentBottom = AtlasPrimary,
                kpiTiles = listOf(Color(0xFFF6D6B8), Color(0xFFEAD5C8), Color(0xFFCDE9E4), Color(0xFFF2CCD6)),
                chartColors = listOf(Color(0xFFF59E0B), Color(0xFF0D9488), Color(0xFFBE123C), Color(0xFFB45309), Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFF059669)),
                recordCrimson = RecordCrimsonLight
            )
        }

        UiStylePreset.EMERALD_OASIS -> {
            val scheme = lightColorScheme(
                primary = OasisPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFC8EFE8),
                onPrimaryContainer = Color(0xFF053834),
                secondary = OasisSecondary,
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD0F0DA),
                onSecondaryContainer = Color(0xFF093A1D),
                tertiary = OasisTertiary,
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFF7EBD2),
                onTertiaryContainer = Color(0xFF473208),
                background = OasisBgTop,
                onBackground = Color(0xFF0B2B26),
                surface = Color(0xFFF0F8F5),
                onSurface = Color(0xFF0B2B26),
                surfaceVariant = Color(0xFFDCEEE7),
                onSurfaceVariant = Color(0xFF396159),
                outline = Color(0xFF9AC5B8),
                error = RecordCrimsonLight
            )
            scheme to UyghurStyleTokens(
                preset = preset,
                isDark = false,
                isClaymorphic = true,
                bgTop = OasisBgTop,
                bgBottom = OasisBgBottom,
                glassSurface = Color(0xE0EFF8F4),
                cardSurfaceBottom = Color(0xFFD5E9E0),
                bevelHighlight = Color(0xCCFFFFFF),
                bevelShadow = Color(0x360E3B35),
                goldHairline = Color(0x70B4832C),
                ornamentStroke = Color(0x160F766E),
                heroTop = OasisHeroTop,
                heroBottom = OasisHeroBottom,
                heroText = Color(0xFFECFBF6),
                sidebarTop = OasisHeroTop,
                sidebarBottom = OasisHeroBottom,
                pillAccentTop = Color(0xFF14B8A6),
                pillAccentBottom = OasisPrimary,
                kpiTiles = listOf(Color(0xFFB3DFD5), Color(0xFFC5E5D2), Color(0xFFD2EBE9), Color(0xFFEAE2C6)),
                chartColors = listOf(Color(0xFF2DD4BF), Color(0xFF10B981), Color(0xFF0F766E), Color(0xFF047857), Color(0xFFD97706), Color(0xFF0284C7), Color(0xFF0D9488)),
                recordCrimson = RecordCrimsonLight
            )
        }

        UiStylePreset.MINIMAL_INK -> {
            val scheme = lightColorScheme(
                primary = MinimalPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF1E3A8A),
                secondary = MinimalSecondary,
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE2E8F0),
                onSecondaryContainer = Color(0xFF0F172A),
                tertiary = MinimalTertiary,
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFCFFAFE),
                onTertiaryContainer = Color(0xFF164E63),
                background = MinimalBgTop,
                onBackground = Color(0xFF0F172A),
                surface = Color.White,
                onSurface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFFF1F5F9),
                onSurfaceVariant = Color(0xFF475569),
                outline = Color(0xFFCBD5E1),
                error = RecordCrimsonLight
            )
            scheme to UyghurStyleTokens(
                preset = preset,
                isDark = false,
                isClaymorphic = false,
                bgTop = MinimalBgTop,
                bgBottom = MinimalBgBottom,
                glassSurface = Color(0xF5FFFFFF),
                cardSurfaceBottom = Color(0xFFF8FAFC),
                bevelHighlight = Color(0xFFFFFFFF),
                bevelShadow = Color(0x220F172A),
                goldHairline = Color(0xFFCBD5E1),
                ornamentStroke = Color(0x0D1D4ED8),
                heroTop = MinimalHeroTop,
                heroBottom = MinimalHeroBottom,
                heroText = Color(0xFFF8FAFC),
                sidebarTop = MinimalHeroTop,
                sidebarBottom = MinimalHeroBottom,
                pillAccentTop = Color(0xFF2563EB),
                pillAccentBottom = MinimalPrimary,
                kpiTiles = listOf(Color(0xFFE0F2FE), Color(0xFFF1F5F9), Color(0xFFECFEFF), Color(0xFFEEF2FF)),
                chartColors = listOf(Color(0xFF3B82F6), Color(0xFF06B6D4), Color(0xFF0F766E), Color(0xFF1D4ED8), Color(0xFF6366F1), Color(0xFF475569), Color(0xFF0284C7)),
                recordCrimson = RecordCrimsonLight
            )
        }

        else -> {
            // UYGHUR_GLASS_DAY
            val scheme = lightColorScheme(
                primary = UyghurSkyPrimaryLight,
                onPrimary = UyghurOnPrimaryLight,
                primaryContainer = UyghurSkyContainerLight,
                onPrimaryContainer = UyghurOnSkyContainerLight,
                secondary = UyghurTurquoiseSecondaryLight,
                onSecondary = UyghurOnSecondaryLight,
                secondaryContainer = UyghurTurquoiseContainerLight,
                onSecondaryContainer = UyghurOnTurquoiseContainerLight,
                tertiary = UyghurGoldTertiaryLight,
                onTertiary = UyghurOnTertiaryLight,
                tertiaryContainer = UyghurGoldContainerLight,
                onTertiaryContainer = UyghurOnGoldContainerLight,
                background = UyghurBgLightTop,
                onBackground = UyghurOnSurfaceLight,
                surface = UyghurSurfaceLight,
                onSurface = UyghurOnSurfaceLight,
                surfaceVariant = UyghurSurfaceVariantLight,
                onSurfaceVariant = UyghurOnSurfaceVariantLight,
                outline = UyghurOutlineLight,
                error = RecordCrimsonLight
            )
            scheme to UyghurStyleTokens(
                preset = UiStylePreset.UYGHUR_GLASS_DAY,
                isDark = false,
                isClaymorphic = false,
                bgTop = UyghurBgLightTop,
                bgBottom = UyghurBgLightBottom,
                glassSurface = UyghurGlassSurfaceLight,
                cardSurfaceBottom = Color(0xDCF0F9FF),
                bevelHighlight = Color(0xE6FFFFFF),
                bevelShadow = Color(0x280284C7),
                goldHairline = UyghurGoldHairlineLight,
                ornamentStroke = Color(0x160284C7),
                heroTop = Color(0xFF0B3A5C),
                heroBottom = Color(0xFF07253D),
                heroText = Color(0xFFF4FAFF),
                sidebarTop = Color(0xFF0A3250),
                sidebarBottom = Color(0xFF062035),
                pillAccentTop = Color(0xFF0EA5E9),
                pillAccentBottom = UyghurSkyPrimaryLight,
                kpiTiles = listOf(Color(0xFFCFF3F0), Color(0xFFDDF0FA), Color(0xFFE4F4FD), Color(0xFFF6ECD4)),
                chartColors = listOf(Color(0xFF38BDF8), Color(0xFF2DD4BF), Color(0xFF0284C7), Color(0xFF0D9488), Color(0xFFC89B3C), Color(0xFF6366F1), Color(0xFF0369A1)),
                recordCrimson = RecordCrimsonLight
            )
        }
    }
}

@Composable
fun UyghurDerisTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    stylePreset: UiStylePreset = UiStylePreset.CLAY_SLATE,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val (colorScheme, styleTokens) = resolvePalette(stylePreset, useDark)

    CompositionLocalProvider(LocalUyghurGlass provides styleTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UyghurTypography,
            shapes = UyghurShapes,
            content = content
        )
    }
}
