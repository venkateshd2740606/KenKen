package com.kenken.domain.repository

import com.kenken.domain.model.Achievement
import com.kenken.domain.model.ChallengeRecord
import com.kenken.domain.model.ChallengeType
import com.kenken.domain.model.KenKenGame
import com.kenken.domain.model.KenKenLevel
import com.kenken.domain.model.Difficulty
import com.kenken.domain.model.EconomyState
import com.kenken.domain.model.PuzzleProfile
import com.kenken.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): KenKenGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): KenKenGame
    suspend fun createTutorialGame(tutorialIndex: Int): KenKenGame?
    suspend fun createEndlessGame(wave: Int): KenKenGame
    suspend fun saveGame(game: KenKenGame): Long
    suspend fun getGame(gameId: Long): KenKenGame?
    suspend fun getInProgressGame(): KenKenGame?
    fun observeInProgressGame(): Flow<KenKenGame?>
    suspend fun completeGame(game: KenKenGame): KenKenGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): KenKenLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): KenKenGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: KenKenGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: KenKenGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.kenken.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.kenken.domain.model.UserPreferences) -> com.kenken.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
