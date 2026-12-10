// File: app/src/main/java/com/quillora/novelwriter/ui/bookdetail/BookDetailScreen.kt
// Book structure screen: reorderable outline (Parts -> Chapters -> Scenes) and corkboard grid.

@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.quillora.novelwriter.ui.bookdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import kotlinx.coroutines.launch
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import sh.calvin.reorderable.rememberReorderableLazyListState

private sealed interface DialogState {
    data object None : DialogState
    data class AddPart(val initial: String = "") : DialogState
    data class EditPart(val part: Part) : DialogState
    data class AddChapter(val partId: String?) : DialogState
    data class EditChapter(val chapterId: String) : DialogState
    data class AddScene(val chapterId: String) : DialogState
    data class EditScene(val sceneId: String) : DialogState
    data class DeletePart(val id: String, val title: String) : DialogState
    data class DeleteChapter(val id: String, val title: String) : DialogState
    data class DeleteScene(val id: String, val title: String) : DialogState
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun BookDetailScreen(
    onBack: () -> Unit,
    onSceneClick: (String) -> Unit,
    onOpenBible: () -> Unit,
    onOpenResearch: () -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPlotGrid: () -> Unit,
    onOpenRelationships: () -> Unit,
    onOpenNames: () -> Unit,
    viewModel: BookDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<DialogState>(DialogState.None) }
    var editBookOpen by remember { mutableStateOf(false) }
    val state = uiState

    val drawerState = androidx.compose.material3.rememberDrawerState(
        androidx.compose.material3.DrawerValue.Closed,
    )
    val drawerScope = androidx.compose.runtime.rememberCoroutineScope()
    val successState = state as? BookDetailViewModel.UiState.Success
    androidx.compose.material3.ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            BookDetailSidebar(
                corkboardMode = successState?.corkboardMode == true,
                onAddPart = {
                    drawerScope.launch { drawerState.close() }
                    dialog = DialogState.AddPart()
                },
                onAddChapter = {
                    drawerScope.launch { drawerState.close() }
                    dialog = DialogState.AddChapter(null)
                },
                onToggleView = {
                    drawerScope.launch { drawerState.close() }
                    viewModel.setCorkboardMode(!(successState?.corkboardMode == true))
                },
                onSearch = {
                    drawerScope.launch { drawerState.close() }
                    onOpenSearch()
                },
                onEditBook = {
                    drawerScope.launch { drawerState.close() }
                    editBookOpen = true
                },
                onBible = {
                    drawerScope.launch { drawerState.close() }
                    onOpenBible()
                },
                onResearch = {
                    drawerScope.launch { drawerState.close() }
                    onOpenResearch()
                },
                onTimeline = {
                    drawerScope.launch { drawerState.close() }
                    onOpenTimeline()
                },
                onPlotGrid = {
                    drawerScope.launch { drawerState.close() }
                    onOpenPlotGrid()
                },
                onRelationships = {
                    drawerScope.launch { drawerState.close() }
                    onOpenRelationships()
                },
                onNames = {
                    drawerScope.launch { drawerState.close() }
                    onOpenNames()
                },
                onReview = {
                    drawerScope.launch { drawerState.close() }
                    onOpenReview()
                },
                onStats = {
                    drawerScope.launch { drawerState.close() }
                    onOpenStats()
                },
                onExport = {
                    drawerScope.launch { drawerState.close() }
                    onOpenExport()
                },
            )
        },
    ) {
    Scaffold(
        topBar = {
            WaveTopBar(
                title = {
                    val title = (state as? BookDetailViewModel.UiState.Success)?.book?.title ?: ""
                    Text(text = title, maxLines = 1)
                },
                navigationIcon = {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.editor_back),
                            )
                        }
                        IconButton(
                            onClick = { drawerScope.launch { drawerState.open() } },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.binder_open),
                            )
                        }
                    }
                },

            )
        },
    ) { paddingValues ->
        when (state) {
            BookDetailViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    WaveLoader()
                }
            }
            is BookDetailViewModel.UiState.Error -> {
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
            is BookDetailViewModel.UiState.Success -> {
                if (state.rows.isEmpty()) {
                    BookEmptyState(
                        paddingValues = paddingValues,
                        onAddPart = { dialog = DialogState.AddPart() },
                        onAddChapter = { dialog = DialogState.AddChapter(null) },
                    )
                } else if (state.corkboardMode) {
                    CorkboardGrid(
                        state = state,
                        paddingValues = paddingValues,
                        viewModel = viewModel,
                        onSceneClick = onSceneClick,
                        onEditScene = { dialog = DialogState.EditScene(it) },
                    )
                } else {
                    OutlineList(
                        state = state,
                        paddingValues = paddingValues,
                        viewModel = viewModel,
                        onSceneClick = onSceneClick,
                        onAddChapter = { dialog = DialogState.AddChapter(it) },
                        onEditPart = { dialog = DialogState.EditPart(it) },
                        onEditChapter = { dialog = DialogState.EditChapter(it) },
                        onAddScene = { dialog = DialogState.AddScene(it) },
                        onEditScene = { dialog = DialogState.EditScene(it) },
                        onDeletePart = { id, title -> dialog = DialogState.DeletePart(id, title) },
                        onDeleteChapter = { id, title -> dialog = DialogState.DeleteChapter(id, title) },
                        onDeleteScene = { id, title -> dialog = DialogState.DeleteScene(id, title) },
                    )
                }
            }
        }
    }

    }
    when (val d = dialog) {
        is DialogState.AddPart -> TitleDialog(
            titleRes = R.string.bookdetail_add_part,
            initial = d.initial,
            onDismiss = { dialog = DialogState.None },
            onConfirm = {
                viewModel.addPart(it)
                dialog = DialogState.None
            },
        )
        is DialogState.EditPart -> TitleDialog(
            titleRes = R.string.bookdetail_edit,
            initial = d.part.title,
            onDismiss = { dialog = DialogState.None },
            onConfirm = {
                viewModel.updatePart(d.part.copy(title = it))
                dialog = DialogState.None
            },
        )
        is DialogState.AddChapter -> ChapterEditDialog(
            initial = null,
            onDismiss = { dialog = DialogState.None },
            onConfirm = { title, status, beatType ->
                viewModel.addChapter(title = title, partId = d.partId, status = status, beatType = beatType)
                dialog = DialogState.None
            },
        )
        is DialogState.EditChapter -> {
            val chapter = (state as? BookDetailViewModel.UiState.Success)
                ?.rows
                ?.filterIsInstance<OutlineRow.ChapterRow>()
                ?.firstOrNull { it.chapter.id == d.chapterId }
                ?.chapter
            if (chapter != null) {
                ChapterEditDialog(
                    initial = chapter,
                    onDismiss = { dialog = DialogState.None },
                    onConfirm = { title, status, beatType ->
                        viewModel.updateChapter(
                            chapter.copy(title = title, status = status, beatType = beatType)
                        )
                        dialog = DialogState.None
                    },
                )
            }
        }
        is DialogState.AddScene -> TitleDialog(
            titleRes = R.string.bookdetail_add_scene,
            initial = "",
            onDismiss = { dialog = DialogState.None },
            onConfirm = {
                viewModel.addScene(chapterId = d.chapterId, title = it)
                dialog = DialogState.None
            },
        )
        is DialogState.EditScene -> {
            val scene = (state as? BookDetailViewModel.UiState.Success)
                ?.scenesByChapter
                ?.values
                ?.flatten()
                ?.firstOrNull { it.id == d.sceneId }
            if (scene != null) {
                TitleDialog(
                    titleRes = R.string.bookdetail_edit,
                    initial = scene.title,
                    onDismiss = { dialog = DialogState.None },
                    onConfirm = {
                        viewModel.updateScene(scene.copy(title = it))
                        dialog = DialogState.None
                    },
                )
            }
        }
        is DialogState.DeletePart -> ConfirmDeleteDialog(
            titleRes = R.string.bookdetail_delete_part_title,
            bodyRes = R.string.bookdetail_delete_part_body,
            bodyArg = d.title,
            onDismiss = { dialog = DialogState.None },
            onConfirm = {
                viewModel.deletePart(d.id)
                dialog = DialogState.None
            },
        )
        is DialogState.DeleteChapter -> ConfirmDeleteDialog(
            titleRes = R.string.bookdetail_delete_chapter_title,
            bodyRes = R.string.bookdetail_delete_chapter_body,
            bodyArg = d.title,
            onDismiss = { dialog = DialogState.None },
            onConfirm = {
                viewModel.deleteChapter(d.id)
                dialog = DialogState.None
            },
        )
        is DialogState.DeleteScene -> ConfirmDeleteDialog(
            titleRes = R.string.bookdetail_delete_scene_title,
            bodyRes = R.string.bookdetail_delete_scene_body,
            bodyArg = d.title,
            onDismiss = { dialog = DialogState.None },
            onConfirm = {
                viewModel.deleteScene(d.id)
                dialog = DialogState.None
            },
        )
        DialogState.None -> Unit
    }

    if (editBookOpen) {
        val success = state as? BookDetailViewModel.UiState.Success
        if (success != null) {
            com.quillora.novelwriter.ui.bookshelf.BookEditDialog(
                existing = success.book,
                onDismiss = { editBookOpen = false },
                onConfirm = { draft ->
                    viewModel.updateBook(
                        success.book.copy(
                            title = draft.title,
                            author = draft.author,
                            genre = draft.genre,
                            description = draft.description,
                            coverColor = draft.coverColor,
                            targetWordCount = draft.targetWordCount,
                            dailyGoal = draft.dailyGoal,
                            status = draft.status,
                        ),
                    )
                    editBookOpen = false
                },
            )
        }
    }
}

@Composable
private fun OutlineList(
    state: BookDetailViewModel.UiState.Success,
    paddingValues: PaddingValues,
    viewModel: BookDetailViewModel,
    onSceneClick: (String) -> Unit,
    onAddChapter: (String?) -> Unit,
    onEditPart: (Part) -> Unit,
    onEditChapter: (String) -> Unit,
    onAddScene: (String) -> Unit,
    onEditScene: (String) -> Unit,
    onDeletePart: (String, String) -> Unit,
    onDeleteChapter: (String, String) -> Unit,
    onDeleteScene: (String, String) -> Unit,
) {
    val lazyListState = rememberLazyListState()
    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val fromKey = from.key.toString()
        val toKey = to.key.toString()
        val fromId = fromKey.substringAfter('/')
        when {
            fromKey.startsWith("part/") && toKey.startsWith("part/") ->
                viewModel.onPartMove(fromId, toKey.substringAfter('/'))
            fromKey.startsWith("chapter/") && toKey.startsWith("chapter/") ->
                viewModel.onChapterMove(fromId, toKey.substringAfter('/'))
            fromKey.startsWith("chapter/") && toKey.startsWith("scene/") ->
                viewModel.onChapterMove(fromId, viewModel.chapterIdOfScene(toKey.substringAfter('/')) ?: return@rememberReorderableLazyListState)
            fromKey.startsWith("scene/") && toKey.startsWith("scene/") ->
                viewModel.onSceneMove(fromId, toKey.substringAfter('/'))
        }
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize().padding(paddingValues),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(items = state.rows, key = { rowKey(it) }) { row ->
            when (row) {
                is OutlineRow.PartRow -> {
                    ReorderableItem(reorderableState, key = rowKey(row)) { isDragging ->
                        androidx.compose.material3.Surface(
                            shadowElevation = if (isDragging) 4.dp else 0.dp,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            PartRowContent(
                                part = row.part,
                                chapterCount = row.chapterCount,
                                expanded = viewModel.isPartExpanded(row.part.id),
                                onToggle = { viewModel.togglePart(row.part.id) },
                                onAddChapter = { onAddChapter(row.part.id) },
                                onEdit = { onEditPart(row.part) },
                                onDelete = { onDeletePart(row.part.id, row.part.title) },
                                dragHandle = {
                                    IconButton(modifier = Modifier.draggableHandle(), onClick = {}) {
                                        Icon(
                                            imageVector = Icons.Default.DragHandle,
                                            contentDescription = stringResource(R.string.content_description_drag_handle),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
                is OutlineRow.ChapterRow -> {
                    ReorderableItem(reorderableState, key = rowKey(row)) { isDragging ->
                        androidx.compose.material3.Surface(
                            shadowElevation = if (isDragging) 4.dp else 0.dp,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            ChapterRowContent(
                                chapter = row.chapter,
                                sceneCount = row.sceneCount,
                                expanded = viewModel.isChapterExpanded(row.chapter.id),
                                onToggle = { viewModel.toggleChapter(row.chapter.id) },
                                onAddScene = { onAddScene(row.chapter.id) },
                                onEdit = { onEditChapter(row.chapter.id) },
                                onDelete = { onDeleteChapter(row.chapter.id, row.chapter.title) },
                                dragHandle = {
                                    IconButton(modifier = Modifier.draggableHandle(), onClick = {}) {
                                        Icon(
                                            imageVector = Icons.Default.DragHandle,
                                            contentDescription = stringResource(R.string.content_description_drag_handle),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
                is OutlineRow.SceneRow -> {
                    ReorderableItem(reorderableState, key = rowKey(row)) { isDragging ->
                        androidx.compose.material3.Surface(
                            shadowElevation = if (isDragging) 4.dp else 0.dp,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            SceneRowContent(
                                scene = row.scene,
                                onClick = { onSceneClick(row.scene.id) },
                                onEdit = { onEditScene(row.scene.id) },
                                onDelete = { onDeleteScene(row.scene.id, row.scene.title) },
                                dragHandle = {
                                    IconButton(modifier = Modifier.draggableHandle(), onClick = {}) {
                                        Icon(
                                            imageVector = Icons.Default.DragHandle,
                                            contentDescription = stringResource(R.string.content_description_drag_handle),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CorkboardGrid(
    state: BookDetailViewModel.UiState.Success,
    paddingValues: PaddingValues,
    viewModel: BookDetailViewModel,
    onSceneClick: (String) -> Unit,
    onEditScene: (String) -> Unit,
) {
    val lazyGridState = rememberLazyGridState()
    val reorderableState = rememberReorderableLazyGridState(lazyGridState) { from, to ->
        val fromKey = from.key.toString()
        val toKey = to.key.toString()
        if (fromKey.startsWith("scene/") && toKey.startsWith("scene/")) {
            viewModel.onSceneMove(fromKey.substringAfter('/'), toKey.substringAfter('/'))
        }
    }

    LazyVerticalGrid(
        state = lazyGridState,
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = Modifier.fillMaxSize().padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val rows = state.rows.filterIsInstance<OutlineRow.ChapterRow>()
        rows.forEach { chapterRow ->
            val scenes = state.scenesByChapter[chapterRow.chapter.id].orEmpty()
            item(
                key = "cheader/" + chapterRow.chapter.id,
                span = { GridItemSpan(maxLineSpan) },
            ) {
                androidx.compose.foundation.layout.Column {
                    Text(
                        text = chapterRow.chapter.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    HorizontalDivider()
                }
            }
            items(items = scenes, key = { "scene/" + it.id }) { scene ->
                ReorderableItem(reorderableState, key = "scene/" + scene.id) { isDragging ->
                    val elevation = if (isDragging) 4.dp else 0.dp
                    androidx.compose.material3.Surface(shadowElevation = elevation) {
                        SceneCard(
                            scene = scene,
                            povName = scene.povCharacterId?.let { state.characterNames[it] },
                            locationName = scene.locationId?.let { state.locationNames[it] },
                            onClick = { onSceneClick(scene.id) },
                            dragHandle = {
                                IconButton(modifier = Modifier.draggableHandle(), onClick = {}) {
                                    Icon(
                                        imageVector = Icons.Default.DragHandle,
                                        contentDescription = stringResource(R.string.content_description_drag_handle),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun rowKey(row: OutlineRow): String = when (row) {
    is OutlineRow.PartRow -> "part/" + row.part.id
    is OutlineRow.ChapterRow -> "chapter/" + row.chapter.id
    is OutlineRow.SceneRow -> "scene/" + row.scene.id
}

@Composable
private fun BookEmptyState(
    paddingValues: PaddingValues,
    onAddPart: () -> Unit,
    onAddChapter: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
        com.quillora.novelwriter.ui.components.MaterialBackdrop(
            modifier = Modifier.fillMaxSize(),
            intensity = 0.12f,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
        com.quillora.novelwriter.ui.components.OrnamentDivider()
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.bookdetail_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.bookdetail_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onAddChapter) {
            Text(stringResource(R.string.bookdetail_empty_cta))
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(onClick = onAddPart) {
            Text(stringResource(R.string.bookdetail_new_part))
        }
        }
    }
}
