// File: app/src/main/java/com/quillora/novelwriter/data/local/dao/ResearchItemDao.kt
// DAO for research vault items.

package com.quillora.novelwriter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.quillora.novelwriter.data.local.entity.ResearchItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchItemDao {

    @Query("SELECT * FROM research_items WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun observeByBook(bookId: String): Flow<List<ResearchItemEntity>>

    @Query("SELECT * FROM research_items WHERE sceneId = :sceneId ORDER BY createdAt DESC")
    fun observeByScene(sceneId: String): Flow<List<ResearchItemEntity>>

    @Query("SELECT * FROM research_items WHERE id = :id")
    suspend fun getById(id: String): ResearchItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ResearchItemEntity)

    @Update
    suspend fun update(item: ResearchItemEntity)

    @Query("DELETE FROM research_items WHERE id = :id")
    suspend fun deleteById(id: String)
}
