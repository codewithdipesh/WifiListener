package com.codewithdipesh.wifilistener.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WifiScreen(
    connected: String?,
    available: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Connected: ${connected ?: "Not connected"}")

        Spacer(Modifier.height(16.dp))

        if (available.isEmpty()) {
            Text("No Wi-Fi networks available")
        } else {
            LazyColumn {
                items(available) { ssid ->
                    Text(text = ssid, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}
