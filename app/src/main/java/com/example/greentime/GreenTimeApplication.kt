package com.example.greentime

import android.app.Application
import app.rive.runtime.kotlin.core.Rive
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class GreenTimeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Rive.init(this)
    }
}
