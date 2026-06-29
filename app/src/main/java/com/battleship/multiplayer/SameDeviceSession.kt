package com.battleship.multiplayer

import com.battleship.domain.model.BattleshipGame
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.MultiplayerMode
import com.battleship.domain.model.MultiplayerSession
import com.battleship.engine.BattleshipEngine
import com.battleship.engine.BattleshipGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SameDeviceSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: BattleshipGame? = null
    private var playerOneName = "Player 1"
    private var playerTwoName = "Player 2"

    fun start(playerOne: String, playerTwo: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerOneName = playerOne
        playerTwoName = playerTwo
        val level = BattleshipGenerator.generate(seed, 1, difficulty)
        sharedGame = BattleshipEngine.createInitialGame(level)
        publishSession(difficulty, seed, isActive = true, activePlayer = playerOneName)
    }

    fun getActiveGame(): BattleshipGame? = sharedGame

    fun applyFire(row: Int, col: Int): BattleshipGame? {
        val game = sharedGame ?: return null
        val updated = BattleshipEngine.playerFire(game, row, col)
        if (updated == game) return updated
        sharedGame = updated
        if (updated.isCompleted || updated.isFailed) {
            val session = _session.value ?: return updated
            val playerOneWon = updated.isCompleted
            val newLocal = session.localScore + if (playerOneWon) 1 else 0
            val newRemote = session.remoteScore + if (playerOneWon) 0 else 1
            val newLevel = BattleshipGenerator.generate(
                session.seed + newLocal + newRemote,
                newLocal + newRemote + 1,
                session.difficulty
            )
            sharedGame = BattleshipEngine.createInitialGame(newLevel)
            _session.value = session.copy(
                localScore = newLocal,
                remoteScore = newRemote,
                activePlayerName = playerOneName
            )
        }
        return updated
    }

    fun end() {
        _session.value = null
        sharedGame = null
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean, activePlayer: String) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerOneName,
            remotePlayerName = playerTwoName,
            activePlayerName = activePlayer,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
