// File: app/src/main/java/com/quillora/novelwriter/data/local/dao/WritingLogDao.kt
// DAO for writing session logs (streaks and statistics).

package com.quillora.novelwriter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.quillora.novelwriter.data.local.entity.WritingLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WritingLogDao {

    @Query("SELECT * FROM writing_logs ORDER BY date ASC")
    fun observeAll(): Flow<List<WritingLogEntity>>

    @Query("SELECT * FROM writing_logs WHERE date = :date ORDER BY id ASC")
    fun observeByDate(date: String): Flow<List<WritingLogEntity>>

    @Query("SELECT COALESCE(SUM(wordCount), 0) FROM writing_logs WHERE date BETWEEN :startDate AND :endDate")
    fun observeWordSumBetween(startDate: String, endDate: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WritingLogEntity)
}
