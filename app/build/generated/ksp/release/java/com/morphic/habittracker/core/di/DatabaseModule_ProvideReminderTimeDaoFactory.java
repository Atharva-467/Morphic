package com.morphic.habittracker.core.di;

import com.morphic.habittracker.data.db.AppDatabase;
import com.morphic.habittracker.data.db.dao.ReminderTimeDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideReminderTimeDaoFactory implements Factory<ReminderTimeDao> {
  private final Provider<AppDatabase> databaseProvider;

  private DatabaseModule_ProvideReminderTimeDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ReminderTimeDao get() {
    return provideReminderTimeDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideReminderTimeDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvideReminderTimeDaoFactory(databaseProvider);
  }

  public static ReminderTimeDao provideReminderTimeDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideReminderTimeDao(database));
  }
}
