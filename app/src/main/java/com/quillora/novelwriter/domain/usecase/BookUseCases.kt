// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/BookUseCases.kt
// Book lifecycle use cases: observe, create (UUID + timestamps), update, delete.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.core.theme.BookCoverColors
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.BookStatus
import com.quillora.novelwriter.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObserveBooksUseCase @Inject constructor(
    private val bookRepository: BookRepository,
) {
    operator fun invoke(): Flow<List<Book>> = bookRepository.observeBooks()
}

class ObserveBookUseCase @Inject constructor(
    private val bookRepository: BookRepository,
) {
    operator fun invoke(id: String): Flow<Book?> = bookRepository.observeBook(id)
}

class CreateBookUseCase @Inject constructor(
    private val bookRepository: BookRepository,
) {
    suspend operator fun invoke(
        title: String,
        author: String,
        genre: String = "",
        description: String = "",
        coverColor: Int = BookCoverColors.Amber,
        coverImage: String? = null,
        coverPattern: Int = -1,
        targetWordCount: Int = 0,
        dailyGoal: Int = 500,
        status: BookStatus = BookStatus.PLANNING,
    ): Book {
        val now = System.currentTimeMillis()
        val book = Book(
            id = UUID.randomUUID().toString(),
            title = title,
            author = author,
            genre = genre,
            description = description,
            coverColor = coverColor,
            coverImage = coverImage,
            coverPattern = coverPattern,
            targetWordCount = targetWordCount,
            dailyGoal = dailyGoal,
            status = status,
            createdAt = now,
            updatedAt = now,
        )
        bookRepository.createBook(book)
        return book
    }
}

class UpdateBookUseCase @Inject constructor(
    private val bookRepository: BookRepository,
) {
    suspend operator fun invoke(book: Book) {
        bookRepository.updateBook(book.copy(updatedAt = System.currentTimeMillis()))
    }
}

class DeleteBookUseCase @Inject constructor(
    private val bookRepository: BookRepository,
) {
    suspend operator fun invoke(id: String) = bookRepository.deleteBook(id)
}

class RestoreBookUseCase @Inject constructor(
    private val bookRepository: BookRepository,
) {
    suspend operator fun invoke(book: Book) = bookRepository.createBook(book)
}
