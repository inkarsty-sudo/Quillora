// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/FilesUseCases.kt
// Use cases for the Files & Backups browser.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.model.FileShareInfo
import com.quillora.novelwriter.domain.model.StorageInfo
import com.quillora.novelwriter.domain.repository.FilesRepository
import javax.inject.Inject

class GetFilesUseCase @Inject constructor(
    private val filesRepository: FilesRepository,
) {
    suspend operator fun invoke(category: FileCategory): List<FileEntry> =
        filesRepository.listFiles(category)
}

class DeleteFileUseCase @Inject constructor(
    private val filesRepository: FilesRepository,
) {
    suspend operator fun invoke(entry: FileEntry): Boolean = filesRepository.deleteFile(entry)
}

class GetFileShareInfoUseCase @Inject constructor(
    private val filesRepository: FilesRepository,
) {
    suspend operator fun invoke(entry: FileEntry): FileShareInfo = filesRepository.getShareInfo(entry)
}

class GetStorageInfoUseCase @Inject constructor(
    private val filesRepository: FilesRepository,
) {
    suspend operator fun invoke(): StorageInfo = filesRepository.getStorageInfo()
}

class SaveAvatarUseCase @Inject constructor(
    private val filesRepository: FilesRepository,
) {
    suspend operator fun invoke(sourceUri: android.net.Uri): String = filesRepository.saveAvatar(sourceUri)
}
