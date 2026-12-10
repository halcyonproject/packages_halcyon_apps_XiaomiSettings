/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.preference.PreferenceManager
import org.hlcyn.xiaomi.settings.battery.BatteryUtils
import org.hlcyn.xiaomi.settings.battery.ChargingLimiterActivity
import org.hlcyn.xiaomi.settings.battery.ChargingLimiterService
import org.hlcyn.xiaomi.settings.dirac.DiracActivity
import org.hlcyn.xiaomi.settings.dirac.DiracUtils
import org.hlcyn.xiaomi.settings.display.AutoHbmService
import org.hlcyn.xiaomi.settings.display.ColorService
import org.hlcyn.xiaomi.settings.display.HbmActivity
import org.hlcyn.xiaomi.settings.display.HbmTileService
import org.hlcyn.xiaomi.settings.display.HbmUtils
import org.hlcyn.xiaomi.settings.doze.DozeService
import org.hlcyn.xiaomi.settings.doze.DozeSettingsActivity
import org.hlcyn.xiaomi.settings.doze.DozeUtils
import org.hlcyn.xiaomi.settings.light.LightNotificationService
import org.hlcyn.xiaomi.settings.light.LightSettingsActivity
import org.hlcyn.xiaomi.settings.popupcamera.PopupCameraService
import org.hlcyn.xiaomi.settings.popupcamera.PopupCameraSettingsActivity
import org.hlcyn.xiaomi.settings.popupcamera.PopupCameraUtils
import org.hlcyn.xiaomi.settings.speaker.ClearSpeakerActivity
import org.hlcyn.xiaomi.settings.thermal.ThermalActivity
import org.hlcyn.xiaomi.settings.thermal.ThermalService
import org.hlcyn.xiaomi.settings.thermal.ThermalTileService
import org.hlcyn.xiaomi.settings.thermal.ThermalUtils
import org.hlcyn.xiaomi.settings.touchsampling.TouchSamplingActivity
import org.hlcyn.xiaomi.settings.touchsampling.TouchSamplingTileService
import org.hlcyn.xiaomi.settings.touchsampling.TouchSamplingUtils
import org.hlcyn.xiaomi.settings.utils.ComponentUtils

class BootCompletedReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "XiaomiSettingsBoot"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Starting XiaomiSettings boot initialization")
        val prefs = PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )

        val chargingLimiterSupported = context.resources.getBoolean(R.bool.config_support_charging_limiter)
        ComponentUtils.setComponentEnabled(context, ChargingLimiterActivity::class.java, chargingLimiterSupported)
        ComponentUtils.setComponentEnabled(context, ChargingLimiterService::class.java, chargingLimiterSupported)
        if (chargingLimiterSupported && prefs.getBoolean(BatteryUtils.PREF_CHARGING_LIMITER, false)) {
            context.startService(Intent(context, ChargingLimiterService::class.java))
        }

        val hbmSupported = context.resources.getBoolean(R.bool.config_support_hbm)
        ComponentUtils.setComponentEnabled(context, HbmActivity::class.java, hbmSupported)
        ComponentUtils.setComponentEnabled(context, HbmTileService::class.java, hbmSupported)
        ComponentUtils.setComponentEnabled(context, AutoHbmService::class.java, hbmSupported)
        if (hbmSupported && HbmUtils.isAutoHbmEnabled(context)) {
            HbmUtils.setAutoHbmEnabled(context, true)
        }

        val colorServiceSupported = context.resources.getBoolean(R.bool.config_support_color_service)
        ComponentUtils.setComponentEnabled(context, ColorService::class.java, colorServiceSupported)
        if (colorServiceSupported) {
            context.startService(Intent(context, ColorService::class.java))
        }

        val touchSamplingSupported = context.resources.getBoolean(R.bool.config_support_touch_sampling)
        ComponentUtils.setComponentEnabled(context, TouchSamplingActivity::class.java, touchSamplingSupported)
        ComponentUtils.setComponentEnabled(context, TouchSamplingTileService::class.java, touchSamplingSupported)
        if (touchSamplingSupported && TouchSamplingUtils.isEnabled(context)) {
            TouchSamplingUtils.setEnabled(context, true)
        }

        val clearSpeakerSupported = context.resources.getBoolean(R.bool.config_support_clear_speaker)
        ComponentUtils.setComponentEnabled(context, ClearSpeakerActivity::class.java, clearSpeakerSupported)

        val diracSupported = context.resources.getBoolean(R.bool.config_support_dirac)
        ComponentUtils.setComponentEnabled(context, DiracActivity::class.java, diracSupported)
        if (diracSupported) {
            DiracUtils.initialize(context)
        }

        val thermalSupported = context.resources.getBoolean(R.bool.config_support_thermal)
        val thermalTileSupported = thermalSupported && context.resources.getBoolean(R.bool.config_support_thermal_tile)
        ComponentUtils.setComponentEnabled(context, ThermalActivity::class.java, thermalSupported)
        ComponentUtils.setComponentEnabled(context, ThermalService::class.java, thermalSupported)
        ComponentUtils.setComponentEnabled(context, ThermalTileService::class.java, thermalTileSupported)
        if (thermalSupported) {
            ThermalUtils.startService(context)
        }

        val dozeSupported = context.resources.getBoolean(R.bool.config_support_doze)
        ComponentUtils.setComponentEnabled(context, DozeSettingsActivity::class.java, dozeSupported)
        ComponentUtils.setComponentEnabled(context, DozeService::class.java, dozeSupported)
        if (dozeSupported) {
            DozeUtils.checkDozeService(context)
        }

        val lightSupported = context.resources.getBoolean(R.bool.config_support_light)
        ComponentUtils.setComponentEnabled(context, LightSettingsActivity::class.java, lightSupported)
        ComponentUtils.setComponentEnabled(context, LightNotificationService::class.java, lightSupported)

        val popupCameraSupported = context.resources.getBoolean(R.bool.config_support_popup_camera)
        ComponentUtils.setComponentEnabled(context, PopupCameraSettingsActivity::class.java, popupCameraSupported)
        ComponentUtils.setComponentEnabled(context, PopupCameraService::class.java, popupCameraSupported)
        if (popupCameraSupported) {
            PopupCameraUtils.startService(context)
        }
    }
}
