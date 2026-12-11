// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookshelfViewModel.kt
// Bookshelf state: debounced search over the live book list, create/edit/delete with undo.

package com.quillora.novelwriter.ui.bookshelf

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.BookStatus
import com.quillora.novelwriter.domain.usecase.CreateBookUseCase
import com.quillora.novelwriter.domain.usecase.DeleteBookUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookWordsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBooksUseCase
import com.quillora.novelwriter.domain.usecase.ObserveWritingLogsUseCase
import com.quillora.novelwriter.domain.usecase.RestoreBookUseCase
import com.quillora.novelwriter.domain.usecase.UpdateBookUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class BookshelfViewModel @Inject constructor(
    observeBooksUseCase: ObserveBooksUseCase,
    observeWritingLogsUseCase: ObserveWritingLogsUseCase,
    private val createBookUseCase: CreateBookUseCase,
    private val updateBookUseCase: UpdateBookUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
    private val restoreBookUseCase: RestoreBookUseCase,
    private val observeBookWordsUseCase: ObserveBookWordsUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    data class DayWords(
        val label: String,
        val words: Int,
        val isToday: Boolean,
    )

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val books: List<Book>,
            val query: String,
            val todayWords: Int = 0,
            val goalWords: Int = 500,
            val streakDays: Int = 0,
            val penName: String = "",
            val weekDays: List<DayWords> = emptyList(),
        ) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    sealed interface Event {
        data object BookDeleted : Event
    }

    private val rawQuery = MutableStateFlow("")
    private val debouncedQuery = MutableStateFlow("")
    private var lastDeleted: Book? = null

    private val penNameFlow = context.userDataStore.data
        .map { it[UserPreferenceKeys.PEN_NAME] ?: "" }
        .distinctUntilChanged()

    val lastSceneId: StateFlow<String> = context.userDataStore.data
        .map { it[UserPreferenceKeys.LAST_SCENE_ID] ?: "" }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val uiState: StateFlow<UiState> =
        combine(observeBooksUseCase(), debouncedQuery, observeWritingLogsUseCase(), penNameFlow) { books, query, logs, penName ->
            val filtered = if (query.isBlank()) {
                books
            } else {
                books.filter { book ->
                    book.title.contains(query, ignoreCase = true) ||
                        book.author.contains(query, ignoreCase = true) ||
                        book.genre.contains(query, ignoreCase = true)
                }
            }
            val now = LocalDate.now()
            val today = now.toString()
            val weekStart = now.with(DayOfWeek.MONDAY)
            val weekDays = (0L..6L).map { offset ->
                val date = weekStart.plusDays(offset)
                DayWords(
                    label = date.dayOfWeek.getDisplayName(
                        java.time.format.TextStyle.SHORT,
                        Locale.getDefault(),
                    ),
                    words = logs.filter { it.date == date.toString() }.sumOf { it.wordCount },
                    isToday = date == now,
                )
            }
            UiState.Success(
                books = filtered,
                query = query,
                todayWords = logs.filter { it.date == today }.sumOf { it.wordCount },
                goalWords = books.map { it.dailyGoal }.filter { it > 0 }.maxOrNull() ?: 500,
                streakDays = streakDays(logs),
                penName = penName,
                weekDays = weekDays,
            ) as UiState
        }
            .catch { emit(UiState.Error(R.string.error_generic)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading,
            )

    val currentWords: StateFlow<Int> = uiState
        .map { state -> (state as? UiState.Success)?.books?.maxByOrNull { it.updatedAt }?.id }
        .distinctUntilChanged()
        .flatMapLatest { id ->
            if (id == null) flowOf(0) else observeBookWordsUseCase(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0,
        )

    init {
        viewModelScope.launch {
            rawQuery.collectLatest { query ->
                delay(SEARCH_DEBOUNCE_MS)
                debouncedQuery.value = query
            }
        }
    }

    fun onQueryChange(query: String) {
        rawQuery.value = query
    }

    fun createBook(
        title: String,
        author: String,
        genre: String,
        description: String,
        coverColor: Int,
        targetWordCount: Int,
        dailyGoal: Int,
        status: BookStatus,
    ) {
        viewModelScope.launch {
            createBookUseCase(
                title = title,
                author = author,
                genre = genre,
                description = description,
                coverColor = coverColor,
                targetWordCount = targetWordCount,
                dailyGoal = dailyGoal,
                status = status,
            )
        }
    }

    fun updateBook(book: Book) {
        viewModelScope.launch { updateBookUseCase(book) }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            deleteBookUseCase(book.id)
            lastDeleted = book
            _events.emit(Event.BookDeleted)
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            val book = lastDeleted
            if (book != null) {
                restoreBookUseCase(book)
                lastDeleted = null
            }
        }
    }

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    private fun streakDays(logs: List<com.quillora.novelwriter.domain.model.WritingLog>): Int {
        val dates = logs.map { it.date }.toSet()
        if (dates.isEmpty()) return 0
        var cursor = LocalDate.now()
        if (!dates.contains(cursor.toString())) {
            cursor = cursor.minusDays(1)
        }
        var streak = 0
        while (dates.contains(cursor.toString())) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
