package com.morphic.habittracker.notifications;

import com.morphic.habittracker.core.di.IoDispatcher;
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
public final class BootAndTimeChangeReceiver_MembersInjector implements MembersInjector<BootAndTimeChangeReceiver> {
  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<CoroutineDispatcher> ioDispatcherProvider;

  private BootAndTimeChangeReceiver_MembersInjector(
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.ioDispatcherProvider = ioDispatcherProvider;
  }

  @Override
  public void injectMembers(BootAndTimeChangeReceiver instance) {
    injectReminderScheduler(instance, reminderSchedulerProvider.get());
    injectIoDispatcher(instance, ioDispatcherProvider.get());
  }

  public static MembersInjector<BootAndTimeChangeReceiver> create(
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    return new BootAndTimeChangeReceiver_MembersInjector(reminderSchedulerProvider, ioDispatcherProvider);
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.BootAndTimeChangeReceiver.reminderScheduler")
  public static void injectReminderScheduler(BootAndTimeChangeReceiver instance,
      ReminderScheduler reminderScheduler) {
    instance.reminderScheduler = reminderScheduler;
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.BootAndTimeChangeReceiver.ioDispatcher")
  @IoDispatcher
  public static void injectIoDispatcher(BootAndTimeChangeReceiver instance,
      CoroutineDispatcher ioDispatcher) {
    instance.ioDispatcher = ioDispatcher;
  }
}
