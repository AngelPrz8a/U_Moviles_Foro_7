package com.steptrack.app.utilities

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * Conversor de tipos para Room, permite guardar/recuperar objetos de Java Time.
 */
class Converters {
    @TypeConverter
    fun fromTimestamp(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDate?): String? {
        return date?.toString()
    }
}