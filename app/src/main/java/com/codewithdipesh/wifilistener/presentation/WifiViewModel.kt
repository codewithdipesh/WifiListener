package com.codewithdipesh.wifilistener.presentation

import androidx.lifecycle.ViewModel
import com.codewithdipesh.wifilistener.data.WifiObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WifiViewModel @Inject constructor(
    private val wifiObserver: WifiObserver
) : ViewModel() {

    val connectedSsid = wifiObserver.connectedWifi
    val availableSsids = wifiObserver.availableWifis

    init {
        wifiObserver.start()
    }

    fun refresh() = wifiObserver.refresh()

    override fun onCleared() {
        wifiObserver.stop()
    }
}
