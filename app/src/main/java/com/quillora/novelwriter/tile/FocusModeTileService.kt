// File: app/src/main/java/com/quillora/novelwriter/tile/FocusModeTileService.kt
// Quick Settings tile that toggles the focus-mode flag with live tile state.

package com.quillora.novelwriter.tile

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.datastore.preferences.core.edit
import com.quillora.novelwriter.R
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FocusModeTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        serviceScope.launch {
            val enabled = readFocusMode()
            refreshTile(enabled)
        }
    }

    override fun onClick() {
        super.onClick()
        unlockAndRun {
            serviceScope.launch {
                val enabled = !readFocusMode()
                writeFocusMode(enabled)
                refreshTile(enabled)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private suspend fun readFocusMode(): Boolean =
        userDataStore.data.first()[UserPreferenceKeys.FOCUS_MODE_ENABLED] ?: false

    private suspend fun writeFocusMode(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.FOCUS_MODE_ENABLED] = enabled
            }
        }
    }

    private fun refreshTile(enabled: Boolean) {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_focus_label)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(
                if (enabled) R.string.tile_focus_subtitle_on else R.string.tile_focus_subtitle_off
            )
        }
        tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
