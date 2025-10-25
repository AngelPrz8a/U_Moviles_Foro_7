package com.steptrack.app.di

import android.app.Application
import com.steptrack.app.data.AndroidSensorRepository
import com.steptrack.app.data.SensorRepository
import com.steptrack.app.data.local.AppDatabase
import com.steptrack.app.data.repository.StepRecordRepository
import com.steptrack.app.data.repository.StepRecordRepositoryImpl
import com.steptrack.app.domain.usecase.GetDailyStepsUseCase
import com.steptrack.app.domain.usecase.GetHistoryUseCase
import com.steptrack.app.domain.usecase.ProcessStepsUseCase
import com.steptrack.app.domain.usecase.SaveDailyStepsUseCase
import kotlinx.coroutines.Dispatchers

/**
 * Contenedor de Dependencias del Gráfico de la Aplicación (Inyección Manual).
 */
interface AppContainer {
    val sensorRepository: SensorRepository
    val stepRecordRepository: StepRecordRepository
    val processStepsUseCase: ProcessStepsUseCase
    val saveDailyStepsUseCase: SaveDailyStepsUseCase
    val getHistoryUseCase: GetHistoryUseCase
    val getDailyStepsUseCase: GetDailyStepsUseCase

}

class DefaultAppContainer(private val applicationContext: Application) : AppContainer {

    // 1. Data Layer: Database (Singleton de Room)
    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(applicationContext)
    }

    // 2. Data Layer: Repositories
    override val sensorRepository: SensorRepository by lazy {
        AndroidSensorRepository(applicationContext)
    }

    override val stepRecordRepository: StepRecordRepository by lazy {
        StepRecordRepositoryImpl(database.stepRecordDao())
    }

    // 3. Domain Layer: Use Cases
    override val processStepsUseCase: ProcessStepsUseCase by lazy {
        // Usamos Dispatchers.Default o Dispatchers.IO para procesamiento intensivo
        ProcessStepsUseCase(Dispatchers.Default)
    }

    override val saveDailyStepsUseCase: SaveDailyStepsUseCase by lazy {
        SaveDailyStepsUseCase(stepRecordRepository)
    }

    override val getHistoryUseCase: GetHistoryUseCase by lazy {
        GetHistoryUseCase(stepRecordRepository)
    }

    override val getDailyStepsUseCase: GetDailyStepsUseCase by lazy { // <--- NUEVO BLOQUE
        GetDailyStepsUseCase(stepRecordRepository)
    }
}