package com.example.needmoney

import android.app.Application
import com.example.needmoney.util.CurrencyUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NeedMoneyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CurrencyUtils.init(this)
    }
}