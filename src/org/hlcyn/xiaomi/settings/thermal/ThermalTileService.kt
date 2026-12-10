/*
 * Copyright (C) 2023-2024 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.thermal

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.preference.PreferenceManager
import org.hlcyn.xiaomi.settings.R

class ThermalTileService : TileService() {
    private val profiles = listOf(
        ThermalUtils.STATE_DEFAULT to R.string.thermal_default,
        ThermalUtils.STATE_BENCHMARK to R.string.thermal_benchmark,
        ThermalUtils.STATE_GAMING to R.string.thermal_gaming,
        ThermalUtils.STATE_VIDEO to R.string.thermal_video,
    )

    override fun onStartListening() {
        super.onStartListening()
        updateTile(getCurrentProfile())
    }

    override fun onClick() {
        super.onClick()
        val current = getCurrentProfile()
        val idx = profiles.indexOfFirst { it.first == current }
        val next = profiles[(idx + 1) % profiles.size].first
        PreferenceManager.getDefaultSharedPreferences(createDeviceProtectedStorageContext())
            .edit()
            .putInt(ThermalUtils.PREF_GLOBAL_PROFILE, next)
            .apply()
        ThermalUtils.applyProfile(this, next)
        updateTile(next)
    }

    private fun getCurrentProfile(): Int {
        val prefs = PreferenceManager.getDefaultSharedPreferences(createDeviceProtectedStorageContext())
        return prefs.getInt(ThermalUtils.PREF_GLOBAL_PROFILE, ThermalUtils.STATE_DEFAULT)
    }

    private fun updateTile(profile: Int) {
        val labelRes = profiles.find { it.first == profile }?.second ?: R.string.thermal_default
        qsTile?.apply {
            state = if (profile == ThermalUtils.STATE_DEFAULT) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
            label = getString(R.string.thermal_title)
            subtitle = getString(labelRes)
            updateTile()
        }
    }
}
