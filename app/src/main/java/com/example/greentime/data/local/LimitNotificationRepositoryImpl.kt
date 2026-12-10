package com.example.greentime.data.local

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.greentime.MainActivity
import com.example.greentime.R
import com.example.greentime.domain.model.AppLimit
import com.example.greentime.domain.model.LimitUnit
import com.example.greentime.domain.repository.LimitNotificationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class LimitNotificationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LimitNotificationRepository {

    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val notificationManager = NotificationManagerCompat.from(context)

    init {
        createChannel()
    }

    override fun showLimitNotification(limit: AppLimit) {
        if (!shouldNotify(limit.id)) return

        notificationManager.notify(
            limit.id.hashCode(),
            buildNotification(
                title = "Limite bientôt ou déjà dépassée",
                text = "${limit.appName} a dépassé sa limite ${limitDescription(limit)}.",
                limit = limit
            ).build()
        )
    }

    override fun showBlockedNotification(limit: AppLimit) {
        if (!shouldNotify(limit.id)) return

        notificationManager.notify(
            limit.id.hashCode(),
            buildNotification(
                title = "${limit.appName} a été bloquée",
                text = "L'ouverture n'est pas autorisée : ${limitDescription(limit)} atteinte.",
                limit = limit
            ).build()
        )
    }

    private fun buildNotification(
        title: String,
        text: String,
        limit: AppLimit
    ): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AppLimitAccessibilityService.EXTRA_BLOCKED_PACKAGE, limit.packageName)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            limit.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
    }

    private fun shouldNotify(limitId: String): Boolean {
        val now = System.currentTimeMillis()
        val key = "last_notification_$limitId"
        val previous = preferences.getLong(key, 0L)
        if (now - previous < NOTIFICATION_COOLDOWN_MS) return false

        preferences.edit().putLong(key, now).apply()
        return true
    }

    private fun limitDescription(limit: AppLimit): String =
        if (limit.thresholdUnit == LimitUnit.HOURS) {
            "de ${limit.thresholdValue.toDisplayString()} h aujourd'hui"
        } else {
            "de ${limit.thresholdValue.toDisplayString()} g de CO₂e aujourd'hui"
        }

    private fun Float.toDisplayString(): String =
        if (this % 1f == 0f) toInt().toString() else toString()

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertes de limites",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications lorsque une limite d'application est atteinte."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private companion object {
        const val CHANNEL_ID = "green_time_app_limits"
        const val PREFS_NAME = "green_time_notifications"
        const val NOTIFICATION_COOLDOWN_MS = 60 * 1000L
    }
}
