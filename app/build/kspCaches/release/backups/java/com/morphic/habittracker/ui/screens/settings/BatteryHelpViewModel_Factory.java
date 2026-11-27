package com.morphic.habittracker.ui.screens.settings;

import com.morphic.habittracker.notifications.NotificationHelper;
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
public final class BatteryHelpViewModel_Factory implements Factory<BatteryHelpViewModel> {
  private final Provider<NotificationHelper> notificationHelperProvider;

  private BatteryHelpViewModel_Factory(Provider<NotificationHelper> notificationHelperProvider) {
    this.notificationHelperProvider = notificationHelperProvider;
  }

  @Override
  public BatteryHelpViewModel get() {
    return newInstance(notificationHelperProvider.get());
  }

  public static BatteryHelpViewModel_Factory create(
      Provider<NotificationHelper> notificationHelperProvider) {
    return new BatteryHelpViewModel_Factory(notificationHelperProvider);
  }

  public static BatteryHelpViewModel newInstance(NotificationHelper notificationHelper) {
    return new BatteryHelpViewModel(notificationHelper);
  }
}
