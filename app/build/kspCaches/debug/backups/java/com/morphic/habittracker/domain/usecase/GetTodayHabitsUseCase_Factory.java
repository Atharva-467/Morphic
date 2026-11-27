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
public final class GetTodayHabitsUseCase_Factory implements Factory<GetTodayHabitsUseCase> {
  private final Provider<ComputeStreakUseCase> computeStreakUseCaseProvider;

  private GetTodayHabitsUseCase_Factory(
      Provider<ComputeStreakUseCase> computeStreakUseCaseProvider) {
    this.computeStreakUseCaseProvider = computeStreakUseCaseProvider;
  }

  @Override
  public GetTodayHabitsUseCase get() {
    return newInstance(computeStreakUseCaseProvider.get());
  }

  public static GetTodayHabitsUseCase_Factory create(
      Provider<ComputeStreakUseCase> computeStreakUseCaseProvider) {
    return new GetTodayHabitsUseCase_Factory(computeStreakUseCaseProvider);
  }

  public static GetTodayHabitsUseCase newInstance(ComputeStreakUseCase computeStreakUseCase) {
    return new GetTodayHabitsUseCase(computeStreakUseCase);
  }
}
