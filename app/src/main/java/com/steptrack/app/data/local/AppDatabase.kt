package com.steptrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.steptrack.app.utilities.Converters

@Database(entities = [StepRecordEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class) // Permite a Room manejar objetos como LocalDate (aunque aquí usamos String)
abstract class AppDatabase : RoomDatabase() {

    abstract fun stepRecordDao(): StepRecordDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                // Patrón Singleton para la base de datos
                Room.databaseBuilder(context, AppDatabase::class.java, "steptrack_db")
                    .fallbackToDestructiveMigration() // Útil en desarrollo, eliminar en producción.
                    .build()
                    .also { Instance = it }
            }
        }
    }
}