/*
 * Copyright (C) 2015 The CyanogenMod Project
 * Copyright (C) 2017-2024 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.doze

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.display.AmbientDisplayConfiguration
import android.os.PowerManager
import android.os.SystemClock
import android.os.UserHandle
import android.provider.Settings
import android.util.Log
import androidx.preference.PreferenceManager
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.utils.FileUtils

object DozeUtils {
    private const val TAG = "XiaomiDozeUtils"
    const val DOZE_INTENT = "com.android.systemui.doze.pulse"

    const val PREF_WAKE_ON_GESTURE = "doze_wake_on_gesture"
    const val PREF_AOD = "doze_aod"
    const val PREF_PICKUP = "doze_pickup"
    const val PREF_TILT = "doze_tilt"
    const val PREF_HAND_WAVE = "doze_hand_wave"
    const val PREF_POCKET = "doze_pocket"

    fun startService(context: Context) {
        context.startServiceAsUser(Intent(context, DozeService::class.java), UserHandle.CURRENT)
    }

    fun stopService(context: Context) {
        context.stopServiceAsUser(Intent(context, DozeService::class.java), UserHandle.CURRENT)
    }

    fun checkDozeService(context: Context) {
        if (sensorsEnabled(context) && (isDozeEnabled(context) || isWakeOnGestureEnabled(context))) {
            startService(context)
        } else {
            stopService(context)
        }
    }

    fun wakeOrLaunchDozePulse(context: Context) {
        if (isWakeOnGestureEnabled(context)) {
            val powerManager = context.getSystemService(PowerManager::class.java)
            powerManager?.wakeUp(
                SystemClock.uptimeMillis(),
                PowerManager.WAKE_REASON_GESTURE,
                TAG,
            )
            return
        }
        val dozeModeNode = context.getString(R.string.config_doze_mode_node)
        if (dozeModeNode.isNotBlank()) {
            FileUtils.writeLine(dozeModeNode, "1")
        }
        context.sendBroadcastAsUser(Intent(DOZE_INTENT), UserHandle(UserHandle.USER_CURRENT))
    }

    fun isDozeEnabled(context: Context): Boolean =
        Settings.Secure.getIntForUser(
            context.contentResolver,
            Settings.Secure.DOZE_ENABLED,
            1,
            UserHandle.USER_CURRENT,
        ) != 0

    fun setDozeEnabled(context: Context, enabled: Boolean): Boolean =
        Settings.Secure.putIntForUser(
            context.contentResolver,
            Settings.Secure.DOZE_ENABLED,
            if (enabled) 1 else 0,
            UserHandle.USER_CURRENT,
        )

    fun isAlwaysOnEnabled(context: Context): Boolean =
        AmbientDisplayConfiguration(context).alwaysOnEnabled(UserHandle.USER_CURRENT)

    fun isWakeOnGestureEnabled(context: Context): Boolean =
        isGestureEnabled(context, PREF_WAKE_ON_GESTURE)

    fun isGestureEnabled(context: Context, key: String): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        return prefs.getBoolean(key, false)
    }

    fun setGestureEnabled(context: Context, key: String, enabled: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
        prefs.edit().putBoolean(key, enabled).apply()
    }

    fun sensorsEnabled(context: Context): Boolean {
        val res = context.resources
        return (res.getBoolean(R.bool.config_doze_has_aod_sensor) && isGestureEnabled(context, PREF_AOD)) ||
            (res.getBoolean(R.bool.config_doze_has_pickup_sensor) && isGestureEnabled(context, PREF_PICKUP)) ||
            (res.getBoolean(R.bool.config_doze_has_tilt_sensor) && isGestureEnabled(context, PREF_TILT)) ||
            (res.getBoolean(R.bool.config_doze_has_proximity_sensor) &&
                (isGestureEnabled(context, PREF_HAND_WAVE) || isGestureEnabled(context, PREF_POCKET)))
    }

    fun getSensor(sensorManager: SensorManager?, type: String): Sensor? {
        if (sensorManager == null || type.isBlank()) return null
        return sensorManager.getSensorList(Sensor.TYPE_ALL).firstOrNull {
            it.stringType == type
        }
    }

    fun getPickupSensor(context: Context, sensorManager: SensorManager?): Sensor? {
        if (sensorManager == null) return null
        val customType = context.getString(R.string.config_doze_pickup_sensor_type)
        val sensor = getSensor(sensorManager, customType)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_PICK_UP_GESTURE)
        if (sensor == null) {
            Log.w(TAG, "No pickup sensor found for type=$customType")
        }
        return sensor
    }
}
