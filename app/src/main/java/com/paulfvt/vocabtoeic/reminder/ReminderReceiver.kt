package com.paulfvt.vocabtoeic.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.paulfvt.vocabtoeic.MainActivity
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.di.ApplicationScope
import com.paulfvt.vocabtoeic.session.data.SessionRepository
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Reçoit l'alarme du rappel : notifie seulement si la séance du jour n'est pas faite, puis programme le lendemain.
@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {
    @Inject lateinit var settings: SettingsRepository

    @Inject lateinit var sessions: SessionRepository

    @Inject lateinit var scheduler: ReminderScheduler

    @Inject @ApplicationScope
    lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        // goAsync : le récepteur peut finir son travail (lecture de DataStore) après onReceive.
        val pending = goAsync()
        scope.launch {
            try {
                val current = settings.settings.first()
                if (current.reminderEnabled) {
                    if (sessions.today() !in sessions.completedDays.first()) notify(context)
                    scheduler.schedule(current.reminderMinutes)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun notify(context: Context) {
        // Vrai avant Android 13 sauf si l'utilisateur a coupé les notifications de l'app ; à partir d'Android 13,
        // reflète aussi la permission POST_NOTIFICATIONS.
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        createChannel(context)
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(context.getString(R.string.reminder_text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "daily_reminder"
        private const val NOTIFICATION_ID = 1

        fun createChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
