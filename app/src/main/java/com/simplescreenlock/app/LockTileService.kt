package com.simplescreenlock.app

import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

/**
 * Quick Settings tile "Lock Screen".
 * One tap turns the screen off. The tile can be turned off in Settings.
 */
class LockTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    /** Draws the tile: active when enabled, unavailable when the toggle is off. */
    private fun updateTile() {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_label)
        tile.icon = Icon.createWithResource(this, R.drawable.ic_lock)
        tile.state = if (Prefs.showTile(this)) Tile.STATE_ACTIVE else Tile.STATE_UNAVAILABLE
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()

        if (!Prefs.showTile(this)) {
            updateTile()
            return
        }

        val locked = ScreenLocker.lock(this)
        if (!locked) {
            Toast.makeText(this, R.string.msg_android_9_needed, Toast.LENGTH_LONG).show()
        }
    }
}
