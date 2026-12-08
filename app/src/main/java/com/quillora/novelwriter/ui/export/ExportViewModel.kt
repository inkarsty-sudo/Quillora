// File: app/src/main/java/com/quillora/novelwriter/ui/export/ExportViewModel.kt
// Export & Backup state: format selection, export runs, and the backup archive list.

package com.quillora.novelwriter.ui.export

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.ExportRoute
import com.quillora.novelwriter.domain.model.ExportFormat
import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.model.FileShareInfo
import com.quillora.novelwriter.domain.usecase.CreateBackupUseCase
import com.quillora.novelwriter.domain.usecase.DeleteFileUseCase
import com.quillora.novelwriter.domain.usecase.ExportBookUseCase
import com.quillora.novelwriter.domain.usecase.GetFilesUseCase
import com.quillora.novelwriter.domain.usecase.GetFileShareInfoUseCase
import com.quillora.novelwriter.domain.usecase.RestoreBackupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val exportBookUseCase: ExportBookUseCase,
    private val createBackupUseCase: CreateBackupUseCase,
    private val restoreBackupUseCase: RestoreBackupUseCase,
    private val getFilesUseCase: GetFilesUseCase,
    private val deleteFileUseCase: DeleteFileUseCase,
    private val getFileShareInfoUseCase: GetFileShareInfoUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<ExportRoute>().bookId

    sealed interface Event {
        data class ShareFile(val shareInfo: FileShareInfo) : Event
        data class Message(val messageRes: Int) : Event
        data object RestoreDone : Event
    }

    private val _format = MutableStateFlow(ExportFormat.TXT)
    val format: StateFlow<ExportFormat> = _format.asStateFlow()

    private val _backups = MutableStateFlow<List<FileEntry>>(emptyList())
    val backups: StateFlow<List<FileEntry>> = _backups.asStateFlow()

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    init {
        refreshBackups()
    }

    fun setFormat(format: ExportFormat) {
        _format.value = format
    }

    fun export() {
        viewModelScope.launch {
            val entry = exportBookUseCase(bookId, _format.value)
            if (entry == null) {
                _events.emit(Event.Message(R.string.export_failed))
                return@launch
            }
            val shareInfo = getFileShareInfoUseCase(entry)
            _events.emit(Event.Message(R.string.export_success))
            _events.emit(Event.ShareFile(shareInfo))
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            runCatching { createBackupUseCase() }
                .onSuccess {
                    refreshBackups()
                    _events.emit(Event.Message(R.string.backup_created))
                }
                .onFailure { _events.emit(Event.Message(R.string.backup_failed)) }
        }
    }

    fun restoreBackup(entry: FileEntry) {
        viewModelScope.launch {
            val success = restoreBackupUseCase(entry)
            if (success) {
                _events.emit(Event.RestoreDone)
            } else {
                _events.emit(Event.Message(R.string.backup_restore_failed))
            }
        }
    }

    fun deleteBackup(entry: FileEntry) {
        viewModelScope.launch {
            deleteFileUseCase(entry)
            refreshBackups()
        }
    }

    private fun refreshBackups() {
        viewModelScope.launch {
            _backups.value = getFilesUseCase(FileCategory.BACKUPS)
        }
    }
}
