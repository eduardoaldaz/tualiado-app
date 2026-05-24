package com.tualiado.app

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.tualiado.app.BuildConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TualiadoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Controlado por local.properties → USE_FIREBASE_EMULATOR=true/false
        // En release siempre es false (forzado en build.gradle.kts)
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099)
        }
    }
}
