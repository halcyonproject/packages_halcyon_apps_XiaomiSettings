/*
 * Copyright (C) 2023-2025 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.light

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.preference.PreferenceManager

class LightNotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            createDeviceProtectedStorageContext(),
        )
        if (!prefs.getBoolean(LedManager.PREF_LIGHT_ENABLED, false)) return
        val brightness = prefs.getInt(LedManager.PREF_LIGHT_BRIGHTNESS, 128)
        LedManager.setLedColor(this, "FFFFFF", brightness)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (activeNotifications.isNullOrEmpty()) {
            LedManager.turnOff(this)
        }
    }
}
