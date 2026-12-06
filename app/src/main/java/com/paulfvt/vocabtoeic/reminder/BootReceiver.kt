package com.paulfvt.vocabtoeic.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.paulfvt.vocabtoeic.core.di.ApplicationScope
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Les alarmes sont effacées au redémarrage du téléphone et à la mise à jour de l'app : on reprogramme le rappel.
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject lateinit var settings: SettingsRepository

    @Inject lateinit var scheduler: ReminderScheduler

    @Inject @ApplicationScope
    lateinit var scope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        scope.launch {
            try {
                val current = settings.settings.first()
                if (current.reminderEnabled) scheduler.schedule(current.reminderMinutes)
            } finally {
                pending.finish()
            }
        }
    }
}
