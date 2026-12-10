/*
 * Copyright (C) 2018 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.dirac

import android.media.audiofx.AudioEffect
import java.util.UUID

class DiracSound(priority: Int, audioSession: Int) :
    AudioEffect(EFFECT_TYPE_NULL, EFFECT_TYPE_DIRACSOUND, priority, audioSession) {

    companion object {
        private const val DIRACSOUND_PARAM_HEADSET_TYPE = 1
        private const val DIRACSOUND_PARAM_EQ_LEVEL = 2
        private const val DIRACSOUND_PARAM_MUSIC = 4
        private val EFFECT_TYPE_DIRACSOUND =
            UUID.fromString("e069d9e0-8329-11df-9168-0002a5d5c51b")
    }

    var music: Int
        get() {
            val value = IntArray(1)
            checkStatus(getParameter(DIRACSOUND_PARAM_MUSIC, value))
            return value[0]
        }
        set(enable) {
            checkStatus(setParameter(DIRACSOUND_PARAM_MUSIC, enable))
        }

    var headsetType: Int
        get() {
            val value = IntArray(1)
            checkStatus(getParameter(DIRACSOUND_PARAM_HEADSET_TYPE, value))
            return value[0]
        }
        set(type) {
            checkStatus(setParameter(DIRACSOUND_PARAM_HEADSET_TYPE, type))
        }

    fun getLevel(band: Int): Float {
        val param = intArrayOf(DIRACSOUND_PARAM_EQ_LEVEL, band)
        val value = ByteArray(10)
        checkStatus(getParameter(param, value))
        return String(value).trim('\u0000').toFloatOrNull() ?: 0f
    }

    fun setLevel(band: Int, level: Float) {
        checkStatus(setParameter(intArrayOf(DIRACSOUND_PARAM_EQ_LEVEL, band), level.toString().toByteArray()))
    }
}
