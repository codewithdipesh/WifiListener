package com.codewithdipesh.wifilistener.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow

class WifiObserver(context: Context) {

    private val appContext = context.applicationContext
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    val connectedWifi = MutableStateFlow<String?>(null)
    val availableWifis = MutableStateFlow<List<String>>(emptyList())

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                WifiManager.SCAN_RESULTS_AVAILABLE_ACTION -> {
                    availableWifis.value = readScanResults()
                }

                WifiManager.WIFI_STATE_CHANGED_ACTION -> {
                    if (wifiManager.isWifiEnabled) {
                        availableWifis.value = readScanResults()
                        connectedWifi.value = readConnected()
                    } else {
                        availableWifis.value = emptyList()
                        connectedWifi.value = null
                    }
                }
            }
        }
    }

    fun start() {
        val filter = IntentFilter().apply {
            addAction(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
        }
        ContextCompat.registerReceiver(
            appContext, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
        )
        refresh()
    }

    fun stop() {
        runCatching {
            appContext.unregisterReceiver(receiver)
        }
    }

    fun refresh() {
        availableWifis.value = readScanResults()
        connectedWifi.value = readConnected()
        runCatching {
            wifiManager.startScan()
        }
    }

    @SuppressLint("MissingPermission")
    private fun readScanResults(): List<String> {
        if (!hasLocationPermission()) return emptyList()
        return runCatching {
            Log.d("Observer","${wifiManager.scanResults}")
            wifiManager.scanResults.mapNotNull {
                sanitize(it.SSID)
            }.distinct()
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    private fun readConnected(): String? {
        if (!hasLocationPermission() || !wifiManager.isWifiEnabled) return null
        return runCatching {
            sanitize(wifiManager.connectionInfo?.ssid)
        }.getOrNull()
    }


    private fun sanitize(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val name = raw.removeSurrounding("\"")
        return name.ifBlank { null }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
}
