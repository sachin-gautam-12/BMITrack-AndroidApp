package com.ivinnovations.bmitrack

import android.app.Application
import com.google.firebase.FirebaseApp
import com.ivinnovations.bmitrack.di.AppContainer

class BmiTrackApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        container = AppContainer(this)
    }
}
