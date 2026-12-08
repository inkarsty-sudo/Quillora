// File: app/src/main/java/com/quillora/novelwriter/data/local/dao/SceneCommentDao.kt
// DAO for inline scene comments.

package com.quillora.novelwriter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.quillora.novelwriter.data.local.entity.SceneCommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SceneCommentDao {
    @Query("SELECT * FROM scene_comments WHERE sceneId = :sceneId ORDER BY createdAt ASC")
    fun observeForScene(sceneId: String): Flow<List<SceneCommentEntity>>

    @Insert
    suspend fun insert(comment: SceneCommentEntity)

    @Delete
    suspend fun delete(comment: SceneCommentEntity)

    @Query("DELETE FROM scene_comments WHERE id = :id")
    suspend fun deleteById(id: String)
}
