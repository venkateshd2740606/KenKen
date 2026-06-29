package com.kenken.engine

import com.kenken.domain.model.CageDef
import com.kenken.domain.model.CageOperation
import com.kenken.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class KenKenEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        TutorialLevels.all.forEach { level ->
            assertTrue("Tutorial ${level.levelNumber} invalid", KenKenEngine.validateLevel(level))
        }
    }

    @Test
    fun setDigit_updatesCellValue() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        var game = KenKenEngine.createInitialGame(level)
        game = KenKenEngine.setDigit(game, 1, 0, 3)
        assertEquals(3, game.values[KenKenEngine.cellIndex(level, 1, 0)])
        assertEquals(1, game.moves)
    }

    @Test
    fun completingTutorial_winsGame() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        var game = KenKenEngine.createInitialGame(level)
        for (cellIndex in 0 until level.cellCount) {
            if (cellIndex in level.givens) continue
            val digit = level.solution[cellIndex]
            val (row, col) = KenKenEngine.rowCol(level, cellIndex)
            game = KenKenEngine.setDigit(game, row, col, digit)
        }
        assertTrue(KenKenEngine.isWon(game))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = KenKenGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(KenKenEngine.validateLevel(level))
    }

    @Test
    fun generatedLevel_sizeInRange() {
        val level = KenKenGenerator.generate(54321L, 1, Difficulty.HARD)
        assertTrue(level.size in 4..9)
    }

    @Test
    fun hint_fillsOneCell() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        val game = KenKenEngine.createInitialGame(level)
        val hint = KenKenEngine.getHintMove(game)
        assertNotNull(hint)
        val updated = KenKenEngine.applyHint(game)
        assertEquals(game.hintsUsed + 1, updated.hintsUsed)
        val cellIndex = KenKenEngine.cellIndex(level, hint!!.first, hint.second)
        assertEquals(hint.third, updated.values[cellIndex])
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = KenKenGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = KenKenGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.solution, b.solution)
        assertEquals(a.cages, b.cages)
    }

    @Test
    fun latinSquare_hasNoRowColDuplicates() {
        val solution = KenKenGenerator.generateLatinSquare(6, Random(42))!!
        for (row in 0 until 6) {
            val digits = (0 until 6).map { solution[row * 6 + it] }
            assertEquals(digits.size, digits.toSet().size)
        }
        for (col in 0 until 6) {
            val digits = (0 until 6).map { solution[it * 6 + col] }
            assertEquals(digits.size, digits.toSet().size)
        }
    }

    @Test
    fun cageMatches_validatesOperations() {
        assertTrue(KenKenEngine.cageMatches(listOf(3, 4), 7, CageOperation.ADD))
        assertTrue(KenKenEngine.cageMatches(listOf(2, 3), 6, CageOperation.MULTIPLY))
        assertTrue(KenKenEngine.cageMatches(listOf(5, 2), 3, CageOperation.SUBTRACT))
        assertTrue(KenKenEngine.cageMatches(listOf(6, 2), 3, CageOperation.DIVIDE))
        assertFalse(KenKenEngine.cageMatches(listOf(1, 2), 4, CageOperation.ADD))
    }

    @Test
    fun rowConstraint_rejectsDuplicateInRow() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        var game = KenKenEngine.createInitialGame(level)
        game = KenKenEngine.setDigit(game, 0, 2, 1)
        assertFalse(KenKenEngine.validatePartial(game))
    }
}
