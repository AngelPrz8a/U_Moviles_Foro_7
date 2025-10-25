package com.steptrack.app.domain.usecase

import com.steptrack.app.data.repository.StepRecordRepository
import java.time.LocalDate

/**
 * Caso de Uso para obtener el total de pasos del día actual desde la base de datos.
 */
class GetDailyStepsUseCase(
    private val recordRepository: StepRecordRepository
) {
    suspend fun execute(): Int {
        val today = LocalDate.now()
        // Lee el registro para hoy. Si no existe, devuelve 0.
        return recordRepository.getRecord(today)?.steps ?: 0
    }
}