package com.battleship.engine

import androidx.compose.ui.graphics.Color
import com.battleship.domain.model.BattleTurn
import com.battleship.domain.model.BattleshipGame
import com.battleship.domain.model.BattleshipLevel
import com.battleship.domain.model.GameStatus
import com.battleship.domain.model.ShipDef
import com.battleship.domain.model.ShotMark
import kotlin.random.Random

object BattleshipPalette {
    val fleetColors: List<Color> = listOf(
        Color(0xFF455A64), Color(0xFF5D4037), Color(0xFF388E3C),
        Color(0xFF1976D2), Color(0xFF7B1FA2)
    )

    fun colorForShip(id: Int): Color = fleetColors[id % fleetColors.size]
}

object BattleshipEngine {

    fun createInitialGame(level: BattleshipLevel, random: Random = Random(level.seed)): BattleshipGame {
        val size = level.boardSize
        val playerFleet = if (level.presetOpponentShips != null && level.isTutorial) {
            emptyFleet(size)
        } else {
            placeFleet(size, level.shipSizes, random)
        }
        val opponentPreset = level.presetOpponentShips
        val opponentFleet = if (opponentPreset != null) {
            fleetFromDefs(size, opponentPreset)
        } else {
            placeFleet(size, level.shipSizes, Random(level.seed xor 0xDEADBEEF))
        }
        if (level.isTutorial && level.presetOpponentShips != null) {
            // Tutorial: only opponent has preset ship; player board empty for firing practice
        }
        val playerFleetFinal = if (level.isTutorial && opponentPreset != null) {
            placeFleet(size, level.shipSizes, Random(level.seed + 7))
        } else {
            playerFleet
        }
        return BattleshipGame(
            level = level,
            playerFleet = playerFleetFinal,
            opponentFleet = opponentFleet,
            playerShots = emptyShots(size),
            opponentShots = emptyShots(size),
            playerShipsRemaining = level.shipSizes.size,
            opponentShipsRemaining = level.shipSizes.size
        )
    }

    fun canFire(game: BattleshipGame, row: Int, col: Int): Boolean =
        game.status == GameStatus.IN_PROGRESS &&
            game.turn == BattleTurn.PLAYER &&
            row in 0 until game.level.boardSize &&
            col in 0 until game.level.boardSize &&
            game.playerShots[row][col] == ShotMark.UNKNOWN

    fun playerFire(game: BattleshipGame, row: Int, col: Int): BattleshipGame {
        if (!canFire(game, row, col)) return game
        var updated = applyShot(game, row, col, targetingOpponent = true)
        if (updated.status != GameStatus.IN_PROGRESS) return updated
        updated = updated.copy(turn = BattleTurn.OPPONENT, lastPlayedAt = System.currentTimeMillis())
        return executeAiTurn(updated, Random(updated.level.seed + updated.moves + 1))
    }

    fun executeAiTurn(game: BattleshipGame, random: Random = Random.Default): BattleshipGame {
        if (game.turn != BattleTurn.OPPONENT || game.status != GameStatus.IN_PROGRESS) return game
        val size = game.level.boardSize
        val candidates = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (game.opponentShots[r][c] == ShotMark.UNKNOWN) candidates.add(r to c)
            }
        }
        if (candidates.isEmpty()) return game
        val (row, col) = candidates[random.nextInt(candidates.size)]
        return applyShot(game, row, col, targetingOpponent = false)
    }

    private fun applyShot(
        game: BattleshipGame,
        row: Int,
        col: Int,
        targetingOpponent: Boolean
    ): BattleshipGame {
        val size = game.level.boardSize
        if (targetingOpponent) {
            val fleet = game.opponentFleet
            val shipId = fleet[row][col]
            val mark = if (shipId >= 0) ShotMark.HIT else ShotMark.MISS
            val shots = game.playerShots.map { it.toMutableList() }.toMutableList()
            shots[row][col] = mark
            var opponentRemaining = game.opponentShipsRemaining
            var sunkMark = mark
            if (shipId >= 0 && isShipSunk(fleet, shots, shipId)) {
                markSunk(shots, fleet, shipId)
                opponentRemaining -= 1
                sunkMark = ShotMark.SUNK
            }
            shots[row][col] = sunkMark
            val status = if (opponentRemaining <= 0) {
                GameStatus.COMPLETED
            } else {
                game.status
            }
            return game.copy(
                playerShots = shots.map { it.toList() },
                opponentShipsRemaining = opponentRemaining,
                moves = game.moves + 1,
                turn = if (status == GameStatus.COMPLETED) BattleTurn.FINISHED else game.turn,
                status = status,
                completedAt = if (status == GameStatus.COMPLETED) System.currentTimeMillis() else game.completedAt,
                lastPlayedAt = System.currentTimeMillis()
            )
        } else {
            val fleet = game.playerFleet
            val shipId = fleet[row][col]
            val mark = if (shipId >= 0) ShotMark.HIT else ShotMark.MISS
            val shots = game.opponentShots.map { it.toMutableList() }.toMutableList()
            shots[row][col] = mark
            var playerRemaining = game.playerShipsRemaining
            var sunkMark = mark
            if (shipId >= 0 && isShipSunk(fleet, shots, shipId)) {
                markSunk(shots, fleet, shipId)
                playerRemaining -= 1
                sunkMark = ShotMark.SUNK
            }
            shots[row][col] = sunkMark
            val status = if (playerRemaining <= 0) GameStatus.FAILED else game.status
            return game.copy(
                opponentShots = shots.map { it.toList() },
                playerShipsRemaining = playerRemaining,
                turn = if (status == GameStatus.FAILED) BattleTurn.FINISHED else BattleTurn.PLAYER,
                status = status,
                completedAt = if (status == GameStatus.FAILED) System.currentTimeMillis() else game.completedAt,
                lastPlayedAt = System.currentTimeMillis()
            )
        }
    }

    fun parseFirePayload(payload: String): Pair<Int, Int>? {
        val raw = payload.removePrefix("fire:").trim()
        val parts = raw.split(",")
        if (parts.size != 2) return null
        val row = parts[0].toIntOrNull() ?: return null
        val col = parts[1].toIntOrNull() ?: return null
        return row to col
    }

    fun formatFirePayload(row: Int, col: Int): String = "fire:$row,$col"

    fun getHintMove(game: BattleshipGame): Pair<Int, Int>? {
        if (game.turn != BattleTurn.PLAYER) return null
        val size = game.level.boardSize
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (game.playerShots[r][c] == ShotMark.UNKNOWN) return r to c
            }
        }
        return null
    }

    fun applyHint(game: BattleshipGame): BattleshipGame {
        val hint = getHintMove(game) ?: return game
        return playerFire(game, hint.first, hint.second).copy(hintsUsed = game.hintsUsed + 1)
    }

    fun validateLevel(level: BattleshipLevel): Boolean =
        level.boardSize >= 5 && level.shipSizes.isNotEmpty() &&
            level.shipSizes.all { it >= 1 && it <= level.boardSize }

    fun optimalMoveCount(game: BattleshipGame): Int =
        game.level.shipSizes.sum().coerceAtLeast(1)

    fun botFire(game: BattleshipGame, random: Random = Random.Default): Pair<Int, Int>? {
        val size = game.level.boardSize
        val unknown = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (game.playerShots[r][c] == ShotMark.UNKNOWN) unknown.add(r to c)
            }
        }
        return if (unknown.isEmpty()) null else unknown[random.nextInt(unknown.size)]
    }

    private fun emptyFleet(size: Int): List<List<Int>> =
        List(size) { List(size) { BattleshipLevel.WATER } }

    private fun emptyShots(size: Int): List<List<ShotMark>> =
        List(size) { List(size) { ShotMark.UNKNOWN } }

    private fun fleetFromDefs(size: Int, ships: List<ShipDef>): List<List<Int>> {
        val grid = MutableList(size) { MutableList(size) { BattleshipLevel.WATER } }
        ships.forEachIndexed { index, ship ->
            ship.cells.forEach { (r, c) ->
                if (r in 0 until size && c in 0 until size) grid[r][c] = index
            }
        }
        return grid.map { it.toList() }
    }

    private fun placeFleet(size: Int, shipSizes: List<Int>, random: Random): List<List<Int>> {
        val grid = MutableList(size) { MutableList(size) { BattleshipLevel.WATER } }
        shipSizes.forEachIndexed { shipId, shipSize ->
            var placed = false
            repeat(200) {
                val horizontal = random.nextBoolean()
                val row = random.nextInt(size)
                val col = random.nextInt(size)
                if (fits(grid, row, col, shipSize, horizontal)) {
                    applyShip(grid, row, col, shipSize, horizontal, shipId)
                    placed = true
                    return@forEachIndexed
                }
            }
            if (!placed) {
                applyShip(grid, shipId, 0, shipSize.coerceAtMost(size), horizontal = true, shipId)
            }
        }
        return grid.map { it.toList() }
    }

    private fun fits(
        grid: List<MutableList<Int>>,
        row: Int,
        col: Int,
        size: Int,
        horizontal: Boolean
    ): Boolean {
        for (i in 0 until size) {
            val r = if (horizontal) row else row + i
            val c = if (horizontal) col + i else col
            if (r !in grid.indices || c !in grid.indices) return false
            if (grid[r][c] != BattleshipLevel.WATER) return false
        }
        return true
    }

    private fun applyShip(
        grid: MutableList<MutableList<Int>>,
        row: Int,
        col: Int,
        size: Int,
        horizontal: Boolean,
        shipId: Int
    ) {
        for (i in 0 until size) {
            val r = if (horizontal) row else row + i
            val c = if (horizontal) col + i else col
            if (r in grid.indices && c in grid.indices) grid[r][c] = shipId
        }
    }

    private fun isShipSunk(
        fleet: List<List<Int>>,
        shots: List<List<ShotMark>>,
        shipId: Int
    ): Boolean {
        for (r in fleet.indices) {
            for (c in fleet[r].indices) {
                if (fleet[r][c] == shipId &&
                    shots[r][c] != ShotMark.HIT &&
                    shots[r][c] != ShotMark.SUNK
                ) {
                    return false
                }
            }
        }
        return true
    }

    private fun markSunk(
        shots: MutableList<MutableList<ShotMark>>,
        fleet: List<List<Int>>,
        shipId: Int
    ) {
        for (r in fleet.indices) {
            for (c in fleet[r].indices) {
                if (fleet[r][c] == shipId) shots[r][c] = ShotMark.SUNK
            }
        }
    }
}
