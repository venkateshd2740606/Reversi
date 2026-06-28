package com.reversi.presentation.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.reversi.R
import com.reversi.domain.model.ReversiGame
import com.reversi.engine.ReversiEngine
import com.reversi.engine.ReversiPalette

@Composable
fun ReversiBoard(
    game: ReversiGame,
    reducedMotion: Boolean,
    onSquareClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.color_sort)
    val validDestinations = ReversiEngine.validDestinations(game).toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .aspectRatio(1f)
                .border(2.dp, MaterialTheme.colorScheme.outline)
                .background(ReversiPalette.boardGreen)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0 until ReversiEngine.SIZE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        for (col in 0 until ReversiEngine.SIZE) {
                            val isLight = (row + col) % 2 == 0
                            val disc = game.board[row][col]
                            val isDestination = row to col in validDestinations
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(
                                        when {
                                            isDestination -> ReversiPalette.validMove
                                            isLight -> ReversiPalette.boardGreenLight
                                            else -> ReversiPalette.boardGreen
                                        }
                                    )
                                    .clickable(enabled = isDestination) { onSquareClick(row, col) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (disc != ReversiEngine.EMPTY) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.78f)
                                            .clip(CircleShape)
                                            .background(ReversiPalette.colorForDisc(disc))
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                                CircleShape
                                            )
                                    )
                                } else if (isDestination) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.28f)
                                            .clip(CircleShape)
                                            .background(ReversiPalette.hintMove.copy(alpha = 0.55f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
