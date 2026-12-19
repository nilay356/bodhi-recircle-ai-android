package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.local.GamificationManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application() {

    @Inject
    lateinit var gamificationManager: GamificationManager

    override fun onCreate() {
        super.onCreate()

        // Initialize gamification data
        CoroutineScope(Dispatchers.IO).launch {
            gamificationManager.initializeIfNeeded()
        }
    }
}