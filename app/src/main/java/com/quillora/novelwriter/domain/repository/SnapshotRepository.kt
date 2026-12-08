// File: app/src/main/java/com/quillora/novelwriter/domain/repository/SnapshotRepository.kt
// Contract for scene snapshot history.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.Snapshot
import kotlinx.coroutines.flow.Flow

interface SnapshotRepository {
    fun observeSnapshots(sceneId: String): Flow<List<Snapshot>>
    suspend fun getSnapshot(id: String): Snapshot?
    suspend fun createSnapshot(snapshot: Snapshot)
    suspend fun deleteSnapshot(id: String)
}
