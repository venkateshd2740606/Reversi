package com.reversi.domain.repository

import com.reversi.domain.model.Achievement
import com.reversi.domain.model.ChallengeRecord
import com.reversi.domain.model.ChallengeType
import com.reversi.domain.model.ReversiGame
import com.reversi.domain.model.ReversiLevel
import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.EconomyState
import com.reversi.domain.model.PuzzleProfile
import com.reversi.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): ReversiGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): ReversiGame
    suspend fun createTutorialGame(tutorialIndex: Int): ReversiGame?
    suspend fun createEndlessGame(wave: Int): ReversiGame
    suspend fun saveGame(game: ReversiGame): Long
    suspend fun getGame(gameId: Long): ReversiGame?
    suspend fun getInProgressGame(): ReversiGame?
    fun observeInProgressGame(): Flow<ReversiGame?>
    suspend fun completeGame(game: ReversiGame): ReversiGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): ReversiLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): ReversiGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: ReversiGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: ReversiGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.reversi.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.reversi.domain.model.UserPreferences) -> com.reversi.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
