package com.steptrack.app

import android.app.Application
import com.steptrack.app.di.AppContainer
import com.steptrack.app.di.DefaultAppContainer

class StepTrackApplication : Application() {

    // Contenedor de dependencias (acceso global)
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // Inicializamos el contenedor con el contexto de la aplicación
        container = DefaultAppContainer(this)
    }
}