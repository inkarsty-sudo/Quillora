// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/CommentUseCases.kt
// Use cases for inline scene comments.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.SceneComment
import com.quillora.novelwriter.domain.repository.CommentRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObserveSceneCommentsUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
) {
    operator fun invoke(sceneId: String): Flow<List<SceneComment>> =
        commentRepository.observeComments(sceneId)
}

class AddSceneCommentUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
) {
    suspend operator fun invoke(sceneId: String, anchorText: String, text: String) {
        commentRepository.addComment(
            SceneComment(
                id = UUID.randomUUID().toString(),
                sceneId = sceneId,
                anchorText = anchorText,
                text = text,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}

class DeleteSceneCommentUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
) {
    suspend operator fun invoke(id: String) = commentRepository.deleteComment(id)
}
