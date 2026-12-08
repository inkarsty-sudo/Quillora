// File: app/src/main/java/com/quillora/novelwriter/data/local/dao/SceneDao.kt
// DAO for scenes: content edits, word-count sums for statistics, transactional reorder.

package com.quillora.novelwriter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.quillora.novelwriter.data.local.entity.SceneEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SceneDao {

    @Query("SELECT * FROM scenes WHERE chapterId = :chapterId ORDER BY orderIndex ASC")
    fun observeByChapter(chapterId: String): Flow<List<SceneEntity>>

    @Query(
        "SELECT s.* FROM scenes s INNER JOIN chapters c ON s.chapterId = c.id " +
            "WHERE c.bookId = :bookId ORDER BY c.orderIndex ASC, s.orderIndex ASC"
    )
    fun observeByBook(bookId: String): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes WHERE id = :id")
    fun observeById(id: String): Flow<SceneEntity?>

    @Query("SELECT * FROM scenes WHERE chapterId = :chapterId ORDER BY orderIndex ASC")
    suspend fun getAllByChapter(chapterId: String): List<SceneEntity>

    @Query("SELECT * FROM scenes WHERE id = :id")
    suspend fun getById(id: String): SceneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scene: SceneEntity)

    @Update
    suspend fun update(scene: SceneEntity)

    @Query("DELETE FROM scenes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE scenes SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun updateOrder(id: String, orderIndex: Int)

    @Transaction
    suspend fun reorder(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id -> updateOrder(id, index) }
    }

    @Query("SELECT COALESCE(SUM(wordCount), 0) FROM scenes")
    fun observeTotalWordCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(wordCount), 0) FROM scenes WHERE chapterId = :chapterId")
    fun observeChapterWordCount(chapterId: String): Flow<Int>

    @Query(
        "SELECT COALESCE(SUM(s.wordCount), 0) FROM scenes s " +
            "INNER JOIN chapters c ON s.chapterId = c.id WHERE c.bookId = :bookId"
    )
    fun observeBookWordCount(bookId: String): Flow<Int>
}
