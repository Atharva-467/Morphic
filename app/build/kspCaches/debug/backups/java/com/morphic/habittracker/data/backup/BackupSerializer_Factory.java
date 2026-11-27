package com.morphic.habittracker.data.backup;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.serialization.json.Json;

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
public final class BackupSerializer_Factory implements Factory<BackupSerializer> {
  private final Provider<Json> jsonProvider;

  private BackupSerializer_Factory(Provider<Json> jsonProvider) {
    this.jsonProvider = jsonProvider;
  }

  @Override
  public BackupSerializer get() {
    return newInstance(jsonProvider.get());
  }

  public static BackupSerializer_Factory create(Provider<Json> jsonProvider) {
    return new BackupSerializer_Factory(jsonProvider);
  }

  public static BackupSerializer newInstance(Json json) {
    return new BackupSerializer(json);
  }
}
