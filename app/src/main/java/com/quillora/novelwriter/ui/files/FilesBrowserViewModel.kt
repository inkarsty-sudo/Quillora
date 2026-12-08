// File: app/src/main/java/com/quillora/novelwriter/ui/files/FilesBrowserViewModel.kt
// Files & Backups state: per-category file lists, storage info, delete and share.

package com.quillora.novelwriter.ui.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.model.FileShareInfo
import com.quillora.novelwriter.domain.model.StorageInfo
import com.quillora.novelwriter.domain.usecase.DeleteFileUseCase
import com.quillora.novelwriter.domain.usecase.GetFileShareInfoUseCase
import com.quillora.novelwriter.domain.usecase.GetFilesUseCase
import com.quillora.novelwriter.domain.usecase.GetStorageInfoUseCase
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
class FilesBrowserViewModel @Inject constructor(
    private val getFilesUseCase: GetFilesUseCase,
    private val deleteFileUseCase: DeleteFileUseCase,
    private val getFileShareInfoUseCase: GetFileShareInfoUseCase,
    private val getStorageInfoUseCase: GetStorageInfoUseCase,
) : ViewModel() {

    data class CategoryFiles(
        val category: FileCategory,
        val files: List<FileEntry>,
    )

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val storage: StorageInfo,
            val categories: List<CategoryFiles>,
        ) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    sealed interface Event {
        data class ShareFile(val info: FileShareInfo) : Event
        data class OpenFile(val info: FileShareInfo) : Event
        data class Message(val messageRes: Int) : Event
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching {
                val storage = getStorageInfoUseCase()
                val categories = FileCategory.entries.map { category ->
                    CategoryFiles(category = category, files = getFilesUseCase(category))
                }
                _uiState.value = UiState.Success(storage = storage, categories = categories)
            }.onFailure {
                _uiState.value = UiState.Error(R.string.error_generic)
            }
        }
    }

    fun deleteFile(entry: FileEntry) {
        viewModelScope.launch {
            deleteFileUseCase(entry)
            _events.emit(Event.Message(R.string.files_deleted))
            refresh()
        }
    }

    fun shareFile(entry: FileEntry) {
        viewModelScope.launch {
            runCatching { getFileShareInfoUseCase(entry) }
                .onSuccess { info -> _events.emit(Event.ShareFile(info)) }
                .onFailure { _events.emit(Event.Message(R.string.files_share_failed)) }
        }
    }

    fun openFile(entry: FileEntry) {
        viewModelScope.launch {
            runCatching { getFileShareInfoUseCase(entry) }
                .onSuccess { info -> _events.emit(Event.OpenFile(info)) }
                .onFailure { _events.emit(Event.Message(R.string.files_open_failed)) }
        }
    }
}
