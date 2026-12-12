// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookshelfScreen.kt
// Home — exactly as the display reference: Quillora wordmark and avatar, the
// "Welcome back!" greeting, the shelf illustration, the Create a New Book
// card, Your Books rows with cover art, and the four-item bottom bar (Home,
// Library, Write, Settings). Stage palette throughout.

package com.quillora.novelwriter.ui.bookshelf

import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.quillora.novelwriter.ui.components.QuillLoader
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.core.theme.StageColors
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookshelfScreen(
    onBookClick: (String) -> Unit,
    onResumeScene: (String) -> Unit = {},
    onOpenFiles: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenSearchAll: () -> Unit = {},
    onOpenSprint: () -> Unit = {},
    onOpenBible: (String) -> Unit = {},
    onOpenPlotGrid: (String) -> Unit = {},
    viewModel: BookshelfViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lastSceneId by viewModel.lastSceneId.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.bookshelf_deleted)
    val undoLabel = stringResource(R.string.bookshelf_undo)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is BookshelfViewModel.Event.BookDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = deletedMessage,
                        actionLabel = undoLabel,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete()
                    }
                }
            }
        }
    }

    var creatingBook by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<Book?>(null) }
    var libraryTab by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = StageColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            HomeBottomBar(
                librarySelected = libraryTab,
                onHome = { libraryTab = false },
                onLibrary = { libraryTab = true },
                onWrite = {
                    if (lastSceneId.isNotEmpty()) {
                        onResumeScene(lastSceneId)
                    } else {
                        val state = uiState as? BookshelfViewModel.UiState.Success
                        val recent = state?.books?.maxByOrNull { it.updatedAt }
                        if (recent != null) {
                            onBookClick(recent.id)
                        } else {
                            creatingBook = true
                        }
                    }
                },
                onSettings = onOpenSettings,
            )
        },
    ) { padding ->
        when (val state = uiState) {
            is BookshelfViewModel.UiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) {
                    QuillLoader(color = StageColors.Cyan)
                }
            }

            is BookshelfViewModel.UiState.Error -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) {
                    Text(
                        text = stringResource(state.messageRes),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = StageColors.Body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )
                }
            }

            is BookshelfViewModel.UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                ) {
                    HomeHeader(onAvatarClick = onOpenSettings)
                    if (!libraryTab) {
                        EnterOnLoad(0) { GreetingSection() }
                        EnterOnLoad(70) { ShelfIllustration() }
                        EnterOnLoad(150) { CreateBookCard(onClick = { creatingBook = true }) }
                    }
                    EnterOnLoad(if (libraryTab) 0 else 210) {
                        YourBooksHeader(
                            libraryMode = libraryTab,
                            onSeeAll = { libraryTab = true },
                            onSearchAll = onOpenSearchAll,
                        )
                    }
                    if (state.books.isEmpty()) {
                        CompactEmptyState(hasQuery = false)
                    } else {
                        state.books.forEachIndexed { index, book ->
                            EnterOnLoad(250 + index * 60) {
                                BookRow(
                                    book = book,
                                    onClick = { onBookClick(book.id) },
                                    onEdit = { editingBook = book },
                                    onDelete = { viewModel.deleteBook(book) },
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
                        coverImage = draft.coverImage,
                        coverPattern = draft.coverPattern,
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

// ------------------------------------------------------------- home pieces

@Composable
private fun EnterOnLoad(
    delayMillis: Int = 0,
    content: @Composable () -> Unit,
) {
    val visibleState = remember {
        androidx.compose.animation.core.MutableTransitionState(false).apply { targetState = true }
    }
    androidx.compose.animation.AnimatedVisibility(
        visibleState = visibleState,
        enter = com.quillora.novelwriter.ui.components.stageEnter(delayMillis),
    ) {
        content()
    }
}

@Composable
private fun HomeHeader(onAvatarClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 24.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
    ) {
        Text(
            text = "Quillora",
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = StageColors.CyanBright,
        )
        Spacer(modifier = Modifier.weight(1f))
        val press = rememberPressScale()
        Box(
            modifier = Modifier
                .size(46.dp)
                .pressScale(press)
                .clip(CircleShape)
                .background(StageColors.AvatarTeal)
                .bouncyClick(press, onClick = onAvatarClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(R.string.home_avatar_desc),
                tint = StageColors.TileIcon,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun GreetingSection() {
    Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp)) {
        Text(
            text = stringResource(R.string.home_welcome),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 34.sp,
            color = StageColors.Ink,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_welcome_sub),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
            color = StageColors.Body,
        )
    }
}

@Composable
private fun ShelfIllustration() {
    com.quillora.novelwriter.ui.components.ShelfArt(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.6f)
            .padding(top = 18.dp),
    )
}

@Composable
private fun CreateBookCard(onClick: () -> Unit) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(24.dp))
            .background(StageColors.Row)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        com.quillora.novelwriter.ui.components.CreateBookArt(
            modifier = Modifier.size(72.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_create_title),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = StageColors.Ink,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.home_create_sub),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = StageColors.Body,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(StageColors.CyanBright),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = StageColors.OnCyan,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun YourBooksHeader(
    libraryMode: Boolean,
    onSeeAll: () -> Unit,
    onSearchAll: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 20.dp, top = 18.dp, bottom = 12.dp),
    ) {
        Text(
            text = stringResource(R.string.home_your_books),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = StageColors.Ink,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (libraryMode) {
            val press = rememberPressScale()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .pressScale(press)
                    .clip(CircleShape)
                    .bouncyClick(press, onClick = onSearchAll)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.bookshelf_search_cd),
                    tint = StageColors.CyanBright,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            val press = rememberPressScale()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .pressScale(press)
                    .clip(CircleShape)
                    .bouncyClick(press, onClick = onSeeAll)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_see_all),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = StageColors.CyanBright,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = StageColors.CyanBright,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun BookRow(
    book: Book,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 7.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(20.dp))
            .background(StageColors.Row)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        BookCover(book = book, width = 64.dp, height = 84.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = book.title,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = StageColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_brand_quill),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(StageColors.CyanBright),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        R.string.home_last_edited,
                        relativeTimeText(book.updatedAt),
                    ),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = StageColors.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        var menuOpen by remember { mutableStateOf(false) }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.bookshelf_book_options),
                    tint = StageColors.Body,
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.bookdetail_edit)) },
                    onClick = { menuOpen = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dialog_delete)) },
                    onClick = { menuOpen = false; onDelete() },
                )
            }
        }
    }
}

@Composable
private fun HomeBottomBar(
    librarySelected: Boolean,
    onHome: () -> Unit,
    onLibrary: () -> Unit,
    onWrite: () -> Unit,
    onSettings: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .background(StageColors.Canvas)
            .navigationBarsPadding()
            .padding(top = 10.dp, bottom = 12.dp),
    ) {
        BottomBarItem(
            icon = Icons.Default.Home,
            label = stringResource(R.string.home_tab_home),
            selected = !librarySelected,
            onClick = onHome,
        )
        BottomBarItem(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            label = stringResource(R.string.home_tab_library),
            selected = librarySelected,
            onClick = onLibrary,
        )
        BottomBarQuill(
            label = stringResource(R.string.home_tab_write),
            onClick = onWrite,
        )
        BottomBarItem(
            icon = Icons.Default.Settings,
            label = stringResource(R.string.home_tab_settings),
            selected = false,
            onClick = onSettings,
        )
    }
}

@Composable
private fun BottomBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    val tint by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) StageColors.CyanBright else StageColors.Dim,
        animationSpec = tween(260, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
        label = "navTint",
    )
    val iconScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1.14f else 1f,
        animationSpec = tween(280, easing = com.quillora.novelwriter.ui.components.EmphasizedDecelerate),
        label = "navScale",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(16.dp))
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp).scale(iconScale),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            color = tint,
        )
    }
}

@Composable
private fun BottomBarQuill(
    label: String,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(16.dp))
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_quill),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(StageColors.Dim),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = StageColors.Dim,
        )
    }
}

// ------------------------------------------------------------ book pieces

@Composable
private fun BookCover(book: Book, width: Dp, height: Dp) {
    if (!book.coverImage.isNullOrBlank()) {
        coil3.compose.AsyncImage(
            model = book.coverImage,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = width, height = height)
                .clip(RoundedCornerShape(12.dp)),
        )
        return
    }
    if (book.coverColor == 0) {
        com.quillora.novelwriter.ui.components.ShapeCover(
            seed = book.id.hashCode(),
            pattern = book.coverPattern,
            modifier = Modifier
                .size(width = width, height = height)
                .clip(RoundedCornerShape(12.dp)),
        )
        return
    }
    val coverColor = Color(book.coverColor)
    val onCover = if (coverColor.luminance() > 0.55f) Color(0xFF1A1510) else Color(0xFFF7F2E9)
    val initial = book.title.trim().firstOrNull()?.uppercase() ?: "Q"
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(12.dp))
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
        Text(
            text = stringResource(
                if (hasQuery) R.string.bookshelf_no_results else R.string.home_no_books,
            ),
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = StageColors.Body,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun relativeTimeText(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val minutes = (now - timestamp) / 60_000
    return when {
        minutes < 1 -> stringResource(R.string.home_just_now)
        minutes < 60 -> stringResource(R.string.home_minutes_ago, minutes.toInt())
        minutes < 60 * 24 -> stringResource(R.string.home_hours_ago, (minutes / 60).toInt())
        minutes < 60 * 24 * 7 -> stringResource(R.string.home_days_ago, (minutes / (60 * 24)).toInt())
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}
