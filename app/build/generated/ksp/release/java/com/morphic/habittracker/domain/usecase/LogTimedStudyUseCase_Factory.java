package com.morphic.habittracker.domain.usecase;

import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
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
public final class LogTimedStudyUseCase_Factory implements Factory<LogTimedStudyUseCase> {
  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<TimeProvider> timeProvider;

  private LogTimedStudyUseCase_Factory(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<TimeProvider> timeProvider) {
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public LogTimedStudyUseCase get() {
    return newInstance(habitRepositoryProvider.get(), settingsRepositoryProvider.get(), timeProvider.get());
  }

  public static LogTimedStudyUseCase_Factory create(
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<TimeProvider> timeProvider) {
    return new LogTimedStudyUseCase_Factory(habitRepositoryProvider, settingsRepositoryProvider, timeProvider);
  }

  public static LogTimedStudyUseCase newInstance(HabitRepository habitRepository,
      SettingsRepository settingsRepository, TimeProvider timeProvider) {
    return new LogTimedStudyUseCase(habitRepository, settingsRepository, timeProvider);
  }
}
