package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AiEngineMode
import com.example.domain.AppThemeMode
import com.example.domain.UiStylePreset
import com.example.domain.UserPreferences
import com.example.ui.components.JustifiedUyghurParagraphs
import com.example.ui.components.KutadguBiligWisdomCard
import com.example.ui.components.UyghurAppFooter
import com.example.ui.components.UyghurGlassCard
import com.example.ui.theme.LocalUyghurGlass
import com.example.ui.theme.previewSwatchColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    showAboutDialog: Boolean,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectStylePreset: (UiStylePreset) -> Unit,
    onSelectEngine: (AiEngineMode) -> Unit,
    onSaveApiKey: (AiEngineMode, String) -> Unit,
    onClearApiKey: (AiEngineMode) -> Unit,
    onBuildJsonBackup: suspend () -> String,
    onImportJsonBackup: (String) -> Unit,
    onCleanWipeAll: () -> Unit,
    onToggleAboutDialog: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var apiKeyDraft by remember(preferences.aiEngineMode) { mutableStateOf("") }
    var showWipeConfirm by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onBuildJsonBackup()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                    onImportJsonBackup(reader.readText())
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        // 0. Exclusive Visual Style Gallery inside Settings (2-Column Grid of all 6 Presets)
        UyghurGlassCard(highlightGold = true) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("settings_style_picker_section")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "كۆرۈنمە يۈز ئۇسلۇبلىرى (6 خىل تاللاش)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "ھازىرقى ئۇسلۇب: ${preferences.stylePreset.titleUg} — ${preferences.stylePreset.subtitleUg}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val presetRows = UiStylePreset.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    presetRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { preset ->
                                SettingsStyleTile(
                                    preset = preset,
                                    selected = preset == preferences.stylePreset,
                                    onClick = { onSelectStylePreset(preset) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Theme Mode Selector (Light Default + Dark Luxury + System)
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = stringResource(R.string.settings_theme_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                ThemeOptionRow(
                    label = stringResource(R.string.settings_theme_light),
                    selected = preferences.themeMode == AppThemeMode.LIGHT,
                    onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                    testTag = "theme_option_light"
                )
                ThemeOptionRow(
                    label = stringResource(R.string.settings_theme_dark),
                    selected = preferences.themeMode == AppThemeMode.DARK,
                    onClick = { onSelectTheme(AppThemeMode.DARK) },
                    testTag = "theme_option_dark"
                )
                ThemeOptionRow(
                    label = stringResource(R.string.settings_theme_system),
                    selected = preferences.themeMode == AppThemeMode.SYSTEM,
                    onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
                    testTag = "theme_option_system"
                )
            }
        }

        // 2. STT & Summarization Engine Selector (100% Offline Default + Optional User-Supplied API Key)
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = stringResource(R.string.settings_engine_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                ThemeOptionRow(
                    label = stringResource(R.string.settings_engine_offline),
                    selected = preferences.aiEngineMode == AiEngineMode.OFFLINE_LOCAL,
                    onClick = { onSelectEngine(AiEngineMode.OFFLINE_LOCAL) },
                    testTag = "engine_option_offline"
                )
                ThemeOptionRow(
                    label = stringResource(R.string.settings_engine_openai),
                    selected = preferences.aiEngineMode == AiEngineMode.USER_OPENAI,
                    onClick = { onSelectEngine(AiEngineMode.USER_OPENAI) },
                    testTag = "engine_option_openai"
                )
                ThemeOptionRow(
                    label = stringResource(R.string.settings_engine_gemini),
                    selected = preferences.aiEngineMode == AiEngineMode.USER_GEMINI,
                    onClick = { onSelectEngine(AiEngineMode.USER_GEMINI) },
                    testTag = "engine_option_gemini"
                )

                val needsKey = preferences.aiEngineMode != AiEngineMode.OFFLINE_LOCAL
                val hasKey = when (preferences.aiEngineMode) {
                    AiEngineMode.USER_OPENAI -> preferences.hasOpenAiKey
                    AiEngineMode.USER_GEMINI -> preferences.hasGeminiKey
                    AiEngineMode.OFFLINE_LOCAL -> false
                }

                AnimatedVisibility(visible = needsKey) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (hasKey) {
                                "شەخسىي ئاچقۇچ Android Keystore AES-256 بىلەن شىفىرلىنىپ ساقلانغان."
                            } else {
                                stringResource(R.string.settings_api_key_hint)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            label = { Text(stringResource(R.string.settings_api_key_label)) },
                            leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_api_key_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveApiKey(preferences.aiEngineMode, apiKeyDraft)
                                    apiKeyDraft = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_api_key_button")
                            ) {
                                Text(stringResource(R.string.settings_api_key_save))
                            }
                            if (hasKey) {
                                OutlinedButton(
                                    onClick = { onClearApiKey(preferences.aiEngineMode) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("clear_api_key_button")
                                ) {
                                    Text(stringResource(R.string.settings_api_key_clear))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Data Sovereignty (JSON Export / Import / Clean Wipe)
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Text(
                        text = stringResource(R.string.settings_data_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                OutlinedButton(
                    onClick = { exportBackupLauncher.launch("uyghurai_deris_backup.json") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("export_json_backup_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_export_json))
                }

                OutlinedButton(
                    onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("import_json_backup_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_import_json))
                }

                Button(
                    onClick = { showWipeConfirm = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("clean_wipe_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_clean_wipe))
                }
            }
        }

        // 4. Privacy Guarantee Card & About Modal Trigger
        UyghurGlassCard(highlightGold = true) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = stringResource(R.string.settings_privacy_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "• نۆل ئىز قوغلاش: Google Analytics، Firebase ۋە Sentry قەتئىي يوق.\n" +
                        "• خىتاي شىركەتلىرىدىن %100 خالىي: Baidu، Tencent، Aliyun، ByteDance ۋە خىتاي AI مودېللىرى چەكلەنگەن.\n" +
                        "• ئەڭ ئاز ئىجازەت: GPS، كامېرا ياكى ئالاقىداشلار زىيارەت قىلىنمايدۇ.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = { onToggleAboutDialog(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_about_dialog_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_about_button))
                }
            }
        }

        KutadguBiligWisdomCard()
        UyghurAppFooter()
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text(stringResource(R.string.wipe_confirm_title)) },
            text = { Text(stringResource(R.string.wipe_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWipeConfirm = false
                        onCleanWipeAll()
                    }
                ) {
                    Text(stringResource(R.string.action_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { onToggleAboutDialog(false) },
            title = { Text("${stringResource(R.string.app_name)} (v1.1.1)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JustifiedUyghurParagraphs(
                        text = "«UyghurAI دەرىس» — UyghurAI گۇرۇپپىسى تەرىپىدىن شەرقىي تۈركىستانلىقلار ئۈچۈن ياسالغان پاكىز، بىخەتەر، نۆل ئىز قوغلايدىغان ۋە %100 تورسىز دەرىس خاتىرىلەش ۋە خۇلاسىلەش قۇرالىدۇر."
                    )
                    Text(
                        text = "${stringResource(R.string.wisdom_quote)}\n${stringResource(R.string.wisdom_source)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onToggleAboutDialog(false) }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }
}

@Composable
private fun SettingsStyleTile(
    preset: UiStylePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalUyghurGlass.current
    val swatches = previewSwatchColors(preset)
    val shape = RoundedCornerShape(18.dp)

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (selected) 8.dp else 3.dp,
                shape = shape,
                ambientColor = style.bevelShadow,
                spotColor = style.bevelShadow
            )
            .clip(shape)
            .border(
                BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else style.bevelHighlight
                ),
                shape
            )
            .clickable(onClick = onClick)
            .testTag("style_preset_${preset.name.lowercase()}"),
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            style.glassSurface
        }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    swatches.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = preset.titleUg,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.subtitleUg,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ThemeOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
