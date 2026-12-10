/*
 * Copyright (C) 2023-2026 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.display

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import org.hlcyn.settings.ui.HalcyonSliderPreference
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity
import kotlin.math.roundToInt

class HbmActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        HbmScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun HbmScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    var hbmEnabled by remember { mutableStateOf(HbmUtils.isHbmEnabled(context)) }
    var autoHbmEnabled by remember { mutableStateOf(HbmUtils.isAutoHbmEnabled(context)) }
    var luxThreshold by remember { mutableIntStateOf(HbmUtils.getAutoHbmThreshold(context)) }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.hbm_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.hbm_enable_title),
            summary = stringResource(R.string.hbm_summary),
            checked = hbmEnabled,
            onCheckedChange = { checked ->
                hbmEnabled = checked
                HbmUtils.setHbmEnabled(context, checked)
            },
        )

        HalcyonPreferenceGroup(title = stringResource(R.string.auto_hbm_section_title)) {
            HalcyonPreference(
                title = stringResource(R.string.auto_hbm_title),
                summary = stringResource(R.string.auto_hbm_summary),
                checked = autoHbmEnabled,
                onCheckedChange = { checked ->
                    autoHbmEnabled = checked
                    HbmUtils.setAutoHbmEnabled(context, checked)
                },
                onClick = {
                    val next = !autoHbmEnabled
                    autoHbmEnabled = next
                    HbmUtils.setAutoHbmEnabled(context, next)
                },
            )
            HalcyonSliderPreference(
                title = stringResource(R.string.auto_hbm_threshold_title),
                summary = stringResource(R.string.auto_hbm_threshold_summary, luxThreshold),
                value = luxThreshold.toFloat(),
                valueRange = 5000f..50000f,
                steps = 44,
                valueLabel = "$luxThreshold lux",
                enabled = autoHbmEnabled,
                onValueChange = { luxThreshold = (it / 1000f).roundToInt() * 1000 },
                onValueChangeFinished = {
                    HbmUtils.setAutoHbmThreshold(context, luxThreshold)
                },
            )
        }

        HalcyonFooterInfo(text = stringResource(R.string.hbm_footer))
    }
}
