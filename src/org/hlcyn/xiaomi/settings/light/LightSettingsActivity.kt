/*
 * Copyright (C) 2023-2025 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.preference.PreferenceManager
import org.hlcyn.settings.ui.HalcyonFooterInfo
import org.hlcyn.settings.ui.HalcyonMainSwitch
import org.hlcyn.settings.ui.HalcyonPreferenceGroup
import org.hlcyn.settings.ui.HalcyonSettingsScaffold
import org.hlcyn.settings.ui.HalcyonSliderPreference
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity
import kotlin.math.roundToInt

class LightSettingsActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        LightSettingsScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun LightSettingsScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember {
        PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
    }
    var enabled by remember {
        mutableStateOf(prefs.getBoolean(LedManager.PREF_LIGHT_ENABLED, false))
    }
    var brightness by remember {
        mutableIntStateOf(prefs.getInt(LedManager.PREF_LIGHT_BRIGHTNESS, 128))
    }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.light_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.light_enable_title),
            summary = stringResource(R.string.light_summary),
            checked = enabled,
            onCheckedChange = { checked ->
                enabled = checked
                prefs.edit().putBoolean(LedManager.PREF_LIGHT_ENABLED, checked).apply()
                if (!checked) LedManager.turnOff(context)
            },
        )

        HalcyonPreferenceGroup {
            HalcyonSliderPreference(
                title = stringResource(R.string.light_brightness_title),
                value = brightness.toFloat(),
                valueRange = 16f..255f,
                valueLabel = "$brightness",
                enabled = enabled,
                onValueChange = { brightness = it.roundToInt() },
                onValueChangeFinished = {
                    prefs.edit().putInt(LedManager.PREF_LIGHT_BRIGHTNESS, brightness).apply()
                },
            )
        }

        HalcyonFooterInfo(text = stringResource(R.string.light_footer))
    }
}
