package com.example.agrisenseai

import android.app.Application
import com.example.agrisenseai.di.AppContainer

class AgriSenseApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}