package com.example.tvmazeapp.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.tvmazeapp.R
import com.example.tvmazeapp.data.worker.NotificationActionReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Encapsulates all notification building.
 *
 *   - Success → "Open" action (deep-link to the show detail)
 *   - Failure → "Retry"  action (broadcast → BroadcastReceiver re-enqueues the worker)
 */
@Singleton
class AppNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.notif_channel_desc) }
            nm.createNotificationChannel(channel)
        }
    }

    fun notifySuccess(query: String, showId: Int?, historyId: Long) {
        // Deep-link Intent (we reuse our own myapp:// scheme)
        val openIntent = Intent(
            Intent.ACTION_VIEW,
            android.net.Uri.parse(
                if (showId != null) "myapp://show/$showId"
                else "myapp://search?q=" + java.net.URLEncoder.encode(query, "UTF-8")
            )
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            `package` = context.packageName
        }
        val openPi = PendingIntent.getActivity(
            context,
            historyId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_title_success))
            .setContentText(context.getString(R.string.notif_text_success, query))
            .setStyle(NotificationCompat.BigTextStyle())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .addAction(0, context.getString(R.string.open), openPi)
            .build()

        safeNotify(historyId.toInt(), notif)
    }

    fun notifyFailure(query: String, historyId: Long, message: String?) {
        // "Retry" action: broadcast that re-enqueues the worker for the same history id
        val retryIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_RETRY
            putExtra(NotificationActionReceiver.EXTRA_HISTORY_ID, historyId)
        }
        val retryPi = PendingIntent.getBroadcast(
            context,
            historyId.toInt(),
            retryIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_title_failed))
            .setContentText(context.getString(R.string.notif_text_failed, query))
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    context.getString(R.string.notif_text_failed, query) +
                            if (!message.isNullOrBlank()) "\n$message" else ""
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .addAction(0, context.getString(R.string.retry), retryPi)
            .build()

        safeNotify(historyId.toInt(), notif)
    }

    private fun safeNotify(id: Int, notification: android.app.Notification) {
        // Honour POST_NOTIFICATIONS runtime permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    companion object {
        const val CHANNEL_ID = "background_searches"
    }
}
