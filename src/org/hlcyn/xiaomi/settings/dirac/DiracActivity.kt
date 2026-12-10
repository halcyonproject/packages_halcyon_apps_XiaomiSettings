/*
 * Copyright (C) 2018-2020 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.dirac

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.hlcyn.settings.ui.HalcyonMainSwitch
import org.hlcyn.settings.ui.HalcyonPreference
import org.hlcyn.settings.ui.HalcyonPreferenceGroup
import org.hlcyn.settings.ui.HalcyonSelectionDialog
import org.hlcyn.settings.ui.HalcyonSettingsScaffold
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity

class DiracActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        DiracScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun DiracScreen(onNavigateBack: () -> Unit) {
    var enabled by remember { mutableStateOf(DiracUtils.isDiracEnabled()) }
    var headsetType by remember { mutableIntStateOf(DiracUtils.getHeadsetType()) }
    var showHeadsetDialog by remember { mutableStateOf(false) }

    val headsetOptions = listOf(
        0 to stringResource(R.string.dirac_headset_none),
        1 to stringResource(R.string.dirac_headset_earbuds),
        2 to stringResource(R.string.dirac_headset_in_ear),
        3 to stringResource(R.string.dirac_headset_piston),
        7 to stringResource(R.string.dirac_headset_over_ear),
    )

    HalcyonSettingsScaffold(
        title = stringResource(R.string.dirac_title),
        onNavigateBack = onNavigateBack,
    ) {
        HalcyonMainSwitch(
            title = stringResource(R.string.dirac_enable_title),
            summary = stringResource(R.string.dirac_summary),
            checked = enabled,
            onCheckedChange = { checked ->
                enabled = checked
                DiracUtils.setDiracEnabled(checked)
            },
        )

        HalcyonPreferenceGroup {
            val currentLabel = headsetOptions.find { it.first == headsetType }?.second
                ?: stringResource(R.string.dirac_headset_none)
            HalcyonPreference(
                title = stringResource(R.string.dirac_headset_title),
                summary = currentLabel,
                onClick = { if (enabled) showHeadsetDialog = true },
            )
        }
    }

    if (showHeadsetDialog) {
        HalcyonSelectionDialog(
            title = stringResource(R.string.dirac_headset_title),
            options = headsetOptions,
            selectedValue = headsetType,
            icon = Icons.Outlined.Headphones,
            onSelect = { selected ->
                headsetType = selected
                DiracUtils.setHeadsetType(selected)
            },
            onDismiss = { showHeadsetDialog = false },
            dismissLabel = stringResource(R.string.cancel),
        )
    }
}
