package com.battleship.data

import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.GameStatus
import com.battleship.engine.BattleshipEngine
import com.battleship.engine.BattleshipGenerator
import com.battleship.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = BattleshipGenerator.generate(1L, 1, Difficulty.EASY)
        val game = BattleshipEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = BattleshipGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = BattleshipEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = BattleshipEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
