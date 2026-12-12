// File: app/src/main/java/com/quillora/novelwriter/ui/cover/CoverEditorViewModel.kt
// Tiny bridge so the cover editor can persist picked photos.

package com.quillora.novelwriter.ui.cover

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.quillora.novelwriter.domain.usecase.SaveAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CoverEditorViewModel @Inject constructor(
    private val saveAvatarUseCase: SaveAvatarUseCase,
) : ViewModel() {

    suspend fun saveCover(source: Uri): String = saveAvatarUseCase(source)
}
