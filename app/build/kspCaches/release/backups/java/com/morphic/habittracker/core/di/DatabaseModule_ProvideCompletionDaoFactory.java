package com.morphic.habittracker.core.di;

import com.morphic.habittracker.data.db.AppDatabase;
import com.morphic.habittracker.data.db.dao.CompletionDao;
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
public final class DatabaseModule_ProvideCompletionDaoFactory implements Factory<CompletionDao> {
  private final Provider<AppDatabase> databaseProvider;

  private DatabaseModule_ProvideCompletionDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public CompletionDao get() {
    return provideCompletionDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideCompletionDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvideCompletionDaoFactory(databaseProvider);
  }

  public static CompletionDao provideCompletionDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideCompletionDao(database));
  }
}
