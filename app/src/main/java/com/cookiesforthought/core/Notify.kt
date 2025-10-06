package com.cookiesforthought.core

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cookiesforthought.R

object Notify {

    private const val CHANNEL_ID = "cft_notifications"
    private const val CHANNEL_NAME = "Notificaciones al completar o terminar sesiones"
    private const val CHANNEL_DESC = "Notificaciones de Cookies For Thought"

    fun createDefaultChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC
            }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission") // ya verificamos permiso y estado antes de notificar
    fun showCompleted(context: Context, cookies: Long, successful: Boolean, extreme: Boolean) {
        if (!canPostNotifications(context)) return

        val title = if (successful) "Sesión completada" else "Sesión finalizada"
        val sub = when {
            extreme && successful -> " (Extrema con multiplicador)"
            extreme && !successful -> " (Extrema abortada)"
            else -> ""
        }
        val text = "Has obtenido $cookies galletas$sub"

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(1001, notif)
        }
    }

    @SuppressLint("MissingPermission") // ya verificamos permiso y estado antes de notificar
    fun showAchievement(context: Context, title: String, text: String) {
        if (!canPostNotifications(context)) return

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .build()

        runCatching {
            // id estable pero distinto de showCompleted
            val id = 2000 + (title.hashCode() and 0x7fffffff) % 1000
            NotificationManagerCompat.from(context).notify(id, notif)
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        // En Android <= 12 no hay permiso runtime
        if (Build.VERSION.SDK_INT < 33) return true

        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()

        return granted && enabled
    }
}
