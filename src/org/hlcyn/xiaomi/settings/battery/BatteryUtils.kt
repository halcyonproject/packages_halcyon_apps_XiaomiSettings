/*
 * Copyright (C) 2023-2026 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.battery

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.hlcyn.xiaomi.settings.R
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets

object BatteryUtils {
    private const val TAG = "XiaomiBatteryUtils"
    const val PREF_CHARGING_LIMITER = "charging_limiter"
    const val PREF_CHARGING_LIMIT = "charging_limit"

    private val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun setChargingSuspend(context: Context, suspend: Boolean) {
        val node = context.getString(R.string.config_charging_limit_node)
        if (node.isBlank()) return
        val file = File(node)
        if (!file.exists()) return
        val value = if (suspend) {
            context.getString(R.string.config_charging_limit_suspend_value)
        } else {
            context.getString(R.string.config_charging_limit_resume_value)
        }
        try {
            FileOutputStream(file).use { fos ->
                fos.write(value.toByteArray(StandardCharsets.UTF_8))
                fos.flush()
                try {
                    fos.fd.sync()
                } catch (ignored: IOException) {}
            }
            Log.d(TAG, "Successfully wrote $value to $node")
        } catch (e: IOException) {
            Log.e(TAG, "Failed to write to $node", e)
        }
    }

    fun setChargingSuspendAsync(context: Context, suspend: Boolean) {
        val appContext = context.applicationContext
        ioScope.launch {
            setChargingSuspend(appContext, suspend)
        }
    }
}
