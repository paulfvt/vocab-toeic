package com.paulfvt.vocabtoeic

import android.app.Application
import com.paulfvt.vocabtoeic.core.di.ApplicationScope
import com.paulfvt.vocabtoeic.reminder.ReminderReceiver
import com.paulfvt.vocabtoeic.vocab.data.VocabImporter
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Point d'entrée de Hilt : génère le conteneur de dépendances qui vit aussi longtemps que l'app.
@HiltAndroidApp
class VocabApplication : Application() {
    @Inject lateinit var vocabImporter: VocabImporter

    @Inject @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        // En arrière-plan pour ne pas retarder l'ouverture de l'app. Les écrans observent la base et se mettent à
        // jour d'eux-mêmes quand l'import se termine.
        applicationScope.launch { vocabImporter.importIfNeeded() }
        // Le canal doit exister avant la première notification ; le recréer à chaque lancement ne change rien.
        ReminderReceiver.createChannel(this)
    }
}
