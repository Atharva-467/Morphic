package com.morphic.habittracker;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class MorphicApplication_MembersInjector implements MembersInjector<MorphicApplication> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private MorphicApplication_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  @Override
  public void injectMembers(MorphicApplication instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  public static MembersInjector<MorphicApplication> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new MorphicApplication_MembersInjector(workerFactoryProvider);
  }

  @InjectedFieldSignature("com.morphic.habittracker.MorphicApplication.workerFactory")
  public static void injectWorkerFactory(MorphicApplication instance,
      HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
