// File: app/src/main/java/com/quillora/novelwriter/ui/files/FilesBrowserScreen.kt
// Files & Backups: storage usage bar, category sections, share/open/delete per file.

package com.quillora.novelwriter.ui.files

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.ui.settings.SettingsTopBar
import com.quillora.novelwriter.ui.settings.settingsBody
import com.quillora.novelwriter.ui.settings.settingsCanvas
import com.quillora.novelwriter.ui.settings.settingsCard
import com.quillora.novelwriter.ui.settings.settingsChip
import com.quillora.novelwriter.ui.settings.settingsCyan
import com.quillora.novelwriter.ui.settings.settingsDim
import com.quillora.novelwriter.ui.settings.settingsInk
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesBrowserScreen(
    onBack: () -> Unit,
    viewModel: FilesBrowserViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var deletingEntry by remember { mutableStateOf<FileEntry?>(null) }
    val deletedMessage = stringResource(R.string.files_deleted)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is FilesBrowserViewModel.Event.ShareFile -> {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = event.info.mimeType
                        putExtra(Intent.EXTRA_STREAM, event.info.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(send, null))
                    }
                }
                is FilesBrowserViewModel.Event.OpenFile -> {
                    val view = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(event.info.uri, event.info.mimeType)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching { context.startActivity(view) }
                        .onFailure { snackbarHostState.showSnackbar(context.getString(R.string.files_open_failed)) }
                }
                is FilesBrowserViewModel.Event.Message -> {
                    snackbarHostState.showSnackbar(
                        if (event.messageRes == R.string.files_deleted) deletedMessage
                        else context.getString(event.messageRes)
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = settingsCanvas,
        topBar = {
            SettingsTopBar(title = stringResource(R.string.files_title), onBack = onBack)
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        when (val state = uiState) {
            FilesBrowserViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    WaveLoader()
                }
            }
            is FilesBrowserViewModel.UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(state.messageRes),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            is FilesBrowserViewModel.UiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        StorageCard(usedBytes = state.storage.usedBytes, freeBytes = state.storage.freeBytes)
                    }
                    state.categories.forEach { categoryFiles ->
                        item(key = "header_" + categoryFiles.category.name) {
                            CategoryHeader(category = categoryFiles.category)
                        }
                        if (categoryFiles.files.isEmpty()) {
                            item(key = "empty_" + categoryFiles.category.name) {
                                Text(
                                    text = stringResource(R.string.files_empty_folder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
                                )
                            }
                        } else {
                            items(items = categoryFiles.files, key = { it.absolutePath }) { entry ->
                                FileRow(
                                    entry = entry,
                                    onShare = { viewModel.shareFile(entry) },
                                    onOpen = { viewModel.openFile(entry) },
                                    onDelete = { deletingEntry = entry },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    deletingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            title = { Text(stringResource(R.string.files_delete_title)) },
            text = {
                Text(stringResource(R.string.files_delete_body, entry.name))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteFile(entry)
                        deletingEntry = null
                    },
                ) {
                    Text(stringResource(R.string.dialog_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEntry = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun StorageCard(usedBytes: Long, freeBytes: Long) {
    val total = (usedBytes + freeBytes).coerceAtLeast(1L)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(settingsCard)
            .padding(18.dp),
    ) {
        Text(
            text = stringResource(R.string.files_storage_title),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = settingsInk,
        )
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { usedBytes.toFloat() / total.toFloat() },
            modifier = Modifier.fillMaxWidth(),
            color = settingsCyan,
            trackColor = settingsChip,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(
                R.string.files_storage_used,
                formatBytes(usedBytes),
                formatBytes(freeBytes),
            ),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = settingsBody,
        )
    }
}

@Composable
private fun CategoryHeader(category: FileCategory) {
    Text(
        text = stringResource(
            when (category) {
                FileCategory.BACKUPS -> R.string.files_category_backups
                FileCategory.EXPORTS -> R.string.files_category_exports
                FileCategory.AVATARS -> R.string.files_category_avatars
                FileCategory.RESEARCH -> R.string.files_category_research
                FileCategory.INBOX -> R.string.files_category_inbox
            }
        ),
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = settingsDim,
        modifier = Modifier.padding(top = 12.dp, start = 4.dp),
    )
}

@Composable
private fun FileRow(
    entry: FileEntry,
    onShare: () -> Unit,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(settingsCard)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val isImage = entry.name.substringAfterLast('.', "").lowercase() in setOf("png", "jpg", "jpeg", "webp", "gif")
        Icon(
            imageVector = if (isImage) Icons.Outlined.Image else Icons.Outlined.Description,
            contentDescription = stringResource(R.string.content_description_file_icon),
            tint = settingsCyan,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.size(12.dp))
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
                text = formatBytes(entry.sizeBytes) + " · " + dateFormat.format(Date(entry.lastModified)),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = settingsDim,
            )
        }
        IconButton(onClick = onOpen) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = stringResource(R.string.files_open),
            )
        }
        IconButton(onClick = onShare) {
            Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = stringResource(R.string.files_share),
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.dialog_delete),
            )
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val units = listOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var unitIndex = 0
    while (value >= 1024.0 && unitIndex < units.size - 1) {
        value /= 1024.0
        unitIndex += 1
    }
    val formatted = if (unitIndex == 0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
    return formatted + " " + units[unitIndex]
}
