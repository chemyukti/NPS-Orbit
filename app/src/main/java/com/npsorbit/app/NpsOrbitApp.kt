package com.npsorbit.app

import android.app.Application
import com.npsorbit.app.ads.AppOpenAdManager

class NpsOrbitApp : Application() {

    lateinit var appOpenAdManager: AppOpenAdManager
        private set

    override fun onCreate() {
        super.onCreate()
        appOpenAdManager = AppOpenAdManager(this)
        appOpenAdManager.register()
    }
}
