/*
 * Copyright (C) 2015 The CyanogenMod Project
 * Copyright (C) 2017-2024 The LineageOS Project
 * Copyright (C) 2026 Halcyon Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.xiaomi.settings.doze

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import org.hlcyn.xiaomi.settings.R
import java.util.concurrent.Executors

class DozeService : Service() {
    companion object {
        private const val MIN_PULSE_INTERVAL_MS = 2500L
        private const val TILT_BATCH_LATENCY_US = 100 * 1000
        private const val HANDWAVE_MAX_DELTA_NS = 1_000_000_000L
        private const val POCKET_MIN_DELTA_NS = 2_000_000_000L
    }

    private val executor = Executors.newSingleThreadExecutor()
    private var sensorManager: SensorManager? = null

    private var aodSensor: Sensor? = null
    private var pickupSensor: Sensor? = null
    private var tiltSensor: Sensor? = null
    private var proximitySensor: Sensor? = null

    private var aodEntryTimestamp = 0L
    private var pickupEntryTimestamp = 0L
    private var tiltEntryTimestamp = 0L
    private var sawNear = false
    private var inPocketTime = 0L

    private val aodListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val delta = SystemClock.elapsedRealtime() - aodEntryTimestamp
            if (delta < MIN_PULSE_INTERVAL_MS) return
            aodEntryTimestamp = SystemClock.elapsedRealtime()
            if (event.values.isNotEmpty() && event.values[0] == 1f) {
                DozeUtils.wakeOrLaunchDozePulse(this@DozeService)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val pickupListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val delta = SystemClock.elapsedRealtime() - pickupEntryTimestamp
            if (delta < MIN_PULSE_INTERVAL_MS) return
            pickupEntryTimestamp = SystemClock.elapsedRealtime()
            if (event.values.isNotEmpty() && event.values[0] == 1f) {
                DozeUtils.wakeOrLaunchDozePulse(this@DozeService)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val tiltListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val delta = SystemClock.elapsedRealtime() - tiltEntryTimestamp
            if (delta < MIN_PULSE_INTERVAL_MS) return
            tiltEntryTimestamp = SystemClock.elapsedRealtime()
            if (event.values.isNotEmpty() && event.values[0] == 1f) {
                DozeUtils.wakeOrLaunchDozePulse(this@DozeService)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val proximityListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val sensor = proximitySensor ?: return
            if (event.values.isEmpty()) return
            val isNear = event.values[0] < sensor.maximumRange
            if (sawNear && !isNear) {
                val delta = event.timestamp - inPocketTime
                val handwave = DozeUtils.isGestureEnabled(this@DozeService, DozeUtils.PREF_HAND_WAVE)
                val pocket = DozeUtils.isGestureEnabled(this@DozeService, DozeUtils.PREF_POCKET)
                val shouldPulse = when {
                    handwave && pocket -> true
                    handwave -> delta < HANDWAVE_MAX_DELTA_NS
                    pocket -> delta >= POCKET_MIN_DELTA_NS
                    else -> false
                }
                if (shouldPulse) {
                    DozeUtils.wakeOrLaunchDozePulse(this@DozeService)
                }
            } else {
                inPocketTime = event.timestamp
            }
            sawNear = isNear
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_ON -> unregisterSensors()
                Intent.ACTION_SCREEN_OFF -> registerSensors()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SensorManager::class.java)

        if (resources.getBoolean(R.bool.config_doze_has_aod_sensor)) {
            aodSensor = DozeUtils.getSensor(sensorManager, getString(R.string.config_doze_aod_sensor_type))
        }
        if (resources.getBoolean(R.bool.config_doze_has_pickup_sensor)) {
            pickupSensor = DozeUtils.getPickupSensor(this, sensorManager)
        }
        if (resources.getBoolean(R.bool.config_doze_has_tilt_sensor)) {
            tiltSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_TILT_DETECTOR)
        }
        if (resources.getBoolean(R.bool.config_doze_has_proximity_sensor)) {
            proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY, false)
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val pm = getSystemService(PowerManager::class.java)
        if (pm != null && !pm.isInteractive) {
            registerSensors()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterSensors()
        unregisterReceiver(screenReceiver)
        executor.shutdownNow()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerSensors() {
        unregisterSensors()
        if (!DozeUtils.isDozeEnabled(this) && !DozeUtils.isWakeOnGestureEnabled(this)) return

        executor.submit {
            aodSensor?.let {
                if (DozeUtils.isGestureEnabled(this, DozeUtils.PREF_AOD)) {
                    sensorManager?.registerListener(aodListener, it, SensorManager.SENSOR_DELAY_NORMAL)
                    aodEntryTimestamp = SystemClock.elapsedRealtime()
                }
            }
            pickupSensor?.let {
                if (DozeUtils.isGestureEnabled(this, DozeUtils.PREF_PICKUP)) {
                    sensorManager?.registerListener(pickupListener, it, SensorManager.SENSOR_DELAY_NORMAL)
                    pickupEntryTimestamp = SystemClock.elapsedRealtime()
                }
            }
            tiltSensor?.let {
                if (DozeUtils.isGestureEnabled(this, DozeUtils.PREF_TILT)) {
                    sensorManager?.registerListener(
                        tiltListener,
                        it,
                        SensorManager.SENSOR_DELAY_NORMAL,
                        TILT_BATCH_LATENCY_US,
                    )
                    tiltEntryTimestamp = SystemClock.elapsedRealtime()
                }
            }
            proximitySensor?.let {
                if (DozeUtils.isGestureEnabled(this, DozeUtils.PREF_HAND_WAVE) ||
                    DozeUtils.isGestureEnabled(this, DozeUtils.PREF_POCKET)
                ) {
                    sawNear = false
                    inPocketTime = 0L
                    sensorManager?.registerListener(proximityListener, it, SensorManager.SENSOR_DELAY_NORMAL)
                }
            }
        }
    }

    private fun unregisterSensors() {
        executor.submit {
            sensorManager?.unregisterListener(aodListener)
            sensorManager?.unregisterListener(pickupListener)
            sensorManager?.unregisterListener(tiltListener)
            sensorManager?.unregisterListener(proximityListener)
        }
    }
}
