package com.morphic.habittracker.core.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.time.Clock;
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
public final class TimeModule_Companion_ProvideSystemClockFactory implements Factory<Clock> {
  @Override
  public Clock get() {
    return provideSystemClock();
  }

  public static TimeModule_Companion_ProvideSystemClockFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static Clock provideSystemClock() {
    return Preconditions.checkNotNullFromProvides(TimeModule.Companion.provideSystemClock());
  }

  private static final class InstanceHolder {
    static final TimeModule_Companion_ProvideSystemClockFactory INSTANCE = new TimeModule_Companion_ProvideSystemClockFactory();
  }
}
