package com.steptrack.app.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.steptrack.app.domain.model.StepRecord
import com.steptrack.app.domain.usecase.GetHistoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
    getHistoryUseCase: GetHistoryUseCase
) : ViewModel() {

    // [RF05] Estado que contiene el historial de pasos
    val history: StateFlow<List<StepRecord>> = getHistoryUseCase.execute()
        .map { records ->
            // Ordena los registros de más antiguo a más reciente para el gráfico
            records.sortedBy { it.date }
        }
        .stateIn(
            scope = viewModelScope,
            // Empieza a recolectar inmediatamente y se mantiene activo
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}