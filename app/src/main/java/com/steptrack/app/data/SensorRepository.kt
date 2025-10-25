package com.steptrack.app.data

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Interfaz para la abstracción de la fuente de datos del sensor.
 */
interface SensorRepository {
    fun getAccelerationMagnitudeFlow(): Flow<Float>
    fun startListening()
    fun stopListening()
}

/**
 * Implementación concreta que usa el Sensor.TYPE_ACCELEROMETER.
 */
class AndroidSensorRepository(
    private val context: Application
) : SensorRepository, SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // Flow para emitir los valores de magnitud de aceleración
    private val _accelerationMagnitudeFlow = MutableStateFlow(0f)

    init {
        if (accelerometer == null) {
            // Log crítico si el sensor no existe en el emulador
            android.util.Log.e("StepTrackSensor", "¡ERROR! Acelerómetro (Sensor.TYPE_ACCELEROMETER) NO ENCONTRADO.")
        } else {
            android.util.Log.d("StepTrackSensor", "SensorRepository inicializado. Acelerómetro encontrado.")
        }
    }

    override fun getAccelerationMagnitudeFlow(): Flow<Float> = _accelerationMagnitudeFlow.asStateFlow()

    override fun startListening() {
        if (accelerometer != null) {
            // Alta tasa de muestreo para la detección de picos.
            android.util.Log.d("StepTrackSensor", "startListening: Registrando listener del sensor...")
            sensorManager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_GAME
            )
        } else {
            android.util.Log.w("StepTrackSensor", "startListening: No se puede registrar, el acelerómetro es nulo.")
        }
    }

    override fun stopListening() {
        android.util.Log.d("StepTrackSensor", "stopListening: Eliminando registro del listener.")
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        android.util.Log.d("StepTrackSensor", "onSensorChanged: ¡EVENTO RECIBIDO!")
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Cálculo de la magnitud total: |A| = sqrt(x² + y² + z²)
            val magnitude = sqrt(x.pow(2) + y.pow(2) + z.pow(2))
            //android.util.Log.d("StepTrackSensor", "Magnitude: $magnitude")
            // Emitimos el nuevo valor al Flow
            android.util.Log.d("StepTrackSensor", "onSensorChanged: Nueva Magnitud: $magnitude")
            _accelerationMagnitudeFlow.value = magnitude
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No es necesario implementar para la funcionalidad principal
        android.util.Log.d("StepTrackSensor", "onAccuracyChanged: Nueva precisión: $accuracy")
    }
}