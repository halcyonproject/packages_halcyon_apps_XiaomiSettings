/*
 * Copyright (C) 2023-2026 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.battery

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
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

class ChargingLimiterActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        ChargingLimiterScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun ChargingLimiterScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember {
        PreferenceManager.getDefaultSharedPreferences(
            context.createDeviceProtectedStorageContext(),
        )
    }
    var enabled by remember {
        mutableStateOf(prefs.getBoolean(BatteryUtils.PREF_CHARGING_LIMITER, false))
    }
    var limit by remember {
        mutableIntStateOf(prefs.getInt(BatteryUtils.PREF_CHARGING_LIMIT, 80))
    }

    fun applyState(newEnabled: Boolean, newLimit: Int) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val level = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 0
        BatteryUtils.setChargingSuspendAsync(context, newEnabled && level >= newLimit)
        context.startService(Intent(context, ChargingLimiterService::class.java))
    }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.charging_limiter_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.charging_limiter_enable_title),
            summary = stringResource(R.string.charging_limiter_summary),
            checked = enabled,
            onCheckedChange = { checked ->
                enabled = checked
                prefs.edit().putBoolean(BatteryUtils.PREF_CHARGING_LIMITER, checked).apply()
                applyState(checked, limit)
            },
        )

        HalcyonPreferenceGroup {
            HalcyonSliderPreference(
                title = stringResource(R.string.charging_limit_title, limit),
                summary = stringResource(R.string.charging_limit_summary, limit),
                value = limit.toFloat(),
                valueRange = 50f..95f,
                steps = 44,
                valueLabel = "$limit%",
                enabled = enabled,
                onValueChange = { value ->
                    limit = value.roundToInt()
                },
                onValueChangeFinished = {
                    prefs.edit().putInt(BatteryUtils.PREF_CHARGING_LIMIT, limit).apply()
                    applyState(enabled, limit)
                },
            )
        }

        HalcyonFooterInfo(text = stringResource(R.string.charging_limiter_footer))
    }
}
