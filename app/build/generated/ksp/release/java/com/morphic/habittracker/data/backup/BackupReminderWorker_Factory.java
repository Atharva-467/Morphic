package com.morphic.habittracker.data.backup;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.notifications.NotificationHelper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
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
public final class BackupReminderWorker_Factory {
  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<TimeProvider> timeProvider;

  private BackupReminderWorker_Factory(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<TimeProvider> timeProvider) {
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.timeProvider = timeProvider;
  }

  public BackupReminderWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, habitRepositoryProvider.get(), settingsRepositoryProvider.get(), notificationHelperProvider.get(), timeProvider.get());
  }

  public static BackupReminderWorker_Factory create(
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<TimeProvider> timeProvider) {
    return new BackupReminderWorker_Factory(habitRepositoryProvider, settingsRepositoryProvider, notificationHelperProvider, timeProvider);
  }

  public static BackupReminderWorker newInstance(Context appContext, WorkerParameters workerParams,
      HabitRepository habitRepository, SettingsRepository settingsRepository,
      NotificationHelper notificationHelper, TimeProvider timeProvider) {
    return new BackupReminderWorker(appContext, workerParams, habitRepository, settingsRepository, notificationHelper, timeProvider);
  }
}
