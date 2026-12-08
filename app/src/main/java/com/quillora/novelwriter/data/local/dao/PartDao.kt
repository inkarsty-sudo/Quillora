// File: app/src/main/java/com/quillora/novelwriter/data/local/dao/PartDao.kt
// DAO for parts with transactional reorder.

package com.quillora.novelwriter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.quillora.novelwriter.data.local.entity.PartEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PartDao {

    @Query("SELECT * FROM parts WHERE bookId = :bookId ORDER BY orderIndex ASC")
    fun observeByBook(bookId: String): Flow<List<PartEntity>>

    @Query("SELECT * FROM parts WHERE bookId = :bookId ORDER BY orderIndex ASC")
    suspend fun getAllByBook(bookId: String): List<PartEntity>

    @Query("SELECT * FROM parts WHERE id = :id")
    suspend fun getById(id: String): PartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(part: PartEntity)

    @Update
    suspend fun update(part: PartEntity)

    @Query("DELETE FROM parts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE parts SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun updateOrder(id: String, orderIndex: Int)

    @Transaction
    suspend fun reorder(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id -> updateOrder(id, index) }
    }
}
