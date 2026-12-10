/*
 * Copyright (C) 2015 The CyanogenMod Project
 * Copyright (C) 2017-2024 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.doze

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.hlcyn.settings.ui.HalcyonFooterInfo
import org.hlcyn.settings.ui.HalcyonMainSwitch
import org.hlcyn.settings.ui.HalcyonPreference
import org.hlcyn.settings.ui.HalcyonPreferenceGroup
import org.hlcyn.settings.ui.HalcyonSettingsScaffold
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity

class DozeSettingsActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        DozeSettingsScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun DozeSettingsScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val res = context.resources

    val hasAod = remember { res.getBoolean(R.bool.config_doze_has_aod_sensor) }
    val hasPickup = remember { res.getBoolean(R.bool.config_doze_has_pickup_sensor) }
    val hasTilt = remember { res.getBoolean(R.bool.config_doze_has_tilt_sensor) }
    val hasProximity = remember { res.getBoolean(R.bool.config_doze_has_proximity_sensor) }

    var dozeEnabled by remember { mutableStateOf(DozeUtils.isDozeEnabled(context)) }
    var wakeOnGesture by remember { mutableStateOf(DozeUtils.isWakeOnGestureEnabled(context)) }
    var aodEnabled by remember { mutableStateOf(DozeUtils.isGestureEnabled(context, DozeUtils.PREF_AOD)) }
    var pickupEnabled by remember { mutableStateOf(DozeUtils.isGestureEnabled(context, DozeUtils.PREF_PICKUP)) }
    var tiltEnabled by remember { mutableStateOf(DozeUtils.isGestureEnabled(context, DozeUtils.PREF_TILT)) }
    var handWaveEnabled by remember { mutableStateOf(DozeUtils.isGestureEnabled(context, DozeUtils.PREF_HAND_WAVE)) }
    var pocketEnabled by remember { mutableStateOf(DozeUtils.isGestureEnabled(context, DozeUtils.PREF_POCKET)) }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.doze_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.doze_enable_title),
            summary = stringResource(R.string.doze_enable_summary),
            checked = dozeEnabled,
            onCheckedChange = { checked ->
                dozeEnabled = checked
                DozeUtils.setDozeEnabled(context, checked)
                DozeUtils.checkDozeService(context)
            },
        )

        HalcyonPreferenceGroup {
            HalcyonPreference(
                title = stringResource(R.string.doze_wake_on_gesture_title),
                summary = stringResource(R.string.doze_wake_on_gesture_summary),
                checked = wakeOnGesture,
                onCheckedChange = { checked ->
                    wakeOnGesture = checked
                    DozeUtils.setGestureEnabled(context, DozeUtils.PREF_WAKE_ON_GESTURE, checked)
                    DozeUtils.checkDozeService(context)
                },
            )
        }

        HalcyonPreferenceGroup(title = stringResource(R.string.doze_gestures_title)) {
            if (hasAod) {
                HalcyonPreference(
                    title = stringResource(R.string.doze_aod_title),
                    summary = stringResource(R.string.doze_aod_summary),
                    checked = aodEnabled,
                    onCheckedChange = {
                        aodEnabled = it
                        DozeUtils.setGestureEnabled(context, DozeUtils.PREF_AOD, it)
                        DozeUtils.checkDozeService(context)
                    },
                )
            }
            if (hasPickup) {
                HalcyonPreference(
                    title = stringResource(R.string.doze_pickup_title),
                    summary = stringResource(R.string.doze_pickup_summary),
                    checked = pickupEnabled,
                    onCheckedChange = {
                        pickupEnabled = it
                        DozeUtils.setGestureEnabled(context, DozeUtils.PREF_PICKUP, it)
                        DozeUtils.checkDozeService(context)
                    },
                )
            }
            if (hasTilt) {
                HalcyonPreference(
                    title = stringResource(R.string.doze_tilt_title),
                    summary = stringResource(R.string.doze_tilt_summary),
                    checked = tiltEnabled,
                    onCheckedChange = {
                        tiltEnabled = it
                        DozeUtils.setGestureEnabled(context, DozeUtils.PREF_TILT, it)
                        DozeUtils.checkDozeService(context)
                    },
                )
            }
            if (hasProximity) {
                HalcyonPreference(
                    title = stringResource(R.string.doze_hand_wave_title),
                    summary = stringResource(R.string.doze_hand_wave_summary),
                    checked = handWaveEnabled,
                    onCheckedChange = {
                        handWaveEnabled = it
                        DozeUtils.setGestureEnabled(context, DozeUtils.PREF_HAND_WAVE, it)
                        DozeUtils.checkDozeService(context)
                    },
                )
                HalcyonPreference(
                    title = stringResource(R.string.doze_pocket_title),
                    summary = stringResource(R.string.doze_pocket_summary),
                    checked = pocketEnabled,
                    onCheckedChange = {
                        pocketEnabled = it
                        DozeUtils.setGestureEnabled(context, DozeUtils.PREF_POCKET, it)
                        DozeUtils.checkDozeService(context)
                    },
                )
            }
        }

        HalcyonFooterInfo(text = stringResource(R.string.doze_footer))
    }
}
