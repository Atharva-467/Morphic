package com.morphic.habittracker.data.repo;

import com.morphic.habittracker.data.db.AppDatabase;
import com.morphic.habittracker.data.db.dao.CompletionDao;
import com.morphic.habittracker.data.db.dao.HabitDao;
import com.morphic.habittracker.data.db.dao.ReminderTimeDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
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
public final class HabitRepositoryImpl_Factory implements Factory<HabitRepositoryImpl> {
  private final Provider<AppDatabase> databaseProvider;

  private final Provider<HabitDao> habitDaoProvider;

  private final Provider<CompletionDao> completionDaoProvider;

  private final Provider<ReminderTimeDao> reminderTimeDaoProvider;

  private HabitRepositoryImpl_Factory(Provider<AppDatabase> databaseProvider,
      Provider<HabitDao> habitDaoProvider, Provider<CompletionDao> completionDaoProvider,
      Provider<ReminderTimeDao> reminderTimeDaoProvider) {
    this.databaseProvider = databaseProvider;
    this.habitDaoProvider = habitDaoProvider;
    this.completionDaoProvider = completionDaoProvider;
    this.reminderTimeDaoProvider = reminderTimeDaoProvider;
  }

  @Override
  public HabitRepositoryImpl get() {
    return newInstance(databaseProvider.get(), habitDaoProvider.get(), completionDaoProvider.get(), reminderTimeDaoProvider.get());
  }

  public static HabitRepositoryImpl_Factory create(Provider<AppDatabase> databaseProvider,
      Provider<HabitDao> habitDaoProvider, Provider<CompletionDao> completionDaoProvider,
      Provider<ReminderTimeDao> reminderTimeDaoProvider) {
    return new HabitRepositoryImpl_Factory(databaseProvider, habitDaoProvider, completionDaoProvider, reminderTimeDaoProvider);
  }

  public static HabitRepositoryImpl newInstance(AppDatabase database, HabitDao habitDao,
      CompletionDao completionDao, ReminderTimeDao reminderTimeDao) {
    return new HabitRepositoryImpl(database, habitDao, completionDao, reminderTimeDao);
  }
}
