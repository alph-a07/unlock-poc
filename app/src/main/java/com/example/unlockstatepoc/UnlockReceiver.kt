package com.example.unlockstatepoc // IMPORTANT: Replace with your actual package name!

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class UnlockReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // ACTION_USER_PRESENT is triggered when the device is unlocked
        if (intent.action == Intent.ACTION_USER_PRESENT) {
            triggerUnlockNotification(context)
        }
    }

    private fun triggerUnlockNotification(context: Context) {
        val channelId = "unlock_event_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Device Unlock Events",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications triggered upon device unlock"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Build and show the notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_lock_idle_lock) // Default android icon for POC
            .setContentTitle("Device Unlocked!")
            .setContentText("Detected user present state at ${System.currentTimeMillis()}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        // Use a random/unique ID so multiple notifications can stack for testing
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}