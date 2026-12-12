package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.UiStylePreset
import com.example.ui.theme.LocalUyghurGlass
import com.example.ui.theme.previewSwatchColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed atmospheric background supporting both tactile 3D frosted slate claymorphism
 * and luminous East Turkestan geometric lattice glassmorphism.
 */
@Composable
fun UyghurAtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val style = LocalUyghurGlass.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(style.bgTop, style.bgBottom),
                    start = Offset.Zero,
                    end = Offset(900f, 1800f)
                )
            )
            .drawBehind {
                // Soft ambient clay / glass light blooms
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (style.isDark) 0.06f else 0.30f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.84f, size.height * 0.08f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width * 0.84f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = if (style.isDark) 0.14f else 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.72f),
                        radius = size.minDimension * 0.58f
                    ),
                    radius = size.minDimension * 0.58f,
                    center = Offset(size.width * 0.14f, size.height * 0.72f)
                )

                // Subtle 8-pointed traditional Uyghur star geometric watermark
                val starCenter = Offset(size.width * 0.14f, size.height * 0.14f)
                val outerR = size.minDimension * 0.15f
                val innerR = outerR * 0.58f
                val path = Path()
                for (i in 0 until 16) {
                    val angle = (i * PI / 8.0) - PI / 2.0
                    val r = if (i % 2 == 0) outerR else innerR
                    val x = starCenter.x + (r * cos(angle)).toFloat()
                    val y = starCenter.y + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = style.ornamentStroke,
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = primary.copy(alpha = if (style.isDark) 0.09f else 0.07f),
                    radius = innerR * 0.62f,
                    center = starCenter,
                    style = Stroke(width = 1.2f)
                )
                // Quiet gold accent dot
                drawCircle(
                    color = tertiary.copy(alpha = 0.12f),
                    radius = 6f,
                    center = starCenter
                )
            },
        content = content
    )
}

/**
 * Tactile 3D Claymorphic / Glassmorphic Card with soft drop shadow, inner specular highlight rim,
 * and subtle top-to-bottom sculptural gradient.
 */
@Composable
fun UyghurGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: Dp = 16.dp,
    highlightGold: Boolean = false,
    tintOverride: Color? = null,
    content: @Composable () -> Unit
) {
    val style = LocalUyghurGlass.current
    val tertiary = MaterialTheme.colorScheme.tertiary
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(cornerRadius)

    val topFill = tintOverride ?: style.glassSurface
    val bottomFill = tintOverride?.copy(
        red = (tintOverride.red * 0.92f).coerceIn(0f, 1f),
        green = (tintOverride.green * 0.92f).coerceIn(0f, 1f),
        blue = (tintOverride.blue * 0.94f).coerceIn(0f, 1f)
    ) ?: style.cardSurfaceBottom

    val rimBrush = if (highlightGold) {
        Brush.linearGradient(
            colors = listOf(
                style.bevelHighlight,
                tertiary.copy(alpha = 0.65f),
                style.bevelShadow
            )
        )
    } else if (style.isClaymorphic) {
        Brush.linearGradient(
            colors = listOf(
                style.bevelHighlight,
                style.bevelHighlight.copy(alpha = 0.28f),
                style.bevelShadow
            ),
            start = Offset.Zero,
            end = Offset(500f, 600f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                style.bevelHighlight,
                style.goldHairline,
                primary.copy(alpha = 0.22f)
            )
        )
    }

    val elevationDp = if (style.isClaymorphic) 10.dp else 4.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevationDp,
                shape = shape,
                ambientColor = style.bevelShadow,
                spotColor = style.bevelShadow
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topFill, bottomFill)
                )
            )
            .border(BorderStroke(1.25.dp, rimBrush), shape)
            .padding(contentPadding)
    ) {
        content()
    }
}

/**
 * 3D Sculpted Clay Icon Tile (matches the elevated square pastel icon badges in the reference).
 */
@Composable
fun ClayIconTile(
    icon: ImageVector,
    tint: Color,
    tileColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    val style = LocalUyghurGlass.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = style.bevelShadow,
                spotColor = style.bevelShadow
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tileColor.copy(alpha = 0.96f),
                        tileColor.copy(
                            red = (tileColor.red * 0.86f).coerceIn(0f, 1f),
                            green = (tileColor.green * 0.88f).coerceIn(0f, 1f),
                            blue = (tileColor.blue * 0.90f).coerceIn(0f, 1f)
                        )
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.72f), Color.Black.copy(alpha = 0.14f))
                    )
                ),
                shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

/**
 * Tactile 3D Pill Action Button matching the sculpted teal CTA pills in the reference image.
 */
@Composable
fun ClayPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val style = LocalUyghurGlass.current
    val shape = RoundedCornerShape(50)
    val bgBrush = if (enabled) {
        Brush.verticalGradient(listOf(style.pillAccentTop, style.pillAccentBottom))
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )
        )
    }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                ambientColor = style.bevelShadow,
                spotColor = style.bevelShadow
            )
            .clip(shape)
            .background(bgBrush)
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.25f))
                    )
                ),
                shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}

/**
 * Pastel 3D Sculpted KPI Metric Tile (matches the 4 colored cards in the reference dashboard).
 */
@Composable
fun ClayKpiMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    tileColor: Color,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    val inkColor = if (style.isDark) Color(0xFFF0F7FC) else Color(0xFF102538)
    val subColor = if (style.isDark) Color(0xFFC5DBEC) else Color(0xFF2F485E)

    UyghurGlassCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        contentPadding = 14.dp,
        tintOverride = tileColor
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ClayIconTile(
                icon = icon,
                tint = if (style.isDark) Color.White else Color(0xFF1D4357),
                tileColor = if (style.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.62f),
                size = 38.dp
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = inkColor,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 3D Capsule Weekly Bar Chart matching the "Listening Overview" chart in the reference dashboard.
 */
@Composable
fun WeeklyActivityBarChart(
    dayCounts: List<Int>,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    val labels = listOf("دۈ", "سە", "چا", "پە", "جۈ", "شە", "يە")
    val safeCounts = if (dayCounts.size == 7) dayCounts else List(7) { 0 }
    val maxVal = (safeCounts.maxOrNull() ?: 0).coerceAtLeast(1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            val count = 7
            val barWidth = (size.width / (count * 2.1f)).coerceIn(14f, 32f)
            val totalBarsW = barWidth * count
            val gap = (size.width - totalBarsW) / (count + 1)
            val bottomY = size.height - 8f

            // Soft horizontal grid lines
            for (g in 0..2) {
                val y = bottomY - (size.height - 20f) * (g / 2f)
                drawLine(
                    color = style.bevelShadow.copy(alpha = 0.18f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.2f
                )
            }

            safeCounts.forEachIndexed { idx, value ->
                val x = gap + idx * (barWidth + gap)
                val fraction = if (safeCounts.all { it == 0 }) {
                    // Subtle resting baseline heights when archive is empty
                    listOf(0.28f, 0.42f, 0.34f, 0.52f, 0.38f, 0.46f, 0.30f)[idx]
                } else {
                    (value.toFloat() / maxVal.toFloat()).coerceIn(0.16f, 1.0f)
                }
                val barH = (size.height - 20f) * fraction
                val topY = bottomY - barH
                val baseColor = style.chartColors[idx % style.chartColors.size]

                // Soft cast shadow
                drawRoundRect(
                    color = style.bevelShadow.copy(alpha = 0.24f),
                    topLeft = Offset(x + 3f, topY + 4f),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
                // Main 3D capsule gradient
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            baseColor.copy(alpha = 0.98f),
                            baseColor.copy(
                                red = (baseColor.red * 0.78f).coerceIn(0f, 1f),
                                green = (baseColor.green * 0.80f).coerceIn(0f, 1f),
                                blue = (baseColor.blue * 0.84f).coerceIn(0f, 1f)
                            )
                        ),
                        startX = x,
                        endX = x + barWidth
                    ),
                    topLeft = Offset(x, topY),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
                // Specular gloss strip on capsule edge
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.42f),
                    topLeft = Offset(x + barWidth * 0.18f, topY + 5f),
                    size = Size(barWidth * 0.20f, (barH - 12f).coerceAtLeast(6f)),
                    cornerRadius = CornerRadius(barWidth * 0.1f, barWidth * 0.1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            labels.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 3D Beveled Donut Chart matching the "Top Genres" chart in the reference dashboard.
 */
@Composable
fun TopicDistributionDonutChart(
    distribution: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    val items = distribution.ifEmpty {
        listOf(
            "ئومۇمىي دەرىس" to 40,
            "تارىخ" to 25,
            "پەن-تېخنىكا" to 20,
            "ئەدەبىيات" to 15
        )
    }
    val total = items.sumOf { it.second }.coerceAtLeast(1)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Canvas(
            modifier = Modifier.size(104.dp)
        ) {
            val strokeWidth = 22.dp.toPx()
            val inset = strokeWidth / 2f + 4f
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)

            // Outer soft ambient ring shadow
            drawArc(
                color = style.bevelShadow.copy(alpha = 0.24f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset + 2f, inset + 3f),
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )

            var startAngle = -90f
            items.forEachIndexed { idx, (_, count) ->
                val sweep = (count.toFloat() / total.toFloat()) * 360f
                val sliceColor = style.chartColors[(idx + 1) % style.chartColors.size]
                drawArc(
                    color = sliceColor,
                    startAngle = startAngle,
                    sweepAngle = (sweep - 2.5f).coerceAtLeast(4f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }

            // Inner specular bevel ring
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = arcSize.minDimension / 2f - strokeWidth / 2f + 1.5f,
                center = center,
                style = Stroke(width = 1.5f)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEachIndexed { idx, (topic, count) ->
                val pct = ((count * 100f) / total).toInt()
                val dotColor = style.chartColors[(idx + 1) % style.chartColors.size]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Horizontal tactile multi-style selector with live color swatches (selectable anywhere in 1 tap).
 */
@Composable
fun StylePresetPickerRow(
    selectedPreset: UiStylePreset,
    onSelectPreset: (UiStylePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        UiStylePreset.entries.forEach { preset ->
            val isSelected = preset == selectedPreset
            val swatches = previewSwatchColors(preset)
            val shape = RoundedCornerShape(18.dp)

            Surface(
                modifier = Modifier
                    .width(142.dp)
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .border(
                        BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else style.bevelHighlight
                        ),
                        shape
                    )
                    .clickable { onSelectPreset(preset) }
                    .testTag("style_preset_${preset.name.lowercase()}"),
                shape = shape,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                } else {
                    style.glassSurface
                }
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            swatches.forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = preset.titleUg,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = preset.subtitleUg,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Renders multi-paragraph Uyghur literary text strictly complying with Uyghur typography rules:
 * - Full justification (TextAlign.Justify)
 * - First-line indentation (~2 Uyghur characters = 28.sp) on every paragraph
 */
@Composable
fun JustifiedUyghurParagraphs(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val paragraphs = text.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        paragraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = TextAlign.Justify,
                    textIndent = TextIndent(firstLine = 28.sp),
                    lineHeight = 30.sp
                ),
                color = color,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Real-time smooth Audio Waveform visualizer Canvas driven by microphone amplitude history.
 */
@Composable
fun LiveWaveformVisualizer(
    amplitudes: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outline

    val activeWeight by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.35f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "waveform_active_weight"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
    ) {
        val bars = amplitudes.ifEmpty { List(44) { 0.08f } }
        val count = bars.size
        val totalSpacing = size.width * 0.36f
        val barWidth = ((size.width - totalSpacing) / count).coerceAtLeast(3f)
        val gap = if (count > 1) totalSpacing / (count - 1) else 0f
        val centerY = size.height / 2f

        drawLine(
            color = outline.copy(alpha = 0.35f),
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = 1.5f
        )

        val activeBrush = Brush.horizontalGradient(
            colors = listOf(primary, secondary, tertiary, primary)
        )

        bars.forEachIndexed { idx, amp ->
            val clamped = amp.coerceIn(0.06f, 1.0f) * activeWeight
            val barHeight = (size.height * 0.88f * clamped).coerceAtLeast(8f)
            val x = idx * (barWidth + gap)
            val topY = centerY - barHeight / 2f
            drawRoundRect(
                brush = activeBrush,
                topLeft = Offset(x, topY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

/**
 * Cultural wisdom card quoting Yusuf Khass Hajib's Kutadgu Bilig.
 */
@Composable
fun KutadguBiligWisdomCard(modifier: Modifier = Modifier) {
    UyghurGlassCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        contentPadding = 16.dp,
        highlightGold = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClayIconTile(
                    icon = Icons.Rounded.AutoAwesome,
                    tint = MaterialTheme.colorScheme.tertiary,
                    tileColor = MaterialTheme.colorScheme.tertiaryContainer,
                    size = 34.dp
                )
                Text(
                    text = "ھېكمەت",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = stringResource(R.string.wisdom_quote),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Justify
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.wisdom_source),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PrivacyStatusChip(
    label: String,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false
) {
    val bg = if (isAccent) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f)
    }
    val fg = if (isAccent) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg
        )
    }
}

@Composable
fun UyghurAppFooter(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.footer_text),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    )
}
