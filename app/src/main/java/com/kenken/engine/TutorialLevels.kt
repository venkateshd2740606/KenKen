package com.kenken.engine

import com.kenken.domain.model.CageDef
import com.kenken.domain.model.CageOperation
import com.kenken.domain.model.Difficulty
import com.kenken.domain.model.KenKenLevel

object TutorialLevels {

    val all: List<KenKenLevel> = listOf(
        level1Basics(),
        level2Addition(),
        level3Multiply(),
        level4MixedOps(),
        level5Challenge()
    )

    fun getTutorialLevel(index: Int): KenKenLevel? = all.getOrNull(index - 1) ?: all.getOrNull(index)

    private fun level1Basics(): KenKenLevel {
        val size = 4
        val solution = listOf(
            1, 3, 4, 2,
            4, 2, 1, 3,
            2, 4, 3, 1,
            3, 1, 2, 4
        )
        return buildLevel(
            seed = 1,
            levelNumber = 1,
            difficulty = Difficulty.BEGINNER,
            size = size,
            solution = solution,
            cages = listOf(
                cage(size, 0, listOf(0, 1), 4, CageOperation.ADD),
                cage(size, 1, listOf(2), 4, CageOperation.SINGLE),
                cage(size, 2, listOf(3), 2, CageOperation.SINGLE),
                cage(size, 3, listOf(4, 5), 6, CageOperation.ADD),
                cage(size, 4, listOf(6, 7), 4, CageOperation.ADD),
                cage(size, 5, listOf(8, 9), 6, CageOperation.ADD),
                cage(size, 6, listOf(10, 11), 4, CageOperation.ADD),
                cage(size, 7, listOf(12, 13), 4, CageOperation.ADD),
                cage(size, 8, listOf(14, 15), 6, CageOperation.ADD)
            ),
            givens = mapOf(0 to 1, 5 to 2)
        )
    }

    private fun level2Addition(): KenKenLevel {
        val size = 4
        val solution = listOf(
            2, 1, 4, 3,
            3, 4, 1, 2,
            1, 2, 3, 4,
            4, 3, 2, 1
        )
        return buildLevel(
            seed = 2,
            levelNumber = 2,
            difficulty = Difficulty.BEGINNER,
            size = size,
            solution = solution,
            cages = listOf(
                cage(size, 0, listOf(0, 4), 5, CageOperation.ADD),
                cage(size, 1, listOf(1, 2), 5, CageOperation.ADD),
                cage(size, 2, listOf(3), 3, CageOperation.SINGLE),
                cage(size, 3, listOf(5, 6), 5, CageOperation.ADD),
                cage(size, 4, listOf(7), 2, CageOperation.SINGLE),
                cage(size, 5, listOf(8, 9), 3, CageOperation.ADD),
                cage(size, 6, listOf(10, 11), 7, CageOperation.ADD),
                cage(size, 7, listOf(12, 13), 7, CageOperation.ADD),
                cage(size, 8, listOf(14, 15), 3, CageOperation.ADD)
            ),
            givens = mapOf(8 to 1)
        )
    }

    private fun level3Multiply(): KenKenLevel {
        val size = 4
        val solution = listOf(
            3, 1, 4, 2,
            1, 4, 2, 3,
            4, 2, 3, 1,
            2, 3, 1, 4
        )
        return buildLevel(
            seed = 3,
            levelNumber = 3,
            difficulty = Difficulty.EASY,
            size = size,
            solution = solution,
            cages = listOf(
                cage(size, 0, listOf(0, 1), 3, CageOperation.MULTIPLY),
                cage(size, 1, listOf(2), 4, CageOperation.SINGLE),
                cage(size, 2, listOf(3), 2, CageOperation.SINGLE),
                cage(size, 3, listOf(4, 5), 4, CageOperation.MULTIPLY),
                cage(size, 4, listOf(6, 7), 6, CageOperation.MULTIPLY),
                cage(size, 5, listOf(8, 12), 8, CageOperation.MULTIPLY),
                cage(size, 6, listOf(9, 10), 6, CageOperation.MULTIPLY),
                cage(size, 7, listOf(11), 1, CageOperation.SINGLE),
                cage(size, 8, listOf(13, 14), 3, CageOperation.MULTIPLY),
                cage(size, 9, listOf(15), 4, CageOperation.SINGLE)
            )
        )
    }

    private fun level4MixedOps(): KenKenLevel {
        val size = 5
        val solution = listOf(
            1, 2, 3, 4, 5,
            3, 4, 5, 1, 2,
            5, 1, 2, 3, 4,
            2, 3, 4, 5, 1,
            4, 5, 1, 2, 3
        )
        return buildLevel(
            seed = 4,
            levelNumber = 4,
            difficulty = Difficulty.EASY,
            size = size,
            solution = solution,
            cages = listOf(
                cage(size, 0, listOf(0, 1), 1, CageOperation.SUBTRACT),
                cage(size, 1, listOf(2, 3), 7, CageOperation.ADD),
                cage(size, 2, listOf(4), 5, CageOperation.SINGLE),
                cage(size, 3, listOf(5, 10), 6, CageOperation.ADD),
                cage(size, 4, listOf(6, 7), 9, CageOperation.ADD),
                cage(size, 5, listOf(8, 9), 3, CageOperation.ADD),
                cage(size, 6, listOf(11, 12), 3, CageOperation.MULTIPLY),
                cage(size, 7, listOf(13, 14), 9, CageOperation.ADD),
                cage(size, 8, listOf(15, 16), 5, CageOperation.ADD),
                cage(size, 9, listOf(17, 18), 6, CageOperation.ADD),
                cage(size, 10, listOf(19), 1, CageOperation.SINGLE),
                cage(size, 11, listOf(20, 21), 2, CageOperation.SUBTRACT),
                cage(size, 12, listOf(22, 23), 7, CageOperation.ADD),
                cage(size, 13, listOf(24), 3, CageOperation.SINGLE)
            ),
            givens = mapOf(0 to 1)
        )
    }

    private fun level5Challenge(): KenKenLevel {
        val size = 6
        val solution = listOf(
            2, 1, 4, 3, 6, 5,
            3, 5, 6, 1, 4, 2,
            1, 4, 2, 5, 3, 6,
            5, 3, 1, 6, 2, 4,
            4, 6, 5, 2, 1, 3,
            6, 2, 3, 4, 5, 1
        )
        return buildLevel(
            seed = 5,
            levelNumber = 5,
            difficulty = Difficulty.MEDIUM,
            size = size,
            solution = solution,
            cages = listOf(
                cage(size, 0, listOf(0, 1), 1, CageOperation.SUBTRACT),
                cage(size, 1, listOf(2, 3), 7, CageOperation.ADD),
                cage(size, 2, listOf(4, 5), 30, CageOperation.MULTIPLY),
                cage(size, 3, listOf(6, 7), 8, CageOperation.ADD),
                cage(size, 4, listOf(8, 9), 6, CageOperation.MULTIPLY),
                cage(size, 5, listOf(10, 11), 3, CageOperation.ADD),
                cage(size, 6, listOf(12, 13), 6, CageOperation.ADD),
                cage(size, 7, listOf(14, 15), 9, CageOperation.ADD),
                cage(size, 8, listOf(16, 17), 8, CageOperation.ADD),
                cage(size, 9, listOf(18, 19), 6, CageOperation.MULTIPLY),
                cage(size, 10, listOf(20, 21), 9, CageOperation.ADD),
                cage(size, 11, listOf(22, 23), 7, CageOperation.ADD),
                cage(size, 12, listOf(24, 25), 7, CageOperation.ADD),
                cage(size, 13, listOf(26, 27), 9, CageOperation.ADD),
                cage(size, 14, listOf(28, 29), 8, CageOperation.ADD),
                cage(size, 15, listOf(30, 31), 7, CageOperation.ADD),
                cage(size, 16, listOf(32, 33), 9, CageOperation.ADD),
                cage(size, 17, listOf(34, 35), 2, CageOperation.SUBTRACT)
            )
        )
    }

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        size: Int,
        solution: List<Int>,
        cages: List<CageDef>,
        givens: Map<Int, Int> = emptyMap()
    ): KenKenLevel = KenKenLevel(
        seed = seed,
        levelNumber = levelNumber,
        difficulty = difficulty,
        size = size,
        cages = cages,
        solution = solution,
        givens = givens,
        isTutorial = true
    )

    private fun cage(
        size: Int,
        id: Int,
        cells: List<Int>,
        target: Int,
        operation: CageOperation
    ): CageDef {
        val labelCell = cells.minWith(compareBy({ it / size }, { it % size }))
        return CageDef(id, cells, target, operation, labelCell)
    }
}
