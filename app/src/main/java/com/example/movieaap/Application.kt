package com.example.movieaap

import android.app.Application
import com.example.movieaap.Data.AppContainer

class MovieApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        instance = this // Uygulama başladığında instance'ı eşitle
    }

    companion object {
        lateinit var instance: MovieApplication
            private set
    }
}