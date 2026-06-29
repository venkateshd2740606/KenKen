package com.kenken.di

import com.kenken.data.repository.ChallengeRepositoryImpl
import com.kenken.data.repository.GameRepositoryImpl
import com.kenken.data.repository.PreferencesRepositoryImpl
import com.kenken.data.repository.ProgressionRepositoryImpl
import com.kenken.domain.repository.ChallengeRepository
import com.kenken.domain.repository.GameRepository
import com.kenken.domain.repository.PreferencesRepository
import com.kenken.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
