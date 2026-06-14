package com.example.a209516_afnannaufal_drnazatul_project2

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class MotivationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuoteRepository()

    var quote by mutableStateOf("")
    var author by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var shakeDetected by mutableStateOf(false)

    // ── Accelerometer setup ──────────────────────────────────────────────────
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null

    private var lastShakeTime = 0L
    private val shakeThreshold = 12f

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val acceleration = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            val currentTime = System.currentTimeMillis()

            if (acceleration > shakeThreshold && currentTime - lastShakeTime > 1000) {
                lastShakeTime = currentTime
                shakeDetected = true
                fetchQuote()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    init {
        try {
            sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        } catch (e: Exception) {
            // Running in Preview — no sensor service available
        }

        try {
            fetchQuote()
        } catch (e: Exception) {
            quote = "Keep learning, keep growing!"
            author = "EduFlow"
        }
    }

    fun fetchQuote() {
        viewModelScope.launch {
            isLoading = true
            shakeDetected = false
            val result = try {
                repository.getRandomQuote()
            } catch (e: Exception) {
                null
            }
            if (result != null) {
                quote = result.q
                author = result.a
            } else {
                quote = "Keep learning, keep growing!"
                author = "EduFlow"
            }
            isLoading = false
        }
    }

    fun registerSensor() {
        if (accelerometer != null) {
            sensorManager?.registerListener(
                sensorListener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    fun unregisterSensor() {
        sensorManager?.unregisterListener(sensorListener)
    }
}