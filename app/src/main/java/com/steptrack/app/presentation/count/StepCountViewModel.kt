package com.steptrack.app.presentation.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.steptrack.app.data.SensorRepository
import com.steptrack.app.domain.usecase.GetDailyStepsUseCase
import com.steptrack.app.domain.usecase.ProcessStepsUseCase
import com.steptrack.app.domain.usecase.SaveDailyStepsUseCase
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StepCountViewModel(
    private val sensorRepository: SensorRepository,
    private val processStepsUseCase: ProcessStepsUseCase,
    private val saveDailyStepsUseCase: SaveDailyStepsUseCase,
    private val getDailyStepsUseCase: GetDailyStepsUseCase
) : ViewModel() {

    private var stepsAtSessionStart: Int = 0
    private val _stepCount = MutableStateFlow(0)
    val stepCount: StateFlow<Int> = _stepCount.asStateFlow()

    private var sensorJob: Job? = null

    init {
        android.util.Log.d("StepTrackVM", "¡ViewModel CREADO (init)!")

        viewModelScope.launch {
            android.util.Log.d("StepTrackVM", "init: Cargando pasos (loadDailySteps)...")
            loadDailySteps()

            android.util.Log.d("StepTrackVM", "init: Pasos cargados. Iniciando sensor (startSensorListening)...")
            startSensorListening()
        }
    }

    // Hacemos que loadDailySteps sea 'suspend' para que el 'init' espere.
    private suspend fun loadDailySteps() {
        stepsAtSessionStart = getDailyStepsUseCase.execute()
        _stepCount.value = stepsAtSessionStart
    }

    // Nueva función para manejar el inicio/reinicio de la recolección del sensor
    private fun startSensorListening() {
        android.util.Log.d("StepTrackVM", "startSensorListening: Verificando sensorJob...")
        if (sensorJob == null || sensorJob?.isCancelled == true) {
            android.util.Log.d("StepTrackVM", "startSensorListening: ¡Iniciando sensorJob! Llamando a sensorRepository.startListening()...")
            sensorRepository.startListening()

            sensorJob = viewModelScope.launch {
                android.util.Log.d("StepTrackVM", "sensorJob: ¡Recolectando (collect) el Flow del UseCase!")
                var currentSessionSteps = 0

                processStepsUseCase
                    .execute(sensorRepository.getAccelerationMagnitudeFlow())
                    .collect { sessionStepsDelta ->
                        android.util.Log.d("StepTrackVM", "sensorJob: Recibido (collect) valor: $sessionStepsDelta")
                        currentSessionSteps = sessionStepsDelta

                        // CLAVE: Suma la base cargada (stepsAtSessionStart)
                        // con lo que el sensor ha contado en ESTA sesión (currentSessionSteps).
                        _stepCount.value = stepsAtSessionStart + currentSessionSteps
                    }
            }
        }else{
            android.util.Log.d("StepTrackVM", "startSensorListening: sensorJob ya estaba activo. No se hace nada.")
        }
    }

    fun setListening(isListening: Boolean) {
        if (isListening) {
            // Cuando la app vuelve (onResume), lanzamos la secuencia de nuevo
            viewModelScope.launch {
                loadDailySteps()
                startSensorListening()
            }
        } else { // !isListening (Pausar)
            sensorJob?.cancel()
            sensorJob = null
            saveCurrentSteps() // Guardamos el valor actual
            sensorRepository.stopListening()
        }
    }

    private fun saveCurrentSteps() {
        GlobalScope.launch { // <-- 2. CAMBIAR EL SCOPE
            saveDailyStepsUseCase.execute(_stepCount.value)
            android.util.Log.d("StepTrackVM", "Guardado ejecutado en GlobalScope. Total: ${_stepCount.value}")
        }
    }

    override fun onCleared() {
        setListening(false)
        super.onCleared()
    }
}