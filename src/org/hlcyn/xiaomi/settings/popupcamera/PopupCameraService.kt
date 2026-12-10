/*
 * Copyright (C) 2019 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.popupcamera

import android.app.Service
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import vendor.xiaomi.hardware.motor.V1_0.IMotor

class PopupCameraService : Service() {
    companion object {
        private const val TAG = "PopupCameraService"
        private const val FRONT_CAMERA_ID = "1"
    }

    private var motor: IMotor? = null
    private var cameraManager: CameraManager? = null
    private val handler = Handler(Looper.getMainLooper())

    private val availabilityCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraAvailable(cameraId: String) {
            if (cameraId == FRONT_CAMERA_ID) {
                takeBackMotor()
            }
        }

        override fun onCameraUnavailable(cameraId: String) {
            if (cameraId == FRONT_CAMERA_ID) {
                popupMotor()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        try {
            motor = IMotor.getService()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get IMotor service", e)
        }
        cameraManager = getSystemService(CameraManager::class.java)
        cameraManager?.registerAvailabilityCallback(availabilityCallback, handler)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        cameraManager?.unregisterAvailabilityCallback(availabilityCallback)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun popupMotor() {
        try {
            motor?.popupMotor(1)
        } catch (e: Exception) {
            Log.e(TAG, "popupMotor failed", e)
        }
    }

    private fun takeBackMotor() {
        try {
            motor?.takebackMotor(1)
        } catch (e: Exception) {
            Log.e(TAG, "takebackMotor failed", e)
        }
    }
}
