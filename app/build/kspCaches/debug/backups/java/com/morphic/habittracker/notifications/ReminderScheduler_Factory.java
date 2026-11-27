package com.morphic.habittracker.notifications;

import android.content.Context;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ReminderScheduler_Factory implements Factory<ReminderScheduler> {
  private final Provider<Context> contextProvider;

  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<TimeProvider> timeProvider;

  private ReminderScheduler_Factory(Provider<Context> contextProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<TimeProvider> timeProvider) {
    this.contextProvider = contextProvider;
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.timeProvider = timeProvider;
  }

  @Override
  public ReminderScheduler get() {
    return newInstance(contextProvider.get(), habitRepositoryProvider.get(), settingsRepositoryProvider.get(), timeProvider.get());
  }

  public static ReminderScheduler_Factory create(Provider<Context> contextProvider,
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<TimeProvider> timeProvider) {
    return new ReminderScheduler_Factory(contextProvider, habitRepositoryProvider, settingsRepositoryProvider, timeProvider);
  }

  public static ReminderScheduler newInstance(Context context, HabitRepository habitRepository,
      SettingsRepository settingsRepository, TimeProvider timeProvider) {
    return new ReminderScheduler(context, habitRepository, settingsRepository, timeProvider);
  }
}
