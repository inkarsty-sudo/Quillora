// File: app/src/main/java/com/quillora/novelwriter/ui/editor/EditorViewModel.kt
// Editor Pro state: TextFieldValue buffer, 2000ms debounce auto-save, metadata patches, snapshots.

package com.quillora.novelwriter.ui.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.EditorRoute
import com.quillora.novelwriter.core.utils.WordCounter
import com.quillora.novelwriter.domain.model.AiProvider
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.EditorPrefs
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.Snapshot
import com.quillora.novelwriter.domain.usecase.AddSceneCommentUseCase
import com.quillora.novelwriter.domain.usecase.CreateSnapshotUseCase
import com.quillora.novelwriter.domain.usecase.CreateSceneUseCase
import com.quillora.novelwriter.domain.usecase.DeleteSceneCommentUseCase
import com.quillora.novelwriter.domain.usecase.ObserveSceneCommentsUseCase
import com.quillora.novelwriter.domain.usecase.DeleteSceneUseCase
import com.quillora.novelwriter.domain.usecase.DeleteSnapshotUseCase
import com.quillora.novelwriter.domain.usecase.GetAiKeyUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChapterUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChaptersUseCase
import com.quillora.novelwriter.domain.usecase.ObservePartsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveEditorPrefsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveLocationsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveSceneUseCase
import com.quillora.novelwriter.domain.usecase.ObserveScenesUseCase
import com.quillora.novelwriter.domain.usecase.ReorderScenesUseCase
import com.quillora.novelwriter.domain.usecase.LogWritingSessionUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveSnapshotsUseCase
import com.quillora.novelwriter.domain.usecase.RestoreSnapshotUseCase
import com.quillora.novelwriter.domain.usecase.SaveSceneContentUseCase
import com.quillora.novelwriter.domain.usecase.SetEditorPrefsUseCase
import com.quillora.novelwriter.domain.usecase.StreamAiCompletionUseCase
import com.quillora.novelwriter.domain.usecase.UpdateSceneUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeSceneUseCase: ObserveSceneUseCase,
    observeChapterUseCase: ObserveChapterUseCase,
    observeCharactersUseCase: ObserveCharactersUseCase,
    observeLocationsUseCase: ObserveLocationsUseCase,
    observeSnapshotsUseCase: ObserveSnapshotsUseCase,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeEditorPrefsUseCase: ObserveEditorPrefsUseCase,
    private val setEditorPrefsUseCase: SetEditorPrefsUseCase,
    private val saveSceneContentUseCase: SaveSceneContentUseCase,
    private val updateSceneUseCase: UpdateSceneUseCase,
    private val createSceneUseCase: CreateSceneUseCase,
    private val deleteSceneUseCase: DeleteSceneUseCase,
    private val observeScenesUseCase: ObserveScenesUseCase,
    private val observePartsUseCase: ObservePartsUseCase,
    private val observeChaptersUseCase: ObserveChaptersUseCase,
    private val reorderScenesUseCase: ReorderScenesUseCase,
    observeSceneCommentsUseCase: ObserveSceneCommentsUseCase,
    private val addSceneCommentUseCase: AddSceneCommentUseCase,
    private val deleteSceneCommentUseCase: DeleteSceneCommentUseCase,
    private val createSnapshotUseCase: CreateSnapshotUseCase,
    private val restoreSnapshotUseCase: RestoreSnapshotUseCase,
    private val deleteSnapshotUseCase: DeleteSnapshotUseCase,
    private val logWritingSessionUseCase: LogWritingSessionUseCase,
    private val getAiKeyUseCase: GetAiKeyUseCase,
    private val streamAiCompletionUseCase: StreamAiCompletionUseCase,
) : ViewModel() {

    val sceneId: String = savedStateHandle.toRoute<EditorRoute>().sceneId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val scene: Scene,
            val chapterTitle: String,
            val bookId: String,
            val text: TextFieldValue,
            val focusMode: Boolean,
            val previewMode: Boolean,
            val characters: List<Character>,
            val locations: List<Location>,
            val snapshots: List<Snapshot>,
            val unsavedChanges: Boolean,
        ) : UiState

        data class Error(val messageRes: Int) : UiState
    }

    private val editorText = MutableStateFlow(TextFieldValue(""))
    private val textSeeded = MutableStateFlow(false)
    private val focusMode = MutableStateFlow(false)
    private val previewMode = MutableStateFlow(false)
    private val unsavedChanges = MutableStateFlow(false)
    private val characters = MutableStateFlow<List<Character>>(emptyList())
    private val locations = MutableStateFlow<List<Location>>(emptyList())
    val bookScenes = MutableStateFlow<List<Scene>>(emptyList())
    val outline = MutableStateFlow<List<OutlineRow>>(emptyList())
    private val chapterTitleState = MutableStateFlow("")
    private val bookIdState = MutableStateFlow("")

    private val sceneFlow = observeSceneUseCase(sceneId)

    val editorPrefs: StateFlow<EditorPrefs> = observeEditorPrefsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EditorPrefs(),
        )

    fun updateEditorPrefs(transform: (EditorPrefs) -> EditorPrefs) {
        viewModelScope.launch {
            setEditorPrefsUseCase(transform(editorPrefs.value))
        }
    }

    private var saveJob: Job? = null
    private var lastLoggedWords: Int = 0
    private var lastLogTimeMs: Long = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            val scene = sceneFlow.first()
            if (scene == null) {
                editorText.value = TextFieldValue("")
                return@launch
            }
            editorText.value = TextFieldValue(
                text = scene.content,
                selection = TextRange(scene.content.length),
            )
            textSeeded.value = true
            lastLoggedWords = WordCounter.countWords(scene.content)
            lastLogTimeMs = System.currentTimeMillis()
            val chapter = observeChapterUseCase(scene.chapterId).first()
            if (chapter != null) {
                chapterTitleState.value = chapter.title
                bookIdState.value = chapter.bookId
                launch {
                    observeCharactersUseCase(chapter.bookId).collect { characters.value = it }
                }
                launch {
                    observeLocationsUseCase(chapter.bookId).collect { locations.value = it }
                }
                launch {
                    observeBookScenesUseCase(chapter.bookId).collect { scenes ->
                        bookScenes.value = scenes
                    }
                }
                launch {
                    combine(
                        observePartsUseCase(chapter.bookId),
                        observeChaptersUseCase(chapter.bookId),
                        observeBookScenesUseCase(chapter.bookId),
                    ) { parts, chapters, scenes ->
                        buildOutline(parts, chapters, scenes)
                    }.collect { outline.value = it }
                }
            }
        }
    }

    val uiState: StateFlow<UiState> = combine(
        sceneFlow,
        combine(editorText, textSeeded, unsavedChanges) { text, seeded, unsaved -> Triple(text, seeded, unsaved) },
        combine(focusMode, previewMode) { focus, preview -> focus to preview },
        combine(characters, locations, observeSnapshotsUseCase(sceneId)) { chars, locs, snaps ->
            Triple(chars, locs, snaps)
        },
        combine(chapterTitleState, bookIdState) { title, book -> title to book },
    ) { scene, textInfo, modes, meta, titleInfo ->
        if (scene == null || !textInfo.second) {
            if (scene == null) UiState.Error(R.string.error_generic) as UiState
            else UiState.Loading as UiState
        } else {
            UiState.Success(
                scene = scene,
                chapterTitle = titleInfo.first,
                bookId = titleInfo.second,
                text = textInfo.first,
                focusMode = modes.first,
                previewMode = modes.second,
                characters = meta.first,
                locations = meta.second,
                snapshots = meta.third,
                unsavedChanges = textInfo.third,
            ) as UiState
        }
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    private suspend fun logWordDelta(currentText: String) {
        val newWords = WordCounter.countWords(currentText)
        val delta = newWords - lastLoggedWords
        if (delta != 0) {
            val now = System.currentTimeMillis()
            logWritingSessionUseCase(
                wordCount = delta,
                durationMs = (now - lastLogTimeMs).coerceAtLeast(1L),
                sceneId = sceneId,
            )
            lastLogTimeMs = now
        }
        lastLoggedWords = newWords
    }

    private val undoStack = ArrayDeque<TextFieldValue>()
    private val redoStack = ArrayDeque<TextFieldValue>()

    fun onTextChange(value: TextFieldValue) {
        undoStack.addLast(editorText.value)
        if (undoStack.size > MAX_UNDO_STEPS) {
            undoStack.removeFirst()
        }
        redoStack.clear()
        val smartValue = applySmartPunctuation(value)
        editorText.value = smartValue
        scheduleSave(smartValue)
    }

    fun undo() {
        val previous = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(editorText.value)
        editorText.value = previous
        scheduleSave(previous)
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(editorText.value)
        editorText.value = next
        scheduleSave(next)
    }

    private fun scheduleSave(value: TextFieldValue) {
        unsavedChanges.value = true
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(AUTOSAVE_DEBOUNCE_MS)
            saveSceneContentUseCase(sceneId, value.text)
            logWordDelta(value.text)
            unsavedChanges.value = false
        }
    }

    fun insertAtCaret(text: String) {
        val current = editorText.value
        val caret = current.selection.end.coerceIn(0, current.text.length)
        val newText = current.text.substring(0, caret) + text + current.text.substring(caret)
        onTextChange(TextFieldValue(text = newText, selection = TextRange(caret + text.length)))
    }

    fun wrapSelection(prefix: String, suffix: String) {
        val current = editorText.value
        val start = current.selection.start
        val end = current.selection.end
        val inner = current.text.substring(start, end)
        val newText = current.text.substring(0, start) + prefix + inner + suffix + current.text.substring(end)
        onTextChange(
            TextFieldValue(
                text = newText,
                selection = TextRange(start + prefix.length, end + prefix.length),
            ),
        )
    }

    private fun applySmartPunctuation(value: TextFieldValue): TextFieldValue {
        if (!editorPrefs.value.smartPunctuation) return value
        val caret = value.selection.end
        if (!value.selection.collapsed || caret <= 0 || caret > value.text.length) return value
        val text = value.text
        return when (text[caret - 1]) {
            '"' -> {
                val open = caret == 1 || !text[caret - 2].isLetterOrDigit()
                replaced(text, caret - 1, caret, if (open) "“" else "”", caret)
            }
            '\'' -> {
                val open = caret == 1 || !text[caret - 2].isLetterOrDigit()
                replaced(text, caret - 1, caret, if (open) "‘" else "’", caret)
            }
            '-' -> {
                if (caret >= 2 && text[caret - 2] == '-') {
                    replaced(text, caret - 2, caret, "—", caret - 1)
                } else {
                    value
                }
            }
            '.' -> {
                if (caret >= 3 && text[caret - 2] == '.' && text[caret - 3] == '.') {
                    replaced(text, caret - 3, caret, "…", caret - 2)
                } else {
                    value
                }
            }
            else -> value
        }
    }

    private fun replaced(
        text: String,
        start: Int,
        end: Int,
        replacement: String,
        newCaret: Int,
    ): TextFieldValue {
        val newText = text.substring(0, start) + replacement + text.substring(end)
        return TextFieldValue(text = newText, selection = TextRange(newCaret))
    }

    fun setFocusMode(enabled: Boolean) {
        focusMode.value = enabled
    }

    fun setPreviewMode(enabled: Boolean) {
        previewMode.value = enabled
    }

    /** Applies [transform] to the scene while preserving the live editor text. */
    fun updateMetadata(transform: (Scene) -> Scene) {
        viewModelScope.launch {
            val current = sceneFlow.first() ?: return@launch
            val text = editorText.value.text
            val merged = current.copy(
                content = text,
                wordCount = WordCounter.countWords(text),
            )
            updateSceneUseCase(transform(merged))
        }
    }

    /**
     * Splits the scene at the caret: keeps the text before the caret and creates a
     * new scene in the same chapter with the remaining text, ordered right after.
     */
    fun splitSceneAtCursor(onCreated: (String) -> Unit = {}) {
        val state = uiState.value as? UiState.Success ?: return
        val current = state.scene
        val caret = editorText.value.selection.end.coerceIn(0, editorText.value.text.length)
        val before = editorText.value.text.substring(0, caret)
        val after = editorText.value.text.substring(caret)
        viewModelScope.launch {
            saveJob?.cancel()
            saveSceneContentUseCase(current.id, before)
            val created = createSceneUseCase(
                chapterId = current.chapterId,
                title = current.title + " (2)",
                content = after,
            )
            val ids = observeScenesUseCase(current.chapterId).first()
                .map { it.id }
                .filter { it != created.id }
                .toMutableList()
            val insertAt = ids.indexOf(current.id).let { if (it < 0) ids.size else it + 1 }
            ids.add(insertAt, created.id)
            reorderScenesUseCase(ids)
            onCreated(created.id)
        }
    }

    /** Merges the next scene of the chapter into this one and deletes it. */
    fun mergeWithNext(onDone: () -> Unit = {}) {
        val state = uiState.value as? UiState.Success ?: return
        val current = state.scene
        viewModelScope.launch {
            saveJob?.cancel()
            saveSceneContentUseCase(current.id, editorText.value.text)
            val siblings = observeScenesUseCase(current.chapterId).first()
                .sortedBy { it.orderIndex }
            val next = siblings.getOrNull(
                siblings.indexOfFirst { it.id == current.id } + 1,
            )
            if (next == null) {
                onDone()
                return@launch
            }
            val merged = editorText.value.text.trimEnd() + "\n\n" + next.content.trimStart()
            saveSceneContentUseCase(current.id, merged)
            deleteSceneUseCase(next.id)
            onDone()
        }
    }

    /** Moves the scene to (or back from) the boneyard. */
    fun setBoneyard(boneyard: Boolean) {
        updateMetadata { it.copy(boneyard = boneyard) }
    }

    val comments: StateFlow<List<com.quillora.novelwriter.domain.model.SceneComment>> =
        observeSceneCommentsUseCase(sceneId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    fun addComment(anchorText: String, text: String) {
        viewModelScope.launch {
            addSceneCommentUseCase(sceneId, anchorText, text)
        }
    }

    fun deleteComment(id: String) {
        viewModelScope.launch {
            deleteSceneCommentUseCase(id)
        }
    }

    fun createSnapshot() {
        viewModelScope.launch {
            val text = editorText.value.text
            val scene = sceneFlow.first() ?: return@launch
            createSnapshotUseCase(
                sceneId = sceneId,
                title = java.text.SimpleDateFormat(
                    "yyyy-MM-dd HH:mm",
                    java.util.Locale.getDefault(),
                ).format(java.util.Date()),
                content = text,
            )
        }
    }

    fun restoreSnapshot(snapshotId: String) {
        saveJob?.cancel()
        viewModelScope.launch {
            val restored = restoreSnapshotUseCase(snapshotId) ?: return@launch
            editorText.value = TextFieldValue(
                text = restored.content,
                selection = TextRange(restored.content.length),
            )
            unsavedChanges.value = true
            saveJob = launch {
                delay(AUTOSAVE_DEBOUNCE_MS)
                saveSceneContentUseCase(sceneId, restored.content)
                logWordDelta(restored.content)
                unsavedChanges.value = false
            }
        }
    }

    fun deleteSnapshot(snapshotId: String) {
        viewModelScope.launch { deleteSnapshotUseCase(snapshotId) }
    }

    /** Replaces the [start, end) range of the editor text with [replacement]. */
    fun replaceRange(start: Int, end: Int, replacement: String) {
        val current = editorText.value
        val safeStart = start.coerceIn(0, current.text.length)
        val safeEnd = end.coerceIn(safeStart, current.text.length)
        val newText = current.text.replaceRange(safeStart, safeEnd, replacement)
        onTextChange(
            TextFieldValue(
                text = newText,
                selection = TextRange(safeStart + replacement.length),
            ),
        )
    }

    fun replaceAll(find: String, replace: String) {
        if (find.isEmpty()) return
        val current = editorText.value
        val newText = current.text.replace(find, replace)
        if (newText != current.text) {
            onTextChange(TextFieldValue(text = newText, selection = TextRange(newText.length)))
        }
    }

    fun nextSceneId(): String? {
        val ids = bookScenes.value.map { it.id }
        val index = ids.indexOf(sceneId)
        return if (index >= 0 && index < ids.lastIndex) ids[index + 1] else null
    }

    fun previousSceneId(): String? {
        val ids = bookScenes.value.map { it.id }
        val index = ids.indexOf(sceneId)
        return if (index > 0) ids[index - 1] else null
    }

    fun insertMention(characterId: String, characterName: String) {
        val current = editorText.value
        val text = current.text
        val caret = current.selection.end.coerceIn(0, text.length)
        var triggerIndex = -1
        var i = caret - 1
        while (i >= 0) {
            val ch = text[i]
            if (ch == '@') {
                triggerIndex = i
                break
            }
            if (ch.isWhitespace()) break
            i--
        }
        if (triggerIndex < 0) return
        val insert = "@$characterName "
        val newText = text.substring(0, triggerIndex) + insert + text.substring(caret)
        val newCaret = triggerIndex + insert.length
        onTextChange(TextFieldValue(text = newText, selection = TextRange(newCaret)))
    }

    /** Character suggestions for a smart mention, given the text and caret position. */
    fun mentionSuggestions(text: String, caret: Int): List<Character> {
        var triggerIndex = -1
        var i = caret - 1
        while (i >= 0) {
            val ch = text[i]
            if (ch == '@') {
                triggerIndex = i
                break
            }
            if (ch.isWhitespace()) break
            i--
        }
        if (triggerIndex < 0) return emptyList()
        val query = text.substring(triggerIndex + 1, caret).lowercase()
        return characters.value.filter { it.name.lowercase().startsWith(query) }
    }

    // ============ Selection AI editing ============

    sealed interface AiEditState {
        data object Idle : AiEditState
        data class Working(val text: String) : AiEditState
        data class Done(val text: String) : AiEditState
        data class Failed(@StringRes val messageRes: Int) : AiEditState
    }

    val aiEditState: MutableStateFlow<AiEditState> = MutableStateFlow(AiEditState.Idle)
    private var aiJob: Job? = null

    /** Runs an AI instruction over the current selection and streams the result. */
    fun aiModifySelection(instruction: String) {
        val success = uiState.value as? UiState.Success ?: return
        val selection = success.text.selection
        if (selection.collapsed) return
        val selected = success.text.text.substring(selection.min, selection.max)
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            aiEditState.value = AiEditState.Working("")
            var provider: AiProvider? = null
            var key: String? = null
            for (candidate in AiProvider.entries) {
                val found = getAiKeyUseCase(candidate)
                if (!found.isNullOrBlank()) {
                    provider = candidate
                    key = found
                    break
                }
            }
            if (provider == null || key.isNullOrBlank()) {
                aiEditState.value = AiEditState.Failed(R.string.selection_ai_no_key)
                return@launch
            }
            try {
                val buffer = StringBuilder()
                streamAiCompletionUseCase(
                    provider = provider,
                    apiKey = key,
                    baseUrl = provider.defaultBaseUrl,
                    model = provider.defaultModel,
                    systemPrompt = SELECTION_SYSTEM_PROMPT,
                    userPrompt = instruction + "\n\nText:\n" + selected,
                ).collect { delta ->
                    buffer.append(delta)
                    aiEditState.value = AiEditState.Working(buffer.toString())
                }
                aiEditState.value = AiEditState.Done(buffer.toString().trim())
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                aiEditState.value = AiEditState.Failed(R.string.selection_ai_error)
            }
        }
    }

    /** Swaps the selection for the finished AI result. */
    fun applyAiEdit() {
        val done = aiEditState.value as? AiEditState.Done ?: return
        val success = uiState.value as? UiState.Success ?: return
        val selection = success.text.selection
        if (selection.collapsed) return
        replaceRange(selection.min, selection.max, done.text)
        aiEditState.value = AiEditState.Idle
    }

    fun dismissAiEdit() {
        aiJob?.cancel()
        aiJob = null
        aiEditState.value = AiEditState.Idle
    }

    companion object {
        const val SELECTION_SYSTEM_PROMPT =
            "You are a line editor for fiction. Rewrite or adapt the text exactly as " +
                "instructed. Return ONLY the resulting text, with no quotes, notes or " +
                "commentary."
        const val AUTOSAVE_DEBOUNCE_MS = 2_000L
        const val MAX_UNDO_STEPS = 100
    }
}

/** One row of the editor binder: a part, a chapter or a scene. */
data class OutlineRow(
    val kind: Kind,
    val id: String,
    val title: String,
    val level: Int,
    val wordCount: Int = 0,
) {
    enum class Kind { PART, CHAPTER, SCENE }
}

private fun buildOutline(
    parts: List<Part>,
    chapters: List<Chapter>,
    scenes: List<Scene>,
): List<OutlineRow> {
    val scenesByChapter = scenes.groupBy { it.chapterId }
    val chaptersByPart = chapters.groupBy { it.partId }
    val rows = mutableListOf<OutlineRow>()

    fun addChapters(list: List<Chapter>, level: Int) {
        list.sortedBy { it.orderIndex }.forEach { chapter ->
            val chapterScenes = scenesByChapter[chapter.id].orEmpty()
            rows += OutlineRow(
                kind = OutlineRow.Kind.CHAPTER,
                id = chapter.id,
                title = chapter.title,
                level = level,
                wordCount = chapterScenes.sumOf { it.wordCount },
            )
            chapterScenes.sortedBy { it.orderIndex }.forEach { scene ->
                rows += OutlineRow(
                    kind = OutlineRow.Kind.SCENE,
                    id = scene.id,
                    title = scene.title,
                    level = level + 1,
                    wordCount = scene.wordCount,
                )
            }
        }
    }

    parts.sortedBy { it.orderIndex }.forEach { part ->
        val partChapters = chaptersByPart[part.id].orEmpty()
        rows += OutlineRow(
            kind = OutlineRow.Kind.PART,
            id = part.id,
            title = part.title,
            level = 0,
            wordCount = partChapters.sumOf { ch ->
                scenesByChapter[ch.id].orEmpty().sumOf { it.wordCount }
            },
        )
        addChapters(partChapters, level = 1)
    }
    addChapters(chaptersByPart[null].orEmpty(), level = 0)
    return rows
}
