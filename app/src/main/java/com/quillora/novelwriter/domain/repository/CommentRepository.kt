// File: app/src/main/java/com/quillora/novelwriter/domain/repository/CommentRepository.kt
// Contract for inline scene comments anchored by quoted text.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.SceneComment
import kotlinx.coroutines.flow.Flow

interface CommentRepository {
    fun observeComments(sceneId: String): Flow<List<SceneComment>>
    suspend fun addComment(comment: SceneComment)
    suspend fun deleteComment(id: String)
}
