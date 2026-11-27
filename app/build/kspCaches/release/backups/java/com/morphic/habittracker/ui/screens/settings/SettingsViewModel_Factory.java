package com.morphic.habittracker.ui.screens.settings;

import com.morphic.habittracker.data.backup.BackupManager;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.notifications.NotificationHelper;
import com.morphic.habittracker.notifications.ReminderScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<BackupManager> backupManagerProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private SettingsViewModel_Factory(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BackupManager> backupManagerProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.backupManagerProvider = backupManagerProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsRepositoryProvider.get(), backupManagerProvider.get(), notificationHelperProvider.get(), reminderSchedulerProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BackupManager> backupManagerProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider) {
    return new SettingsViewModel_Factory(settingsRepositoryProvider, backupManagerProvider, notificationHelperProvider, reminderSchedulerProvider);
  }

  public static SettingsViewModel newInstance(SettingsRepository settingsRepository,
      BackupManager backupManager, NotificationHelper notificationHelper,
      ReminderScheduler reminderScheduler) {
    return new SettingsViewModel(settingsRepository, backupManager, notificationHelper, reminderScheduler);
  }
}
