package com.codewithdipesh.wifilistener.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WifiScreen(
    connected: String?,
    available: List<String>,
    showBackgroundLocationBanner: Boolean,
    onEnableBackgroundLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (showBackgroundLocationBanner) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Background location not granted",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Without this, the notification can't update the Wi-Fi name while the app is minimized. Open Settings → Permissions → Location, and choose \"Allow all the time\".",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onEnableBackgroundLocation) {
                        Text("Open Settings")
                    }
                }
            }
        }

        Text("Connected: ${connected ?: "Not Connected"}")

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
