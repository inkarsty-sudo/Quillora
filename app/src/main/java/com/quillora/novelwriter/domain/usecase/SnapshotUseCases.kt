// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/SnapshotUseCases.kt
// Snapshot use cases: capture scene versions and restore them into the editor.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.core.utils.WordCounter
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.Snapshot
import com.quillora.novelwriter.domain.repository.OutlineRepository
import com.quillora.novelwriter.domain.repository.SnapshotRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObserveSnapshotsUseCase @Inject constructor(
    private val snapshotRepository: SnapshotRepository,
) {
    operator fun invoke(sceneId: String): Flow<List<Snapshot>> = snapshotRepository.observeSnapshots(sceneId)
}

class CreateSnapshotUseCase @Inject constructor(
    private val snapshotRepository: SnapshotRepository,
) {
    suspend operator fun invoke(sceneId: String, title: String, content: String): Snapshot {
        val snapshot = Snapshot(
            id = UUID.randomUUID().toString(),
            sceneId = sceneId,
            title = title,
            content = content,
            createdAt = System.currentTimeMillis(),
        )
        snapshotRepository.createSnapshot(snapshot)
        return snapshot
    }
}

class RestoreSnapshotUseCase @Inject constructor(
    private val snapshotRepository: SnapshotRepository,
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(snapshotId: String): Scene? {
        val snapshot = snapshotRepository.getSnapshot(snapshotId) ?: return null
        val scene = outlineRepository.getScene(snapshot.sceneId) ?: return null
        val restored = scene.copy(
            content = snapshot.content,
            wordCount = WordCounter.countWords(snapshot.content),
            updatedAt = System.currentTimeMillis(),
        )
        outlineRepository.updateScene(restored)
        return restored
    }
}

class DeleteSnapshotUseCase @Inject constructor(
    private val snapshotRepository: SnapshotRepository,
) {
    suspend operator fun invoke(id: String) = snapshotRepository.deleteSnapshot(id)
}
