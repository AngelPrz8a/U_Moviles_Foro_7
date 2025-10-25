package com.steptrack.app.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * [RF02] Caso de Uso para procesar la señal del acelerómetro y contar pasos.
 * ESTA VERSIÓN ES STATELESS (SIN ESTADO) Y CORREGIDA.
 */
class ProcessStepsUseCase(
    private val dispatcher: CoroutineDispatcher
) {
    // Parámetros de ajuste del algoritmo (constantes)
    private val PEAK_THRESHOLD = 9.9f
    private val MIN_PEAK_DELAY_MS = 200L

    // !! SE ELIMINARON LAS VARIABLES DE ESTADO MIEMBRO !!

    fun execute(accelerationFlow: Flow<Float>): Flow<Int> = flow {

        // El estado ahora es LOCAL para esta instancia del Flow.
        // Se reinicia cada vez que el ViewModel se suscribe.
        var stepCount = 0
        var lastPeakTime = 0L
        var isPeakDetected = false

        android.util.Log.d("StepTrackProcessor", "¡NUEVA EJECUCIÓN DE FLOW! Estado (isPeakDetected) reseteado a false.")

        accelerationFlow
            .flowOn(dispatcher) // Procesamiento en hilo secundario
            .collect { magnitude ->
                // Descomenta este log para ver la magnitud y el estado
                // android.util.Log.d("StepTrackProcessor", "Processing: $magnitude (isPeakDetected: $isPeakDetected)")

                val currentTime = System.currentTimeMillis()

                // 1. Detección de Pico
                if (magnitude > PEAK_THRESHOLD && !isPeakDetected) {
                    isPeakDetected = true // Marcamos que estamos en el pico

                    // 2. Conteo de Paso
                    if (currentTime - lastPeakTime > MIN_PEAK_DELAY_MS) {
                        stepCount++ // No se necesita Mutex, 'collect' se serializa
                        lastPeakTime = currentTime
                        emit(stepCount) // Emitimos el nuevo conteo
                        android.util.Log.d("StepTrackProcessor", "¡¡PASO DETECTADO!! Total: $stepCount")
                    }
                }
                // 3. Resetear Detección
                else if (magnitude < PEAK_THRESHOLD) {
                    isPeakDetected = false
                }
            }
    }
}