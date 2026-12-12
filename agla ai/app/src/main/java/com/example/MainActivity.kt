package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.AppTab
import com.example.ui.components.UyghurAtmosphericBackground
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.LectureDetailScreen
import com.example.ui.screens.RecordScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalUyghurGlass
import com.example.ui.theme.UyghurDerisTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UyghurDerisApp()
        }
    }
}

@Composable
fun UyghurDerisApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val recentLectures by viewModel.recentLectures.collectAsStateWithLifecycle()
    val lectures by viewModel.lectures.collectAsStateWithLifecycle()
    val availableTopics by viewModel.availableTopics.collectAsStateWithLifecycle()
    val selectedLecture by viewModel.selectedLecture.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBanner, recordingState.errorMessage) {
        val msg = uiState.statusBanner ?: recordingState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    // Strict Right-To-Left (RTL) layout enforcement across all screens for Uyghur script
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        UyghurDerisTheme(
            themeMode = preferences.themeMode,
            stylePreset = preferences.stylePreset
        ) {
            val showDetail = selectedLecture != null

            UyghurAtmosphericBackground {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useSidebar = maxWidth >= 640.dp

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useSidebar && !showDetail) {
                                SculptedBottomNavBar(
                                    activeTab = uiState.activeTab,
                                    onSelectTab = viewModel::selectTab
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Deep Sculpted Slate Sidebar on Medium/Expanded Screens
                            if (useSidebar && !showDetail) {
                                SculptedSlateSidebar(
                                    activeTab = uiState.activeTab,
                                    onSelectTab = viewModel::selectTab,
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .width(208.dp)
                                        .fillMaxHeight()
                                )
                            }

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                val contentMod = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 760.dp)

                                val currentLecture = selectedLecture
                                if (currentLecture != null) {
                                    LectureDetailScreen(
                                        lecture = currentLecture,
                                        playbackState = playbackState,
                                        isAnalyzing = uiState.isAnalyzing,
                                        onBack = viewModel::closeLectureDetail,
                                        onToggleAudio = viewModel::toggleAudioPlayback,
                                        onSeekAudio = viewModel::seekAudio,
                                        onReanalyze = viewModel::updateAndReanalyzeLecture,
                                        onDelete = viewModel::deleteLecture,
                                        modifier = contentMod
                                    )
                                } else {
                                    when (uiState.activeTab) {
                                        AppTab.RECORD -> RecordScreen(
                                            uiState = uiState,
                                            recordingState = recordingState,
                                            preferences = preferences,
                                            metrics = metrics,
                                            recentLectures = recentLectures,
                                            onTitleChange = viewModel::updateDraftTitle,
                                            onTopicChange = viewModel::updateDraftTopic,
                                            onTranscriptChange = viewModel::updateDraftTranscript,
                                            onLiveDictationToggle = viewModel::setLiveDictationEnabled,
                                            onToggleLightDark = viewModel::toggleLightDarkQuick,
                                            onStartRecording = viewModel::startRecording,
                                            onPauseRecording = viewModel::pauseRecording,
                                            onResumeRecording = viewModel::resumeRecording,
                                            onStopAndAnalyze = viewModel::stopRecordingAndAnalyze,
                                            onAnalyzeTextOnly = viewModel::analyzeTextDraftDirectly,
                                            onOpenArchive = { viewModel.selectTab(AppTab.ARCHIVE) },
                                            onOpenLecture = viewModel::openLecture,
                                            modifier = contentMod
                                        )
                                        AppTab.ARCHIVE -> ArchiveScreen(
                                            lectures = lectures,
                                            searchQuery = uiState.searchQuery,
                                            selectedTopic = uiState.selectedTopicFilter,
                                            availableTopics = availableTopics,
                                            onSearchChange = viewModel::updateSearchQuery,
                                            onTopicSelect = viewModel::updateTopicFilter,
                                            onOpenLecture = viewModel::openLecture,
                                            modifier = contentMod
                                        )
                                        AppTab.SETTINGS -> SettingsScreen(
                                            preferences = preferences,
                                            showAboutDialog = uiState.showAboutDialog,
                                            onSelectTheme = viewModel::setThemeMode,
                                            onSelectStylePreset = viewModel::setStylePreset,
                                            onSelectEngine = viewModel::setAiEngineMode,
                                            onSaveApiKey = viewModel::saveUserApiKey,
                                            onClearApiKey = viewModel::clearUserApiKey,
                                            onBuildJsonBackup = viewModel::buildFullJsonBackup,
                                            onImportJsonBackup = viewModel::importFullJsonBackup,
                                            onCleanWipeAll = viewModel::cleanWipeAllData,
                                            onToggleAboutDialog = viewModel::setAboutDialogVisible,
                                            modifier = contentMod
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SculptedBottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val style = LocalUyghurGlass.current
    val barShape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .shadow(12.dp, barShape, ambientColor = style.bevelShadow, spotColor = style.bevelShadow)
                .clip(barShape)
                .background(
                    Brush.verticalGradient(listOf(style.sidebarTop, style.sidebarBottom))
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.35f))
                        )
                    ),
                    barShape
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomPillItem(
                label = stringResource(R.string.nav_record),
                icon = if (activeTab == AppTab.RECORD) Icons.Rounded.Mic else Icons.Outlined.Mic,
                selected = activeTab == AppTab.RECORD,
                onClick = { onSelectTab(AppTab.RECORD) },
                testTag = "nav_tab_record"
            )
            BottomPillItem(
                label = stringResource(R.string.nav_archive),
                icon = if (activeTab == AppTab.ARCHIVE) {
                    Icons.AutoMirrored.Rounded.LibraryBooks
                } else {
                    Icons.AutoMirrored.Outlined.LibraryBooks
                },
                selected = activeTab == AppTab.ARCHIVE,
                onClick = { onSelectTab(AppTab.ARCHIVE) },
                testTag = "nav_tab_archive"
            )
            BottomPillItem(
                label = stringResource(R.string.nav_settings),
                icon = if (activeTab == AppTab.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                selected = activeTab == AppTab.SETTINGS,
                onClick = { onSelectTab(AppTab.SETTINGS) },
                testTag = "nav_tab_settings"
            )
        }
    }
}

@Composable
private fun BottomPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val style = LocalUyghurGlass.current
    val pillShape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .then(
                if (selected) {
                    Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFDDEAF3), Color(0xFFAEC5D6))
                            )
                        )
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)), pillShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) style.sidebarBottom else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) style.sidebarBottom else Color.White.copy(alpha = 0.80f)
        )
    }
}

@Composable
private fun SculptedSlateSidebar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .shadow(14.dp, shape, ambientColor = style.bevelShadow, spotColor = style.bevelShadow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(style.sidebarTop, style.sidebarBottom)))
            .border(
                BorderStroke(
                    1.2.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.30f), Color.Black.copy(alpha = 0.38f))
                    )
                ),
                shape
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .shadow(10.dp, RoundedCornerShape(22.dp), ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(RoundedCornerShape(22.dp))
                    .border(BorderStroke(1.5.dp, Color(0xFF8BE2E6).copy(alpha = 0.58f)), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_angla_logo_1796391837993),
                    contentDescription = stringResource(R.string.brand_angla_logo_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = stringResource(R.string.brand_angla),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
            Spacer(Modifier.height(6.dp))
            SidebarNavItem(
                label = stringResource(R.string.nav_record),
                icon = Icons.Rounded.Mic,
                selected = activeTab == AppTab.RECORD,
                onClick = { onSelectTab(AppTab.RECORD) }
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_archive),
                icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                selected = activeTab == AppTab.ARCHIVE,
                onClick = { onSelectTab(AppTab.ARCHIVE) }
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_settings),
                icon = Icons.Rounded.Settings,
                selected = activeTab == AppTab.SETTINGS,
                onClick = { onSelectTab(AppTab.SETTINGS) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)), RoundedCornerShape(20.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = style.pillAccentTop,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "%100 تورسىز",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
            Text(
                text = "نۆل ئىز قوغلاش",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val style = LocalUyghurGlass.current
    val pillShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .then(
                if (selected) {
                    Modifier
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFDDEAF3), Color(0xFFAEC5D6)))
                        )
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)), pillShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) style.sidebarBottom else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) style.sidebarBottom else Color.White.copy(alpha = 0.85f)
        )
    }
}
