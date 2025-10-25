package com.steptrack.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.steptrack.app.data.SensorRepository
import com.steptrack.app.domain.usecase.GetDailyStepsUseCase
import com.steptrack.app.domain.usecase.GetHistoryUseCase
import com.steptrack.app.domain.usecase.ProcessStepsUseCase
import com.steptrack.app.domain.usecase.SaveDailyStepsUseCase
import com.steptrack.app.presentation.count.StepCountViewModel
import com.steptrack.app.presentation.history.HistoryViewModel

/**
 * Factory personalizada para Inyección Manual de Dependencias en ViewModels.
 */
class StepCountViewModelFactory(
    private val sensorRepository: SensorRepository,
    private val processStepsUseCase: ProcessStepsUseCase,
    private val saveDailyStepsUseCase: SaveDailyStepsUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val getDailyStepsUseCase: GetDailyStepsUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StepCountViewModel::class.java)) {
            return StepCountViewModel(
                sensorRepository = sensorRepository,
                processStepsUseCase = processStepsUseCase,
                saveDailyStepsUseCase = saveDailyStepsUseCase,
                getDailyStepsUseCase = getDailyStepsUseCase
            ) as T
        }
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            return HistoryViewModel(
                getHistoryUseCase = getHistoryUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}