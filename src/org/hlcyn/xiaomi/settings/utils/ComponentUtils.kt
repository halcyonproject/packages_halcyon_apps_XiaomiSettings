/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object ComponentUtils {
    fun setComponentEnabled(context: Context, cls: Class<*>, enabled: Boolean) {
        val pm = context.packageManager
        val componentName = ComponentName(context, cls)
        val newState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        if (pm.getComponentEnabledSetting(componentName) != newState) {
            pm.setComponentEnabledSetting(
                componentName,
                newState,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
