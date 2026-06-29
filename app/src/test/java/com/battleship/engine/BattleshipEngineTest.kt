package com.battleship.engine

import com.battleship.domain.model.BattleTurn
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.GameStatus
import com.battleship.domain.model.ShotMark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BattleshipEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(BattleshipEngine.validateLevel(level))
    }

    @Test
    fun createInitialGame_placesFleets() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        val game = BattleshipEngine.createInitialGame(level)
        assertEquals(BattleTurn.PLAYER, game.turn)
        assertEquals(1, game.opponentShipsRemaining)
    }

    @Test
    fun playerFire_marksShot() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        val game = BattleshipEngine.createInitialGame(level)
        val updated = BattleshipEngine.playerFire(game, 2, 2)
        assertTrue(updated.playerShots[2][2] != ShotMark.UNKNOWN)
        assertEquals(BattleTurn.PLAYER, updated.turn)
    }

    @Test
    fun parseFirePayload_readsP2PFormat() {
        val coords = BattleshipEngine.parseFirePayload("fire:3,4")
        assertNotNull(coords)
        assertEquals(3 to 4, coords)
    }

    @Test
    fun generatedLevel_isValid() {
        val level = BattleshipGenerator.generate(999L, 1, Difficulty.EASY)
        assertTrue(BattleshipEngine.validateLevel(level))
    }

    @Test
    fun tutorial_hasFiveLevels() {
        assertEquals(5, TutorialLevels.all.size)
    }
}
