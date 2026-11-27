package com.morphic.habittracker.ui.screens.today;

import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.domain.usecase.GetTodayHabitsUseCase;
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase;
import com.morphic.habittracker.domain.usecase.ToggleCompletionUseCase;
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
public final class TodayViewModel_Factory implements Factory<TodayViewModel> {
  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<GetTodayHabitsUseCase> getTodayHabitsUseCaseProvider;

  private final Provider<ToggleCompletionUseCase> toggleCompletionUseCaseProvider;

  private final Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider;

  private final Provider<TimeProvider> timeProvider;

  private TodayViewModel_Factory(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<GetTodayHabitsUseCase> getTodayHabitsUseCaseProvider,
      Provider<ToggleCompletionUseCase> toggleCompletionUseCaseProvider,
      Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider,
      Provider<TimeProvider> timeProvider) {
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.getTodayHabitsUseCaseProvider = getTodayHabitsUseCaseProvider;
    this.toggleCompletionUseCaseProvider = toggleCompletionUseCaseProvider;
    this.logTimedStudyUseCaseProvider = logTimedStudyUseCaseProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public TodayViewModel get() {
    return newInstance(habitRepositoryProvider.get(), settingsRepositoryProvider.get(), getTodayHabitsUseCaseProvider.get(), toggleCompletionUseCaseProvider.get(), logTimedStudyUseCaseProvider.get(), timeProvider.get());
  }

  public static TodayViewModel_Factory create(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<GetTodayHabitsUseCase> getTodayHabitsUseCaseProvider,
      Provider<ToggleCompletionUseCase> toggleCompletionUseCaseProvider,
      Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider,
      Provider<TimeProvider> timeProvider) {
    return new TodayViewModel_Factory(habitRepositoryProvider, settingsRepositoryProvider, getTodayHabitsUseCaseProvider, toggleCompletionUseCaseProvider, logTimedStudyUseCaseProvider, timeProvider);
  }

  public static TodayViewModel newInstance(HabitRepository habitRepository,
      SettingsRepository settingsRepository, GetTodayHabitsUseCase getTodayHabitsUseCase,
      ToggleCompletionUseCase toggleCompletionUseCase, LogTimedStudyUseCase logTimedStudyUseCase,
      TimeProvider timeProvider) {
    return new TodayViewModel(habitRepository, settingsRepository, getTodayHabitsUseCase, toggleCompletionUseCase, logTimedStudyUseCase, timeProvider);
  }
}
