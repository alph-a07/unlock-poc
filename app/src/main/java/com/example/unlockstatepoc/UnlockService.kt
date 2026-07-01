package com.example.unlockstatepoc // IMPORTANT: Replace with your actual package name!

import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class UnlockService : Service() {

    private lateinit var unlockReceiver: UnlockReceiver

    override fun onCreate() {
        super.onCreate()

        // 1. Start the service in the foreground immediately
        startForeground(1, createForegroundNotification())

        // 2. Dynamically register the receiver
        unlockReceiver = UnlockReceiver()
        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        registerReceiver(unlockReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // START_STICKY tells the OS to restart this service if it gets killed for memory
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up receiver to prevent memory leaks
        unregisterReceiver(unlockReceiver)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null // We don't need bound service functionality for this POC
    }

    private fun createForegroundNotification(): Notification {
        val channelId = "unlock_service_channel"
        val channelName = "Unlock Listener Service"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_LOW // Low priority so it doesn't buzz the user constantly
            )
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_menu_view)
            .setContentTitle("Unlock Listener Active")
            .setContentText("Listening for device unlocks in all states...")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}