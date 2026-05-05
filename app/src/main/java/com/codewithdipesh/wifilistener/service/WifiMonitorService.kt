package com.codewithdipesh.wifilistener.service

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import com.codewithdipesh.wifilistener.data.WifiObserver
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WifiMonitorService : Service() {

    @Inject lateinit var wifiObserver: WifiObserver

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        WifiNotification.ensureChannel(this)

        wifiObserver.start()

        startForeground(
            WifiNotification.NOTIFICATION_ID,
            WifiNotification.build(this, wifiObserver.connectedWifi.value)
        )

        scope.launch {
            wifiObserver.connectedWifi.collect { ssid ->
                postNotification(ssid)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        wifiObserver.stop()
        super.onDestroy()
    }

    @SuppressLint("MissingPermission")
    private fun postNotification(ssid: String?) {
        NotificationManagerCompat.from(this).notify(
            WifiNotification.NOTIFICATION_ID,
            WifiNotification.build(this, ssid)
        )
    }
}
