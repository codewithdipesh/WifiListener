package com.codewithdipesh.wifilistener.service

import com.codewithdipesh.wifilistener.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.codewithdipesh.wifilistener.MainActivity

object WifiNotification {

    const val NOTIFICATION_ID = 1001
    private const val CHANNEL_ID = "wifi_status"
    private const val CHANNEL_NAME = "Wi-Fi Status"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun build(context: Context, ssid: String?): Notification {
        val intent = Intent(context, MainActivity::class.java)
        val tapIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Wi-Fi")
            .setContentText(ssid ?: "Not Connected")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(tapIntent)
            .build()
    }
}
