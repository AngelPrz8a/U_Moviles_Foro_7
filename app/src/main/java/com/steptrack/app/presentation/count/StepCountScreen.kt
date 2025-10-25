package com.steptrack.app.presentation.count

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.steptrack.app.R
import com.steptrack.app.StepTrackApplication
import com.steptrack.app.presentation.StepCountViewModelFactory

@Composable
fun StepCountScreen(
    // Inyección de dependencias manual en la composición
    factory: StepCountViewModelFactory = getStepCountViewModelFactory(LocalContext.current.applicationContext as StepTrackApplication)
) {
    // Obtenemos el ViewModel usando la Factory
    val viewModel: StepCountViewModel = viewModel(factory = factory)

    // [RF03] Recolectamos el estado del ViewModel para la UI
    val currentSteps by viewModel.stepCount.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.label_steps_today),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))
        // El contador principal
        Text(
            text = "$currentSteps",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 96.sp),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.text_keep_walking),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Función helper para simplificar la obtención del Factory
 */
fun getStepCountViewModelFactory(app: StepTrackApplication): StepCountViewModelFactory {
    return StepCountViewModelFactory(
        sensorRepository = app.container.sensorRepository,
        processStepsUseCase = app.container.processStepsUseCase,
        saveDailyStepsUseCase = app.container.saveDailyStepsUseCase,
        getHistoryUseCase = app.container.getHistoryUseCase,
        getDailyStepsUseCase = app.container.getDailyStepsUseCase
    )
}