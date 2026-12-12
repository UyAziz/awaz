package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackState
import com.example.domain.LectureRecord
import com.example.domain.MarkdownExporter
import com.example.domain.OfflineSummarizer
import com.example.ui.components.JustifiedUyghurParagraphs
import com.example.ui.components.UyghurAppFooter
import com.example.ui.components.UyghurGlassCard
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LectureDetailScreen(
    lecture: LectureRecord,
    playbackState: PlaybackState,
    isAnalyzing: Boolean,
    onBack: () -> Unit,
    onToggleAudio: (String) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onReanalyze: (LectureRecord, String) -> Unit,
    onDelete: (LectureRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var isEditingTranscript by remember(lecture.id) { mutableStateOf(false) }
    var editedTranscript by remember(lecture.id, lecture.transcript) { mutableStateOf(lecture.transcript) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingExportContent by remember { mutableStateOf<String?>(null) }

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val content = pendingExportContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }
        }
        pendingExportContent = null
    }

    val saveTextLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val content = pendingExportContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }
        }
        pendingExportContent = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.detail_back)
                )
            }
            Text(
                text = lecture.topic.ifBlank { "دەرىس" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("detail_delete_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.detail_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        // Title & Metadata Glass Card
        UyghurGlassCard(highlightGold = true) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${MarkdownExporter.formatDate(lecture.createdAtMillis)} • ${lecture.engineUsed}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Local Audio Player if recording file exists
                val audioPath = lecture.audioFilePath
                if (audioPath != null && File(audioPath).exists()) {
                    val isCurrentTrack = playbackState.activePath == audioPath
                    val isPlaying = isCurrentTrack && playbackState.isPlaying
                    val durationMs = if (isCurrentTrack && playbackState.durationMs > 0) {
                        playbackState.durationMs
                    } else {
                        (lecture.durationSeconds * 1000L).toInt().coerceAtLeast(1000)
                    }
                    val currentMs = if (isCurrentTrack) playbackState.currentMs else 0

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { onToggleAudio(audioPath) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("detail_audio_play_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(
                                    if (isPlaying) R.string.detail_audio_pause else R.string.detail_audio_play
                                ),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Slider(
                                value = currentMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                onValueChange = { onSeekAudio(it.toInt()) },
                                valueRange = 0f..durationMs.toFloat()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = OfflineSummarizer.formatDurationUyghur((currentMs / 1000).toLong()),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = OfflineSummarizer.formatDurationUyghur((durationMs / 1000).toLong()),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // Export & Share Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    pendingExportContent = MarkdownExporter.toMarkdown(lecture)
                    saveDocumentLauncher.launch("deris_${lecture.id}.md")
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("export_markdown_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.detail_export_md), style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = {
                    pendingExportContent = MarkdownExporter.toPlainText(lecture)
                    saveTextLauncher.launch("deris_${lecture.id}.txt")
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("export_text_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.detail_export_txt), style = MaterialTheme.typography.labelMedium)
            }
            IconButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, lecture.title)
                        putExtra(Intent.EXTRA_TEXT, MarkdownExporter.toMarkdown(lecture))
                    }
                    context.startActivity(Intent.createChooser(shareIntent, lecture.title))
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .testTag("share_lecture_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.detail_share),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // 1. Concise Summary (Justified + 2-char Indented Uyghur Typography)
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.detail_section_summary)
                )
                JustifiedUyghurParagraphs(
                    text = lecture.summary,
                    modifier = Modifier.testTag("detail_summary_text")
                )
            }
        }

        // 2. Key Points List
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.Rounded.CheckCircleOutline,
                    title = stringResource(R.string.detail_section_key_points)
                )
                lecture.keyPoints.forEachIndexed { idx, point ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Justify),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Key Terms / Concepts
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.AutoMirrored.Rounded.Label,
                    title = stringResource(R.string.detail_section_keywords)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    lecture.keywords.forEach { kw ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = kw,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // 4. Full Transcript (Editable + Re-analyze)
        UyghurGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        icon = Icons.Rounded.Description,
                        title = stringResource(R.string.detail_section_transcript)
                    )
                    IconButton(
                        onClick = { isEditingTranscript = !isEditingTranscript },
                        modifier = Modifier.testTag("toggle_edit_transcript_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "تەھرىرلەش",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (isEditingTranscript) {
                    OutlinedTextField(
                        value = editedTranscript,
                        onValueChange = { editedTranscript = it },
                        minLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_transcript_field")
                    )
                    Button(
                        onClick = {
                            onReanalyze(lecture, editedTranscript)
                            isEditingTranscript = false
                        },
                        enabled = !isAnalyzing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("reanalyze_lecture_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.detail_reanalyze))
                    }
                } else {
                    if (lecture.transcript.isBlank()) {
                        Text(
                            text = "تېكىست كىرگۈزۈلمىگەن. يۇقىرىدىكى قەلەم كۇنۇپكىسىنى بېسىپ تېكىست قوشالايسىز ياكى قايتا خۇلاسىلىيەلەيسىز.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        JustifiedUyghurParagraphs(
                            text = lecture.transcript,
                            modifier = Modifier.testTag("detail_transcript_text")
                        )
                    }
                }
            }
        }

        UyghurAppFooter()
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("دەرىسنى ئۆچۈرەمسىز؟") },
            text = { Text("بۇ دەرىس خاتىرىسى ۋە يەرلىك ئاۋاز ھۆججىتى تېلېفوندىن پۈتۈنلەي ئۆچۈرۈلىدۇ.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(lecture)
                    }
                ) {
                    Text(stringResource(R.string.detail_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
