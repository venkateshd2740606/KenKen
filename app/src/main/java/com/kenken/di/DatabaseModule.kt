package com.kenken.di

import android.content.Context
import androidx.room.Room
import com.kenken.data.local.database.KenKenDatabase
import com.kenken.data.local.database.dao.AchievementDao
import com.kenken.data.local.database.dao.ChallengeDao
import com.kenken.data.local.database.dao.EconomyDao
import com.kenken.data.local.database.dao.GameDao
import com.kenken.data.local.database.dao.ProfileDao
import com.kenken.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): KenKenDatabase =
        Room.databaseBuilder(context, KenKenDatabase::class.java, "kenken.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: KenKenDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: KenKenDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: KenKenDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: KenKenDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: KenKenDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: KenKenDatabase): ProfileDao = db.profileDao()
}
