package com.morphic.habittracker.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.morphic.habittracker.data.datastore.SettingsDataStore
import com.morphic.habittracker.data.db.AppDatabase
import com.morphic.habittracker.data.db.dao.CompletionDao
import com.morphic.habittracker.data.db.dao.HabitDao
import com.morphic.habittracker.data.db.dao.ReminderTimeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME,
        ).build()
    }

    @Provides
    fun provideHabitDao(database: AppDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideCompletionDao(database: AppDatabase): CompletionDao = database.completionDao()

    @Provides
    fun provideReminderTimeDao(database: AppDatabase): ReminderTimeDao = database.reminderTimeDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(SettingsDataStore.DATASTORE_FILE_NAME) },
        )
    }
}
