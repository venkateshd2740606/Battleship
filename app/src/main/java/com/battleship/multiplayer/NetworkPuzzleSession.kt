package com.battleship.multiplayer

import com.battleship.domain.model.BattleshipGame
import com.battleship.domain.model.Difficulty
import com.battleship.domain.model.MultiplayerMode
import com.battleship.domain.model.MultiplayerSession
import com.battleship.domain.model.P2PRole
import com.battleship.engine.BattleshipEngine
import com.battleship.engine.BattleshipGenerator
import com.battleship.network.P2PMessage
import com.battleship.network.P2PSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkPuzzleSession @Inject constructor(
    private val p2pSessionManager: P2PSessionManager
) {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: BattleshipGame? = null
    private var localName = "Player 1"
    private var remoteName = "Player 2"
    private var isMyTurn = false

    val isLocalTurn: Boolean get() = isMyTurn

    suspend fun startAsHost(localPlayer: String, remotePlayer: String, difficulty: Difficulty) {
        localName = localPlayer
        remoteName = remotePlayer
        val seed = System.currentTimeMillis()
        val level = BattleshipGenerator.generate(seed, 1, difficulty)
        val game = BattleshipEngine.createInitialGame(level)
        sharedGame = game
        isMyTurn = true
        publishSession(difficulty, seed, isActive = true)
        p2pSessionManager.send(
            P2PMessage.gameStart(
                levelSeed = seed,
                levelNumber = 1,
                hostName = localName,
                difficulty = difficulty.name
            )
        )
    }

    fun getGame(): BattleshipGame? = sharedGame

    suspend fun applyLocalFire(row: Int, col: Int): BattleshipGame? {
        if (!isMyTurn) return null
        val game = sharedGame ?: return null
        val updated = BattleshipEngine.playerFire(game, row, col)
        if (updated == game) return updated
        sharedGame = updated
        isMyTurn = false
        publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
        p2pSessionManager.send(P2PMessage.move(BattleshipEngine.formatFirePayload(row, col)))
        return updated
    }

    suspend fun onRemoteMessage(message: P2PMessage): BattleshipGame? {
        return when (message.type) {
            P2PMessage.TYPE_GAME_START -> {
                val seed = message.levelSeed ?: return null
                val levelNumber = message.levelNumber ?: 1
                val difficulty = message.difficulty?.let {
                    runCatching { Difficulty.valueOf(it) }.getOrNull()
                } ?: Difficulty.MEDIUM
                val level = BattleshipGenerator.generate(seed, levelNumber, difficulty)
                val game = BattleshipEngine.createInitialGame(level)
                sharedGame = game
                isMyTurn = false
                remoteName = message.playerName ?: remoteName
                publishSession(difficulty, seed, isActive = true)
                game
            }
            P2PMessage.TYPE_MOVE -> {
                if (isMyTurn) return sharedGame
                val coords = BattleshipEngine.parseFirePayload(message.movePayload ?: return null)
                    ?: return null
                val game = sharedGame ?: return null
                val updated = BattleshipEngine.playerFire(game, coords.first, coords.second)
                sharedGame = updated
                isMyTurn = true
                publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
                updated
            }
            P2PMessage.TYPE_RESIGN -> {
                isMyTurn = false
                sharedGame
            }
            else -> sharedGame
        }
    }

    suspend fun resign() {
        p2pSessionManager.send(P2PMessage.resign())
    }

    fun onRoundWon(localWon: Boolean) {
        val session = _session.value ?: return
        val newLocal = session.localScore + if (localWon) 1 else 0
        val newRemote = session.remoteScore + if (localWon) 0 else 1
        val newLevel = BattleshipGenerator.generate(
            session.seed + newLocal + newRemote,
            newLocal + newRemote + 1,
            session.difficulty
        )
        sharedGame = BattleshipEngine.createInitialGame(newLevel)
        isMyTurn = if (localWon) {
            p2pSessionManager.role.value != P2PRole.HOST
        } else {
            p2pSessionManager.role.value == P2PRole.HOST
        }
        _session.value = session.copy(
            localScore = newLocal,
            remoteScore = newRemote,
            activePlayerName = if (isMyTurn) localName else remoteName
        )
    }

    fun end() {
        _session.value = null
        sharedGame = null
        isMyTurn = false
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.LOCAL_P2P,
            localPlayerName = localName,
            remotePlayerName = remoteName,
            activePlayerName = if (isMyTurn) localName else remoteName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
