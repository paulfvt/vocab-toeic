package com.paulfvt.vocabtoeic.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

// Programme le rappel avec AlarmManager, sans dépendance en plus. Alarme inexacte (fenêtre de 10 minutes) : elle
// ne demande aucune permission spéciale et suffit pour un rappel de révision.
@Singleton
class ReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val clock: Clock
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(minutesOfDay: Int) {
        val trigger = nextReminder(ZonedDateTime.now(clock), minutesOfDay).toInstant().toEpochMilli()
        alarmManager.setWindow(AlarmManager.RTC_WAKEUP, trigger, WINDOW_MILLIS, pendingIntent())
    }

    fun cancel() {
        alarmManager.cancel(pendingIntent())
    }

    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private companion object {
        const val WINDOW_MILLIS = 10 * 60 * 1000L
    }
}
