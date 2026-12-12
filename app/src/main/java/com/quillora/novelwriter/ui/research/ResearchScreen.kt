// File: app/src/main/java/com/quillora/novelwriter/ui/research/ResearchScreen.kt
// Research Vault screen: category-filtered cards, edit dialog with scene attachment, link opening.

package com.quillora.novelwriter.ui.research

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.domain.model.ResearchItem
import com.quillora.novelwriter.domain.model.ResearchType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchScreen(
    onBack: () -> Unit,
    viewModel: ResearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pinnedIds by viewModel.pinnedIds.collectAsStateWithLifecycle()
    var createOpen by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<ResearchItem?>(null) }
    var deleteItem by remember { mutableStateOf<ResearchItem?>(null) }
    val context = LocalContext.current
    val state = uiState

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.research_title)) },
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
        floatingActionButton = {
            FloatingActionButton(onClick = { createOpen = true }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.research_add),
                )
            }
        },
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                FilterChip(
                    selected = (state as? ResearchViewModel.UiState.Success)?.filter == null,
                    onClick = { viewModel.setFilter(null) },
                    label = { Text(stringResource(R.string.research_filter_all)) },
                )
                ResearchType.entries.forEach { type ->
                    FilterChip(
                        selected = (state as? ResearchViewModel.UiState.Success)?.filter == type,
                        onClick = { viewModel.setFilter(type) },
                        label = { Text(stringResource(type.labelRes())) },
                    )
                }
            }
            when (state) {
                ResearchViewModel.UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        WaveLoader()
                    }
                }
                is ResearchViewModel.UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(state.messageRes),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                is ResearchViewModel.UiState.Success -> {
                    if (state.items.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.research_no_items),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(items = state.items, key = { it.id }) { item ->
                                ResearchCard(
                                    item = item,
                                    sceneTitle = item.sceneId?.let { id ->
                                        state.scenes.firstOrNull { it.id == id }?.title
                                    },
                                    onOpenLink = { link ->
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                                        }
                                    },
                                    onEdit = { editItem = item },
                                    onDelete = { deleteItem = item },
                                    isPinned = item.id in pinnedIds,
                                    onTogglePin = {
                                        viewModel.setResearchPinned(item.id, item.id !in pinnedIds)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (createOpen) {
        ResearchEditDialog(
            initial = null,
            scenes = (state as? ResearchViewModel.UiState.Success)?.scenes.orEmpty(),
            onDismiss = { createOpen = false },
            onConfirm = { type, title, content, uri, sceneId ->
                viewModel.createItem(type, title, content, uri, sceneId)
                createOpen = false
            },
        )
    }
    editItem?.let { item ->
        ResearchEditDialog(
            initial = item,
            scenes = (state as? ResearchViewModel.UiState.Success)?.scenes.orEmpty(),
            onDismiss = { editItem = null },
            onConfirm = { type, title, content, uri, sceneId ->
                viewModel.updateItem(
                    item.copy(type = type, title = title, content = content, uri = uri, sceneId = sceneId),
                )
                editItem = null
            },
        )
    }
    deleteItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteItem = null },
            title = { Text(stringResource(R.string.research_delete_title)) },
            text = { Text(stringResource(R.string.research_delete_body, item.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteItem(item.id)
                        deleteItem = null
                    },
                ) {
                    Text(stringResource(R.string.dialog_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteItem = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun ResearchCard(
    item: ResearchItem,
    sceneTitle: String?,
    onOpenLink: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (isPinned) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_pin),
                        contentDescription = stringResource(R.string.research_pin),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 2.dp).size(14.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(item.type.labelRes()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = " · " + item.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!item.content.isNullOrBlank()) {
                    Text(
                        text = item.content ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = sceneTitle ?: stringResource(R.string.research_scene_none),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!item.uri.isNullOrBlank() && item.type == ResearchType.LINK) {
                TextButton(onClick = { onOpenLink(item.uri ?: "") }) {
                    Text(stringResource(R.string.research_open_link))
                }
            }
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.bookshelf_book_options),
                )
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.bookdetail_edit)) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(
                                if (isPinned) R.string.research_unpin else R.string.research_pin,
                            ),
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_pin),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onTogglePin()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dialog_delete)) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResearchEditDialog(
    initial: ResearchItem?,
    scenes: List<com.quillora.novelwriter.domain.model.Scene>,
    onDismiss: () -> Unit,
    onConfirm: (ResearchType, String, String?, String?, String?) -> Unit,
) {
    var type by remember { mutableStateOf(initial?.type ?: ResearchType.NOTE) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var uri by remember { mutableStateOf(initial?.uri ?: "") }
    var sceneId by remember { mutableStateOf(initial?.sceneId) }
    var sceneMenuExpanded by remember { mutableStateOf(false) }
    val selectedSceneTitle = scenes.firstOrNull { it.id == sceneId }?.title
        ?: stringResource(R.string.research_scene_none)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.research_add else R.string.research_edit
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    ResearchType.entries.forEach { option ->
                        FilterChip(
                            selected = type == option,
                            onClick = { type = option },
                            label = { Text(stringResource(option.labelRes())) },
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.research_item_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(stringResource(R.string.research_content)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uri,
                    onValueChange = { uri = it },
                    label = { Text(stringResource(R.string.research_uri)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ExposedDropdownMenuBox(
                    expanded = sceneMenuExpanded,
                    onExpandedChange = { sceneMenuExpanded = it },
                ) {
                    OutlinedTextField(
                        value = selectedSceneTitle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.research_attached_scene)) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = sceneMenuExpanded)
                        },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = sceneMenuExpanded,
                        onDismissRequest = { sceneMenuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.research_scene_none)) },
                            onClick = {
                                sceneId = null
                                sceneMenuExpanded = false
                            },
                        )
                        scenes.forEach { scene ->
                            DropdownMenuItem(
                                text = {
                                    Text(scene.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                },
                                onClick = {
                                    sceneId = scene.id
                                    sceneMenuExpanded = false
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onConfirm(
                        type,
                        title.trim(),
                        content.trim().ifBlank { null },
                        uri.trim().ifBlank { null },
                        sceneId,
                    )
                },
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

private fun ResearchType.labelRes(): Int = when (this) {
    ResearchType.NOTE -> R.string.research_type_note
    ResearchType.LINK -> R.string.research_type_link
    ResearchType.IMAGE -> R.string.research_type_image
    ResearchType.PDF -> R.string.research_type_pdf
    ResearchType.VIDEO -> R.string.research_type_video
    ResearchType.FILE -> R.string.research_type_file
    ResearchType.GLOSSARY -> R.string.research_type_glossary
}
