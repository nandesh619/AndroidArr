package org.androidarr.host

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class ServerHostService : Service() {
    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        getSharedPreferences(STATE_PREFS, MODE_PRIVATE)
            .edit().putBoolean(STATE_RUNNING, true).apply()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // This keeps the AndroidArr host process alive. It does not start media services.
        return START_STICKY
    }

    override fun onDestroy() {
        getSharedPreferences(STATE_PREFS, MODE_PRIVATE)
            .edit().putBoolean(STATE_RUNNING, false).apply()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AndroidArr server",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentTitle("AndroidArr host active")
            .setContentText("Host active; service runtimes are not installed")
            .setOngoing(true)
            .build()
    }

    companion object {
        const val STATE_PREFS = "androidarr_host_state"
        const val STATE_RUNNING = "running"
        private const val CHANNEL_ID = "androidarr_host"
        private const val NOTIFICATION_ID = 4101
    }
}
