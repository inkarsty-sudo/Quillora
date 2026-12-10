// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookshelfScreen.kt
// The library: editorial header, today strip, book cards with cover blocks,
// swipe-to-delete with undo, live search, create/edit dialogs, empty states.

package com.quillora.novelwriter.ui.bookshelf

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.MaterialBackdrop
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import kotlinx.coroutines.flow.first
import com.quillora.novelwriter.core.theme.EditorialDisplay
import com.quillora.novelwriter.core.utils.WritingPrompts
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.Hairline
import com.quillora.novelwriter.ui.components.ProgressRule
import com.quillora.novelwriter.ui.components.SectionLabel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookshelfScreen(
    onBookClick: (String) -> Unit,
    onOpenFiles: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenSearchAll: () -> Unit = {},
    onResumeScene: (String) -> Unit = {},
    viewModel: BookshelfViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = androidx.compose.ui.platform.LocalContext.current
    var lastSceneId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        lastSceneId = context.userDataStore.data.first()[UserPreferenceKeys.LAST_SCENE_ID]
    }
    var searchVisible by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<Book?>(null) }
    var creatingBook by remember { mutableStateOf(false) }
    val deletedMessage = stringResource(R.string.bookshelf_deleted)
    val undoLabel = stringResource(R.string.bookshelf_undo)
    val query = (uiState as? BookshelfViewModel.UiState.Success)?.query ?: ""

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is BookshelfViewModel.Event.BookDeleted) {
                val result = snackbarHostState.showSnackbar(
                    message = deletedMessage,
                    actionLabel = undoLabel,
                    withDismissAction = true,
                    duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDelete()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            EditorialHeader(
                onToggleSearch = { searchVisible = !searchVisible },
                onOpenAppearance = onOpenAppearance,
                onOpenFiles = onOpenFiles,
                onOpenSettings = onOpenSettings,
                    onOpenSearchAll = onOpenSearchAll,
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = { creatingBook = true },
                shape = CircleShape,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.bookshelf_new_book_cd),
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = searchVisible,
                enter = androidx.compose.animation.expandVertically() +
                    androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.shrinkVertically() +
                    androidx.compose.animation.fadeOut(),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::onQueryChange,
                    label = { Text(stringResource(R.string.bookshelf_search_hint)) },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            when (val state = uiState) {
                BookshelfViewModel.UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        WaveLoader()
                    }
                }
                is BookshelfViewModel.UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(state.messageRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                is BookshelfViewModel.UiState.Success -> {
                    TodayStrip(
                        todayWords = state.todayWords,
                        goalWords = state.goalWords,
                        streakDays = state.streakDays,
                        worksCount = state.books.size,
                    )
                    lastSceneId?.let { resumeId ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .clickable { onResumeScene(resumeId) },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = com.quillora.novelwriter.core.theme.teardropShape(),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_launcher_fg_sapphire),
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.resume_writing),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                    if (state.books.isEmpty()) {
                        EmptyState(hasQuery = state.query.isNotBlank())
                    } else {
                        val pagerState = androidx.compose.foundation.pager.rememberPagerState(
                            pageCount = { state.books.size },
                        )
                        androidx.compose.foundation.pager.HorizontalPager(
                            state = pagerState,
                            pageSpacing = 14.dp,
                            contentPadding = PaddingValues(horizontal = 34.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) { page ->
                            val book = state.books[page]
                            CarouselBookCard(
                                book = book,
                                onClick = { onBookClick(book.id) },
                                onEdit = { editingBook = book },
                                onDelete = { viewModel.deleteBook(book) },
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        ) {
                            repeat(state.books.size) { index ->
                                val active = index == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(if (active) 9.dp else 7.dp)
                                        .background(
                                            color = if (active) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHighest
                                            },
                                            shape = androidx.compose.foundation.shape.CircleShape,
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (creatingBook) {
        BookCreationFlow(
            onDismiss = { creatingBook = false },
            onCreate = { title, author, genre, description, coverColor, targetWordCount, dailyGoal, status ->
                viewModel.createBook(
                    title = title,
                    author = author,
                    genre = genre,
                    description = description,
                    coverColor = coverColor,
                    targetWordCount = targetWordCount,
                    dailyGoal = dailyGoal,
                    status = status,
                )
                creatingBook = false
            },
        )
    }

    editingBook?.let { book ->
        BookEditDialog(
            existing = book,
            onDismiss = { editingBook = null },
            onConfirm = { draft ->
                viewModel.updateBook(
                    book.copy(
                        title = draft.title,
                        author = draft.author,
                        genre = draft.genre,
                        description = draft.description,
                        coverColor = draft.coverColor,
                        targetWordCount = draft.targetWordCount,
                        dailyGoal = draft.dailyGoal,
                        status = draft.status,
                    )
                )
                editingBook = null
            },
        )
    }
}

@Composable
private fun EditorialHeader(
    onToggleSearch: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearchAll: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        MaterialBackdrop(modifier = Modifier.fillMaxWidth().height(168.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = stringResource(R.string.library_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                com.quillora.novelwriter.core.theme.RibbonStrip(
                    modifier = Modifier.width(110.dp),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onOpenSearchAll) {
                Icon(
                    imageVector = Icons.Default.TravelExplore,
                    contentDescription = stringResource(R.string.search_all_cd),
                )
            }
            IconButton(onClick = onToggleSearch) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.bookshelf_search_cd),
                )
            }
            IconButton(onClick = onOpenAppearance) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = stringResource(R.string.bookshelf_appearance_cd),
                )
            }
            IconButton(onClick = onOpenFiles) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = stringResource(R.string.bookshelf_files_cd),
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.bookshelf_settings_cd),
                )
            }
        }
    }
    }
}

@Composable
private fun TodayStrip(
    todayWords: Int,
    goalWords: Int,
    streakDays: Int,
    worksCount: Int,
) {
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(text = stringResource(R.string.today_label))
            Spacer(modifier = Modifier.weight(1f))
            SectionLabel(
                text = if (worksCount == 1) {
                    stringResource(R.string.library_works_one)
                } else {
                    stringResource(R.string.library_works_count, worksCount)
                },
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = numberFormat.format(todayWords),
                style = EditorialDisplay,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.today_of_goal, numberFormat.format(goalWords)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (streakDays > 0) {
                    stringResource(R.string.streak_days, streakDays)
                } else {
                    stringResource(R.string.streak_none)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        ProgressRule(progress = if (goalWords > 0) todayWords.toFloat() / goalWords else 0f)
    }
}

@Composable
private fun CarouselBookCard(
    book: Book,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val coverColor = Color(book.coverColor)
    val onCover = if (coverColor.luminance() > 0.55f) Color(0xFF1A1510) else Color(0xFFF7F2E9)
    val initial = book.title.trim().firstOrNull()?.uppercase() ?: "Q"
    val pressState2 = com.quillora.novelwriter.ui.components.rememberPressScale()
    Surface(
        shape = MaterialTheme.shapes.large,
        shadowElevation = 2.dp,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(pressState2)
            .clickable(
                interactionSource = pressState2.interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            ),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .padding(10.dp)
                    .clip(com.quillora.novelwriter.core.theme.squircleShape())
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(coverColor, coverColor.copy(alpha = 0.72f)),
                        ),
                    ),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.displayMedium,
                    color = onCover,
                    modifier = Modifier.padding(start = 24.dp),
                )
            }
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (book.author.isNotBlank()) {
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onEdit) {
                        Text(stringResource(R.string.carousel_edit))
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.carousel_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToDeleteBookCard(
    book: Book,
    onBookClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = CircleShape,
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        BookCard(book = book, onClick = onBookClick, onEdit = onEdit)
    }
}

@Composable
private fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onEdit: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val coverColor = Color(book.coverColor)
    val onCover = if (coverColor.luminance() > 0.55f) Color(0xFF1A1510) else Color(0xFFF7F2E9)
    val initial = book.title.trim().firstOrNull()?.uppercase() ?: "Q"

    val pressState = com.quillora.novelwriter.ui.components.rememberPressScale()
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(pressState)
            .bouncyClick(pressState, onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(width = 68.dp, height = 96.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(coverColor, coverColor.copy(alpha = 0.78f)),
                        ),
                        shape = RoundedCornerShape(6.dp),
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(7.dp)
                        .height(96.dp)
                        .background(
                            Color.Black.copy(alpha = 0.22f),
                            RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp),
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(3.dp)
                        .height(96.dp)
                        .background(onCover.copy(alpha = 0.16f)),
                )
                Text(
                    text = initial,
                    style = MaterialTheme.typography.displaySmall,
                    color = onCover,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 6.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 10.dp)
                        .width(28.dp)
                        .height(2.dp)
                        .background(onCover.copy(alpha = 0.7f)),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (book.author.isNotBlank()) {
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                SectionLabel(
                    text = listOf(
                        stringResource(book.status.labelRes()),
                        book.genre,
                        stringResource(
                            R.string.bookshelf_updated_at,
                            dateFormat.format(Date(book.updatedAt)),
                        ),
                    ).filter { it.isNotBlank() }.joinToString("  ·  "),
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.bookshelf_book_options),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.bookshelf_edit_action)) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(hasQuery: Boolean) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.ic_brand_quill),
            contentDescription = null,
            alpha = 0.07f,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp)
                .size(210.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
        if (hasQuery) {
            Text(
                text = stringResource(R.string.bookshelf_no_results),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            return
        }
        SectionLabel(text = stringResource(R.string.prompt_label))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(WritingPrompts.promptOfTheDay()),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.primary),
        )
        Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.bookshelf_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
