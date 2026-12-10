package com.finora.app.di

import com.finora.app.data.repository.AccountRepositoryImpl
import com.finora.app.data.repository.AuthRepositoryImpl
import com.finora.app.data.repository.ConfigRepositoryImpl
import com.finora.app.data.repository.LedgerRepositoryImpl
import com.finora.app.data.repository.ScheduleRepositoryImpl
import com.finora.app.domain.repository.AccountRepository
import com.finora.app.domain.repository.AuthRepository
import com.finora.app.domain.repository.ConfigRepository
import com.finora.app.domain.repository.LedgerRepository
import com.finora.app.domain.repository.ScheduleRepository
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
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    @Binds
    @Singleton
    abstract fun bindLedgerRepository(impl: LedgerRepositoryImpl): LedgerRepository

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(impl: ScheduleRepositoryImpl): ScheduleRepository

    @Binds
    @Singleton
    abstract fun bindConfigRepository(impl: ConfigRepositoryImpl): ConfigRepository
}
