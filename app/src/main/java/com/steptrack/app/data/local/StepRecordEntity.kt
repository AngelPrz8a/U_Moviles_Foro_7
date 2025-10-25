package com.steptrack.app.data.local

import androidx.room.Entity
import com.steptrack.app.domain.model.StepRecord
import java.time.LocalDate

/**
 * Entidad de Room para el registro diario de pasos.
 */
@Entity(tableName = "step_records", primaryKeys = ["date"])
data class StepRecordEntity(
    val date: String, // La fecha se guarda como String (ISO-8601)
    val steps: Int
) {
    fun toDomain(): StepRecord = StepRecord(
        date = LocalDate.parse(date),
        steps = steps
    )

    companion object {
        fun fromDomain(record: StepRecord): StepRecordEntity = StepRecordEntity(
            date = record.date.toString(),
            steps = record.steps
        )
    }
}