/*
 * Copyright (C) 2023-2026 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.display

import android.content.Context
import android.content.Intent
import android.os.UserHandle
import android.provider.Settings
import android.util.Log
import androidx.preference.PreferenceManager
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.utils.FileUtils

object HbmUtils {
    private const val TAG = "XiaomiHbmUtils"
    const val PREF_HBM = "hbm"
    const val PREF_AUTO_HBM = "auto_hbm"
    const val PREF_AUTO_HBM_THRESHOLD = "auto_hbm_threshold"

    fun isHbmEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getBoolean(PREF_HBM, false)
    }

    fun setHbmEnabled(context: Context, enabled: Boolean) {
        val node = context.getString(R.string.config_hbm_node)
        val value = if (enabled) {
            context.getString(R.string.config_hbm_enable_value)
        } else {
            context.getString(R.string.config_hbm_disable_value)
        }
        val ok = FileUtils.writeLine(node, value)
        if (!ok) {
            Log.e(TAG, "Failed to write HBM state ($value) to $node")
        }
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putBoolean(PREF_HBM, enabled).apply()
    }

    fun isAutoHbmEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getBoolean(PREF_AUTO_HBM, false)
    }

    fun setAutoHbmEnabled(context: Context, enabled: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putBoolean(PREF_AUTO_HBM, enabled).apply()
        val intent = Intent(context, AutoHbmService::class.java)
        if (enabled) {
            context.startServiceAsUser(intent, UserHandle.CURRENT)
        } else {
            context.stopServiceAsUser(intent, UserHandle.CURRENT)
        }
    }

    fun getAutoHbmThreshold(context: Context): Int {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        val defaultThreshold = context.resources.getInteger(R.integer.config_hbm_auto_lux_threshold)
        return prefs.getInt(PREF_AUTO_HBM_THRESHOLD, defaultThreshold)
    }

    fun setAutoHbmThreshold(context: Context, threshold: Int) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putInt(PREF_AUTO_HBM_THRESHOLD, threshold).apply()
    }

    fun isAutoBrightnessEnabled(context: Context): Boolean {
        return Settings.System.getIntForUser(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            UserHandle.USER_CURRENT,
        ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
    }
}
