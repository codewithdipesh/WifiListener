package com.codewithdipesh.wifilistener.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow

class WifiObserver(context: Context) {

    private val appContext = context.applicationContext
    private val wifiManager =
        appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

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

                WifiManager.NETWORK_STATE_CHANGED_ACTION -> {
                    connectedWifi.value = readConnected()
                }
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onLost(network: Network) {
            connectedWifi.value = null
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            val ssid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (caps.transportInfo as? WifiInfo)?.let { sanitize(it.ssid) }
            } else null
            connectedWifi.value = ssid ?: readConnected()
        }
    }

    private var startCount = 0

    fun start() {
        if (startCount++ > 0) return
        val filter = IntentFilter().apply {
            addAction(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
        }
        ContextCompat.registerReceiver(
            appContext, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        connectivityManager.registerNetworkCallback(request, networkCallback)

        refresh()
    }

    fun stop() {
        if (startCount == 0) return
        if (--startCount > 0) return
        runCatching { appContext.unregisterReceiver(receiver) }
        runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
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
        if (!wifiManager.isWifiEnabled) return emptyList()
        return runCatching {
            wifiManager.scanResults.mapNotNull {
                sanitize(it.SSID)
            }.distinct()
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    private fun readConnected(): String? {
        if (!hasLocationPermission() || !wifiManager.isWifiEnabled) return null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val active = connectivityManager.activeNetwork
            val caps = active?.let { connectivityManager.getNetworkCapabilities(it) }
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
                val info = caps.transportInfo as? WifiInfo
                sanitize(info?.ssid)?.let { return it }
            }
        }

        return runCatching {
            sanitize(wifiManager.connectionInfo?.ssid)
        }.getOrNull()
    }

    private fun sanitize(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val name = raw.removeSurrounding("\"")
        return if (name.isEmpty() || name == "<unknown ssid>") null else name
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
}
