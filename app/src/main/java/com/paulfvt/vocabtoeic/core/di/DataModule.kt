package com.paulfvt.vocabtoeic.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.paulfvt.vocabtoeic.core.database.CustomWordDao
import com.paulfvt.vocabtoeic.core.database.ReviewDao
import com.paulfvt.vocabtoeic.core.database.VocabDao
import com.paulfvt.vocabtoeic.core.database.VocabDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

// Explique à Hilt comment construire la base et le DataStore, en un seul exemplaire pour toute l'app.
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VocabDatabase = VocabDatabase.build(context)

    @Provides
    fun provideVocabDao(database: VocabDatabase): VocabDao = database.vocabDao()

    @Provides
    fun provideCustomWordDao(database: VocabDatabase): CustomWordDao = database.customWordDao()

    @Provides
    fun provideReviewDao(database: VocabDatabase): ReviewDao = database.reviewDao()

    // Horloge injectée : les tests peuvent fixer « aujourd'hui ».
    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()

    @Provides
    @Singleton
    fun providePreferences(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("vocab_preferences") }
}
