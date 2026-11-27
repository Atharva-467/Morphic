package com.morphic.habittracker.timer;

import com.morphic.habittracker.core.di.IoDispatcher;
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineDispatcher;

@QualifierMetadata("com.morphic.habittracker.core.di.IoDispatcher")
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
public final class StudyTimerService_MembersInjector implements MembersInjector<StudyTimerService> {
  private final Provider<StudyTimerManager> timerManagerProvider;

  private final Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider;

  private final Provider<CoroutineDispatcher> ioDispatcherProvider;

  private StudyTimerService_MembersInjector(Provider<StudyTimerManager> timerManagerProvider,
      Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    this.timerManagerProvider = timerManagerProvider;
    this.logTimedStudyUseCaseProvider = logTimedStudyUseCaseProvider;
    this.ioDispatcherProvider = ioDispatcherProvider;
  }

  @Override
  public void injectMembers(StudyTimerService instance) {
    injectTimerManager(instance, timerManagerProvider.get());
    injectLogTimedStudyUseCase(instance, logTimedStudyUseCaseProvider.get());
    injectIoDispatcher(instance, ioDispatcherProvider.get());
  }

  public static MembersInjector<StudyTimerService> create(
      Provider<StudyTimerManager> timerManagerProvider,
      Provider<LogTimedStudyUseCase> logTimedStudyUseCaseProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    return new StudyTimerService_MembersInjector(timerManagerProvider, logTimedStudyUseCaseProvider, ioDispatcherProvider);
  }

  @InjectedFieldSignature("com.morphic.habittracker.timer.StudyTimerService.timerManager")
  public static void injectTimerManager(StudyTimerService instance,
      StudyTimerManager timerManager) {
    instance.timerManager = timerManager;
  }

  @InjectedFieldSignature("com.morphic.habittracker.timer.StudyTimerService.logTimedStudyUseCase")
  public static void injectLogTimedStudyUseCase(StudyTimerService instance,
      LogTimedStudyUseCase logTimedStudyUseCase) {
    instance.logTimedStudyUseCase = logTimedStudyUseCase;
  }

  @InjectedFieldSignature("com.morphic.habittracker.timer.StudyTimerService.ioDispatcher")
  @IoDispatcher
  public static void injectIoDispatcher(StudyTimerService instance,
      CoroutineDispatcher ioDispatcher) {
    instance.ioDispatcher = ioDispatcher;
  }
}
