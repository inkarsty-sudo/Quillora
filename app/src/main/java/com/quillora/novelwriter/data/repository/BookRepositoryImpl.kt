// File: app/src/main/java/com/quillora/novelwriter/data/repository/BookRepositoryImpl.kt
// BookRepository backed by BookDao; Book deletion cascades at the database level.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.BookDao
import com.quillora.novelwriter.data.mapper.toDomain
import com.quillora.novelwriter.data.mapper.toEntity
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.repository.BookRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao,
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeBook(id: String): Flow<Book?> =
        bookDao.observeById(id).map { it?.toDomain() }

    override suspend fun getBook(id: String): Book? = withContext(Dispatchers.IO) {
        bookDao.getById(id)?.toDomain()
    }

    override suspend fun createBook(book: Book) {
        withContext(Dispatchers.IO) { bookDao.insert(book.toEntity()) }
    }

    override suspend fun updateBook(book: Book) {
        withContext(Dispatchers.IO) { bookDao.update(book.toEntity()) }
    }

    override suspend fun deleteBook(id: String) {
        withContext(Dispatchers.IO) { bookDao.deleteById(id) }
    }
}
