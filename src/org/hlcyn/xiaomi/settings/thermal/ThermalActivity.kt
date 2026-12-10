/*
 * Copyright (C) 2020 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.thermal

import android.content.pm.ApplicationInfo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.hlcyn.settings.ui.HalcyonAppItem
import org.hlcyn.settings.ui.HalcyonAppList
import org.hlcyn.settings.ui.HalcyonSelectionDialog
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.ui.BaseSettingsActivity

class ThermalActivity : BaseSettingsActivity() {
    @Composable
    override fun Content() {
        ThermalScreen(onNavigateBack = { finish() })
    }
}

@Composable
fun ThermalScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val pm = context.packageManager

    val profileOptions = listOf(
        ThermalUtils.STATE_DEFAULT to stringResource(R.string.thermal_default),
        ThermalUtils.STATE_BENCHMARK to stringResource(R.string.thermal_benchmark),
        ThermalUtils.STATE_BROWSER to stringResource(R.string.thermal_browser),
        ThermalUtils.STATE_CAMERA to stringResource(R.string.thermal_camera),
        ThermalUtils.STATE_DIALER to stringResource(R.string.thermal_dialer),
        ThermalUtils.STATE_GAMING to stringResource(R.string.thermal_gaming),
        ThermalUtils.STATE_NAVIGATION to stringResource(R.string.thermal_navigation),
        ThermalUtils.STATE_STREAMING to stringResource(R.string.thermal_streaming),
        ThermalUtils.STATE_VIDEO to stringResource(R.string.thermal_video),
    )

    var baseApps by remember { mutableStateOf<List<HalcyonAppItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val appProfiles = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) {
            pm.getInstalledApplications(0)
                .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
                .map { info ->
                    val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    HalcyonAppItem(
                        packageName = info.packageName,
                        label = pm.getApplicationLabel(info).toString(),
                        icon = pm.getApplicationIcon(info),
                        isSystem = isSystem,
                    )
                }
                .sortedBy { it.label.lowercase() }
        }
        loaded.forEach { app ->
            appProfiles[app.packageName] = ThermalUtils.getAppProfile(context, app.packageName)
        }
        baseApps = loaded
        isLoading = false
    }

    val configuredTitle = stringResource(R.string.thermal_group_configured)
    val otherTitle = stringResource(R.string.thermal_group_other)
    val resetAllLabel = stringResource(R.string.thermal_reset_all)

    val items = remember(baseApps, appProfiles.toMap(), configuredTitle, otherTitle) {
        val configured = mutableListOf<HalcyonAppItem>()
        val others = mutableListOf<HalcyonAppItem>()
        baseApps.forEach { app ->
            val profile = appProfiles[app.packageName] ?: ThermalUtils.STATE_DEFAULT
            if (profile != ThermalUtils.STATE_DEFAULT) {
                val badge = profileOptions.find { it.first == profile }?.second
                configured += app.copy(groupTitle = configuredTitle, badge = badge)
            } else {
                others += app.copy(groupTitle = otherTitle, badge = null)
            }
        }
        configured + others
    }

    val hasOverrides = appProfiles.values.any { it != ThermalUtils.STATE_DEFAULT }
    val extraMenuActions = remember(hasOverrides, resetAllLabel) {
        if (hasOverrides) {
            listOf(
                resetAllLabel to {
                    appProfiles.keys.toList().forEach { pkg ->
                        appProfiles[pkg] = ThermalUtils.STATE_DEFAULT
                        ThermalUtils.setAppProfile(context, pkg, ThermalUtils.STATE_DEFAULT)
                    }
                },
            )
        } else {
            emptyList()
        }
    }

    var selectedApp by remember { mutableStateOf<HalcyonAppItem?>(null) }

    HalcyonAppList(
        title = stringResource(R.string.thermal_title),
        apps = items,
        isLoading = isLoading,
        extraMenuActions = extraMenuActions,
        onAppClick = { selectedApp = it },
        onNavigateBack = onNavigateBack,
    )

    selectedApp?.let { app ->
        HalcyonSelectionDialog(
            title = app.label,
            options = profileOptions,
            selectedValue = appProfiles[app.packageName] ?: ThermalUtils.STATE_DEFAULT,
            icon = Icons.Outlined.Thermostat,
            onSelect = { profile ->
                appProfiles[app.packageName] = profile
                ThermalUtils.setAppProfile(context, app.packageName, profile)
            },
            onDismiss = { selectedApp = null },
            dismissLabel = stringResource(R.string.cancel),
        )
    }
}
