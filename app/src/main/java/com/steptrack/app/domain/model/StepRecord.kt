package com.steptrack.app.domain.model

import java.time.LocalDate

/**
 * Modelo de Dominio para el registro de pasos diario.
 */
data class StepRecord(
    val date: LocalDate, // Usamos objetos de tiempo modernos de Java
    val steps: Int
)