package com.reversi.di

import android.content.Context
import androidx.room.Room
import com.reversi.data.local.database.ReversiDatabase
import com.reversi.data.local.database.dao.AchievementDao
import com.reversi.data.local.database.dao.ChallengeDao
import com.reversi.data.local.database.dao.EconomyDao
import com.reversi.data.local.database.dao.GameDao
import com.reversi.data.local.database.dao.ProfileDao
import com.reversi.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): ReversiDatabase =
        Room.databaseBuilder(context, ReversiDatabase::class.java, "reversi.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: ReversiDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: ReversiDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: ReversiDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: ReversiDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: ReversiDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: ReversiDatabase): ProfileDao = db.profileDao()
}
