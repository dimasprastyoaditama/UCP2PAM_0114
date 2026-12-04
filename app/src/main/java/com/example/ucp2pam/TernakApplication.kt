package com.example.ucp2pam

import android.app.Application
import com.example.ucp2pam.repository.AppContainer
import com.example.ucp2pam.repository.DefaultAppContainer

class TernakApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}