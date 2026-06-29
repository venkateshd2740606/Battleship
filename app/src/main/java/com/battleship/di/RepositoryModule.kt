package com.battleship.di

import com.battleship.data.repository.ChallengeRepositoryImpl
import com.battleship.data.repository.GameRepositoryImpl
import com.battleship.data.repository.PreferencesRepositoryImpl
import com.battleship.data.repository.ProgressionRepositoryImpl
import com.battleship.domain.repository.ChallengeRepository
import com.battleship.domain.repository.GameRepository
import com.battleship.domain.repository.PreferencesRepository
import com.battleship.domain.repository.ProgressionRepository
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
