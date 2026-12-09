// File: app/src/test/java/com/quillora/novelwriter/domain/usecase/BookUseCasesTest.kt
// In-memory repository tests for the book lifecycle use cases.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.BookStatus
import com.quillora.novelwriter.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BookUseCasesTest {

    private class FakeBookRepository : BookRepository {
        val store = MutableStateFlow<Map<String, Book>>(emptyMap())

        override fun observeBooks(): Flow<List<Book>> = store.map { it.values.toList() }
        override fun observeBook(id: String): Flow<Book?> = store.map { it[id] }
        override suspend fun getBook(id: String): Book? = store.value[id]
        override suspend fun createBook(book: Book) {
            store.value = store.value + (book.id to book)
        }
        override suspend fun updateBook(book: Book) {
            store.value = store.value + (book.id to book)
        }
        override suspend fun deleteBook(id: String) {
            store.value = store.value - id
        }
    }

    @Test
    fun `create book assigns uuid and timestamps`() {
        runBlocking {
        val repository = FakeBookRepository()
        val createBook = CreateBookUseCase(repository)

        val book = createBook(
            title = "The Amber Quill",
            author = "Ada Wren",
            genre = "Fantasy",
            description = "A story",
            coverColor = 0xC19A5B.toInt(),
            targetWordCount = 80000,
            dailyGoal = 500,
        )

        assertTrue(book.id.isNotBlank())
        assertNotEquals(0L, book.createdAt)
        assertEquals(book.createdAt, book.updatedAt)
        assertEquals(BookStatus.PLANNING, book.status)
        assertNotNull(repository.getBook(book.id))
    
        }
    }

    @Test
    fun `update book touches updatedAt and persists`() {
        runBlocking {
        val repository = FakeBookRepository()
        val createBook = CreateBookUseCase(repository)
        val updateBook = UpdateBookUseCase(repository)

        val book = createBook(title = "Draft", author = "Ada")
        val updated = book.copy(title = "Final title")
        updateBook(updated)

        val stored = repository.getBook(book.id)
        assertNotNull(stored)
        assertEquals("Final title", stored.title)
        assertTrue(stored.updatedAt >= book.updatedAt)
    
        }
    }

    @Test
    fun `delete book removes it`() {
        runBlocking {
        val repository = FakeBookRepository()
        val createBook = CreateBookUseCase(repository)
        val deleteBook = DeleteBookUseCase(repository)

        val book = createBook(title = "Gone", author = "Ada")
        deleteBook(book.id)

        assertNull(repository.getBook(book.id))
    
        }
    }
}
