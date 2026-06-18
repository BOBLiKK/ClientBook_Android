package com.example.clientbook

import android.app.Application
import com.example.clientbook.di.AppContainer

class ClientBookApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext)
    }
}
