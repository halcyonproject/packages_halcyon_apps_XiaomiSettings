/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.utils

import android.util.Log
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.io.IOException

object FileUtils {
    private const val TAG = "XiaomiSettingsFileUtils"

    fun readOneLine(fileName: String): String? {
        if (fileName.isBlank()) return null
        return try {
            BufferedReader(FileReader(fileName), 512).use { reader ->
                reader.readLine()
            }
        } catch (e: IOException) {
            Log.e(TAG, "Could not read from file $fileName", e)
            null
        }
    }

    fun writeLine(fileName: String, value: String): Boolean {
        if (fileName.isBlank()) return false
        return try {
            BufferedWriter(FileWriter(fileName)).use { writer ->
                writer.write(value)
            }
            true
        } catch (e: IOException) {
            Log.e(TAG, "Could not write to file $fileName", e)
            false
        }
    }

    fun fileExists(fileName: String): Boolean = fileName.isNotBlank() && File(fileName).exists()

    fun isFileReadable(fileName: String): Boolean {
        if (fileName.isBlank()) return false
        val file = File(fileName)
        return file.exists() && file.canRead()
    }

    fun isFileWritable(fileName: String): Boolean {
        if (fileName.isBlank()) return false
        val file = File(fileName)
        return file.exists() && file.canWrite()
    }
}
