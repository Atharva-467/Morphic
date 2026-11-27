package com.morphic.habittracker.core.di

import com.morphic.habittracker.core.time.SystemTimeProvider
import com.morphic.habittracker.core.time.TimeProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TimeModule {

    @Binds
    @Singleton
    abstract fun bindTimeProvider(impl: SystemTimeProvider): TimeProvider

    companion object {
        @Provides
        @Singleton
        fun provideSystemClock(): Clock = Clock.systemDefaultZone()
    }
}
