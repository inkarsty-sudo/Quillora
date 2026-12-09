// File: app/src/main/java/com/quillora/novelwriter/data/repository/CommentRepositoryImpl.kt
// CommentRepository backed by the scene comment DAO.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.SceneCommentDao
import com.quillora.novelwriter.data.local.entity.SceneCommentEntity
import com.quillora.novelwriter.domain.model.SceneComment
import com.quillora.novelwriter.domain.repository.CommentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentRepositoryImpl @Inject constructor(
    private val sceneCommentDao: SceneCommentDao,
) : CommentRepository {

    override fun observeComments(sceneId: String): Flow<List<SceneComment>> =
        sceneCommentDao.observeForScene(sceneId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun addComment(comment: SceneComment) {
        sceneCommentDao.insert(comment.toEntity())
    }

    override suspend fun deleteComment(id: String) {
        sceneCommentDao.deleteById(id)
    }

    private fun SceneCommentEntity.toDomain(): SceneComment = SceneComment(
        id = id,
        sceneId = sceneId,
        anchorText = anchorText,
        text = text,
        createdAt = createdAt,
    )

    private fun SceneComment.toEntity(): SceneCommentEntity = SceneCommentEntity(
        id = id,
        sceneId = sceneId,
        anchorText = anchorText,
        text = text,
        createdAt = createdAt,
    )
}
