/*
 * Copyright (C) 2020-2024 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.thermal

import android.content.Context
import android.content.Intent
import android.os.UserHandle
import androidx.preference.PreferenceManager
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.utils.FileUtils

object ThermalUtils {
    private const val PREF_THERMAL_PREFIX = "thermal_profile_"
    const val PREF_GLOBAL_PROFILE = "thermal_global_profile"

    const val STATE_DEFAULT = 0
    const val STATE_BENCHMARK = 10
    const val STATE_BROWSER = 11
    const val STATE_CAMERA = 12
    const val STATE_DIALER = 8
    const val STATE_GAMING = 9
    const val STATE_NAVIGATION = 19
    const val STATE_STREAMING = 14
    const val STATE_VIDEO = 21

    fun startService(context: Context) {
        context.startServiceAsUser(
            Intent(context, ThermalService::class.java),
            UserHandle.CURRENT,
        )
    }

    fun getAppProfile(context: Context, packageName: String): Int {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getInt(PREF_THERMAL_PREFIX + packageName, STATE_DEFAULT)
    }

    fun setAppProfile(context: Context, packageName: String, profile: Int) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putInt(PREF_THERMAL_PREFIX + packageName, profile).apply()
    }

    fun applyProfile(context: Context, profile: Int) {
        val node = context.getString(R.string.config_thermal_sconfig_node)
        FileUtils.writeLine(node, profile.toString())
    }

    fun resetProfile(context: Context) {
        applyProfile(context, STATE_DEFAULT)
    }
}
