package com.indpro.calendarapp.di

import com.indpro.calendarapp.data.repository.AuthRepositoryImpl
import com.indpro.calendarapp.data.repository.EventRepositoryImpl
import com.indpro.calendarapp.data.repository.SyncRepositoryImpl
import com.indpro.calendarapp.domain.repository.AuthRepository
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.repository.SyncRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSyncRepository(impl: SyncRepositoryImpl): SyncRepository
}
