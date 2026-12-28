package com.northfield.frostgauge.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.northfield.frostgauge.MainActivity
import com.northfield.frostgauge.R
import java.util.Locale

data class RooftopHudSnapshot(
    val refrigerantCode: String,
    val verdictLabel: String,
    val suctionLabel: String,
    val liquidLabel: String,
    val superheatLabel: String,
    val subcoolingLabel: String,
)

class ServiceNotificationManager(private val context: Context) {
    private val appContext = context.applicationContext

    fun ensureChannel() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = appContext.getString(R.string.notif_channel_desc)
                setShowBadge(false)
            }
        manager.createNotificationChannel(channel)
    }

    // Zero-permission policy: gate via NotificationManagerCompat.areNotificationsEnabled() without runtime prompt
    @SuppressLint("MissingPermission", "NotificationPermission")
    fun pinRooftopHud(snapshot: RooftopHudSnapshot): Boolean {
        ensureChannel()
        if (!NotificationManagerCompat.from(appContext).areNotificationsEnabled()) {
            return false
        }
        val launchIntent =
            Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        val pendingIntent =
            PendingIntent.getActivity(
                appContext,
                101,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val title =
            String.format(
                Locale.US,
                appContext.getString(R.string.notif_title),
                snapshot.refrigerantCode,
                snapshot.verdictLabel,
            )
        val body =
            String.format(
                Locale.US,
                appContext.getString(R.string.notif_body),
                snapshot.suctionLabel,
                snapshot.liquidLabel,
                snapshot.superheatLabel,
                snapshot.subcoolingLabel,
            )
        val notification =
            NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_shortcut_gauge)
                .setContentTitle(title)
                .setContentText(body)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pendingIntent)
                .build()

        return runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun unpinRooftopHud() {
        NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_ID)
    }

    companion object {
        const val CHANNEL_ID = "frostgauge_rooftop_hud"
        const val NOTIFICATION_ID = 4540
    }
}
