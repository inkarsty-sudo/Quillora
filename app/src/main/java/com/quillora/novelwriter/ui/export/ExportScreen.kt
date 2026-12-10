// File: app/src/main/java/com/quillora/novelwriter/ui/export/ExportScreen.kt
// Export & Backup screen: format picker, export with share, and ZIP backup create/restore/delete.

package com.quillora.novelwriter.ui.export

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.domain.model.ExportFormat
import com.quillora.novelwriter.domain.model.FileEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    onBack: () -> Unit,
    viewModel: ExportViewModel = hiltViewModel(),
) {
    val format by viewModel.format.collectAsStateWithLifecycle()
    val backups by viewModel.backups.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var restoreCandidate by remember { mutableStateOf<FileEntry?>(null) }
    var restoreDone by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExportViewModel.Event.Message -> {
                    snackbarHostState.showSnackbar(context.getString(event.messageRes))
                }
                is ExportViewModel.Event.ShareFile -> {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = event.shareInfo.mimeType
                        putExtra(Intent.EXTRA_STREAM, event.shareInfo.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, context.getString(R.string.export_button)))
                }
                ExportViewModel.Event.RestoreDone -> restoreDone = true
            }
        }
    }

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.export_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.export_section),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.export_format),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        ExportFormat.entries.forEach { option ->
                            FilterChip(
                                selected = format == option,
                                onClick = { viewModel.setFormat(option) },
                                label = { Text(stringResource(option.labelRes())) },
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.export() },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.export_button))
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.backup_section),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { viewModel.createBackup() }) {
                            Text(stringResource(R.string.backup_create))
                        }
                    }
                    if (backups.isEmpty()) {
                        Text(
                            text = stringResource(R.string.backup_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    backups.forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = dateFormat.format(Date(entry.lastModified)) + " · " +
                                        formatBytes(entry.sizeBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { restoreCandidate = entry }) {
                                Text(stringResource(R.string.backup_restore))
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            TextButton(onClick = { viewModel.deleteBackup(entry) }) {
                                Text(stringResource(R.string.dialog_delete))
                            }
                        }
                    }
                }
            }
        }
    }

    restoreCandidate?.let { entry ->
        AlertDialog(
            onDismissRequest = { restoreCandidate = null },
            title = { Text(stringResource(R.string.backup_restore_title)) },
            text = { Text(stringResource(R.string.backup_restore_body, entry.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        restoreCandidate = null
                        viewModel.restoreBackup(entry)
                    },
                ) {
                    Text(stringResource(R.string.backup_restore))
                }
            },
            dismissButton = {
                TextButton(onClick = { restoreCandidate = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }

    if (restoreDone) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.backup_restore_done)) },
            text = { Text(stringResource(R.string.backup_restore_done_body)) },
            confirmButton = {
                Button(onClick = { exitProcess(0) }) {
                    Text(stringResource(R.string.backup_ok))
                }
            },
        )
    }
}

private fun ExportFormat.labelRes(): Int = when (this) {
    ExportFormat.TXT -> R.string.export_format_txt
    ExportFormat.MARKDOWN -> R.string.export_format_md
    ExportFormat.HTML -> R.string.export_format_html
    ExportFormat.RTF -> R.string.export_format_rtf
    ExportFormat.DOCX -> R.string.export_format_docx
    ExportFormat.EPUB -> R.string.export_format_epub
    ExportFormat.PDF -> R.string.export_format_pdf
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_048_576 -> String.format(Locale.getDefault(), "%.1f MB", bytes / 1_048_576.0)
    bytes >= 1_024 -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1_024.0)
    else -> "$bytes B"
}
