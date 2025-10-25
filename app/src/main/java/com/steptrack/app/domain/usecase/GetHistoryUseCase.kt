package com.steptrack.app.domain.usecase

import com.steptrack.app.data.repository.StepRecordRepository
import com.steptrack.app.domain.model.StepRecord
import kotlinx.coroutines.flow.Flow

/**
 * [RF05] Caso de Uso para obtener el historial completo de pasos.
 */
class GetHistoryUseCase(
    private val recordRepository: StepRecordRepository
) {
    fun execute(): Flow<List<StepRecord>> {
        // Simplemente expone el Flow del Repository
        return recordRepository.getAllRecords()
    }
}