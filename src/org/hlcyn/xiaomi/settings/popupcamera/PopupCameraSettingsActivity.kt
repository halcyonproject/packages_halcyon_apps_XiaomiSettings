/*
 * Copyright (C) 2019 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.popupcamera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.hlcyn.settings.ui.HalcyonPreference
import org.hlcyn.settings.ui.HalcyonPreferenceGroup
import org.hlcyn.settings.ui.HalcyonSettingsScaffold
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity

class PopupCameraSettingsActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        PopupCameraScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun PopupCameraScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    var ledEnabled by remember { mutableStateOf(PopupCameraUtils.isLedEnabled(context)) }
    var soundEnabled by remember { mutableStateOf(PopupCameraUtils.isSoundEnabled(context)) }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.popup_camera_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonPreferenceGroup {
            HalcyonPreference(
                title = stringResource(R.string.popup_led_title),
                summary = stringResource(R.string.popup_led_summary),
                checked = ledEnabled,
                onCheckedChange = {
                    ledEnabled = it
                    PopupCameraUtils.setLedEnabled(context, it)
                },
                onClick = {
                    val next = !ledEnabled
                    ledEnabled = next
                    PopupCameraUtils.setLedEnabled(context, next)
                },
            )
            HalcyonPreference(
                title = stringResource(R.string.popup_sound_title),
                summary = stringResource(R.string.popup_sound_summary),
                checked = soundEnabled,
                onCheckedChange = {
                    soundEnabled = it
                    PopupCameraUtils.setSoundEnabled(context, it)
                },
                onClick = {
                    val next = !soundEnabled
                    soundEnabled = next
                    PopupCameraUtils.setSoundEnabled(context, next)
                },
            )
        }
    }
}
