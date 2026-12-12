// File: app/src/main/java/com/quillora/novelwriter/ui/bookdetail/BookDetailScreen.kt
// Book structure screen: reorderable outline (Parts -> Chapters -> Scenes) and corkboard grid.

@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.quillora.novelwriter.ui.bookdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.core.theme.StageColors
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.CircleShape
import com.quillora.novelwriter.ui.components.QuillLoader
import com.quillora.novelwriter.R
import kotlinx.coroutines.launch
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
    var coverEditorOpen by remember { mutableStateOf(false) }
    val state = uiState

    val drawerState = androidx.compose.material3.rememberDrawerState(
        androidx.compose.material3.DrawerValue.Closed,
    )
    val drawerScope = androidx.compose.runtime.rememberCoroutineScope()
    val successState = state as? BookDetailViewModel.UiState.Success
    var previewMode by remember { mutableStateOf(false) }
    var draft by remember(successState?.book?.id) {
        mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(successState?.book?.description ?: ""))
    }
    val saveDraft: () -> Unit = {
        val current = successState
        if (current != null) {
            viewModel.updateBook(current.book.copy(description = draft.text))
        }
    }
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
                treeContent = {
                    when {
                        successState == null -> Unit
                        successState.rows.isEmpty() -> BookEmptyState(
                            paddingValues = PaddingValues(0.dp),
                            onAddPart = {
                                drawerScope.launch { drawerState.close() }
                                dialog = DialogState.AddPart()
                            },
                            onAddChapter = {
                                drawerScope.launch { drawerState.close() }
                                dialog = DialogState.AddChapter(null)
                            },
                        )
                        successState.corkboardMode -> CorkboardGrid(
                            state = successState,
                            paddingValues = PaddingValues(0.dp),
                            viewModel = viewModel,
                            onSceneClick = onSceneClick,
                            onEditScene = { dialog = DialogState.EditScene(it) },
                        )
                        else -> OutlineList(
                            state = successState,
                            paddingValues = PaddingValues(0.dp),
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
                },
            )
        },
    ) {
    Scaffold(
        topBar = {
            com.quillora.novelwriter.ui.components.QuilloraTopBar(
                onBack = onBack,
                onSave = saveDraft,
            )
        },
        containerColor = com.quillora.novelwriter.core.theme.StageColors.Canvas,
        bottomBar = {
            val s = state as? BookDetailViewModel.UiState.Success
            if (s != null) {
                WorkspaceBottomBar(
                    onChapters = {
                        saveDraft()
                        drawerScope.launch { drawerState.open() }
                    },
                    onPreviewToggle = {
                        saveDraft()
                        previewMode = !previewMode
                    },
                    onContinue = {
                        saveDraft()
                        val lastScene = s.scenesByChapter.values.flatten().lastOrNull()
                        if (lastScene != null) {
                            onSceneClick(lastScene.id)
                        } else {
                            drawerScope.launch { drawerState.open() }
                        }
                    },
                )
            }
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
                BookWorkspace(
                    state = state,
                    draft = draft,
                    onDraftChange = { draft = it },
                    previewMode = previewMode,
                    onEditBook = { editBookOpen = true },
                    onEditCover = { coverEditorOpen = true },
                    onGenreChange = { viewModel.updateBook(state.book.copy(genre = it)) },
                    paddingValues = paddingValues,
                )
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
            if (coverEditorOpen) {
                com.quillora.novelwriter.ui.cover.CoverEditorSheet(
                    title = success.book.title,
                    seed = success.book.id.hashCode(),
                    initial = com.quillora.novelwriter.ui.cover.CoverChoice(
                        color = success.book.coverColor,
                        image = success.book.coverImage,
                        pattern = success.book.coverPattern,
                    ),
                    onDismiss = { coverEditorOpen = false },
                    onApply = { choice ->
                        viewModel.updateBook(
                            success.book.copy(
                                coverColor = choice.color,
                                coverImage = choice.image,
                                coverPattern = choice.pattern,
                            ),
                        )
                        coverEditorOpen = false
                    },
                )
            }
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
                            coverImage = draft.coverImage,
                            coverPattern = draft.coverPattern,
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
private fun BookWorkspace(
    state: BookDetailViewModel.UiState.Success,
    draft: TextFieldValue,
    onDraftChange: (TextFieldValue) -> Unit,
    previewMode: Boolean,
    onEditBook: () -> Unit,
    onEditCover: () -> Unit = {},
    onGenreChange: (String) -> Unit,
    paddingValues: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(top = 6.dp)) {
            Box {
                CoverArt(book = state.book, width = 128.dp, height = 164.dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(StageColors.Pill)
                        .clickable(onClick = onEditCover),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_camera),
                        contentDescription = stringResource(R.string.bookdetail_change_cover),
                        tint = StageColors.Ink,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.book.title,
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    color = StageColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(StageColors.Chip),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_quill),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        colorFilter = ColorFilter.tint(StageColors.CyanBright),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            R.string.bookdetail_by_author,
                            state.book.author.ifBlank {
                                stringResource(R.string.bookdetail_pen_name_placeholder)
                            },
                        ),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = StageColors.Body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                GenreChip(current = state.book.genre, onSelect = onGenreChange)
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        WorkspaceToolbar(draft = draft, onDraftChange = onDraftChange)
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(StageColors.Row)
                .padding(18.dp),
        ) {
            androidx.compose.animation.AnimatedContent(
                targetState = previewMode,
                transitionSpec = {
                    (
                        fadeIn(
                            tween(
                                260,
                                easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate,
                            ),
                        ) togetherWith fadeOut(
                            tween(
                                180,
                                easing = com.quillora.novelwriter.ui.components.EmphasizedAccelerate,
                            ),
                        )
                        )
                },
                label = "previewMode",
            ) { preview ->
                if (preview) {
                    Text(
                        text = draft.text,
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        lineHeight = 26.sp,
                        color = StageColors.Ink,
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    )
                } else {
                    BasicTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        textStyle = TextStyle(
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp,
                            lineHeight = 26.sp,
                            color = StageColors.Ink,
                        ),
                        cursorBrush = SolidColor(StageColors.CyanBright),
                        decorationBox = { inner ->
                            if (draft.text.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.bookdetail_start_writing),
                                    fontFamily = BalooFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 17.sp,
                                    color = StageColors.Dim,
                                )
                            }
                            inner()
                        },
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(14.dp))
                    .background(StageColors.Pill)
                    .animateContentSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.editor_words, wordCount(draft.text)),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = StageColors.Body,
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun CoverArt(book: com.quillora.novelwriter.domain.model.Book, width: Dp, height: Dp) {
    if (!book.coverImage.isNullOrBlank()) {
        coil3.compose.AsyncImage(
            model = book.coverImage,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = width, height = height)
                .clip(RoundedCornerShape(16.dp)),
        )
        return
    }
    if (book.coverColor == 0) {
        com.quillora.novelwriter.ui.components.ShapeCover(
            seed = book.id.hashCode(),
            pattern = book.coverPattern,
            modifier = Modifier
                .size(width = width, height = height)
                .clip(RoundedCornerShape(16.dp)),
        )
        return
    }
    val coverColor = Color(book.coverColor)
    val onCover = if (coverColor.luminance() > 0.55f) Color(0xFF1A1510) else Color(0xFFF7F2E9)
    val initial = book.title.trim().firstOrNull()?.uppercase() ?: "Q"
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(coverColor, coverColor.copy(alpha = 0.78f)),
                ),
            ),
    ) {
        Text(
            text = initial,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 30.sp,
            color = onCover,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 6.dp),
        )
    }
}

@Composable
private fun GenreChip(current: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val genreRes = listOf(
        R.string.genre_fantasy,
        R.string.genre_scifi,
        R.string.genre_romance,
        R.string.genre_mystery,
        R.string.genre_thriller,
        R.string.genre_horror,
        R.string.genre_historical,
        R.string.genre_literary,
        R.string.genre_ya,
        R.string.genre_adventure,
    )
    val labels = genreRes.map { stringResource(it) }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(StageColors.Pill)
                .clickable { open = true }
                .padding(horizontal = 14.dp, vertical = 9.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_gem),
                contentDescription = null,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = current.ifBlank { labels.first() },
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = StageColors.Ink,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = StageColors.Body,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            labels.forEach { label ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        open = false
                        onSelect(label)
                    },
                )
            }
        }
    }
}

@Composable
private fun WorkspaceToolbar(
    draft: TextFieldValue,
    onDraftChange: (TextFieldValue) -> Unit,
) {
    val undoStack = remember { mutableListOf<TextFieldValue>() }
    val redoStack = remember { mutableListOf<TextFieldValue>() }
    fun wrapSelection(mark: String) {
        undoStack.add(draft)
        redoStack.clear()
        val sel = draft.selection
        val text = draft.text
        val newText: String
        val cursor: Int
        if (sel.collapsed) {
            newText = text.substring(0, sel.start) + mark + mark + text.substring(sel.start)
            cursor = sel.start + mark.length
        } else {
            newText = text.substring(0, sel.start) + mark + text.substring(sel.start, sel.end) + mark + text.substring(sel.end)
            cursor = sel.end + mark.length * 2
        }
        onDraftChange(TextFieldValue(newText, TextRange(cursor)))
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(StageColors.Pill)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        val press = rememberPressScale()
        IconButton(
            onClick = {
                if (undoStack.isNotEmpty()) {
                    redoStack.add(draft)
                    onDraftChange(undoStack.removeAt(undoStack.size - 1))
                }
            },
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Undo,
                contentDescription = stringResource(R.string.editor_toolbar_undo),
                tint = StageColors.Dim,
                modifier = Modifier.size(22.dp),
            )
        }
        IconButton(
            onClick = {
                if (redoStack.isNotEmpty()) {
                    undoStack.add(draft)
                    onDraftChange(redoStack.removeAt(redoStack.size - 1))
                }
            },
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Redo,
                contentDescription = stringResource(R.string.editor_toolbar_redo),
                tint = StageColors.Dim,
                modifier = Modifier.size(22.dp),
            )
        }
        ToolbarDivider()
        TextToolButton(label = "B", bold = true, onClick = { wrapSelection("**") })
        TextToolButton(label = "I", italic = true, onClick = { wrapSelection("*") })
        TextToolButton(label = "U", underline = true, onClick = { wrapSelection("__") })
        ToolbarDivider()
        IconButton(onClick = { wrapSelection("==") }) {
            Image(
                painter = painterResource(R.drawable.ic_align_lines),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        }
        ToolbarDivider()
        IconButton(
            onClick = {
                undoStack.add(draft)
                redoStack.clear()
                val sel = draft.selection
                val text = draft.text
                val insert = "![]()"
                val newText = text.substring(0, sel.start) + insert + text.substring(sel.end)
                onDraftChange(TextFieldValue(newText, TextRange(sel.start + insert.length)))
            },
        ) {
            Image(
                painter = painterResource(R.drawable.ic_image),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .width(1.dp)
            .height(24.dp)
            .background(StageColors.Chip),
    )
}

@Composable
private fun TextToolButton(
    label: String,
    bold: Boolean = false,
    italic: Boolean = false,
    underline: Boolean = false,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(12.dp))
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Bold,
            fontStyle = if (italic) androidx.compose.ui.text.font.FontStyle.Italic else null,
            textDecoration = if (underline) androidx.compose.ui.text.style.TextDecoration.Underline else null,
            fontSize = 18.sp,
            color = StageColors.Ink,
        )
    }
}

@Composable
private fun WorkspaceBottomBar(
    onChapters: () -> Unit,
    onPreviewToggle: () -> Unit,
    onContinue: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(StageColors.Canvas)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(StageColors.Pill)
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            BottomActionItem(
                icon = painterResource(R.drawable.ic_list),
                label = stringResource(R.string.bookdetail_chapters),
                onClick = onChapters,
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(StageColors.Chip),
            )
            BottomActionItem(
                icon = painterResource(R.drawable.ic_eye),
                label = stringResource(R.string.bookdetail_preview),
                onClick = onPreviewToggle,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        val press = rememberPressScale()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .pressScale(press)
                .clip(RoundedCornerShape(24.dp))
                .background(StageColors.CyanBright)
                .bouncyClick(press, onClick = onContinue)
                .padding(horizontal = 20.dp, vertical = 13.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_brand_quill),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(StageColors.OnCyan),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.bookdetail_continue),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = StageColors.OnCyan,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BottomActionItem(
    icon: Painter,
    label: String,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(18.dp))
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = StageColors.Ink,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun wordCount(text: String): Int =
    text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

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
