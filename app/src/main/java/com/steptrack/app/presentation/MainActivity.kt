package com.steptrack.app.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.steptrack.app.R
import com.steptrack.app.StepTrackApplication
import com.steptrack.app.presentation.count.StepCountScreen
import com.steptrack.app.presentation.count.StepCountViewModel
import com.steptrack.app.presentation.history.HistoryScreen
import com.steptrack.app.ui.theme.StepTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Obtenemos el AppContainer para pasarlo a la Factory de ViewModels
        val app = application as StepTrackApplication
        val viewModelFactory = StepCountViewModelFactory(
            app.container.sensorRepository,
            app.container.processStepsUseCase,
            app.container.saveDailyStepsUseCase,
            app.container.getHistoryUseCase,
            getDailyStepsUseCase = app.container.getDailyStepsUseCase
        )

        setContent {
            StepTrackTheme {
                MainScreen(viewModelFactory)
            }
        }
    }
}

// Rutas de navegación
sealed class Screen(val route: String, val titleResId: Int) {
    data object Home : Screen("home", R.string.nav_home)
    data object History : Screen("history", R.string.nav_history)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModelFactory: StepCountViewModelFactory) {
    val navController = rememberNavController()

    // Obtenemos la instancia del StepCountViewModel a través de la Factory
    val stepCountViewModel = viewModelFactory.create(StepCountViewModel::class.java)

    // Hook para manejar el ciclo de vida de la Activity/App
    DisposableEffect(LocalContext.current) {
        // Cuando la Activity se inicia/revisa
        stepCountViewModel.setListening(true)
        onDispose {
            // Cuando la Activity se pausa/destruye (guardar y parar sensor)
            stepCountViewModel.setListening(false)
        }
    }

    val items = listOf(Screen.Home, Screen.History)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(if (screen == Screen.Home) Icons.Filled.Home else Icons.Filled.List, contentDescription = null) },
                        label = { Text(stringResource(screen.titleResId)) },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                // Evita construir una pila de destinos en la parte superior del destino de inicio
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Evita múltiples copias del mismo destino
                                launchSingleTop = true
                                // Restaura el estado al cambiar entre destinos
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Screen.Home.route, Modifier.padding(innerPadding)) {
            composable(Screen.Home.route) {
                // Inyectamos la Factory en la Screen
                StepCountScreen(factory = viewModelFactory)
            }
            composable(Screen.History.route) {
                // Inyectamos la Factory en la Screen
                HistoryScreen(factory = viewModelFactory)
            }
        }
    }
}