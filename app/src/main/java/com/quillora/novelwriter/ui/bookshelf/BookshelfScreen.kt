// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookshelfScreen.kt
// The home dashboard — "Welcome back, {name}! Ready to write?" with the Current
// Project hero card, Daily Goal Tracker with week chips, the My Books shelf and
// quick action pills. Dark stage design with sparkles and Baloo 2 typography.

package com.quillora.novelwriter.ui.bookshelf

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import kotlinx.coroutines.flow.first
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val canvas = Color(0xFF071220)
private val cardFill = Color(0xFF12212F)
private val cardBorder = Color(0xFF22384C)
private val chipFill = Color(0xFF1B2A38)
private val inkWhite = Color(0xFFEAF2FF)
private val inkCyan = Color(0xFF77D5E1)
private val bodyGray = Color(0xFFB3BFCF)
private val dimGray = Color(0xFF8FA0B4)

@Composable
fun BookshelfScreen(
    onBookClick: (String) -> Unit,
    onOpenFiles: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenSearchAll: () -> Unit = {},
    onResumeScene: (String) -> Unit = {},
    onOpenSprint: () -> Unit = {},
    onOpenBible: (String) -> Unit = {},
    onOpenPlotGrid: (String) -> Unit = {},
    viewModel: BookshelfViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentWords by viewModel.currentWords.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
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
        containerColor = canvas,
        topBar = {
            DashboardHeader(
                onOpenSearchAll = onOpenSearchAll,
                onOpenSprint = onOpenSprint,
                onOpenSettings = onOpenSettings,
            )
        },
        floatingActionButton = {
            DashboardFab(onClick = { creatingBook = true })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            val state = uiState
            item {
                Greeting(name = (state as? BookshelfViewModel.UiState.Success)?.penName ?: "")
            }
            when (state) {
                BookshelfViewModel.UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(300.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            WaveLoader()
                        }
                    }
                }
                is BookshelfViewModel.UiState.Error -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(300.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(state.messageRes),
                                fontFamily = BalooFamily,
                                fontSize = 17.sp,
                                color = Color(0xFFF14336),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                is BookshelfViewModel.UiState.Success -> {
                    val current = state.books.maxByOrNull { it.updatedAt }
                    item {
                        CurrentProjectCard(
                            book = current,
                            words = currentWords,
                            canResume = lastSceneId != null,
                            onOpen = { current?.let { onBookClick(it.id) } },
                            onContinue = { lastSceneId?.let(onResumeScene) },
                        )
                    }
                    item {
                        DailyGoalCard(
                            todayWords = state.todayWords,
                            goalWords = state.goalWords,
                            weekDays = state.weekDays,
                        )
                    }
                    item {
                        MyBooksHeader(onToggleSearch = { searchVisible = !searchVisible })
                    }
                    item {
                        AnimatedVisibility(
                            visible = searchVisible,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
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
                    }
                    if (state.books.isEmpty()) {
                        item {
                            CompactEmptyState(hasQuery = state.query.isNotBlank())
                        }
                    } else {
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(state.books, key = { it.id }) { book ->
                                    MiniBookCard(
                                        book = book,
                                        onClick = { onBookClick(book.id) },
                                        onEdit = { editingBook = book },
                                        onDelete = { viewModel.deleteBook(book) },
                                    )
                                }
                            }
                        }
                    }
                    if (current != null) {
                        item {
                            QuickActions(
                                bookId = current.id,
                                onBookClick = onBookClick,
                                onOpenBible = onOpenBible,
                                onOpenPlotGrid = onOpenPlotGrid,
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(96.dp).navigationBarsPadding())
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

// ---------------------------------------------------------------- header

@Composable
private fun DashboardHeader(
    onOpenSearchAll: () -> Unit,
    onOpenSprint: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        IconButton(onClick = onOpenSearchAll) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.dashboard_search_cd),
                tint = inkWhite,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        QuilloraChip()
        Spacer(modifier = Modifier.weight(1f))
        IconButton(onClick = onOpenSprint) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = stringResource(R.string.dashboard_sprint_cd),
                tint = inkWhite,
                modifier = Modifier.size(26.dp),
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(R.string.dashboard_settings_cd),
                tint = inkWhite,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun QuilloraChip() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(cardFill)
            .border(1.dp, cardBorder, CircleShape)
            .padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_quill),
            contentDescription = null,
            colorFilter = ColorFilter.tint(inkCyan),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.app_name),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = inkWhite,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(chipFill)
                .padding(horizontal = 9.dp, vertical = 3.dp),
        ) {
            Text(
                text = stringResource(R.string.dashboard_beta),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color(0xFFBFF0F5),
            )
        }
    }
}

// -------------------------------------------------------------- greeting

@Composable
private fun Greeting(name: String) {
    val headline = if (name.isBlank()) {
        stringResource(R.string.dashboard_welcome)
    } else {
        stringResource(R.string.dashboard_welcome_name, name)
    }
    Text(
        text = headline + "\n" + stringResource(R.string.dashboard_ready),
        fontFamily = BalooFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 31.sp,
        lineHeight = 38.sp,
        color = inkWhite,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    )
}

// -------------------------------------------------------- current project

@Composable
private fun CurrentProjectCard(
    book: Book?,
    words: Int,
    canResume: Boolean,
    onOpen: () -> Unit,
    onContinue: () -> Unit,
) {
    if (book == null) {
        return
    }
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cardFill)
                .border(1.dp, cardBorder, RoundedCornerShape(28.dp))
                .clickable(onClick = onOpen)
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(R.string.dashboard_current_project),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = bodyGray,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                BookCover(book = book, width = 64.dp, height = 86.dp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp,
                        lineHeight = 27.sp,
                        color = inkWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(
                                R.string.dashboard_word_count,
                                numberFormat.format(words),
                                numberFormat.format(book.targetWordCount),
                            ),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = bodyGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (canResume) {
                            Spacer(modifier = Modifier.width(10.dp))
                            val press = rememberPressScale()
                            Box(
                                modifier = Modifier
                                    .pressScale(press)
                                    .clip(CircleShape)
                                    .background(Color(0x1A77D5E1))
                                    .border(1.dp, Color(0x6677D5E1), CircleShape)
                                    .bouncyClick(press, onClick = onContinue)
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.dashboard_continue),
                                    fontFamily = BalooFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = inkCyan,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            val fraction = if (book.targetWordCount > 0) {
                (words.toFloat() / book.targetWordCount).coerceIn(0f, 1f)
            } else {
                0f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(cardBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(inkCyan),
                )
            }
        }
        SparkleCluster(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp),
        )
    }
}

// ---------------------------------------------------------- daily goal

@Composable
private fun DailyGoalCard(
    todayWords: Int,
    goalWords: Int,
    weekDays: List<BookshelfViewModel.DayWords>,
) {
    val numberFormat = remember { NumberFormat.getIntegerInstance() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cardFill)
                .border(1.dp, cardBorder, RoundedCornerShape(28.dp))
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(R.string.dashboard_daily_goal),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = inkWhite,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val progress = if (goalWords > 0) {
                    (todayWords.toFloat() / goalWords).coerceIn(0f, 1f)
                } else {
                    0f
                }
                TodayRing(progress = progress)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = numberFormat.format(todayWords),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp,
                    color = inkCyan,
                )
                Text(
                    text = " / " + numberFormat.format(goalWords),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                    color = dimGray,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                weekDays.forEach { day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = day.label,
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = dimGray,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(chipFill)
                                .then(
                                    if (day.isToday) {
                                        Modifier.border(1.5.dp, inkCyan, RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (day.words > 0) numberFormat.format(day.words) else "·",
                                fontFamily = BalooFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = if (day.words > 0) inkWhite else dimGray,
                            )
                        }
                    }
                }
            }
        }
        SparkleCluster(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp),
        )
    }
}

@Composable
private fun TodayRing(progress: Float) {
    Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(66.dp)) {
            val stroke = 7.dp.toPx()
            drawArc(
                color = cardBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = inkCyan,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = stroke),
            )
        }
        Text(
            text = stringResource(R.string.dashboard_today),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = bodyGray,
        )
    }
}

// ------------------------------------------------------------- my books

@Composable
private fun MyBooksHeader(onToggleSearch: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = stringResource(R.string.dashboard_my_books),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            color = inkWhite,
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(onClick = onToggleSearch) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.bookshelf_search_cd),
                tint = bodyGray,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun MiniBookCard(
    book: Book,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(18.dp))
            .background(cardFill)
            .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
            .bouncyClick(press, onClick = onClick)
            .padding(12.dp)
            .width(232.dp),
    ) {
        BookCover(book = book, width = 44.dp, height = 58.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = book.title,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                color = inkWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.dashboard_last_edited),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = dimGray,
            )
            Text(
                text = dateFormat.format(Date(book.updatedAt)),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = dimGray,
            )
        }
        Column {
            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.dashboard_edit_cd),
                    tint = dimGray,
                    modifier = Modifier.size(17.dp),
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.dashboard_delete_cd),
                    tint = dimGray,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun BookCover(book: Book, width: Dp, height: Dp) {
    val coverColor = Color(book.coverColor)
    val onCover = if (coverColor.luminance() > 0.55f) Color(0xFF1A1510) else Color(0xFFF7F2E9)
    val initial = book.title.trim().firstOrNull()?.uppercase() ?: "Q"
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(10.dp))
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
            fontSize = if (height > 70.dp) 26.sp else 18.sp,
            color = onCover,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 5.dp),
        )
        Image(
            painter = painterResource(R.drawable.ic_brand_quill),
            contentDescription = null,
            colorFilter = ColorFilter.tint(onCover.copy(alpha = 0.85f)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 6.dp)
                .size(if (height > 70.dp) 18.dp else 13.dp),
        )
    }
}

@Composable
private fun CompactEmptyState(hasQuery: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_quill),
            contentDescription = null,
            alpha = 0.12f,
            modifier = Modifier.size(120.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(
                if (hasQuery) R.string.bookshelf_no_results else R.string.dashboard_empty,
            ),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = bodyGray,
            textAlign = TextAlign.Center,
        )
    }
}

// --------------------------------------------------------- quick actions

@Composable
private fun QuickActions(
    bookId: String,
    onBookClick: (String) -> Unit,
    onOpenBible: (String) -> Unit,
    onOpenPlotGrid: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionPill(
                icon = Icons.Default.MenuBook,
                label = stringResource(R.string.dashboard_quick_chapters),
                modifier = Modifier.weight(1f),
                onClick = { onBookClick(bookId) },
            )
            QuickActionPill(
                icon = Icons.Default.TravelExplore,
                label = stringResource(R.string.dashboard_quick_world),
                modifier = Modifier.weight(1f),
                onClick = { onOpenBible(bookId) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionPill(
                icon = Icons.Default.Person,
                label = stringResource(R.string.dashboard_quick_characters),
                modifier = Modifier.weight(1f),
                onClick = { onOpenBible(bookId) },
            )
            QuickActionPill(
                icon = Icons.Default.FormatListBulleted,
                label = stringResource(R.string.dashboard_quick_outline),
                modifier = Modifier.weight(1f),
                onClick = { onOpenPlotGrid(bookId) },
            )
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .pressScale(press)
            .clip(CircleShape)
            .background(cardFill)
            .border(1.dp, cardBorder, CircleShape)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = inkCyan,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = inkWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ------------------------------------------------------------------ fab

@Composable
private fun DashboardFab(onClick: () -> Unit) {
    val press = rememberPressScale()
    Box(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(4.dp)
            .size(64.dp)
            .pressScale(press)
            .clip(CircleShape)
            .background(inkCyan)
            .bouncyClick(press, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.bookshelf_new_book_cd),
            tint = Color(0xFF07222B),
            modifier = Modifier.size(32.dp),
        )
    }
}

// ------------------------------------------------------------- sparkles

@Composable
private fun Sparkle(modifier: Modifier = Modifier, size: Dp = 14.dp, color: Color = inkCyan) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w / 2f, 0f)
            quadraticTo(w / 2f, h / 2f, w, h / 2f)
            quadraticTo(w / 2f, h / 2f, w / 2f, h)
            quadraticTo(w / 2f, h / 2f, 0f, h / 2f)
            quadraticTo(w / 2f, h / 2f, w / 2f, 0f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun SparkleCluster(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width = 76.dp, height = 52.dp)) {
        Sparkle(
            size = 20.dp,
            color = inkCyan,
            modifier = Modifier.align(Alignment.TopEnd),
        )
        Sparkle(
            size = 11.dp,
            color = Color(0xFFBFF0F5),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp),
        )
        Sparkle(
            size = 8.dp,
            color = Color(0xFF4E7A88),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 26.dp, bottom = 2.dp),
        )
    }
}
