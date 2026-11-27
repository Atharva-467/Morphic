package com.morphic.habittracker.notifications;

import com.morphic.habittracker.core.di.IoDispatcher;
import com.morphic.habittracker.core.time.TimeProvider;
import com.morphic.habittracker.domain.repository.HabitRepository;
import com.morphic.habittracker.domain.repository.SettingsRepository;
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
public final class ReminderReceiver_MembersInjector implements MembersInjector<ReminderReceiver> {
  private final Provider<HabitRepository> habitRepositoryProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<TimeProvider> timeProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<CoroutineDispatcher> ioDispatcherProvider;

  private ReminderReceiver_MembersInjector(Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider, Provider<TimeProvider> timeProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    this.habitRepositoryProvider = habitRepositoryProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.timeProvider = timeProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.ioDispatcherProvider = ioDispatcherProvider;
  }

  @Override
  public void injectMembers(ReminderReceiver instance) {
    injectHabitRepository(instance, habitRepositoryProvider.get());
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
    injectTimeProvider(instance, timeProvider.get());
    injectNotificationHelper(instance, notificationHelperProvider.get());
    injectReminderScheduler(instance, reminderSchedulerProvider.get());
    injectIoDispatcher(instance, ioDispatcherProvider.get());
  }

  public static MembersInjector<ReminderReceiver> create(
      Provider<HabitRepository> habitRepositoryProvider,
      Provider<SettingsRepository> settingsRepositoryProvider, Provider<TimeProvider> timeProvider,
      Provider<NotificationHelper> notificationHelperProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<CoroutineDispatcher> ioDispatcherProvider) {
    return new ReminderReceiver_MembersInjector(habitRepositoryProvider, settingsRepositoryProvider, timeProvider, notificationHelperProvider, reminderSchedulerProvider, ioDispatcherProvider);
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.ReminderReceiver.habitRepository")
  public static void injectHabitRepository(ReminderReceiver instance,
      HabitRepository habitRepository) {
    instance.habitRepository = habitRepository;
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.ReminderReceiver.settingsRepository")
  public static void injectSettingsRepository(ReminderReceiver instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.ReminderReceiver.timeProvider")
  public static void injectTimeProvider(ReminderReceiver instance, TimeProvider timeProvider) {
    instance.timeProvider = timeProvider;
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.ReminderReceiver.notificationHelper")
  public static void injectNotificationHelper(ReminderReceiver instance,
      NotificationHelper notificationHelper) {
    instance.notificationHelper = notificationHelper;
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.ReminderReceiver.reminderScheduler")
  public static void injectReminderScheduler(ReminderReceiver instance,
      ReminderScheduler reminderScheduler) {
    instance.reminderScheduler = reminderScheduler;
  }

  @InjectedFieldSignature("com.morphic.habittracker.notifications.ReminderReceiver.ioDispatcher")
  @IoDispatcher
  public static void injectIoDispatcher(ReminderReceiver instance,
      CoroutineDispatcher ioDispatcher) {
    instance.ioDispatcher = ioDispatcher;
  }
}
