package com.steptrack.app.presentation.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.steptrack.app.R
import com.steptrack.app.StepTrackApplication
import com.steptrack.app.domain.model.StepRecord
import com.steptrack.app.presentation.StepCountViewModelFactory

@Composable
fun HistoryScreen(
    factory: StepCountViewModelFactory = getHistoryViewModelFactory(LocalContext.current.applicationContext as StepTrackApplication)
) {
    val viewModel: HistoryViewModel = viewModel(factory = factory)
    val historyRecords by viewModel.history.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.label_step_history),
            style = MaterialTheme.typography.headlineMedium
        )
        // [RF05] Aquí se renderizaría un gráfico real.
        // Por simplicidad y evitar dependencias de librerías complejas, solo listamos los datos.
        if (historyRecords.isEmpty()) {
            Text(stringResource(R.string.text_no_history), modifier = Modifier.padding(top = 16.dp))
        } else {
            // Placeholder del gráfico: Lista de datos
            HistoryList(records = historyRecords)
        }
    }
}

@Composable
fun HistoryList(records: List<StepRecord>) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        records.forEach { record ->
            Text(
                text = "${record.date}: ${record.steps} pasos",
                modifier = Modifier.padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

/**
 * Función helper para simplificar la obtención del Factory para HistoryScreen
 */
fun getHistoryViewModelFactory(app: StepTrackApplication): StepCountViewModelFactory {
    return StepCountViewModelFactory(
        sensorRepository = app.container.sensorRepository, // Aunque no se usa, el Factory lo requiere
        processStepsUseCase = app.container.processStepsUseCase,
        saveDailyStepsUseCase = app.container.saveDailyStepsUseCase,
        getHistoryUseCase = app.container.getHistoryUseCase,
        getDailyStepsUseCase = app.container.getDailyStepsUseCase
    )
}