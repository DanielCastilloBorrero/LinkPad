package com.example.linkpad.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.linkpad.MainActivity
import com.example.linkpad.R

/**
 * Mantiene la aplicación en primer plano mientras el perfil HID Device está registrado.
 *
 * Android desregistra automáticamente una app HID que deja de estar en foreground;
 * este servicio evita perder la conexión al pulsar Home o cambiar de app.
 */
class LinkPadForegroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "LinkPad HID",
                NotificationManager.IMPORTANCE_LOW,
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("LinkPad activo")
            .setContentText("Mando HID registrado en el teléfono")
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
    }

    private companion object {
        const val CHANNEL_ID = "linkpad_hid"
        const val NOTIFICATION_ID = 1001
    }
}
