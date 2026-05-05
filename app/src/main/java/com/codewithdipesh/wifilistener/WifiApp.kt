package com.codewithdipesh.wifilistener

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.codewithdipesh.wifilistener.service.WifiMonitorService
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WifiApp : Application(), DefaultLifecycleObserver {

    override fun onCreate() {
        super<Application>.onCreate()
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        //hide notification
        stopService(Intent(this, WifiMonitorService::class.java))
    }

    override fun onStop(owner: LifecycleOwner) {
        //show notification
        ContextCompat.startForegroundService(
            this, Intent(this, WifiMonitorService::class.java)
        )
    }
}
