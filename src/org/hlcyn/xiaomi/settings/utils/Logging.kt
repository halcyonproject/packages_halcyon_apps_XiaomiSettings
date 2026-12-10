/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.utils

import android.util.Log

object Logging {
    fun d(tag: String, msg: String) {
        if (Log.isLoggable(tag, Log.DEBUG)) {
            Log.d(tag, msg)
        }
    }

    fun e(tag: String, msg: String, tr: Throwable? = null) {
        if (tr != null) {
            Log.e(tag, msg, tr)
        } else {
            Log.e(tag, msg)
        }
    }
}
