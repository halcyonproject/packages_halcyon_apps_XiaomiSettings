/*
 * Copyright (C) 2019 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.popupcamera

import android.content.Context
import android.content.Intent
import android.os.UserHandle
import androidx.preference.PreferenceManager

object PopupCameraUtils {
    const val PREF_POPUP_LED = "popup_led"
    const val PREF_POPUP_SOUND = "popup_sound"

    fun startService(context: Context) {
        context.startServiceAsUser(
            Intent(context, PopupCameraService::class.java),
            UserHandle.CURRENT,
        )
    }

    fun isLedEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getBoolean(PREF_POPUP_LED, true)
    }

    fun setLedEnabled(context: Context, enabled: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putBoolean(PREF_POPUP_LED, enabled).apply()
    }

    fun isSoundEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getBoolean(PREF_POPUP_SOUND, true)
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putBoolean(PREF_POPUP_SOUND, enabled).apply()
    }
}
