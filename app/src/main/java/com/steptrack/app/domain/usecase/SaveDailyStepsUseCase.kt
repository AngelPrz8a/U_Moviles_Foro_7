package com.steptrack.app.domain.usecase

import com.steptrack.app.data.repository.StepRecordRepository
import com.steptrack.app.domain.model.StepRecord
import java.time.LocalDate

/**
 * [RF04] Caso de Uso para consolidar y guardar los pasos del día en la base de datos.
 */
class SaveDailyStepsUseCase(
    private val recordRepository: StepRecordRepository
) {
    /**
     * Guarda el conteo total de pasos para la fecha actual, sumando los pasos de la sesión.
     */
    suspend fun execute(newTotalSteps: Int) {
        val today = LocalDate.now()
        val existingRecord = recordRepository.getRecord(today)

        val newRecord = StepRecord(today, newTotalSteps)
        recordRepository.saveRecord(newRecord)
    }
}