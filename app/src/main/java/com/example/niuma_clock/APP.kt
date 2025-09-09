package com.example.niuma_clock

import android.app.Application
import com.tencent.mmkv.MMKV

class APP: Application() {
    override fun onCreate() {
        super.onCreate()
        MMKV.initialize(this)
    }
}