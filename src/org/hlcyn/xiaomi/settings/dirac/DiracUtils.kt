/*
 * Copyright (C) 2018-2020 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.dirac

import android.content.Context
import android.util.Log

object DiracUtils {
    private const val TAG = "XiaomiDiracUtils"
    private var diracSound: DiracSound? = null

    private fun getDiracSound(): DiracSound? {
        if (diracSound == null) {
            try {
                diracSound = DiracSound(0, 0)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize DiracSound", e)
            }
        }
        return diracSound
    }

    fun initialize(context: Context) {
        getDiracSound()?.let { sound ->
            if (!sound.enabled) {
                sound.enabled = true
            }
        }
    }

    fun isDiracEnabled(): Boolean = try {
        getDiracSound()?.music == 1
    } catch (_: Exception) {
        false
    }

    fun setDiracEnabled(enable: Boolean) {
        try {
            getDiracSound()?.apply {
                enabled = enable
                music = if (enable) 1 else 0
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set Dirac enabled=$enable", e)
        }
    }

    fun getHeadsetType(): Int = try {
        getDiracSound()?.headsetType ?: 0
    } catch (_: Exception) {
        0
    }

    fun setHeadsetType(type: Int) {
        try {
            getDiracSound()?.headsetType = type
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set headset type=$type", e)
        }
    }

    fun setLevel(preset: String) {
        val levels = preset.split(",").mapNotNull { it.trim().toFloatOrNull() }
        try {
            val sound = getDiracSound() ?: return
            levels.forEachIndexed { index, level ->
                sound.setLevel(index, level)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set EQ preset", e)
        }
    }
}
