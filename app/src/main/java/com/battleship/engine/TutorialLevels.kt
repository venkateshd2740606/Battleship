package com.battleship.engine

import com.battleship.domain.model.BattleshipLevel
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.ShipDef

object TutorialLevels {

    val all: List<BattleshipLevel> = listOf(
        level1TinyBoard(),
        level2OneShip(),
        level3TwoShips(),
        level4StandardSmall(),
        level5Challenge()
    )

    fun getTutorialLevel(index: Int): BattleshipLevel? = all.getOrNull(index)

    private fun level1TinyBoard(): BattleshipLevel = BattleshipLevel(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        boardSize = 6,
        shipSizes = listOf(2),
        presetOpponentShips = listOf(ShipDef(2, listOf(2 to 1, 2 to 2)))
    )

    private fun level2OneShip(): BattleshipLevel = BattleshipLevel(
        seed = 2,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        boardSize = 6,
        shipSizes = listOf(3),
        presetOpponentShips = listOf(ShipDef(3, listOf(1 to 2, 2 to 2, 3 to 2)))
    )

    private fun level3TwoShips(): BattleshipLevel = BattleshipLevel(
        seed = 3,
        levelNumber = 3,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        boardSize = 8,
        shipSizes = listOf(3, 2),
        presetOpponentShips = listOf(
            ShipDef(3, listOf(0 to 0, 0 to 1, 0 to 2)),
            ShipDef(2, listOf(4 to 4, 4 to 5))
        )
    )

    private fun level4StandardSmall(): BattleshipLevel = BattleshipLevel(
        seed = 4,
        levelNumber = 4,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        boardSize = 8,
        shipSizes = listOf(4, 3, 2)
    )

    private fun level5Challenge(): BattleshipLevel = BattleshipLevel(
        seed = 5,
        levelNumber = 5,
        difficulty = Difficulty.MEDIUM,
        isTutorial = true,
        boardSize = 10,
        shipSizes = BattleshipLevel.STANDARD_SHIPS
    )
}
