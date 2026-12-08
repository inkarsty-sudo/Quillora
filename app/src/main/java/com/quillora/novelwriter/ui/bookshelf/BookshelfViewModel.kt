// File: app/src/main/java/com/quillora/novelwriter/ui/bookshelf/BookshelfViewModel.kt
// Bookshelf state: debounced search over the live book list, create/edit/delete with undo.

package com.quillora.novelwriter.ui.bookshelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.BookStatus
import com.quillora.novelwriter.domain.usecase.CreateBookUseCase
import com.quillora.novelwriter.domain.usecase.DeleteBookUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBooksUseCase
import com.quillora.novelwriter.domain.usecase.RestoreBookUseCase
import com.quillora.novelwriter.domain.usecase.UpdateBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookshelfViewModel @Inject constructor(
    observeBooksUseCase: ObserveBooksUseCase,
    private val createBookUseCase: CreateBookUseCase,
    private val updateBookUseCase: UpdateBookUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
    private val restoreBookUseCase: RestoreBookUseCase,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val books: List<Book>, val query: String) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    sealed interface Event {
        data object BookDeleted : Event
    }

    private val rawQuery = MutableStateFlow("")
    private val debouncedQuery = MutableStateFlow("")
    private var lastDeleted: Book? = null

    val uiState: StateFlow<UiState> =
        combine(observeBooksUseCase(), debouncedQuery) { books, query ->
            val filtered = if (query.isBlank()) {
                books
            } else {
                books.filter { book ->
                    book.title.contains(query, ignoreCase = true) ||
                        book.author.contains(query, ignoreCase = true) ||
                        book.genre.contains(query, ignoreCase = true)
                }
            }
            UiState.Success(books = filtered, query = query) as UiState
        }
            .catch { emit(UiState.Error(R.string.error_generic)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading,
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

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
