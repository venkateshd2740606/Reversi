package com.reversi.di

import com.reversi.data.repository.ChallengeRepositoryImpl
import com.reversi.data.repository.GameRepositoryImpl
import com.reversi.data.repository.PreferencesRepositoryImpl
import com.reversi.data.repository.ProgressionRepositoryImpl
import com.reversi.domain.repository.ChallengeRepository
import com.reversi.domain.repository.GameRepository
import com.reversi.domain.repository.PreferencesRepository
import com.reversi.domain.repository.ProgressionRepository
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
