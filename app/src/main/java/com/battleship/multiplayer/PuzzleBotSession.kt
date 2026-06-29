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
import kotlin.random.Random

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: BattleshipGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = BattleshipGenerator.generate(seed, 1, difficulty)
        val game = BattleshipEngine.createInitialGame(level)
        playerGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): BattleshipGame? = playerGame

    fun applyPlayerFire(row: Int, col: Int): BattleshipGame? {
        val game = playerGame ?: return null
        val updated = BattleshipEngine.playerFire(game, row, col)
        playerGame = updated
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = BattleshipGenerator.generate(
            newSeed,
            session.localScore + session.remoteScore + 1,
            session.difficulty
        )
        playerGame = BattleshipEngine.createInitialGame(level, Random(newSeed))
    }

    fun end() {
        _session.value = null
        playerGame = null
    }
}
