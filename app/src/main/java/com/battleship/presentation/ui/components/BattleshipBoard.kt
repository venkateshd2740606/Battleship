package com.battleship.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.battleship.R
import com.battleship.domain.model.BattleTurn
import com.battleship.domain.model.BattleshipGame
import com.battleship.domain.model.ShotMark
import com.battleship.engine.BattleshipEngine

@Composable
fun BattleshipBoard(
    game: BattleshipGame,
    reducedMotion: Boolean,
    onCellClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.color_sort)
    val size = game.level.boardSize

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = when (game.turn) {
                BattleTurn.PLAYER -> "Your turn — tap to fire"
                BattleTurn.OPPONENT -> "Opponent firing..."
                BattleTurn.FINISHED -> "Battle finished"
            },
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Enemy ships left: ${game.opponentShipsRemaining}",
            style = MaterialTheme.typography.bodyMedium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (row in 0 until size) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (col in 0 until size) {
                            val mark = game.playerShots[row][col]
                            val canFire = BattleshipEngine.canFire(game, row, col)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(shotColor(mark))
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        RoundedCornerShape(2.dp)
                                    )
                                    .clickable(enabled = canFire) { onCellClick(row, col) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun shotColor(mark: ShotMark): Color = when (mark) {
    ShotMark.UNKNOWN -> Color(0xFF1565C0).copy(alpha = 0.35f)
    ShotMark.MISS -> Color(0xFFB0BEC5)
    ShotMark.HIT -> Color(0xFFE53935)
    ShotMark.SUNK -> Color(0xFF6A1B9A)
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
