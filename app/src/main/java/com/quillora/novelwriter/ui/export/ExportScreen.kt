// File: app/src/main/java/com/quillora/novelwriter/ui/export/ExportScreen.kt
// Backup and export — dark stage design: clean filled cards, Baloo 2 typography,
// cyan accents, pill format chips and rounded buttons.

package com.quillora.novelwriter.ui.export

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.domain.model.ExportFormat
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.ui.settings.SettingsCardBox
import com.quillora.novelwriter.ui.settings.SettingsChip
import com.quillora.novelwriter.ui.settings.SettingsGhostButton
import com.quillora.novelwriter.ui.settings.SettingsPrimaryButton
import com.quillora.novelwriter.ui.settings.SettingsScaffold
import com.quillora.novelwriter.ui.settings.SettingsSectionTitle
import com.quillora.novelwriter.ui.settings.settingsBody
import com.quillora.novelwriter.ui.settings.settingsCyan
import com.quillora.novelwriter.ui.settings.settingsDim
import com.quillora.novelwriter.ui.settings.settingsInk
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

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

    SettingsScaffold(title = stringResource(R.string.export_title), onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsSectionTitle(text = stringResource(R.string.export_section))
            SettingsCardBox {
                Text(
                    text = stringResource(R.string.export_format),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = settingsBody,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    ExportFormat.entries.forEach { option ->
                        SettingsChip(
                            label = stringResource(option.labelRes()),
                            selected = format == option,
                            onClick = { viewModel.setFormat(option) },
                        )
                    }
                }
                SettingsPrimaryButton(
                    label = stringResource(R.string.export_button),
                    onClick = { viewModel.export() },
                )
            }

            SettingsSectionTitle(text = stringResource(R.string.backup_section))
            SettingsCardBox {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.backup_section),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = settingsInk,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    SettingsPrimaryButton(
                        label = stringResource(R.string.backup_create),
                        onClick = { viewModel.createBackup() },
                    )
                }
                if (backups.isEmpty()) {
                    Text(
                        text = stringResource(R.string.backup_empty),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = settingsDim,
                    )
                } else {
                    backups.forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    fontFamily = BalooFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = settingsInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = dateFormat.format(Date(entry.lastModified)),
                                    fontFamily = BalooFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = settingsDim,
                                )
                            }
                            SettingsGhostButton(
                                label = stringResource(R.string.backup_restore),
                                onClick = { restoreCandidate = entry },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { viewModel.deleteBackup(entry) }) {
                                Text(
                                    text = stringResource(R.string.dialog_delete),
                                    fontFamily = BalooFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = settingsDim,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    restoreCandidate?.let { entry ->
        AlertDialog(
            onDismissRequest = { restoreCandidate = null },
            title = { Text(stringResource(R.string.backup_restore_title)) },
            text = { Text(stringResource(R.string.backup_restore_body, entry.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        restoreCandidate = null
                        viewModel.restoreBackup(entry)
                    },
                ) {
                    Text(
                        text = stringResource(R.string.backup_restore),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Bold,
                        color = settingsCyan,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { restoreCandidate = null }) {
                    Text(
                        text = stringResource(R.string.dialog_cancel),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = settingsDim,
                    )
                }
            },
        )
    }

    if (restoreDone) {
        AlertDialog(
            onDismissRequest = { restoreDone = false },
            title = { Text(stringResource(R.string.backup_restore_done)) },
            text = { Text(stringResource(R.string.backup_restore_done_body)) },
            confirmButton = {
                TextButton(onClick = { exitProcess(0) }) {
                    Text(
                        text = stringResource(R.string.backup_ok),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Bold,
                        color = settingsCyan,
                    )
                }
            },
        )
    }

    SnackbarHost(hostState = snackbarHostState)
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
