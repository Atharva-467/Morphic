package com.morphic.habittracker.core.time;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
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
public final class SystemTimeProvider_Factory implements Factory<SystemTimeProvider> {
  private final Provider<Clock> clockProvider;

  private SystemTimeProvider_Factory(Provider<Clock> clockProvider) {
    this.clockProvider = clockProvider;
  }

  @Override
  public SystemTimeProvider get() {
    return newInstance(clockProvider.get());
  }

  public static SystemTimeProvider_Factory create(Provider<Clock> clockProvider) {
    return new SystemTimeProvider_Factory(clockProvider);
  }

  public static SystemTimeProvider newInstance(Clock clock) {
    return new SystemTimeProvider(clock);
  }
}
