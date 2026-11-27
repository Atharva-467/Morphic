package com.morphic.habittracker.domain.usecase;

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
public final class BuildStatsUseCase_Factory implements Factory<BuildStatsUseCase> {
  private final Provider<ComputeStreakUseCase> computeStreakUseCaseProvider;

  private BuildStatsUseCase_Factory(Provider<ComputeStreakUseCase> computeStreakUseCaseProvider) {
    this.computeStreakUseCaseProvider = computeStreakUseCaseProvider;
  }

  @Override
  public BuildStatsUseCase get() {
    return newInstance(computeStreakUseCaseProvider.get());
  }

  public static BuildStatsUseCase_Factory create(
      Provider<ComputeStreakUseCase> computeStreakUseCaseProvider) {
    return new BuildStatsUseCase_Factory(computeStreakUseCaseProvider);
  }

  public static BuildStatsUseCase newInstance(ComputeStreakUseCase computeStreakUseCase) {
    return new BuildStatsUseCase(computeStreakUseCase);
  }
}
