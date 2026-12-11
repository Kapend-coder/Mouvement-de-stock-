package com.arsene.stockcaisse

import android.app.Application
import com.arsene.stockcaisse.platform.AndroidPlatformBridge

class StockCaisseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPlatformBridge.initApplication(this)
    }
}
