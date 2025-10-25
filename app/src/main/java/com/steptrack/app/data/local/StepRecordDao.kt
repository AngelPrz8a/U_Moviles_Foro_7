package com.steptrack.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StepRecordDao {

    // Inserta o reemplaza si la clave primaria (date) ya existe.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: StepRecordEntity)

    @Query("SELECT * FROM step_records WHERE date = :date")
    suspend fun getRecordByDate(date: String): StepRecordEntity?

    @Query("SELECT * FROM step_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<StepRecordEntity>>
}