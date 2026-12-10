/*
 * Copyright (C) 2023-2026 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.display

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import org.hlcyn.xiaomi.settings.R

class HbmTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTile(HbmUtils.isHbmEnabled(this))
    }

    override fun onClick() {
        super.onClick()
        val newState = !HbmUtils.isHbmEnabled(this)
        HbmUtils.setHbmEnabled(this, newState)
        updateTile(newState)
    }

    private fun updateTile(enabled: Boolean) {
        qsTile?.apply {
            state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = getString(R.string.hbm_title)
            updateTile()
        }
    }
}
