/*
 * Copyright (C) 2023-2025 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.touchsampling

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import org.hlcyn.xiaomi.settings.R

class TouchSamplingTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTile(TouchSamplingUtils.isEnabled(this))
    }

    override fun onClick() {
        super.onClick()
        val next = !TouchSamplingUtils.isEnabled(this)
        TouchSamplingUtils.setEnabled(this, next)
        updateTile(next)
    }

    private fun updateTile(enabled: Boolean) {
        qsTile?.apply {
            state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = getString(R.string.touch_sampling_title)
            updateTile()
        }
    }
}
