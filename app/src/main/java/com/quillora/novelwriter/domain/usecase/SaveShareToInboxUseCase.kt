// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/SaveShareToInboxUseCase.kt
// Saves shared text and image URIs into the inbox; returns how many items were stored.

package com.quillora.novelwriter.domain.usecase

import android.net.Uri
import com.quillora.novelwriter.domain.repository.InboxRepository
import javax.inject.Inject

class SaveShareToInboxUseCase @Inject constructor(
    private val inboxRepository: InboxRepository,
) {
    suspend operator fun invoke(text: String?, uris: List<Uri>): Result<Int> {
        var savedCount = 0
        var firstFailure: Throwable? = null

        if (!text.isNullOrBlank()) {
            inboxRepository.saveText(text)
                .onSuccess { savedCount += 1 }
                .onFailure { failure -> if (firstFailure == null) firstFailure = failure }
        }

        uris.forEach { uri ->
            inboxRepository.saveStream(uri)
                .onSuccess { savedCount += 1 }
                .onFailure { failure -> if (firstFailure == null) firstFailure = failure }
        }

        val failure = firstFailure
        return if (failure != null && savedCount == 0) {
            Result.failure(failure)
        } else {
            Result.success(savedCount)
        }
    }
}
