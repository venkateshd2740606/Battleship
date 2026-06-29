package com.battleship.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.battleship.data.local.database.entity.AchievementEntity
import com.battleship.data.local.database.entity.ChallengeEntity
import com.battleship.data.local.database.entity.EconomyEntity
import com.battleship.data.local.database.entity.GameEntity
import com.battleship.data.local.database.entity.ProfileEntity
import com.battleship.data.local.database.entity.StatsEntity
import com.battleship.domain.model.PuzzleArchetype
import com.battleship.domain.model.PuzzleProfile
import com.battleship.domain.model.PuzzleProfileMetrics
import com.battleship.domain.model.SkillCategory
import com.battleship.domain.model.Achievement
import com.battleship.domain.model.ChallengeRecord
import com.battleship.domain.model.ChallengeType
import com.battleship.domain.model.BattleshipGame
import com.battleship.domain.model.BattleshipLevel
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.EconomyState
import com.battleship.domain.model.GameStatus
import com.battleship.domain.model.BattleTurn
import com.battleship.domain.model.ShipDef
import com.battleship.domain.model.ShotMark
import com.battleship.domain.model.UserStats
import com.battleship.engine.BattleshipEngine

object DataMappers {
    private val gson = Gson()
    private val intListType = object : TypeToken<List<List<Int>>>() {}.type

    fun toEntity(game: BattleshipGame): GameEntity = GameEntity(
        id = game.id,
        seed = game.level.seed,
        levelNumber = game.level.levelNumber,
        difficulty = game.level.difficulty.name,
        status = game.status.name,
        tubeStateJson = gson.toJson(
            GameStateJson(
                playerFleet = game.playerFleet,
                opponentFleet = game.opponentFleet,
                playerShots = game.playerShots.map { row -> row.map { it.name } },
                opponentShots = game.opponentShots.map { row -> row.map { it.name } },
                turn = game.turn.name,
                playerShipsRemaining = game.playerShipsRemaining,
                opponentShipsRemaining = game.opponentShipsRemaining
            )
        ),
        selectedTubeId = -1,
        moves = game.moves,
        hintsUsed = game.hintsUsed,
        elapsedSeconds = game.elapsedSeconds,
        createdAt = game.createdAt,
        lastPlayedAt = game.lastPlayedAt,
        completedAt = game.completedAt,
        isTutorial = game.level.isTutorial,
        isEndless = game.level.isEndless,
        challengeType = game.level.challengeType?.name,
        challengeKey = game.level.challengeKey,
        levelJson = gson.toJson(
            LevelJson(
                boardSize = game.level.boardSize,
                shipSizes = game.level.shipSizes,
                presetOpponentShips = game.level.presetOpponentShips?.map {
                    ShipJson(it.size, it.cells)
                }
            )
        ),
        coinsEarned = game.coinsEarned,
        xpEarned = game.xpEarned
    )

    fun fromEntity(entity: GameEntity): BattleshipGame {
        val levelJson = gson.fromJson(entity.levelJson, LevelJson::class.java)
        val state = runCatching {
            gson.fromJson(entity.tubeStateJson, GameStateJson::class.java)
        }.getOrNull()

        val presetShips = levelJson.presetOpponentShips?.map { ShipDef(it.size, it.cells) }
        val level = BattleshipLevel(
            id = entity.id,
            seed = entity.seed,
            levelNumber = entity.levelNumber,
            difficulty = Difficulty.valueOf(entity.difficulty),
            boardSize = levelJson.boardSize,
            shipSizes = levelJson.shipSizes,
            presetOpponentShips = presetShips,
            isTutorial = entity.isTutorial,
            isEndless = entity.isEndless,
            challengeType = entity.challengeType?.let { ChallengeType.valueOf(it) },
            challengeKey = entity.challengeKey
        )

        if (state != null) {
            return BattleshipGame(
                id = entity.id,
                level = level,
                status = GameStatus.valueOf(entity.status),
                playerFleet = state.playerFleet,
                opponentFleet = state.opponentFleet,
                playerShots = state.playerShots.map { row ->
                    row.map { ShotMark.valueOf(it) }
                },
                opponentShots = state.opponentShots.map { row ->
                    row.map { ShotMark.valueOf(it) }
                },
                turn = runCatching { BattleTurn.valueOf(state.turn) }.getOrDefault(BattleTurn.PLAYER),
                playerShipsRemaining = state.playerShipsRemaining,
                opponentShipsRemaining = state.opponentShipsRemaining,
                moves = entity.moves,
                hintsUsed = entity.hintsUsed,
                elapsedSeconds = entity.elapsedSeconds,
                createdAt = entity.createdAt,
                lastPlayedAt = entity.lastPlayedAt,
                completedAt = entity.completedAt,
                coinsEarned = entity.coinsEarned,
                xpEarned = entity.xpEarned
            )
        }

        return BattleshipEngine.createInitialGame(level).copy(
            id = entity.id,
            status = GameStatus.valueOf(entity.status),
            moves = entity.moves,
            hintsUsed = entity.hintsUsed,
            elapsedSeconds = entity.elapsedSeconds,
            createdAt = entity.createdAt,
            lastPlayedAt = entity.lastPlayedAt,
            completedAt = entity.completedAt,
            coinsEarned = entity.coinsEarned,
            xpEarned = entity.xpEarned
        )
    }

    fun toStatsEntity(stats: UserStats): StatsEntity = StatsEntity(
        gamesPlayed = stats.gamesPlayed,
        gamesWon = stats.gamesWon,
        gamesAbandoned = stats.gamesAbandoned,
        totalPlayTimeSeconds = stats.totalPlayTimeSeconds,
        fastestTimeBeginner = stats.fastestTimeBeginner,
        fastestTimeEasy = stats.fastestTimeEasy,
        fastestTimeMedium = stats.fastestTimeMedium,
        fastestTimeHard = stats.fastestTimeHard,
        fastestTimeExpert = stats.fastestTimeExpert,
        fastestTimeMaster = stats.fastestTimeMaster,
        currentStreak = stats.currentStreak,
        longestStreak = stats.longestStreak,
        lastPlayedDate = stats.lastPlayedDate,
        xpPoints = stats.xpPoints,
        level = stats.level,
        hintsUsedTotal = stats.hintsUsedTotal,
        perfectGames = stats.perfectGames,
        poursTotal = stats.poursTotal,
        endlessHighScore = stats.endlessHighScore
    )

    fun fromStatsEntity(entity: StatsEntity?): UserStats {
        if (entity == null) return UserStats()
        return UserStats(
            gamesPlayed = entity.gamesPlayed,
            gamesWon = entity.gamesWon,
            gamesAbandoned = entity.gamesAbandoned,
            totalPlayTimeSeconds = entity.totalPlayTimeSeconds,
            fastestTimeBeginner = entity.fastestTimeBeginner,
            fastestTimeEasy = entity.fastestTimeEasy,
            fastestTimeMedium = entity.fastestTimeMedium,
            fastestTimeHard = entity.fastestTimeHard,
            fastestTimeExpert = entity.fastestTimeExpert,
            fastestTimeMaster = entity.fastestTimeMaster,
            currentStreak = entity.currentStreak,
            longestStreak = entity.longestStreak,
            lastPlayedDate = entity.lastPlayedDate,
            xpPoints = entity.xpPoints,
            level = entity.level,
            hintsUsedTotal = entity.hintsUsedTotal,
            perfectGames = entity.perfectGames,
            poursTotal = entity.poursTotal,
            endlessHighScore = entity.endlessHighScore
        )
    }

    fun toChallengeEntity(record: ChallengeRecord): ChallengeEntity = ChallengeEntity(
        key = record.key,
        type = record.type.name,
        seed = record.seed,
        difficulty = record.difficulty.name,
        isCompleted = record.isCompleted,
        completionTime = record.completionTime,
        moves = record.moves,
        rewardCoins = record.rewardCoins,
        rewardXp = record.rewardXp,
        streakDay = record.streakDay
    )

    fun fromChallengeEntity(entity: ChallengeEntity): ChallengeRecord = ChallengeRecord(
        key = entity.key,
        type = ChallengeType.valueOf(entity.type),
        seed = entity.seed,
        difficulty = Difficulty.valueOf(entity.difficulty),
        isCompleted = entity.isCompleted,
        completionTime = entity.completionTime,
        moves = entity.moves,
        rewardCoins = entity.rewardCoins,
        rewardXp = entity.rewardXp,
        streakDay = entity.streakDay
    )

    fun toEconomyEntity(state: EconomyState): EconomyEntity = EconomyEntity(
        coins = state.coins,
        totalCoinsEarned = state.totalCoinsEarned,
        totalCoinsSpent = state.totalCoinsSpent,
        unlockedThemes = gson.toJson(state.unlockedThemeIds.toList())
    )

    fun fromEconomyEntity(entity: EconomyEntity?): EconomyState {
        if (entity == null) return EconomyState()
        val type = object : TypeToken<List<String>>() {}.type
        val unlocked: List<String> = gson.fromJson(entity.unlockedThemes, type) ?: emptyList()
        return EconomyState(
            coins = entity.coins,
            totalCoinsEarned = entity.totalCoinsEarned,
            totalCoinsSpent = entity.totalCoinsSpent,
            unlockedThemeIds = unlocked.toSet()
        )
    }

    fun mergeAchievement(def: Achievement, entity: AchievementEntity?): Achievement =
        def.copy(
            isUnlocked = entity?.isUnlocked ?: false,
            unlockedAt = entity?.unlockedAt,
            progress = entity?.progress ?: 0
        )

    fun toProfileEntity(profile: PuzzleProfile): ProfileEntity = ProfileEntity(
        gamesAnalyzed = profile.metrics.gamesAnalyzed,
        totalSolveTimeSeconds = profile.metrics.totalSolveTimeSeconds,
        totalMoves = profile.metrics.totalMoves,
        totalOptimalMoves = profile.metrics.totalOptimalMoves,
        totalHintsUsed = profile.metrics.totalHintsUsed,
        fastCompletions = profile.metrics.fastCompletions,
        slowCompletions = profile.metrics.slowCompletions,
        perfectCompletions = profile.metrics.perfectCompletions,
        complexChainWins = profile.metrics.complexChainWins,
        inefficientWins = profile.metrics.inefficientWins,
        hintHeavyWins = profile.metrics.hintHeavyWins,
        archetype = profile.archetype.name,
        strength = profile.strength.name,
        weakness = profile.weakness.name,
        adaptiveColorModifier = profile.adaptiveColorModifier
    )

    fun fromProfileEntity(entity: ProfileEntity?): PuzzleProfile {
        if (entity == null) return PuzzleProfile()
        val metrics = PuzzleProfileMetrics(
            gamesAnalyzed = entity.gamesAnalyzed,
            totalSolveTimeSeconds = entity.totalSolveTimeSeconds,
            totalMoves = entity.totalMoves,
            totalOptimalMoves = entity.totalOptimalMoves,
            totalHintsUsed = entity.totalHintsUsed,
            fastCompletions = entity.fastCompletions,
            slowCompletions = entity.slowCompletions,
            perfectCompletions = entity.perfectCompletions,
            complexChainWins = entity.complexChainWins,
            inefficientWins = entity.inefficientWins,
            hintHeavyWins = entity.hintHeavyWins
        )
        return PuzzleProfile(
            metrics = metrics,
            archetype = runCatching { PuzzleArchetype.valueOf(entity.archetype) }
                .getOrDefault(PuzzleArchetype.EXPLORER),
            strength = runCatching { SkillCategory.valueOf(entity.strength) }
                .getOrDefault(SkillCategory.PATTERN_RECOGNITION),
            weakness = runCatching { SkillCategory.valueOf(entity.weakness) }
                .getOrDefault(SkillCategory.TIME_PRESSURE),
            adaptiveColorModifier = entity.adaptiveColorModifier
        )
    }

    data class LevelJson(
        val boardSize: Int,
        val shipSizes: List<Int>,
        val presetOpponentShips: List<ShipJson>?
    )

    data class ShipJson(val size: Int, val cells: List<Pair<Int, Int>>)

    data class GameStateJson(
        val playerFleet: List<List<Int>>,
        val opponentFleet: List<List<Int>>,
        val playerShots: List<List<String>>,
        val opponentShots: List<List<String>>,
        val turn: String,
        val playerShipsRemaining: Int,
        val opponentShipsRemaining: Int
    )
}
