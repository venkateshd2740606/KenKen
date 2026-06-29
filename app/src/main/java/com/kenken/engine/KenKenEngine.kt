package com.kenken.engine

import com.kenken.domain.model.CageDef
import com.kenken.domain.model.CageOperation
import com.kenken.domain.model.GameStatus
import com.kenken.domain.model.KenKenGame
import com.kenken.domain.model.KenKenLevel
import kotlin.math.abs

object KenKenEngine {

    fun createInitialGame(level: KenKenLevel): KenKenGame = KenKenGame(
        level = level,
        values = level.givens
    )

    fun cellIndex(level: KenKenLevel, row: Int, col: Int): Int = row * level.size + col

    fun rowCol(level: KenKenLevel, cellIndex: Int): Pair<Int, Int> =
        cellIndex / level.size to cellIndex % level.size

    fun selectCell(game: KenKenGame, cellIndex: Int): KenKenGame {
        if (cellIndex !in 0 until game.level.cellCount) return game
        return game.copy(
            selectedCellIndex = cellIndex,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun setDigit(game: KenKenGame, row: Int, col: Int, digit: Int): KenKenGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val level = game.level
        if (row !in 0 until level.size || col !in 0 until level.size) return game
        if (digit !in 1..level.size) return game

        val cellIndex = cellIndex(level, row, col)
        if (cellIndex in level.givens) return game

        val previous = game.values[cellIndex]
        val newValues = game.values.toMutableMap()
        newValues[cellIndex] = digit
        val moveIncrement = if (previous == digit) 0 else 1

        var updated = game.copy(
            values = newValues,
            selectedCellIndex = cellIndex,
            moves = game.moves + moveIncrement,
            lastPlayedAt = System.currentTimeMillis()
        )

        if (isGridFilled(updated) && validateComplete(updated)) {
            updated = markCompleted(updated)
        }
        return updated
    }

    fun clearDigit(game: KenKenGame, cellIndex: Int): KenKenGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        if (cellIndex in game.level.givens) return game
        if (!game.values.containsKey(cellIndex)) return game

        val newValues = game.values.toMutableMap()
        newValues.remove(cellIndex)
        return game.copy(
            values = newValues,
            moves = game.moves + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun isGridFilled(game: KenKenGame): Boolean =
        game.level.cellCount > 0 && game.values.size == game.level.cellCount

    fun isWon(game: KenKenGame): Boolean = game.status == GameStatus.COMPLETED

    fun validatePartial(game: KenKenGame): Boolean {
        val level = game.level
        for ((cellIndex, digit) in game.values) {
            if (digit !in 1..level.size) return false
            val (row, col) = rowCol(level, cellIndex)
            for (c in 0 until level.size) {
                if (c == col) continue
                val other = cellIndex(level, row, c)
                if (game.values[other] == digit) return false
            }
            for (r in 0 until level.size) {
                if (r == row) continue
                val other = cellIndex(level, r, col)
                if (game.values[other] == digit) return false
            }
        }
        return true
    }

    fun validateComplete(game: KenKenGame): Boolean {
        if (!isGridFilled(game)) return false
        if (!validatePartial(game)) return false

        for (cage in game.level.cages) {
            val digits = cage.cells.map { game.values[it] ?: return false }
            if (!cageMatches(digits, cage.target, cage.operation)) return false
        }
        return true
    }

    fun cageMatches(digits: List<Int>, target: Int, operation: CageOperation): Boolean {
        if (digits.isEmpty()) return false
        return when (operation) {
            CageOperation.SINGLE -> digits.size == 1 && digits[0] == target
            CageOperation.ADD -> digits.sum() == target
            CageOperation.MULTIPLY -> digits.fold(1) { acc, value -> acc * value } == target
            CageOperation.SUBTRACT -> {
                digits.size == 2 && abs(digits[0] - digits[1]) == target
            }
            CageOperation.DIVIDE -> {
                if (digits.size != 2) return false
                val larger = digits.max()
                val smaller = digits.min()
                smaller != 0 && larger / smaller == target
            }
        }
    }

    fun cageLabel(cage: CageDef): String =
        if (cage.operation == CageOperation.SINGLE) {
            cage.target.toString()
        } else {
            "${cage.target}${cage.operation.symbol}"
        }

    fun getHintMove(game: KenKenGame): Triple<Int, Int, Int>? {
        if (isWon(game)) return null
        val level = game.level
        for (cellIndex in 0 until level.cellCount) {
            if (cellIndex in level.givens) continue
            val expected = level.solution.getOrNull(cellIndex) ?: continue
            val current = game.values[cellIndex]
            if (current != expected) {
                val (row, col) = rowCol(level, cellIndex)
                return Triple(row, col, expected)
            }
        }
        return null
    }

    fun applyHint(game: KenKenGame): KenKenGame {
        val hint = getHintMove(game) ?: return game
        return setDigit(game, hint.first, hint.second, hint.third)
            .copy(hintsUsed = game.hintsUsed + 1)
    }

    fun validateLevel(level: KenKenLevel): Boolean {
        if (level.size !in 4..9) return false
        if (level.solution.size != level.cellCount) return false
        if (level.solution.any { it !in 1..level.size }) return false
        if (level.cages.isEmpty()) return false
        if (level.isTutorial) return true

        val assigned = BooleanArray(level.cellCount)
        for (cage in level.cages) {
            if (cage.cells.isEmpty()) return false
            for (cell in cage.cells) {
                if (cell !in 0 until level.cellCount) return false
                if (assigned[cell]) return false
                assigned[cell] = true
            }
            val digits = cage.cells.map { level.solution[it] }
            if (!cageMatches(digits, cage.target, cage.operation)) return false
        }
        if (assigned.any { !it }) return false

        val probeValues = level.solution.mapIndexed { index, digit -> index to digit }.toMap()
        val probe = KenKenGame(level = level, values = probeValues)
        if (!validateComplete(probe)) return false

        val game = createInitialGame(level)
        return !isWon(game)
    }

    fun optimalMoveCount(game: KenKenGame): Int =
        (game.level.cellCount - game.level.givens.size).coerceAtLeast(1)

    fun turnEnded(previous: KenKenGame, updated: KenKenGame): Boolean =
        updated.moves > previous.moves && !updated.isCompleted

    fun isSameCage(level: KenKenLevel, cellA: Int, cellB: Int): Boolean {
        val cageA = level.cageAt(cellA) ?: return false
        return cellB in cageA.cells
    }

    fun sharedCageBorder(
        level: KenKenLevel,
        cellA: Int,
        cellB: Int
    ): Boolean = isSameCage(level, cellA, cellB)

    private fun markCompleted(game: KenKenGame): KenKenGame = game.copy(
        status = GameStatus.COMPLETED,
        completedAt = System.currentTimeMillis(),
        lastPlayedAt = System.currentTimeMillis()
    )
}
