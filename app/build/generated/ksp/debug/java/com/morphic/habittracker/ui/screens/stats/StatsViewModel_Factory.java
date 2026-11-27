package com.morphic.habittracker.ui.screens.stats;

import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import com.morphic.habittracker.domain.usecase.BuildStatsUseCase;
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
public final class StatsViewModel_Factory implements Factory<StatsViewModel> {
  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<BuildStatsUseCase> buildStatsUseCaseProvider;

  private final Provider<TimeProvider> timeProvider;

  private StatsViewModel_Factory(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BuildStatsUseCase> buildStatsUseCaseProvider, Provider<TimeProvider> timeProvider) {
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.buildStatsUseCaseProvider = buildStatsUseCaseProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public StatsViewModel get() {
    return newInstance(habitRepositoryProvider.get(), settingsRepositoryProvider.get(), buildStatsUseCaseProvider.get(), timeProvider.get());
  }

  public static StatsViewModel_Factory create(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BuildStatsUseCase> buildStatsUseCaseProvider, Provider<TimeProvider> timeProvider) {
    return new StatsViewModel_Factory(habitRepositoryProvider, settingsRepositoryProvider, buildStatsUseCaseProvider, timeProvider);
  }

  public static StatsViewModel newInstance(HabitRepository habitRepository,
      SettingsRepository settingsRepository, BuildStatsUseCase buildStatsUseCase,
      TimeProvider timeProvider) {
    return new StatsViewModel(habitRepository, settingsRepository, buildStatsUseCase, timeProvider);
  }
}
