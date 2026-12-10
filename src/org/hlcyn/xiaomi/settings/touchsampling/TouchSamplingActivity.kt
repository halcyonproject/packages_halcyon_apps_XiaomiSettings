/*
 * Copyright (C) 2023-2025 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.touchsampling

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.hlcyn.settings.ui.HalcyonFooterInfo
import org.hlcyn.settings.ui.HalcyonMainSwitch
import org.hlcyn.settings.ui.HalcyonSettingsScaffold
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity

class TouchSamplingActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        TouchSamplingScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun TouchSamplingScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(TouchSamplingUtils.isEnabled(context)) }

    HalcyonSettingsScaffold(
        title = stringResource(R.string.touch_sampling_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.touch_sampling_enable_title),
            summary = stringResource(R.string.touch_sampling_summary),
            checked = enabled,
            onCheckedChange = { checked ->
                enabled = checked
                TouchSamplingUtils.setEnabled(context, checked)
            },
        )

        HalcyonFooterInfo(text = stringResource(R.string.touch_sampling_footer))
    }
}
