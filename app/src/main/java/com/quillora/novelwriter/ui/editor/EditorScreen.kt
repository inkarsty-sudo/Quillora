// File: app/src/main/java/com/quillora/novelwriter/ui/editor/EditorScreen.kt
// Editor Pro screen: 100k-word safe BasicTextField writing surface, focus mode, preview and smart mentions.

package com.quillora.novelwriter.ui.editor

import android.app.Activity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.datastore.preferences.core.edit
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import android.speech.tts.TextToSpeech
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.width
import com.quillora.novelwriter.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Surface
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.core.theme.waveBarShape
import kotlinx.coroutines.launch
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.core.utils.MarkdownRenderer
import com.quillora.novelwriter.core.utils.WordCounter

private const val READING_WORDS_PER_MINUTE = 250

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    onBack: () -> Unit,
    onOpenAi: () -> Unit = {},
    onOpenScene: (String) -> Unit = {},
    onOpenOutline: (String) -> Unit = {},
    onOpenCharacters: (String) -> Unit = {},
    onOpenWorld: (String) -> Unit = {},
    onOpenSprint: () -> Unit = {},
    viewModel: EditorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.editorPrefs.collectAsStateWithLifecycle()
    var showMetadata by remember { mutableStateOf(false) }
    var showEditorSettings by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val tts = remember { androidx.compose.runtime.mutableStateOf<TextToSpeech?>(null) }
    var locationTarget by remember { mutableStateOf<com.quillora.novelwriter.domain.model.Location?>(null) }
    val isBoneyard = (uiState as? EditorViewModel.UiState.Success)?.scene?.boneyard == true
    val comments by viewModel.comments.collectAsStateWithLifecycle()
    var commentAnchor by remember { mutableStateOf<String?>(null) }
    var commentDraft by remember { mutableStateOf("") }
    var showComments by remember { mutableStateOf(false) }
    var showSpellCheck by remember { mutableStateOf(false) }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { tts.value?.shutdown() }
    }
    var showSnapshots by remember { mutableStateOf(false) }
    var showFindReplace by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }
    var mentionTarget by remember { mutableStateOf<com.quillora.novelwriter.domain.model.Character?>(null) }
    val context = LocalContext.current
    val state = uiState

    val focusMode = (state as? EditorViewModel.UiState.Success)?.focusMode ?: false
    LaunchedEffect(focusMode) {
        val activity = context as? Activity ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        if (focusMode) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val drawerState = androidx.compose.material3.rememberDrawerState(
        androidx.compose.material3.DrawerValue.Closed,
    )
    val drawerScope = androidx.compose.runtime.rememberCoroutineScope()
    val successState = state as? EditorViewModel.UiState.Success
    val hasSelection = successState?.text?.selection?.let { !it.collapsed } == true
    var showSelectionSheet by remember { mutableStateOf(false) }
    androidx.compose.material3.ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !focusMode,
        drawerContent = {
            EditorSidebar(
                rows = viewModel.outline.collectAsStateWithLifecycle().value,
                currentSceneId = successState?.scene?.id ?: "",
                onSceneClick = { sceneId ->
                    drawerScope.launch { drawerState.close() }
                    if (sceneId != successState?.scene?.id) {
                        onOpenScene(sceneId)
                    }
                },
                onOutline = {
                    drawerScope.launch { drawerState.close() }
                    onOpenOutline(successState?.bookId ?: "")
                },
                onCharacters = {
                    drawerScope.launch { drawerState.close() }
                    onOpenCharacters(successState?.bookId ?: "")
                },
                onWorld = {
                    drawerScope.launch { drawerState.close() }
                    onOpenWorld(successState?.bookId ?: "")
                },
                onAi = {
                    drawerScope.launch { drawerState.close() }
                    onOpenAi()
                },
                onSprint = {
                    drawerScope.launch { drawerState.close() }
                    onOpenSprint()
                },
            )
        },
    ) {
    Scaffold(
        topBar = {
            if (!focusMode) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = waveBarShape(),
                ) {
                androidx.compose.foundation.layout.Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        scrolledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                    title = {
                        val scene = (state as? EditorViewModel.UiState.Success)?.scene
                        Text(text = scene?.title ?: "", maxLines = 1)
                    },
                    navigationIcon = {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = Alignment.CenterVertically,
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
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = stringResource(R.string.binder_open),
                                )
                            }
                        }
                    },
                    actions = {
                        val success = state as? EditorViewModel.UiState.Success
                        IconButton(
                            onClick = { viewModel.setPreviewMode(!(success?.previewMode ?: false)) },
                        ) {
                            Icon(
                                imageVector = if (success?.previewMode == true) Icons.Default.Edit else Icons.Default.List,
                                contentDescription = stringResource(
                                    if (success?.previewMode == true) {
                                        R.string.editor_edit_mode
                                    } else {
                                        R.string.editor_preview_mode
                                    }
                                ),
                            )
                        }
                        IconButton(onClick = { showFindReplace = true }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.editor_find_replace),
                            )
                        }
                        IconButton(onClick = onOpenAi) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = stringResource(R.string.ai_title),
                            )
                        }
                        IconButton(onClick = { showSnapshots = true }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = stringResource(R.string.editor_snapshots),
                            )
                        }
                        IconButton(onClick = { showMetadata = true }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.editor_metadata),
                            )
                        }
                        IconButton(onClick = { showEditorSettings = true }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = stringResource(R.string.editor_settings),
                            )
                        }
                        IconButton(onClick = { viewModel.setFocusMode(true) }) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = stringResource(R.string.editor_focus_mode),
                            )
                        }
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.editor_more_actions),
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (speaking) {
                                                R.string.editor_stop_reading
                                            } else {
                                                R.string.editor_read_aloud
                                            },
                                        ),
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    if (speaking) {
                                        tts.value?.stop()
                                        speaking = false
                                    } else {
                                        val state = uiState as? EditorViewModel.UiState.Success
                                        if (state != null) {
                                            val clean = state.text.text
                                                .replace(Regex("[#*_>`]"), "")
                                                .replace(
                                                    Regex("\\[\\[([^\\]|]+)(\\|[^\\]]+)?\\]\\]"),
                                                    "$1",
                                                )
                                                .replace(Regex("@\\[([^\\]]+)\\]\\([^)]*\\)"), "$1")
                                            val speakNow: (TextToSpeech) -> Unit = { engine ->
                                                engine.language = java.util.Locale.getDefault()
                                                engine.speak(
                                                    clean,
                                                    TextToSpeech.QUEUE_FLUSH,
                                                    null,
                                                    "quillora_scene",
                                                )
                                                speaking = true
                                            }
                                            val engine = tts.value
                                            if (engine != null) {
                                                speakNow(engine)
                                            } else {
                                                tts.value = TextToSpeech(context) { status ->
                                                    if (status == TextToSpeech.SUCCESS) {
                                                        tts.value?.let(speakNow)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.editor_split_scene)) },
                                onClick = {
                                    menuOpen = false
                                    viewModel.splitSceneAtCursor()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.editor_merge_next)) },
                                onClick = {
                                    menuOpen = false
                                    viewModel.mergeWithNext()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sprint_title)) },
                                onClick = {
                                    menuOpen = false
                                    onOpenSprint()
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (isBoneyard) {
                                                R.string.editor_restore
                                            } else {
                                                R.string.editor_boneyard
                                            },
                                        ),
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    viewModel.setBoneyard(!isBoneyard)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.editor_comment_add)) },
                                onClick = {
                                    menuOpen = false
                                    val state = uiState as? EditorViewModel.UiState.Success
                                    val selection = state?.text?.selection
                                    val anchor = if (selection != null && !selection.collapsed) {
                                        state.text.text.substring(selection.min, selection.max)
                                            .trim()
                                    } else {
                                        ""
                                    }
                                    if (anchor.isNotBlank()) {
                                        commentAnchor = anchor
                                        commentDraft = ""
                                    }
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(R.string.editor_comments) +
                                            " (" + comments.size + ")",
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    showComments = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.spellcheck_title)) },
                                onClick = {
                                    menuOpen = false
                                    showSpellCheck = true
                                },
                            )
                        }
                    },
                )
                }
                }
            }
        },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = hasSelection,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                ) {
                    ExtendedFloatingActionButton(
                        onClick = { showSelectionSheet = true },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                            )
                        },
                        text = { Text(stringResource(R.string.selection_enhance)) },
                    )
                }
            },
    ) { paddingValues ->
        when (state) {
            EditorViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    WaveLoader(
                        modifier = Modifier
                            .width(96.dp)
                            .height(32.dp),
                    )
                }
            }
            is EditorViewModel.UiState.Error -> {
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
            is EditorViewModel.UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .imePadding(),
                ) {
                    LaunchedEffect(state.scene.id) {
                        context.userDataStore.edit { prefs ->
                            prefs[UserPreferenceKeys.LAST_SCENE_ID] = state.scene.id
                        }
                    }
                    if (!focusMode) {
                        StatsBar(
                            words = WordCounter.countWords(state.text.text),
                            chars = state.text.text.length,
                            readingMinutes = WordCounter.countWords(state.text.text) / READING_WORDS_PER_MINUTE,
                            unsavedChanges = state.unsavedChanges,
                            onPreviousScene = { viewModel.previousSceneId()?.let(onOpenScene) },
                            onNextScene = { viewModel.nextSceneId()?.let(onOpenScene) },
                        )
                    }
                    androidx.compose.foundation.layout.BoxWithConstraints(
                        modifier = Modifier.weight(1f),
                    ) {
                        val wideLayout = maxWidth >= 840.dp
                        if (state.previewMode && !focusMode) {
                            MarkdownPreview(
                                content = state.text.text,
                                characters = state.characters,
                                locations = state.locations,
                                onMentionClick = { id ->
                                    mentionTarget = state.characters.firstOrNull { it.id == id }
                                },
                                onLocationClick = { id ->
                                    locationTarget = state.locations.firstOrNull { it.id == id }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else if (wideLayout && !focusMode) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                WritingSurface(
                                    state = state,
                                    viewModel = viewModel,
                                    prefs = prefs,
                                    onMentionClick = { mentionTarget = it },
                                    onFindShortcut = { showFindReplace = true },
                                    modifier = Modifier.weight(1f),
                                )
                                androidx.compose.material3.VerticalDivider()
                                MarkdownPreview(
                                    content = state.text.text,
                                    characters = state.characters,
                                    locations = state.locations,
                                    onMentionClick = { id ->
                                        mentionTarget = state.characters.firstOrNull { it.id == id }
                                    },
                                    onLocationClick = { id ->
                                        locationTarget = state.locations.firstOrNull { it.id == id }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        } else {
                            WritingSurface(
                                state = state,
                                viewModel = viewModel,
                                prefs = prefs,
                                onMentionClick = { mentionTarget = it },
                                onFindShortcut = { showFindReplace = true },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    if (focusMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            IconButton(onClick = { viewModel.setFocusMode(false) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.editor_focus_exit),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMetadata) {
        val success = state as? EditorViewModel.UiState.Success
        if (success != null) {
            MetadataSheet(
                title = success.scene.title,
                povCharacterId = success.scene.povCharacterId,
                locationId = success.scene.locationId,
                storyDate = success.scene.storyDate,
                sceneStatus = success.scene.sceneStatus,
                goal = success.scene.goal,
                conflict = success.scene.conflict,
                outcome = success.scene.outcome,
                characters = success.characters,
                participatingCharacterIds = success.scene.participatingCharacterIds,
                locationNames = success.locations.map { it.id to it.name },
                onDismiss = { showMetadata = false },
                onTitleChange = { title -> viewModel.updateMetadata { it.copy(title = title) } },
                onPovChange = { id -> viewModel.updateMetadata { it.copy(povCharacterId = id) } },
                onParticipationChange = { ids ->
                    viewModel.updateMetadata { it.copy(participatingCharacterIds = ids) }
                },
                onLocationChange = { id -> viewModel.updateMetadata { it.copy(locationId = id) } },
                onStoryDateChange = { date -> viewModel.updateMetadata { it.copy(storyDate = date) } },
                onStatusChange = { status -> viewModel.updateMetadata { it.copy(sceneStatus = status) } },
                onGoalChange = { goal -> viewModel.updateMetadata { it.copy(goal = goal) } },
                onConflictChange = { conflict -> viewModel.updateMetadata { it.copy(conflict = conflict) } },
                onOutcomeChange = { outcome -> viewModel.updateMetadata { it.copy(outcome = outcome) } },
                notes = success.scene.notes,
                onNotesChange = { notes -> viewModel.updateMetadata { it.copy(notes = notes) } },
            )
        }
    }
    if (showSnapshots) {
        val success = state as? EditorViewModel.UiState.Success
        if (success != null) {
            SnapshotsSheet(
                snapshots = success.snapshots,
                onCreate = { viewModel.createSnapshot() },
                onRestore = { viewModel.restoreSnapshot(it) },
                onDelete = { viewModel.deleteSnapshot(it) },
                onDismiss = { showSnapshots = false },
            )
        }
    }
    if (showFindReplace) {
        FindReplaceDialog(
            find = findQuery,
            replace = replaceQuery,
            onFindChange = { findQuery = it },
            onReplaceChange = { replaceQuery = it },
            onReplaceAll = {
                viewModel.replaceAll(findQuery, replaceQuery)
                showFindReplace = false
            },
            onDismiss = { showFindReplace = false },
        )
    }
    mentionTarget?.let { character ->
        CharacterCardDialog(
            character = character,
            onDismiss = { mentionTarget = null },
        )
    }
    locationTarget?.let { location ->
        LocationCardDialog(
            location = location,
            onDismiss = { locationTarget = null },
        )
    }
    commentAnchor?.let { anchor ->
        AlertDialog(
            onDismissRequest = { commentAnchor = null },
            title = { Text(stringResource(R.string.editor_comment_add)) },
            text = {
                Column {
                    Text(
                        text = "“" + anchor.take(120) + "”",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        label = { Text(stringResource(R.string.editor_comment_hint)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addComment(anchor, commentDraft.trim())
                        commentAnchor = null
                    },
                    enabled = commentDraft.isNotBlank(),
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { commentAnchor = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
    if (showComments) {
        AlertDialog(
            onDismissRequest = { showComments = false },
            title = { Text(stringResource(R.string.editor_comments)) },
            text = {
                if (comments.isEmpty()) {
                    Text(stringResource(R.string.editor_comments_empty))
                } else {
                    Column {
                        comments.forEach { comment ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "“" + comment.anchorText.take(80) + "”",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteComment(comment.id) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.delete),
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showComments = false }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
    if (showEditorSettings) {
        EditorSettingsSheet(
            prefs = prefs,
            onPrefsChange = { newPrefs -> viewModel.updateEditorPrefs { newPrefs } },
            onDismiss = { showEditorSettings = false },
        )
    }
    }
    if (showSelectionSheet) {
        val sheetState = state as? EditorViewModel.UiState.Success
        val sheetSelection = sheetState?.text?.selection
        val sheetText = if (
            sheetState != null && sheetSelection != null && !sheetSelection.collapsed
        ) {
            sheetState.text.text.substring(sheetSelection.min, sheetSelection.max)
        } else {
            ""
        }
        SelectionSheet(
            selectionText = sheetText,
            aiState = viewModel.aiEditState.collectAsStateWithLifecycle().value,
            onPolish = {
                viewModel.aiModifySelection(
                    "Polish the wording while preserving meaning, voice and tense.",
                )
            },
            onShorten = {
                viewModel.aiModifySelection(
                    "Make the text shorter and tighter without losing key details.",
                )
            },
            onExpand = {
                viewModel.aiModifySelection(
                    "Expand the text with concrete sensory detail, keeping the voice.",
                )
            },
            onSpellFix = {
                showSelectionSheet = false
                showSpellCheck = true
            },
            onReplace = {
                viewModel.applyAiEdit()
                showSelectionSheet = false
            },
            onDismissRequest = {
                viewModel.dismissAiEdit()
                showSelectionSheet = false
            },
        )
    }
    if (showSpellCheck) {
        val spellState = uiState as? EditorViewModel.UiState.Success
        if (spellState != null) {
            SpellCheckDialog(
                text = spellState.text.text,
                onReplace = { start, end, replacement ->
                    viewModel.replaceRange(start, end, replacement)
                },
                onDismiss = { showSpellCheck = false },
            )
        }
    }
}

@Composable
private fun WritingSurface(
    state: EditorViewModel.UiState.Success,
    viewModel: EditorViewModel,
    prefs: com.quillora.novelwriter.domain.model.EditorPrefs,
    onMentionClick: (com.quillora.novelwriter.domain.model.Character) -> Unit,
    onFindShortcut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val suggestions = viewModel.mentionSuggestions(state.text.text, state.text.selection.end)
    val density = LocalDensity.current
    val baseColor = MaterialTheme.colorScheme.onSurface
    val focusTransformation = rememberFocusHighlight(
        enabled = prefs.focusHighlight,
        text = state.text.text,
        selectionEnd = state.text.selection.end,
        baseColor = baseColor,
    )

    LaunchedEffect(state.text.selection.end, prefs.typewriterScrolling, prefs.lineHeightSp) {
        if (prefs.typewriterScrolling) {
            val caret = state.text.selection.end.coerceIn(0, state.text.text.length)
            val lineIndex = state.text.text.substring(0, caret).count { it == '\n' }
            val lineHeightPx = with(density) { prefs.lineHeightSp.sp.toPx() }
            val target = (lineIndex * lineHeightPx - scrollState.viewportSize / 2f)
                .toInt()
                .coerceAtLeast(0)
            scrollState.scrollTo(target)
        }
    }

    Column(modifier = modifier) {
        if (state.chapterTitle.isNotBlank() || state.scene.title.isNotBlank()) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                Text(
                    text = state.chapterTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.scene.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        if (state.unsavedChanges) {
                            R.string.editor_unsaved
                        } else {
                            R.string.editor_saved
                        },
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.unsavedChanges) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))
                com.quillora.novelwriter.ui.components.OrnamentDivider()
            }
        }
        if (suggestions.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                suggestions.forEach { character ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            viewModel.insertMention(character.id, character.name)
                            onMentionClick(character)
                        },
                        label = { Text(character.name) },
                    )
                }
            }
        }
        BasicTextField(
            value = state.text,
            onValueChange = { viewModel.onTextChange(it) },
            textStyle = TextStyle(
                fontFamily = when (prefs.fontFamily) {
                    com.quillora.novelwriter.domain.model.EditorFontFamily.SERIF -> FontFamily.Serif
                    com.quillora.novelwriter.domain.model.EditorFontFamily.SANS -> FontFamily.SansSerif
                    com.quillora.novelwriter.domain.model.EditorFontFamily.MONO -> FontFamily.Monospace
                },
                fontSize = prefs.fontSizeSp.sp,
                lineHeight = prefs.lineHeightSp.sp,
                color = baseColor,
            ),
            visualTransformation = focusTransformation,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(prefs.marginDp.dp)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown || !event.isCtrlPressed) {
                        return@onPreviewKeyEvent false
                    }
                    when (event.key) {
                        Key.B -> {
                            viewModel.wrapSelection("**", "**")
                            true
                        }
                        Key.I -> {
                            viewModel.wrapSelection("*", "*")
                            true
                        }
                        Key.Z -> {
                            if (event.isShiftPressed) viewModel.redo() else viewModel.undo()
                            true
                        }
                        Key.Y -> {
                            viewModel.redo()
                            true
                        }
                        Key.F -> {
                            onFindShortcut()
                            true
                        }
                        else -> false
                    }
                },
            decorationBox = { innerTextField ->
                androidx.compose.foundation.layout.Box {
                    if (state.text.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.editor_placeholder),
                            style = TextStyle(
                                fontSize = prefs.fontSizeSp.sp,
                                lineHeight = prefs.lineHeightSp.sp,
                                color = baseColor.copy(alpha = 0.38f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            ),
                        )
                    }
                    innerTextField()
                }
            },
        )
        AccessoryToolbar(
            onUndo = { viewModel.undo() },
            onRedo = { viewModel.redo() },
            onInsert = { viewModel.insertAtCaret(it) },
            onTab = { viewModel.insertAtCaret("    ") },
            onBold = { viewModel.wrapSelection("**", "**") },
            onItalic = { viewModel.wrapSelection("*", "*") },
        )
    }
}

@Composable
private fun rememberFocusHighlight(
    enabled: Boolean,
    text: String,
    selectionEnd: Int,
    baseColor: Color,
): VisualTransformation {
    return remember(enabled, text, selectionEnd, baseColor) {
        if (!enabled) {
            VisualTransformation.None
        } else {
            VisualTransformation { annotated ->
                val caret = selectionEnd.coerceIn(0, annotated.length)
                val start = annotated.text.lastIndexOf("\n\n", (caret - 1).coerceAtLeast(0))
                    .let { if (it < 0) 0 else it + 2 }
                val end = annotated.text.indexOf("\n\n", caret)
                    .let { if (it < 0) annotated.length else it }
                val dimmed = baseColor.copy(alpha = 0.35f)
                val builder = buildAnnotatedString {
                    if (start > 0) {
                        withStyle(SpanStyle(color = dimmed)) {
                            append(annotated.text.substring(0, start))
                        }
                    }
                    append(annotated.text.substring(start, end))
                    if (end < annotated.length) {
                        withStyle(SpanStyle(color = dimmed)) {
                            append(annotated.text.substring(end))
                        }
                    }
                }
                TransformedText(builder, OffsetMapping.Identity)
            }
        }
    }
}

@Composable
private fun MarkdownPreview(
    content: String,
    characters: List<com.quillora.novelwriter.domain.model.Character>,
    locations: List<com.quillora.novelwriter.domain.model.Location>,
    onMentionClick: (String) -> Unit,
    onLocationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mentions = remember(characters) {
        characters.associate { it.name.lowercase() to it.id }
    }
    val locationLinks = remember(locations) {
        locations.associate { it.name.lowercase() to it.id }
    }
    val baseColor = MaterialTheme.colorScheme.onSurface
    val headingColor = MaterialTheme.colorScheme.primary
    val quoteColor = MaterialTheme.colorScheme.onSurfaceVariant
    val mentionColor = MaterialTheme.colorScheme.primary
    val annotated = remember(
        content,
        mentions,
        locationLinks,
        baseColor,
        headingColor,
        quoteColor,
        mentionColor,
    ) {
        MarkdownRenderer.toAnnotatedString(
            content = content,
            baseColor = baseColor,
            headingColor = headingColor,
            quoteColor = quoteColor,
            mentionColor = mentionColor,
            mentions = mentions,
            onMentionClick = onMentionClick,
            locations = locationLinks,
            onLocationClick = onLocationClick,
        )
    }
    Text(
        text = annotated,
        style = TextStyle(
            fontFamily = FontFamily.Serif,
            fontSize = 18.sp,
            lineHeight = 30.sp,
            color = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    )
}
