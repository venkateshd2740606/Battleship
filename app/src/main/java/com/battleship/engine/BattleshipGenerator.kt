package com.battleship.engine

import com.battleship.domain.model.BattleshipLevel
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.GenerationProfile
import com.battleship.domain.model.ShipDef

object BattleshipGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): BattleshipLevel {
        val level = buildLevel(seed, levelNumber, difficulty, generationProfile)
        return if (BattleshipEngine.validateLevel(level)) level else TutorialLevels.getTutorialLevel(0)!!.copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            isTutorial = false,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(seed: Long, levelNumber: Int, difficulty: Difficulty): BattleshipLevel =
        generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Battleship Level\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): BattleshipLevel {
        val boardSize = when (difficulty) {
            Difficulty.BEGINNER -> 8
            Difficulty.EASY -> 9
            else -> BattleshipLevel.DEFAULT_BOARD_SIZE
        }
        val ships = when (difficulty) {
            Difficulty.BEGINNER -> listOf(3, 2)
            Difficulty.EASY -> listOf(4, 3, 2)
            Difficulty.MEDIUM -> listOf(5, 4, 3)
            Difficulty.HARD -> BattleshipLevel.STANDARD_SHIPS.drop(1)
            else -> BattleshipLevel.STANDARD_SHIPS
        }
        return BattleshipLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            boardSize = boardSize,
            shipSizes = ships,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }
}
