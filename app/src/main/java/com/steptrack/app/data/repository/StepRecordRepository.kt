package com.steptrack.app.data.repository

import com.steptrack.app.data.local.StepRecordDao
import com.steptrack.app.data.local.StepRecordEntity
import com.steptrack.app.domain.model.StepRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Interfaz para la abstracción de la fuente de datos de persistencia (Room).
 */
interface StepRecordRepository {
    suspend fun saveRecord(record: StepRecord)
    suspend fun getRecord(date: LocalDate): StepRecord?
    fun getAllRecords(): Flow<List<StepRecord>>
}

/**
 * Implementación concreta que convierte Entidades de Room a Modelos de Dominio.
 */
class StepRecordRepositoryImpl(private val dao: StepRecordDao) : StepRecordRepository {

    override suspend fun saveRecord(record: StepRecord) {
        dao.insertOrUpdate(StepRecordEntity.fromDomain(record))
    }

    override suspend fun getRecord(date: LocalDate): StepRecord? {
        // La fecha se almacena como String en la base de datos.
        return dao.getRecordByDate(date.toString())?.toDomain()
    }

    override fun getAllRecords(): Flow<List<StepRecord>> {
        // Mapeamos el Flow de Entidades a un Flow de Modelos de Dominio
        return dao.getAllRecords().map { entities ->
            entities.map { it.toDomain() }
        }
    }
}