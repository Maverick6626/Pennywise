package com.example.pennywise

import android.app.Application
import com.example.pennywise.util.CurrencyUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PennywiseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CurrencyUtils.init(this)
    }
}