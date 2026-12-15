package com.route.ecommercec20

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CommerceApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}