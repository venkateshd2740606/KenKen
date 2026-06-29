package com.kenken.presentation.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kenken.R
import com.kenken.domain.model.KenKenGame
import com.kenken.engine.KenKenEngine

@Composable
fun KenKenBoard(
    game: KenKenGame,
    reducedMotion: Boolean,
    onCellClick: (Int) -> Unit,
    onDigitClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.kenken_board)
    val level = game.level
    val gridSize = level.size
    val cageBorderColor = MaterialTheme.colorScheme.onSurface
    val thinBorder = 1.dp
    val thickBorder = 2.5.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (row in 0 until gridSize) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (col in 0 until gridSize) {
                        val cellIndex = KenKenEngine.cellIndex(level, row, col)
                        val cage = level.cageAt(cellIndex)
                        val isGiven = cellIndex in level.givens
                        val digit = game.values[cellIndex]
                        val showLabel = cage?.labelCell == cellIndex

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .drawBehind {
                                    val strokeThin = thinBorder.toPx()
                                    val strokeThick = thickBorder.toPx()
                                    val w = this.size.width
                                    val h = this.size.height

                                    fun neighborIndex(nr: Int, nc: Int): Int? =
                                        if (nr in 0 until gridSize && nc in 0 until gridSize) {
                                            KenKenEngine.cellIndex(level, nr, nc)
                                        } else null

                                    val topNeighbor = neighborIndex(row - 1, col)
                                    val bottomNeighbor = neighborIndex(row + 1, col)
                                    val leftNeighbor = neighborIndex(row, col - 1)
                                    val rightNeighbor = neighborIndex(row, col + 1)

                                    val topThick = topNeighbor == null ||
                                        !KenKenEngine.isSameCage(level, cellIndex, topNeighbor)
                                    val bottomThick = bottomNeighbor == null ||
                                        !KenKenEngine.isSameCage(level, cellIndex, bottomNeighbor)
                                    val leftThick = leftNeighbor == null ||
                                        !KenKenEngine.isSameCage(level, cellIndex, leftNeighbor)
                                    val rightThick = rightNeighbor == null ||
                                        !KenKenEngine.isSameCage(level, cellIndex, rightNeighbor)

                                    if (topThick) {
                                        drawLine(
                                            cageBorderColor,
                                            Offset(0f, 0f),
                                            Offset(w, 0f),
                                            strokeWidth = strokeThick
                                        )
                                    } else {
                                        drawLine(
                                            cageBorderColor.copy(alpha = 0.3f),
                                            Offset(0f, 0f),
                                            Offset(w, 0f),
                                            strokeWidth = strokeThin
                                        )
                                    }
                                    if (bottomThick) {
                                        drawLine(
                                            cageBorderColor,
                                            Offset(0f, h),
                                            Offset(w, h),
                                            strokeWidth = strokeThick
                                        )
                                    } else {
                                        drawLine(
                                            cageBorderColor.copy(alpha = 0.3f),
                                            Offset(0f, h),
                                            Offset(w, h),
                                            strokeWidth = strokeThin
                                        )
                                    }
                                    if (leftThick) {
                                        drawLine(
                                            cageBorderColor,
                                            Offset(0f, 0f),
                                            Offset(0f, h),
                                            strokeWidth = strokeThick
                                        )
                                    } else {
                                        drawLine(
                                            cageBorderColor.copy(alpha = 0.3f),
                                            Offset(0f, 0f),
                                            Offset(0f, h),
                                            strokeWidth = strokeThin
                                        )
                                    }
                                    if (rightThick) {
                                        drawLine(
                                            cageBorderColor,
                                            Offset(w, 0f),
                                            Offset(w, h),
                                            strokeWidth = strokeThick
                                        )
                                    } else {
                                        drawLine(
                                            cageBorderColor.copy(alpha = 0.3f),
                                            Offset(w, 0f),
                                            Offset(w, h),
                                            strokeWidth = strokeThin
                                        )
                                    }
                                }
                                .background(MaterialTheme.colorScheme.background)
                                .clickable(enabled = !isGiven) { onCellClick(cellIndex) }
                                .then(
                                    if (game.selectedCellIndex == cellIndex) {
                                        Modifier.border(
                                            2.dp,
                                            MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(2.dp)
                                        )
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (showLabel && cage != null) {
                                Text(
                                    text = KenKenEngine.cageLabel(cage),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 2.dp, top = 1.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 10.sp
                                )
                            }
                            digit?.let {
                                Text(
                                    text = it.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isGiven) FontWeight.Normal else FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (isGiven) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onBackground
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        DigitPad(
            maxDigit = gridSize,
            onDigitClick = onDigitClick,
            onClearClick = onClearClick,
            enabled = game.selectedCellIndex != null &&
                game.selectedCellIndex !in level.givens
        )
    }
}

@Composable
private fun DigitPad(
    maxDigit: Int,
    onDigitClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    enabled: Boolean
) {
    val digits = (1..maxDigit).toList()
    val rows = digits.chunked(3.coerceAtLeast((maxDigit + 2) / 3))

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { rowDigits ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                rowDigits.forEach { digit ->
                    Button(
                        onClick = { onDigitClick(digit) },
                        enabled = enabled,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Text(digit.toString())
                    }
                }
            }
        }
        Button(
            onClick = onClearClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.clear_cell))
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
