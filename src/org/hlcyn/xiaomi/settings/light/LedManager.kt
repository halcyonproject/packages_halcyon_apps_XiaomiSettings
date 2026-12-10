/*
 * Copyright (C) 2023-2025 Paranoid Android
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.light

import android.content.Context
import org.hlcyn.xiaomi.settings.R
import org.hlcyn.xiaomi.settings.utils.FileUtils

object LedManager {
    const val PREF_LIGHT_ENABLED = "light_notifications_enabled"
    const val PREF_LIGHT_BRIGHTNESS = "light_brightness"

    fun setLedColor(context: Context, hexRgb: String, brightness: Int) {
        val basePath = context.getString(R.string.config_led_base_path)
        if (basePath.isBlank()) return
        FileUtils.writeLine("$basePath/rgbcolor", "0x04 0x$hexRgb")
        FileUtils.writeLine("$basePath/rgbcolor", "0x03 0x$hexRgb")
        FileUtils.writeLine("$basePath/brightness", brightness.toString())
    }

    fun turnOff(context: Context) {
        val basePath = context.getString(R.string.config_led_base_path)
        if (basePath.isBlank()) return
        FileUtils.writeLine("$basePath/brightness", "0")
    }
}
