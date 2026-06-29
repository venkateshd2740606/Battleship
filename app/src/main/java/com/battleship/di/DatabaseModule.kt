package com.battleship.di

import android.content.Context
import androidx.room.Room
import com.battleship.data.local.database.BattleshipDatabase
import com.battleship.data.local.database.dao.AchievementDao
import com.battleship.data.local.database.dao.ChallengeDao
import com.battleship.data.local.database.dao.EconomyDao
import com.battleship.data.local.database.dao.GameDao
import com.battleship.data.local.database.dao.ProfileDao
import com.battleship.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BattleshipDatabase =
        Room.databaseBuilder(context, BattleshipDatabase::class.java, "battleship.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: BattleshipDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: BattleshipDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: BattleshipDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: BattleshipDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: BattleshipDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: BattleshipDatabase): ProfileDao = db.profileDao()
}
