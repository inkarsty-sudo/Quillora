// File: app/src/main/java/com/quillora/novelwriter/tile/SprintTileService.kt
// Quick Settings tile that starts a 25-minute writing sprint.

package com.quillora.novelwriter.tile

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.notifications.NotificationHelper
import com.quillora.novelwriter.data.work.SprintTimerWorker

class SprintTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        unlockAndRun {
            SprintTimerWorker.enqueue(this, SPRINT_MINUTES)
            NotificationHelper.showSprintStarted(this, SPRINT_MINUTES)
            refreshTile()
        }
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_sprint_label)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(R.string.tile_sprint_subtitle)
        }
        tile.state = Tile.STATE_INACTIVE
        tile.updateTile()
    }

    private companion object {
        const val SPRINT_MINUTES = 25L
    }
}
