package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.RecordingSnapshot
import com.example.domain.DashboardMetrics
import com.example.domain.LectureRecord
import com.example.domain.MarkdownExporter
import com.example.domain.OfflineSummarizer
import com.example.domain.RecordingPhase
import com.example.domain.UserPreferences
import com.example.ui.components.ClayIconTile
import com.example.ui.components.ClayKpiMetricCard
import com.example.ui.components.ClayPillButton
import com.example.ui.components.LiveWaveformVisualizer
import com.example.ui.components.TopicDistributionDonutChart
import com.example.ui.components.UyghurAppFooter
import com.example.ui.components.UyghurGlassCard
import com.example.ui.components.WeeklyActivityBarChart
import com.example.ui.theme.LocalUyghurGlass
import com.example.ui.viewmodel.MainUiState

private val QUICK_TOPICS = listOf(
    "ئومۇمىي دەرىس",
    "تارىخ",
    "پەن-تېخنىكا",
    "تىل-ئەدەبىيات",
    "پەلسەپە",
    "ئىقتىساد"
)

@Composable
fun RecordScreen(
    uiState: MainUiState,
    recordingState: RecordingSnapshot,
    preferences: UserPreferences,
    metrics: DashboardMetrics,
    recentLectures: List<LectureRecord>,
    onTitleChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onTranscriptChange: (String) -> Unit,
    onLiveDictationToggle: (Boolean) -> Unit,
    onToggleLightDark: () -> Unit,
    onStartRecording: () -> Unit,
    onPauseRecording: () -> Unit,
    onResumeRecording: () -> Unit,
    onStopAndAnalyze: () -> Unit,
    onAnalyzeTextOnly: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenLecture: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val style = LocalUyghurGlass.current

    // 0 = Live Audio Studio, 1 = Instant Text Summarizer
    var studioMode by rememberSaveable { mutableIntStateOf(0) }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            onStartRecording()
        }
    }

    val isRecording = recordingState.phase == RecordingPhase.RECORDING
    val isPaused = recordingState.phase == RecordingPhase.PAUSED
    val isActiveSession = isRecording || isPaused

    val pulseTransition = rememberInfiniteTransition(label = "record_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isRecording) 1.13f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (isRecording) 0.96f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "btn_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean, Spacious Commercial Top Bar (Dashboard Title + Sculpted Search Pill + Privacy Badge + Day/Night)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "باش تاختا",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "%100 تورسىز ۋە مەخپىي",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Plush Sculpted Search Pill
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .shadow(7.dp, RoundedCornerShape(50), ambientColor = style.bevelShadow, spotColor = style.bevelShadow)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(listOf(style.glassSurface, style.cardSurfaceBottom))
                    )
                    .border(BorderStroke(1.dp, style.bevelHighlight), RoundedCornerShape(50))
                    .clickable(onClick = onOpenArchive)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("dashboard_search_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "ئىزدەش",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "دەرىس ئىزدەش…",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tactile Day/Night Round Pill Button
            IconButton(
                onClick = onToggleLightDark,
                modifier = Modifier
                    .size(46.dp)
                    .shadow(8.dp, CircleShape, ambientColor = style.bevelShadow, spotColor = style.bevelShadow)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(style.pillAccentTop, style.pillAccentBottom))
                    )
                    .border(BorderStroke(1.2.dp, Color.White.copy(alpha = 0.52f)), CircleShape)
                    .testTag("quick_theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (style.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "كۈندۈز / كېچە",
                    tint = Color.White
                )
            }
        }

        // 2. Joyful Showcase 3D Sculpted Hero Banner Card with Bespoke "ئاڭلا" Brand Logo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = style.bevelShadow,
                    spotColor = style.bevelShadow
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF28425B), Color(0xFF1A2F44))
                    )
                )
                .border(
                    BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.42f), Color.Black.copy(alpha = 0.35f))
                        )
                    ),
                    RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Bespoke 3D "ئاڭلا" Brand Emblem + Sculpted Wordmark Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("angla_brand_logo")
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .shadow(14.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black, spotColor = Color.Black)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(0xFF1F354B))
                            .border(
                                BorderStroke(
                                    1.4.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF8BE2E6).copy(alpha = 0.72f),
                                            Color(0xFFE5B96F).copy(alpha = 0.55f)
                                        )
                                    )
                                ),
                                RoundedCornerShape(26.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_angla_logo_1796391837993),
                            contentDescription = stringResource(R.string.brand_angla_logo_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF56A9B0).copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color(0xFF8BE2E6).copy(alpha = 0.50f))
                    ) {
                        Text(
                            text = stringResource(R.string.brand_angla),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFF4FCFF),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isRecording) "نەخ مەيدان ئاڭلانماقتا…" else stringResource(R.string.brand_angla),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFF6FBFF)
                        )
                        if (!isRecording) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE5B96F).copy(alpha = 0.20f),
                                border = BorderStroke(0.8.dp, Color(0xFFE5B96F).copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "تورسىز AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF6D99F),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (isRecording) {
                            "ئېكران ئۆچسىمۇ ئۈزۈلمەيدۇ • يەرلىك ساقلانماقتا"
                        } else {
                            "دەرىس ۋە لېكسىيەڭىزنى تورسىز خاتىرىلەپ، دەرھال خۇلاسىلەڭ"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5E6F5)
                    )
                    Spacer(Modifier.height(2.dp))
                    ClayPillButton(
                        text = when {
                            isRecording -> stringResource(R.string.record_stop_save)
                            isPaused -> stringResource(R.string.record_resume)
                            else -> stringResource(R.string.record_start)
                        },
                        icon = when {
                            isRecording -> Icons.Rounded.Stop
                            isPaused -> Icons.Rounded.PlayArrow
                            else -> Icons.Rounded.Mic
                        },
                        onClick = {
                            studioMode = 0
                            when {
                                isRecording -> onStopAndAnalyze()
                                isPaused -> onResumeRecording()
                                hasAudioPermission -> onStartRecording()
                                else -> audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.testTag("hero_cta_record_button")
                    )
                }
            }
        }

        // Permission Prompt (Least Privilege: Microphone Only)
        AnimatedVisibility(visible = !hasAudioPermission) {
            UyghurGlassCard(highlightGold = true) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.record_permission_required),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ClayPillButton(
                        text = stringResource(R.string.record_permission_grant),
                        icon = Icons.Rounded.Mic,
                        onClick = { audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grant_mic_permission_button")
                    )
                }
            }
        }

        // 3. Four Pastel 3D Sculpted KPI Metric Cards
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 540.dp
            val tiles = style.kpiTiles
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClayKpiMetricCard(
                        icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                        label = "جەمئىي دەرىس",
                        value = "${metrics.totalLectures}",
                        subtitle = "يەرلىك ساقلانغان",
                        tileColor = tiles[0],
                        modifier = Modifier.weight(1f)
                    )
                    ClayKpiMetricCard(
                        icon = Icons.Rounded.AccessTime,
                        label = "ئاڭلىغان ۋاقىت",
                        value = "${metrics.totalMinutes} مىن",
                        subtitle = "ئومۇمىي ئۇزۇنلۇق",
                        tileColor = tiles[1],
                        modifier = Modifier.weight(1f)
                    )
                    ClayKpiMetricCard(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "مۇھىم نۇقتا",
                        value = "${metrics.totalKeyPoints}",
                        subtitle = "تورسىز خۇلاسىلەنگەن",
                        tileColor = tiles[2],
                        modifier = Modifier.weight(1f)
                    )
                    ClayKpiMetricCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = "ئىزچىللىق",
                        value = "${metrics.streakDays} كۈن",
                        subtitle = "ئۈزلۈكسىز ئۆگىنىش",
                        tileColor = tiles[3],
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClayKpiMetricCard(
                            icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                            label = "جەمئىي دەرىس",
                            value = "${metrics.totalLectures}",
                            subtitle = "يەرلىك ساقلانغان",
                            tileColor = tiles[0],
                            modifier = Modifier.weight(1f)
                        )
                        ClayKpiMetricCard(
                            icon = Icons.Rounded.AccessTime,
                            label = "ئاڭلىغان ۋاقىت",
                            value = "${metrics.totalMinutes} مىن",
                            subtitle = "ئومۇمىي ئۇزۇنلۇق",
                            tileColor = tiles[1],
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClayKpiMetricCard(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "مۇھىم نۇقتا",
                            value = "${metrics.totalKeyPoints}",
                            subtitle = "تورسىز خۇلاسىلەنگەن",
                            tileColor = tiles[2],
                            modifier = Modifier.weight(1f)
                        )
                        ClayKpiMetricCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = "ئىزچىللىق",
                            value = "${metrics.streakDays} كۈن",
                            subtitle = "ئۈزلۈكسىز ئۆگىنىش",
                            tileColor = tiles[3],
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. Refined Dual-Mode Live Recording & Instant Summarizer Studio Card
        UyghurGlassCard(highlightGold = isRecording) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sculpted Segmented Pill Toggle inside Studio Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioSegmentPill(
                        label = "جانلىق ئۈن ئېلىش",
                        icon = Icons.Rounded.Mic,
                        selected = studioMode == 0,
                        onClick = { studioMode = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_mode_audio")
                    )
                    StudioSegmentPill(
                        label = "تېكىست خۇلاسىلەش",
                        icon = Icons.Rounded.EditNote,
                        selected = studioMode == 1,
                        onClick = { studioMode = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_mode_text")
                    )
                }

                // Quick Topic Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_TOPICS.forEach { topic ->
                        FilterChip(
                            selected = uiState.draftTopic == topic,
                            onClick = { onTopicChange(topic) },
                            label = { Text(topic) },
                            modifier = Modifier.testTag("topic_chip_$topic")
                        )
                    }
                }

                AnimatedContent(targetState = studioMode, label = "studio_mode_content") { mode ->
                    if (mode == 0) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = OfflineSummarizer.formatDurationUyghur(recordingState.elapsedSeconds),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("recording_timer_text")
                            )

                            LiveWaveformVisualizer(
                                amplitudes = recordingState.amplitudes,
                                isActive = isRecording,
                                modifier = Modifier.testTag("audio_waveform_canvas")
                            )

                            if (uiState.isAnalyzing) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.record_status_analyzing),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!isActiveSession) {
                                        val recordDesc = stringResource(R.string.record_start)
                                        Box(
                                            modifier = Modifier
                                                .size(82.dp)
                                                .scale(buttonScale)
                                                .shadow(12.dp, CircleShape, ambientColor = style.bevelShadow, spotColor = style.bevelShadow)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(style.pillAccentTop, style.pillAccentBottom)
                                                    )
                                                )
                                                .border(BorderStroke(1.5.dp, Color.White.copy(alpha = 0.58f)), CircleShape)
                                                .clickable {
                                                    if (hasAudioPermission) {
                                                        onStartRecording()
                                                    } else {
                                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                    }
                                                }
                                                .semantics { contentDescription = recordDesc }
                                                .testTag("start_recording_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Mic,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                                Text(
                                                    text = stringResource(R.string.record_start),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { if (isRecording) onPauseRecording() else onResumeRecording() },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("pause_resume_recording_button"),
                                            shape = RoundedCornerShape(18.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isRecording) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = null
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(
                                                    if (isRecording) R.string.record_pause else R.string.record_resume
                                                )
                                            )
                                        }

                                        Spacer(Modifier.width(12.dp))

                                        Box(contentAlignment = Alignment.Center) {
                                            if (isRecording) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .scale(pulseScale)
                                                        .clip(CircleShape)
                                                        .background(style.recordCrimson.copy(alpha = 0.22f))
                                                )
                                            }
                                            Button(
                                                onClick = onStopAndAnalyze,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = style.recordCrimson,
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(18.dp),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("stop_recording_button")
                                            ) {
                                                Icon(Icons.Rounded.Stop, contentDescription = null)
                                                Spacer(Modifier.width(6.dp))
                                                Text(stringResource(R.string.record_stop_save))
                                            }
                                        }
                                    }
                                }
                            }

                            // Compact Live Dictation Toggle Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.record_dictation_toggle),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Switch(
                                    checked = preferences.liveDictationEnabled,
                                    onCheckedChange = onLiveDictationToggle,
                                    modifier = Modifier.testTag("live_dictation_switch")
                                )
                            }

                            AnimatedVisibility(visible = uiState.partialDictation.isNotBlank()) {
                                Text(
                                    text = "… ${uiState.partialDictation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.draftTitle,
                                onValueChange = onTitleChange,
                                label = { Text(stringResource(R.string.record_title_label)) },
                                placeholder = { Text(stringResource(R.string.record_title_placeholder)) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("draft_title_input")
                            )

                            OutlinedTextField(
                                value = uiState.draftTranscript,
                                onValueChange = onTranscriptChange,
                                label = { Text(stringResource(R.string.record_live_notes_label)) },
                                placeholder = { Text(stringResource(R.string.record_live_notes_placeholder)) },
                                minLines = 4,
                                maxLines = 8,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("draft_transcript_input")
                            )

                            ClayPillButton(
                                text = stringResource(R.string.record_analyze_text_only),
                                icon = Icons.Rounded.AutoAwesome,
                                enabled = !uiState.isAnalyzing && uiState.draftTranscript.isNotBlank(),
                                onClick = onAnalyzeTextOnly,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("analyze_text_directly_button")
                            )
                        }
                    }
                }
            }
        }

        // 5. Tactile 3D Analytics Charts Row (Weekly Capsules + Topic Donut)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 560.dp
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UyghurGlassCard(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "ھەپتىلىك دەرىس ئومۇمىي كۆرۈنۈشى",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            WeeklyActivityBarChart(dayCounts = metrics.weeklyDayCounts)
                        }
                    }
                    UyghurGlassCard(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "تېمىلار تەقسىماتى",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TopicDistributionDonutChart(distribution = metrics.topicDistribution)
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    UyghurGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "ھەپتىلىك دەرىس ئومۇمىي كۆرۈنۈشى",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            WeeklyActivityBarChart(dayCounts = metrics.weeklyDayCounts)
                        }
                    }
                    UyghurGlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "تېمىلار تەقسىماتى",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TopicDistributionDonutChart(distribution = metrics.topicDistribution)
                        }
                    }
                }
            }
        }

        // 6. Recent Lectures Card ("يېقىنقى دەرىسلەر")
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "يېقىنقى دەرىسلەر",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onOpenArchive) {
                        Text(text = stringResource(R.string.archive_all_topics))
                    }
                }

                if (recentLectures.isEmpty()) {
                    Text(
                        text = "تېخى خاتىرىلەنگەن دەرىس يوق. يۇقىرىدىكى «ئۈنگە ئېلىش» كۇنۇپكىسى بىلەن تۇنجى دەرىسىڭىزنى باشلاڭ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    recentLectures.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .clickable { onOpenLecture(item.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ClayIconTile(
                                icon = Icons.Rounded.GraphicEq,
                                tint = MaterialTheme.colorScheme.primary,
                                tileColor = MaterialTheme.colorScheme.primaryContainer,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.topic} • ${MarkdownExporter.formatDate(item.createdAtMillis).substring(0, 10)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(listOf(style.pillAccentTop, style.pillAccentBottom))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "ئېچىش",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Joyful Bottom Star Wisdom Pill Banner (Echoing the bottom star pill in the reference!)
        UyghurGlassCard(
            cornerRadius = 26.dp,
            contentPadding = 14.dp,
            highlightGold = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClayIconTile(
                    icon = Icons.Rounded.Star,
                    tint = Color(0xFFD99B26),
                    tileColor = MaterialTheme.colorScheme.tertiaryContainer,
                    size = 46.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.wisdom_quote),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.wisdom_source),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ClayPillButton(
                    text = "ئارخىپ",
                    onClick = onOpenArchive,
                    modifier = Modifier.testTag("bottom_banner_archive_button")
                )
            }
        }

        UyghurAppFooter()
    }
}

@Composable
private fun StudioSegmentPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .then(
                if (selected) {
                    Modifier
                        .shadow(4.dp, shape, ambientColor = style.bevelShadow, spotColor = style.bevelShadow)
                        .background(Brush.verticalGradient(listOf(style.pillAccentTop, style.pillAccentBottom)))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)), shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
