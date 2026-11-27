package com.morphic.habittracker.data.backup;

import android.content.Context;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.notifications.ReminderScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineDispatcher;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata({
    "dagger.hilt.android.qualifiers.ApplicationContext",
    "com.morphic.habittracker.core.di.IoDispatcher"
})
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class BackupManager_Factory implements Factory<BackupManager> {
  private final Provider<Context> contextProvider;

  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<BackupSerializer> backupSerializerProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<TimeProvider> timeProvider;

  private final Provider<CoroutineDispatcher> ioDispatcherProvider;

  private BackupManager_Factory(Provider<Context> contextProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BackupSerializer> backupSerializerProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider, Provider<TimeProvider> timeProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    this.contextProvider = contextProvider;
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.backupSerializerProvider = backupSerializerProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.timeProvider = timeProvider;
    this.ioDispatcherProvider = ioDispatcherProvider;
  }

  @Override
  public BackupManager get() {
    return newInstance(contextProvider.get(), habitRepositoryProvider.get(), settingsRepositoryProvider.get(), backupSerializerProvider.get(), reminderSchedulerProvider.get(), timeProvider.get(), ioDispatcherProvider.get());
  }

  public static BackupManager_Factory create(Provider<Context> contextProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BackupSerializer> backupSerializerProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider, Provider<TimeProvider> timeProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    return new BackupManager_Factory(contextProvider, habitRepositoryProvider, settingsRepositoryProvider, backupSerializerProvider, reminderSchedulerProvider, timeProvider, ioDispatcherProvider);
  }

  public static BackupManager newInstance(Context context, HabitRepository habitRepository,
      SettingsRepository settingsRepository, BackupSerializer backupSerializer,
      ReminderScheduler reminderScheduler, TimeProvider timeProvider,
      CoroutineDispatcher ioDispatcher) {
    return new BackupManager(context, habitRepository, settingsRepository, backupSerializer, reminderScheduler, timeProvider, ioDispatcher);
  }
}
