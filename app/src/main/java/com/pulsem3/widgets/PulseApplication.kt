package com.pulsem3.widgets

import android.app.Application
import com.google.android.gms.ads.MobileAds

class PulseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
    }
}
