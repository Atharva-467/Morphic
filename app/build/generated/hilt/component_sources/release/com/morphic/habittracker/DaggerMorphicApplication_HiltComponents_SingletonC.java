package com.morphic.habittracker;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.morphic.habittracker.core.di.AppModule_ProvideJsonFactory;
import com.morphic.habittracker.core.di.DatabaseModule_ProvideAppDatabaseFactory;
import com.morphic.habittracker.core.di.DatabaseModule_ProvideCompletionDaoFactory;
import com.morphic.habittracker.core.di.DatabaseModule_ProvideHabitDaoFactory;
import com.morphic.habittracker.core.di.DatabaseModule_ProvidePreferencesDataStoreFactory;
import com.morphic.habittracker.core.di.DatabaseModule_ProvideReminderTimeDaoFactory;
import com.morphic.habittracker.core.di.DispatcherModule_ProvideIoDispatcherFactory;
import com.morphic.habittracker.core.di.TimeModule_Companion_ProvideSystemClockFactory;
import com.morphic.habittracker.core.time.SystemTimeProvider;
import com.morphic.habittracker.data.backup.BackupManager;
import com.morphic.habittracker.data.backup.BackupReminderWorker;
import com.morphic.habittracker.data.backup.BackupReminderWorker_AssistedFactory;
import com.morphic.habittracker.data.backup.BackupSerializer;
import com.morphic.habittracker.data.datastore.SettingsDataStore;
import com.morphic.habittracker.data.db.AppDatabase;
import com.morphic.habittracker.data.db.dao.CompletionDao;
import com.morphic.habittracker.data.db.dao.HabitDao;
import com.morphic.habittracker.data.db.dao.ReminderTimeDao;
import com.morphic.habittracker.data.repo.HabitRepositoryImpl;
import com.morphic.habittracker.data.repo.SettingsRepositoryImpl;
import com.morphic.habittracker.domain.usecase.BuildStatsUseCase;
import com.morphic.habittracker.domain.usecase.ComputeStreakUseCase;
import com.morphic.habittracker.domain.usecase.GetTodayHabitsUseCase;
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase;
import com.morphic.habittracker.domain.usecase.ToggleCompletionUseCase;
import com.morphic.habittracker.notifications.BootAndTimeChangeReceiver;
import com.morphic.habittracker.notifications.BootAndTimeChangeReceiver_MembersInjector;
import com.morphic.habittracker.notifications.NotificationHelper;
import com.morphic.habittracker.notifications.ReminderActionReceiver;
import com.morphic.habittracker.notifications.ReminderActionReceiver_MembersInjector;
import com.morphic.habittracker.notifications.ReminderReceiver;
import com.morphic.habittracker.notifications.ReminderReceiver_MembersInjector;
import com.morphic.habittracker.notifications.ReminderScheduler;
import com.morphic.habittracker.timer.StudyTimerManager;
import com.morphic.habittracker.timer.StudyTimerService;
import com.morphic.habittracker.timer.StudyTimerService_MembersInjector;
import com.morphic.habittracker.ui.screens.detail.HabitDetailViewModel;
import com.morphic.habittracker.ui.screens.detail.HabitDetailViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.detail.HabitDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.detail.HabitDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.morphic.habittracker.ui.screens.editor.HabitEditorViewModel;
import com.morphic.habittracker.ui.screens.editor.HabitEditorViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.editor.HabitEditorViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.editor.HabitEditorViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.morphic.habittracker.ui.screens.settings.BatteryHelpViewModel;
import com.morphic.habittracker.ui.screens.settings.BatteryHelpViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.settings.BatteryHelpViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.settings.BatteryHelpViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.morphic.habittracker.ui.screens.settings.SettingsViewModel;
import com.morphic.habittracker.ui.screens.settings.SettingsViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.morphic.habittracker.ui.screens.stats.StatsViewModel;
import com.morphic.habittracker.ui.screens.stats.StatsViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.stats.StatsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.stats.StatsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.morphic.habittracker.ui.screens.timer.StudyTimerViewModel;
import com.morphic.habittracker.ui.screens.timer.StudyTimerViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.timer.StudyTimerViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.timer.StudyTimerViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.morphic.habittracker.ui.screens.today.TodayViewModel;
import com.morphic.habittracker.ui.screens.today.TodayViewModel_HiltModules;
import com.morphic.habittracker.ui.screens.today.TodayViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.morphic.habittracker.ui.screens.today.TodayViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SingleCheck;
import java.time.Clock;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import kotlinx.serialization.json.Json;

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
public final class DaggerMorphicApplication_HiltComponents_SingletonC {
  private DaggerMorphicApplication_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public MorphicApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements MorphicApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements MorphicApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements MorphicApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements MorphicApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements MorphicApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements MorphicApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements MorphicApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public MorphicApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends MorphicApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends MorphicApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends MorphicApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends MorphicApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    Map keySetMapOfClassOfAndBooleanBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, Boolean>newMapBuilder(8);
      mapBuilder.put(BatteryHelpViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, BatteryHelpViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(HabitDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HabitDetailViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(HabitEditorViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HabitEditorViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(MainViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MainViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(StatsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, StatsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(StudyTimerViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, StudyTimerViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(TodayViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TodayViewModel_HiltModules.KeyModule.provide());
      return mapBuilder.build();
    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(keySetMapOfClassOfAndBooleanBuilder());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends MorphicApplication_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<BatteryHelpViewModel> batteryHelpViewModelProvider;

    Provider<HabitDetailViewModel> habitDetailViewModelProvider;

    Provider<HabitEditorViewModel> habitEditorViewModelProvider;

    Provider<MainViewModel> mainViewModelProvider;

    Provider<SettingsViewModel> settingsViewModelProvider;

    Provider<StatsViewModel> statsViewModelProvider;

    Provider<StudyTimerViewModel> studyTimerViewModelProvider;

    Provider<TodayViewModel> todayViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    BuildStatsUseCase buildStatsUseCase() {
      return new BuildStatsUseCase(new ComputeStreakUseCase());
    }

    LogTimedStudyUseCase logTimedStudyUseCase() {
      return new LogTimedStudyUseCase(singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.systemTimeProvider.get());
    }

    GetTodayHabitsUseCase getTodayHabitsUseCase() {
      return new GetTodayHabitsUseCase(new ComputeStreakUseCase());
    }

    ToggleCompletionUseCase toggleCompletionUseCase() {
      return new ToggleCompletionUseCase(singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.systemTimeProvider.get());
    }

    Map hiltViewModelMapMapOfClassOfAndProviderOfViewModelBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(8);
      mapBuilder.put(BatteryHelpViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (batteryHelpViewModelProvider)));
      mapBuilder.put(HabitDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (habitDetailViewModelProvider)));
      mapBuilder.put(HabitEditorViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (habitEditorViewModelProvider)));
      mapBuilder.put(MainViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (mainViewModelProvider)));
      mapBuilder.put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (settingsViewModelProvider)));
      mapBuilder.put(StatsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (statsViewModelProvider)));
      mapBuilder.put(StudyTimerViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (studyTimerViewModelProvider)));
      mapBuilder.put(TodayViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (todayViewModelProvider)));
      return mapBuilder.build();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.batteryHelpViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.habitDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.habitEditorViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.mainViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.statsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.studyTimerViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.todayViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(hiltViewModelMapMapOfClassOfAndProviderOfViewModelBuilder());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.morphic.habittracker.ui.screens.settings.BatteryHelpViewModel
          return (T) new BatteryHelpViewModel(singletonCImpl.notificationHelperProvider.get());

          case 1: // com.morphic.habittracker.ui.screens.detail.HabitDetailViewModel
          return (T) new HabitDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), viewModelCImpl.buildStatsUseCase(), viewModelCImpl.logTimedStudyUseCase(), singletonCImpl.reminderSchedulerProvider.get(), singletonCImpl.systemTimeProvider.get());

          case 2: // com.morphic.habittracker.ui.screens.editor.HabitEditorViewModel
          return (T) new HabitEditorViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.reminderSchedulerProvider.get(), singletonCImpl.notificationHelperProvider.get(), singletonCImpl.systemTimeProvider.get());

          case 3: // com.morphic.habittracker.MainViewModel
          return (T) new MainViewModel(singletonCImpl.settingsRepositoryImplProvider.get());

          case 4: // com.morphic.habittracker.ui.screens.settings.SettingsViewModel
          return (T) new SettingsViewModel(singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.backupManagerProvider.get(), singletonCImpl.notificationHelperProvider.get(), singletonCImpl.reminderSchedulerProvider.get());

          case 5: // com.morphic.habittracker.ui.screens.stats.StatsViewModel
          return (T) new StatsViewModel(singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), viewModelCImpl.buildStatsUseCase(), singletonCImpl.systemTimeProvider.get());

          case 6: // com.morphic.habittracker.ui.screens.timer.StudyTimerViewModel
          return (T) new StudyTimerViewModel(viewModelCImpl.savedStateHandle, ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.studyTimerManagerProvider.get(), singletonCImpl.systemTimeProvider.get());

          case 7: // com.morphic.habittracker.ui.screens.today.TodayViewModel
          return (T) new TodayViewModel(singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), viewModelCImpl.getTodayHabitsUseCase(), viewModelCImpl.toggleCompletionUseCase(), viewModelCImpl.logTimedStudyUseCase(), singletonCImpl.systemTimeProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends MorphicApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends MorphicApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    LogTimedStudyUseCase logTimedStudyUseCase() {
      return new LogTimedStudyUseCase(singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.systemTimeProvider.get());
    }

    @Override
    public void injectStudyTimerService(StudyTimerService studyTimerService) {
      injectStudyTimerService2(studyTimerService);
    }

    private StudyTimerService injectStudyTimerService2(StudyTimerService instance) {
      StudyTimerService_MembersInjector.injectTimerManager(instance, singletonCImpl.studyTimerManagerProvider.get());
      StudyTimerService_MembersInjector.injectLogTimedStudyUseCase(instance, logTimedStudyUseCase());
      StudyTimerService_MembersInjector.injectIoDispatcher(instance, DispatcherModule_ProvideIoDispatcherFactory.provideIoDispatcher());
      return instance;
    }
  }

  private static final class SingletonCImpl extends MorphicApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<AppDatabase> provideAppDatabaseProvider;

    Provider<HabitRepositoryImpl> habitRepositoryImplProvider;

    Provider<DataStore<Preferences>> providePreferencesDataStoreProvider;

    Provider<SettingsDataStore> settingsDataStoreProvider;

    Provider<SettingsRepositoryImpl> settingsRepositoryImplProvider;

    Provider<NotificationHelper> notificationHelperProvider;

    Provider<Clock> provideSystemClockProvider;

    Provider<SystemTimeProvider> systemTimeProvider;

    Provider<BackupReminderWorker_AssistedFactory> backupReminderWorker_AssistedFactoryProvider;

    Provider<ReminderScheduler> reminderSchedulerProvider;

    Provider<Json> provideJsonProvider;

    Provider<BackupSerializer> backupSerializerProvider;

    Provider<BackupManager> backupManagerProvider;

    Provider<StudyTimerManager> studyTimerManagerProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    HabitDao habitDao() {
      return DatabaseModule_ProvideHabitDaoFactory.provideHabitDao(provideAppDatabaseProvider.get());
    }

    CompletionDao completionDao() {
      return DatabaseModule_ProvideCompletionDaoFactory.provideCompletionDao(provideAppDatabaseProvider.get());
    }

    ReminderTimeDao reminderTimeDao() {
      return DatabaseModule_ProvideReminderTimeDaoFactory.provideReminderTimeDao(provideAppDatabaseProvider.get());
    }

    Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return Collections.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>singletonMap("com.morphic.habittracker.data.backup.BackupReminderWorker", ((Provider) (backupReminderWorker_AssistedFactoryProvider)));
    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideAppDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(singletonCImpl, 2));
      this.habitRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<HabitRepositoryImpl>(singletonCImpl, 1));
      this.providePreferencesDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<DataStore<Preferences>>(singletonCImpl, 5));
      this.settingsDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<SettingsDataStore>(singletonCImpl, 4));
      this.settingsRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepositoryImpl>(singletonCImpl, 3));
      this.notificationHelperProvider = DoubleCheck.provider(new SwitchingProvider<NotificationHelper>(singletonCImpl, 6));
      this.provideSystemClockProvider = DoubleCheck.provider(new SwitchingProvider<Clock>(singletonCImpl, 8));
      this.systemTimeProvider = DoubleCheck.provider(new SwitchingProvider<SystemTimeProvider>(singletonCImpl, 7));
      this.backupReminderWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<BackupReminderWorker_AssistedFactory>(singletonCImpl, 0));
      this.reminderSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<ReminderScheduler>(singletonCImpl, 9));
      this.provideJsonProvider = DoubleCheck.provider(new SwitchingProvider<Json>(singletonCImpl, 12));
      this.backupSerializerProvider = DoubleCheck.provider(new SwitchingProvider<BackupSerializer>(singletonCImpl, 11));
      this.backupManagerProvider = DoubleCheck.provider(new SwitchingProvider<BackupManager>(singletonCImpl, 10));
      this.studyTimerManagerProvider = DoubleCheck.provider(new SwitchingProvider<StudyTimerManager>(singletonCImpl, 13));
    }

    @Override
    public void injectMorphicApplication(MorphicApplication morphicApplication) {
      injectMorphicApplication2(morphicApplication);
    }

    @Override
    public void injectBootAndTimeChangeReceiver(
        BootAndTimeChangeReceiver bootAndTimeChangeReceiver) {
      injectBootAndTimeChangeReceiver2(bootAndTimeChangeReceiver);
    }

    @Override
    public void injectReminderActionReceiver(ReminderActionReceiver reminderActionReceiver) {
      injectReminderActionReceiver2(reminderActionReceiver);
    }

    @Override
    public void injectReminderReceiver(ReminderReceiver reminderReceiver) {
      injectReminderReceiver2(reminderReceiver);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private MorphicApplication injectMorphicApplication2(MorphicApplication instance) {
      MorphicApplication_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      return instance;
    }

    private BootAndTimeChangeReceiver injectBootAndTimeChangeReceiver2(
        BootAndTimeChangeReceiver instance2) {
      BootAndTimeChangeReceiver_MembersInjector.injectReminderScheduler(instance2, reminderSchedulerProvider.get());
      BootAndTimeChangeReceiver_MembersInjector.injectIoDispatcher(instance2, DispatcherModule_ProvideIoDispatcherFactory.provideIoDispatcher());
      return instance2;
    }

    private ReminderActionReceiver injectReminderActionReceiver2(ReminderActionReceiver instance3) {
      ReminderActionReceiver_MembersInjector.injectHabitRepository(instance3, habitRepositoryImplProvider.get());
      ReminderActionReceiver_MembersInjector.injectSettingsRepository(instance3, settingsRepositoryImplProvider.get());
      ReminderActionReceiver_MembersInjector.injectTimeProvider(instance3, systemTimeProvider.get());
      ReminderActionReceiver_MembersInjector.injectNotificationHelper(instance3, notificationHelperProvider.get());
      ReminderActionReceiver_MembersInjector.injectReminderScheduler(instance3, reminderSchedulerProvider.get());
      ReminderActionReceiver_MembersInjector.injectIoDispatcher(instance3, DispatcherModule_ProvideIoDispatcherFactory.provideIoDispatcher());
      return instance3;
    }

    private ReminderReceiver injectReminderReceiver2(ReminderReceiver instance4) {
      ReminderReceiver_MembersInjector.injectHabitRepository(instance4, habitRepositoryImplProvider.get());
      ReminderReceiver_MembersInjector.injectSettingsRepository(instance4, settingsRepositoryImplProvider.get());
      ReminderReceiver_MembersInjector.injectTimeProvider(instance4, systemTimeProvider.get());
      ReminderReceiver_MembersInjector.injectNotificationHelper(instance4, notificationHelperProvider.get());
      ReminderReceiver_MembersInjector.injectReminderScheduler(instance4, reminderSchedulerProvider.get());
      ReminderReceiver_MembersInjector.injectIoDispatcher(instance4, DispatcherModule_ProvideIoDispatcherFactory.provideIoDispatcher());
      return instance4;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.morphic.habittracker.data.backup.BackupReminderWorker_AssistedFactory
          return (T) new BackupReminderWorker_AssistedFactory() {
            @Override
            public BackupReminderWorker create(Context appContext, WorkerParameters workerParams) {
              return new BackupReminderWorker(appContext, workerParams, singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.notificationHelperProvider.get(), singletonCImpl.systemTimeProvider.get());
            }
          };

          case 1: // com.morphic.habittracker.data.repo.HabitRepositoryImpl
          return (T) new HabitRepositoryImpl(singletonCImpl.provideAppDatabaseProvider.get(), singletonCImpl.habitDao(), singletonCImpl.completionDao(), singletonCImpl.reminderTimeDao());

          case 2: // com.morphic.habittracker.data.db.AppDatabase
          return (T) DatabaseModule_ProvideAppDatabaseFactory.provideAppDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.morphic.habittracker.data.repo.SettingsRepositoryImpl
          return (T) new SettingsRepositoryImpl(singletonCImpl.settingsDataStoreProvider.get());

          case 4: // com.morphic.habittracker.data.datastore.SettingsDataStore
          return (T) new SettingsDataStore(singletonCImpl.providePreferencesDataStoreProvider.get());

          case 5: // androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>
          return (T) DatabaseModule_ProvidePreferencesDataStoreFactory.providePreferencesDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 6: // com.morphic.habittracker.notifications.NotificationHelper
          return (T) new NotificationHelper(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 7: // com.morphic.habittracker.core.time.SystemTimeProvider
          return (T) new SystemTimeProvider(singletonCImpl.provideSystemClockProvider.get());

          case 8: // java.time.Clock
          return (T) TimeModule_Companion_ProvideSystemClockFactory.provideSystemClock();

          case 9: // com.morphic.habittracker.notifications.ReminderScheduler
          return (T) new ReminderScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.systemTimeProvider.get());

          case 10: // com.morphic.habittracker.data.backup.BackupManager
          return (T) new BackupManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.habitRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.backupSerializerProvider.get(), singletonCImpl.reminderSchedulerProvider.get(), singletonCImpl.systemTimeProvider.get(), DispatcherModule_ProvideIoDispatcherFactory.provideIoDispatcher());

          case 11: // com.morphic.habittracker.data.backup.BackupSerializer
          return (T) new BackupSerializer(singletonCImpl.provideJsonProvider.get());

          case 12: // kotlinx.serialization.json.Json
          return (T) AppModule_ProvideJsonFactory.provideJson();

          case 13: // com.morphic.habittracker.timer.StudyTimerManager
          return (T) new StudyTimerManager(singletonCImpl.systemTimeProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
