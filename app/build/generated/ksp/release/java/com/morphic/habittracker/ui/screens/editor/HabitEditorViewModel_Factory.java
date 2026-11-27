package com.morphic.habittracker.ui.screens.editor;

import androidx.lifecycle.SavedStateHandle;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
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
public final class HabitEditorViewModel_Factory implements Factory<HabitEditorViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<TimeProvider> timeProvider;

  private HabitEditorViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<TimeProvider> timeProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public HabitEditorViewModel get() {
    return newInstance(savedStateHandleProvider.get(), habitRepositoryProvider.get(), settingsRepositoryProvider.get(), reminderSchedulerProvider.get(), notificationHelperProvider.get(), timeProvider.get());
  }

  public static HabitEditorViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<TimeProvider> timeProvider) {
    return new HabitEditorViewModel_Factory(savedStateHandleProvider, habitRepositoryProvider, settingsRepositoryProvider, reminderSchedulerProvider, notificationHelperProvider, timeProvider);
  }

  public static HabitEditorViewModel newInstance(SavedStateHandle savedStateHandle,
      HabitRepository habitRepository, SettingsRepository settingsRepository,
      ReminderScheduler reminderScheduler, NotificationHelper notificationHelper,
      TimeProvider timeProvider) {
    return new HabitEditorViewModel(savedStateHandle, habitRepository, settingsRepository, reminderScheduler, notificationHelper, timeProvider);
  }
}
