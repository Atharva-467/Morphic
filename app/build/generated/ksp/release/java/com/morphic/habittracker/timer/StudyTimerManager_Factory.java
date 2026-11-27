package com.morphic.habittracker.timer;

import com.morphic.habittracker.core.time.TimeProvider;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class StudyTimerManager_Factory implements Factory<StudyTimerManager> {
  private final Provider<TimeProvider> timeProvider;

  private StudyTimerManager_Factory(Provider<TimeProvider> timeProvider) {
    this.timeProvider = timeProvider;
  }

  @Override
  public StudyTimerManager get() {
    return newInstance(timeProvider.get());
  }

  public static StudyTimerManager_Factory create(Provider<TimeProvider> timeProvider) {
    return new StudyTimerManager_Factory(timeProvider);
  }

  public static StudyTimerManager newInstance(TimeProvider timeProvider) {
    return new StudyTimerManager(timeProvider);
  }
}
