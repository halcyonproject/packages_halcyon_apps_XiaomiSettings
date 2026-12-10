/*
 * Copyright (C) 2020 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.thermal

import android.app.ActivityManager
import android.app.Service
import android.app.TaskStackListener
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder

class ThermalService : Service() {
    private var previousApp = ""

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                ThermalUtils.resetProfile(context)
            }
        }
    }

    private val taskListener = object : TaskStackListener() {
        override fun onTaskStackChanged() {
            try {
                val info = ActivityManager.getService().focusedRootTaskInfo ?: return
                val foregroundApp = info.topActivity?.packageName ?: return
                if (foregroundApp != previousApp) {
                    previousApp = foregroundApp
                    val profile = ThermalUtils.getAppProfile(this@ThermalService, foregroundApp)
                    ThermalUtils.applyProfile(this@ThermalService, profile)
                }
            } catch (_: Exception) {}
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerReceiver(screenReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
        try {
            ActivityManager.getService().registerTaskStackListener(taskListener)
        } catch (_: Exception) {}
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        unregisterReceiver(screenReceiver)
        try {
            ActivityManager.getService().unregisterTaskStackListener(taskListener)
        } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
