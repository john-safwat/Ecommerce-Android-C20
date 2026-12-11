package com.route.ecommercec20

import android.app.Application
import android.content.Context

class CommerceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        private lateinit var instance: CommerceApp

        val appContext: Context
            get() = instance.applicationContext
    }
}