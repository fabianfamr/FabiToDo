package com.fabian.todolist.util

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.fabian.todolist.R

/**
 * Centraliza la creación y gestión de todos los canales de notificación de FabiToDo
 * siguiendo una arquitectura unificada de servicios y alertas.
 */
object NotificationChannelManager {

    const val CHANNEL_REMINDERS_SOUND = "fabitodo_reminders_sound"
    const val CHANNEL_REMINDERS_SILENT = "fabitodo_reminders_silent"
    const val CHANNEL_QUICK_ADD = "fabitodo_quick_add_channel"
    const val CHANNEL_UPDATES = "fabitodo_app_updates"

    fun ensureAllChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        createChannelIfMissing(
            manager = notificationManager,
            id = CHANNEL_REMINDERS_SOUND,
            name = context.getString(R.string.notification_channel_name),
            description = context.getString(R.string.notification_channel_desc),
            importance = NotificationManager.IMPORTANCE_HIGH,
            soundEnabled = true,
            enableVibration = true
        )

        createChannelIfMissing(
            manager = notificationManager,
            id = CHANNEL_REMINDERS_SILENT,
            name = context.getString(R.string.notification_channel_silent_name),
            description = context.getString(R.string.notification_channel_desc),
            importance = NotificationManager.IMPORTANCE_HIGH,
            soundEnabled = false,
            enableVibration = true
        )

        createChannelIfMissing(
            manager = notificationManager,
            id = CHANNEL_QUICK_ADD,
            name = context.getString(R.string.quick_add_notification_channel_name),
            description = context.getString(R.string.settings_quick_add_notification_desc),
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            soundEnabled = true,
            enableVibration = false
        )

        createChannelIfMissing(
            manager = notificationManager,
            id = CHANNEL_UPDATES,
            name = context.getString(R.string.updates_notification_channel_name),
            description = context.getString(R.string.updates_notification_channel_desc),
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            soundEnabled = true,
            enableVibration = false
        )
    }

    fun getReminderChannelId(context: Context, soundEnabled: Boolean): String {
        ensureAllChannels(context)
        return if (soundEnabled) CHANNEL_REMINDERS_SOUND else CHANNEL_REMINDERS_SILENT
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun notifySafely(context: Context, notificationId: Int, notification: Notification): Boolean {
        if (!hasNotificationPermission(context)) return false
        return try {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun createChannelIfMissing(
        manager: NotificationManager,
        id: String,
        name: String,
        description: String,
        importance: Int,
        soundEnabled: Boolean,
        enableVibration: Boolean
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(id) != null) return

        val channel = NotificationChannel(id, name, importance).apply {
            this.description = description
            setShowBadge(true)
            enableVibration(enableVibration)
            if (enableVibration) {
                vibrationPattern = longArrayOf(0, 500, 250, 500)
            }
            if (!soundEnabled) {
                setSound(null, null)
            }
        }
        manager.createNotificationChannel(channel)
    }
}
