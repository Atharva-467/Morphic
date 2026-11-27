package com.morphic.habittracker.domain.usecase;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ComputeStreakUseCase_Factory implements Factory<ComputeStreakUseCase> {
  @Override
  public ComputeStreakUseCase get() {
    return newInstance();
  }

  public static ComputeStreakUseCase_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ComputeStreakUseCase newInstance() {
    return new ComputeStreakUseCase();
  }

  private static final class InstanceHolder {
    static final ComputeStreakUseCase_Factory INSTANCE = new ComputeStreakUseCase_Factory();
  }
}
