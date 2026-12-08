// File: app/src/main/java/com/quillora/novelwriter/domain/repository/BookRepository.kt
// Contract for book CRUD; deleting a book cascades all of its content.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeBooks(): Flow<List<Book>>
    fun observeBook(id: String): Flow<Book?>
    suspend fun getBook(id: String): Book?
    suspend fun createBook(book: Book)
    suspend fun updateBook(book: Book)
    suspend fun deleteBook(id: String)
}
