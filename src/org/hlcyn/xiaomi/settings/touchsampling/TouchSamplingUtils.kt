/*
 * Copyright (C) 2023-2025 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.touchsampling

import android.content.Context
import android.os.ServiceManager
import android.util.Log
import androidx.preference.PreferenceManager
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.utils.FileUtils
import vendor.xiaomi.hw.touchfeature.ITouchFeature

object TouchSamplingUtils {
    private const val TAG = "XiaomiTouchSamplingUtils"
    const val PREF_TOUCH_SAMPLING = "touch_sampling_enabled"
    private const val TOUCH_GAME_MODE = 0

    private fun isHalBackend(context: Context): Boolean =
        context.getString(R.string.config_touch_sampling_backend) == "hal"

    fun isEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getBoolean(PREF_TOUCH_SAMPLING, false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putBoolean(PREF_TOUCH_SAMPLING, enabled).apply()

        if (isHalBackend(context)) {
            applyHalMode(enabled)
        } else {
            val node = context.getString(R.string.config_touch_sampling_node)
            FileUtils.writeLine(node, if (enabled) "1" else "0")
        }
    }

    private fun applyHalMode(enabled: Boolean) {
        try {
            val fqName = "${ITouchFeature.DESCRIPTOR}/default"
            val binder = ServiceManager.waitForService(fqName)
            val service = ITouchFeature.Stub.asInterface(binder)
            service?.setTouchMode(0, TOUCH_GAME_MODE, if (enabled) 1 else 0)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set touch mode via ITouchFeature", e)
        }
    }
}
