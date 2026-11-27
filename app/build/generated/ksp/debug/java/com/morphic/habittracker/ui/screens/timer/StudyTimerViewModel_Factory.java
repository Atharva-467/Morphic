package com.morphic.habittracker.ui.screens.timer;

import android.content.Context;
import androidx.lifecycle.SavedStateHandle;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.timer.StudyTimerManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class StudyTimerViewModel_Factory implements Factory<StudyTimerViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<Context> contextProvider;

  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<StudyTimerManager> timerManagerProvider;

  private final Provider<TimeProvider> timeProvider;

  private StudyTimerViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<Context> contextProvider, Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<StudyTimerManager> timerManagerProvider, Provider<TimeProvider> timeProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.contextProvider = contextProvider;
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.timerManagerProvider = timerManagerProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public StudyTimerViewModel get() {
    return newInstance(savedStateHandleProvider.get(), contextProvider.get(), habitRepositoryProvider.get(), settingsRepositoryProvider.get(), timerManagerProvider.get(), timeProvider.get());
  }

  public static StudyTimerViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider, Provider<Context> contextProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<StudyTimerManager> timerManagerProvider, Provider<TimeProvider> timeProvider) {
    return new StudyTimerViewModel_Factory(savedStateHandleProvider, contextProvider, habitRepositoryProvider, settingsRepositoryProvider, timerManagerProvider, timeProvider);
  }

  public static StudyTimerViewModel newInstance(SavedStateHandle savedStateHandle, Context context,
      HabitRepository habitRepository, SettingsRepository settingsRepository,
      StudyTimerManager timerManager, TimeProvider timeProvider) {
    return new StudyTimerViewModel(savedStateHandle, context, habitRepository, settingsRepository, timerManager, timeProvider);
  }
}
