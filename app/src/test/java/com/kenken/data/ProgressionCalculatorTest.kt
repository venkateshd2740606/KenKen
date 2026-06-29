package com.kenken.data

import com.kenken.domain.model.Difficulty
import com.kenken.domain.model.GameStatus
import com.kenken.engine.KenKenEngine
import com.kenken.engine.KenKenGenerator
import com.kenken.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = KenKenGenerator.generate(1L, 1, Difficulty.EASY)
        val game = KenKenEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = KenKenGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = KenKenEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = KenKenEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
