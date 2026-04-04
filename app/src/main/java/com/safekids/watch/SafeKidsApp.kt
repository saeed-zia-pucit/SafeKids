package com.safekids.watch

import android.app.Application
import com.google.firebase.FirebaseApp

class SafeKidsApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        AppGraph.init(this)
    }
}
