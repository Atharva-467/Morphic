package com.morphic.habittracker.ui.screens.detail;

import androidx.lifecycle.SavedStateHandle;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.domain.usecase.BuildStatsUseCase;
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase;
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
public final class HabitDetailViewModel_Factory implements Factory<HabitDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<BuildStatsUseCase> buildStatsUseCaseProvider;

  private final Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<TimeProvider> timeProvider;

  private HabitDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BuildStatsUseCase> buildStatsUseCaseProvider,
      Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider, Provider<TimeProvider> timeProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.buildStatsUseCaseProvider = buildStatsUseCaseProvider;
    this.logTimedStudyUseCaseProvider = logTimedStudyUseCaseProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public HabitDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), habitRepositoryProvider.get(), settingsRepositoryProvider.get(), buildStatsUseCaseProvider.get(), logTimedStudyUseCaseProvider.get(), reminderSchedulerProvider.get(), timeProvider.get());
  }

  public static HabitDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BuildStatsUseCase> buildStatsUseCaseProvider,
      Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider, Provider<TimeProvider> timeProvider) {
    return new HabitDetailViewModel_Factory(savedStateHandleProvider, habitRepositoryProvider, settingsRepositoryProvider, buildStatsUseCaseProvider, logTimedStudyUseCaseProvider, reminderSchedulerProvider, timeProvider);
  }

  public static HabitDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      HabitRepository habitRepository, SettingsRepository settingsRepository,
      BuildStatsUseCase buildStatsUseCase, LogTimedStudyUseCase logTimedStudyUseCase,
      ReminderScheduler reminderScheduler, TimeProvider timeProvider) {
    return new HabitDetailViewModel(savedStateHandle, habitRepository, settingsRepository, buildStatsUseCase, logTimedStudyUseCase, reminderScheduler, timeProvider);
  }
}
