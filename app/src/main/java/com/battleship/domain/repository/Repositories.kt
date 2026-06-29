package com.battleship.domain.repository

import com.battleship.domain.model.Achievement
import com.battleship.domain.model.ChallengeRecord
import com.battleship.domain.model.ChallengeType
import com.battleship.domain.model.BattleshipGame
import com.battleship.domain.model.BattleshipLevel
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.EconomyState
import com.battleship.domain.model.PuzzleProfile
import com.battleship.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): BattleshipGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): BattleshipGame
    suspend fun createTutorialGame(tutorialIndex: Int): BattleshipGame?
    suspend fun createEndlessGame(wave: Int): BattleshipGame
    suspend fun saveGame(game: BattleshipGame): Long
    suspend fun getGame(gameId: Long): BattleshipGame?
    suspend fun getInProgressGame(): BattleshipGame?
    fun observeInProgressGame(): Flow<BattleshipGame?>
    suspend fun completeGame(game: BattleshipGame): BattleshipGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): BattleshipLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): BattleshipGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: BattleshipGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: BattleshipGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.battleship.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.battleship.domain.model.UserPreferences) -> com.battleship.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
