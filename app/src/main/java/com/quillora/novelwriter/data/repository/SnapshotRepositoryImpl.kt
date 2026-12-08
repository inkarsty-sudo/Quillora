// File: app/src/main/java/com/quillora/novelwriter/data/repository/SnapshotRepositoryImpl.kt
// SnapshotRepository backed by SnapshotDao.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.SnapshotDao
import com.quillora.novelwriter.data.mapper.toDomain
import com.quillora.novelwriter.data.mapper.toEntity
import com.quillora.novelwriter.domain.model.Snapshot
import com.quillora.novelwriter.domain.repository.SnapshotRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SnapshotRepositoryImpl @Inject constructor(
    private val snapshotDao: SnapshotDao,
) : SnapshotRepository {

    override fun observeSnapshots(sceneId: String): Flow<List<Snapshot>> =
        snapshotDao.observeByScene(sceneId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getSnapshot(id: String): Snapshot? = withContext(Dispatchers.IO) {
        snapshotDao.getById(id)?.toDomain()
    }

    override suspend fun createSnapshot(snapshot: Snapshot) {
        withContext(Dispatchers.IO) { snapshotDao.insert(snapshot.toEntity()) }
    }

    override suspend fun deleteSnapshot(id: String) {
        withContext(Dispatchers.IO) { snapshotDao.deleteById(id) }
    }
}
