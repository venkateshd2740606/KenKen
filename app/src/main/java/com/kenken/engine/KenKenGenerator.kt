package com.kenken.engine

import com.kenken.domain.model.CageDef
import com.kenken.domain.model.CageOperation
import com.kenken.domain.model.Difficulty
import com.kenken.domain.model.GenerationProfile
import com.kenken.domain.model.KenKenLevel
import kotlin.random.Random

object KenKenGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): KenKenLevel {
        var attemptSeed = seed
        repeat(64) {
            val level = buildLevel(attemptSeed, levelNumber, difficulty, generationProfile)
            if (KenKenEngine.validateLevel(level)) return level
            attemptSeed++
        }
        return TutorialLevels.getTutorialLevel(1)!!.copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            isTutorial = false,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): KenKenLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "KenKen • Level $levelNumber • ${difficulty.displayName} • Seed $seed"

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): KenKenLevel {
        val random = Random(seed)
        val size = gridSizeFor(difficulty, profile.colorCountModifier)
        val solution = generateLatinSquare(size, random) ?: return invalidLevel(seed, levelNumber, difficulty)
        val cages = createCages(size, solution, random, profile.emptyTubeModifier)
        return KenKenLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            size = size,
            cages = cages,
            solution = solution.toList(),
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    private fun invalidLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): KenKenLevel =
        KenKenLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            size = 4,
            cages = emptyList(),
            solution = emptyList()
        )

    private fun gridSizeFor(difficulty: Difficulty, modifier: Int): Int {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 4
            Difficulty.EASY -> 4
            Difficulty.MEDIUM -> 5
            Difficulty.HARD -> 6
            Difficulty.EXPERT -> 7
            Difficulty.MASTER -> 8
            Difficulty.ENDLESS -> 5
        }
        return (base + modifier).coerceIn(4, 9)
    }

    internal fun generateLatinSquare(size: Int, random: Random): IntArray? {
        val grid = IntArray(size * size)
        val digits = (1..size).toList()

        fun isValid(pos: Int, digit: Int): Boolean {
            val row = pos / size
            val col = pos % size
            for (c in 0 until size) {
                if (c != col && grid[row * size + c] == digit) return false
            }
            for (r in 0 until size) {
                if (r != row && grid[r * size + col] == digit) return false
            }
            return true
        }

        fun backtrack(pos: Int): Boolean {
            if (pos == size * size) return true
            for (digit in digits.shuffled(random)) {
                if (!isValid(pos, digit)) continue
                grid[pos] = digit
                if (backtrack(pos + 1)) return true
                grid[pos] = 0
            }
            return false
        }

        return if (backtrack(0)) grid else null
    }

    internal fun createCages(
        size: Int,
        solution: IntArray,
        random: Random,
        densityModifier: Int
    ): List<CageDef> {
        val assigned = BooleanArray(size * size)
        val cages = mutableListOf<CageDef>()
        var cageId = 0
        val starts = (0 until size * size).shuffled(random)

        for (start in starts) {
            if (assigned[start]) continue
            val cageCells = mutableListOf(start)
            assigned[start] = true

            val preferSmall = random.nextFloat() < 0.2f + densityModifier * 0.05f
            val targetSize = when {
                preferSmall -> 1
                random.nextFloat() < 0.35f -> 2
                else -> random.nextInt(2, minOf(5, size + 1))
            }

            while (cageCells.size < targetSize) {
                val neighbors = cageCells
                    .flatMap { cell -> adjacentCells(cell, size).filter { !assigned[it] } }
                    .distinct()
                    .shuffled(random)
                if (neighbors.isEmpty()) break
                val next = neighbors.first()
                cageCells.add(next)
                assigned[next] = true
            }

            cages.add(buildCage(cageId++, cageCells, solution, random, size))
        }

        return cages
    }

    internal fun buildCage(
        id: Int,
        cells: List<Int>,
        solution: IntArray,
        random: Random,
        gridSize: Int
    ): CageDef {
        val values = cells.map { solution[it] }
        val labelCell = cells.minWith(compareBy({ it / gridSize }, { it % gridSize }))

        return when (cells.size) {
            1 -> CageDef(id, cells, values[0], CageOperation.SINGLE, labelCell)
            2 -> {
                val larger = values.max()
                val smaller = values.min()
                if (smaller > 0 && larger % smaller == 0 && larger / smaller > 1 && random.nextBoolean()) {
                    CageDef(id, cells, larger / smaller, CageOperation.DIVIDE, labelCell)
                } else {
                    CageDef(id, cells, larger - smaller, CageOperation.SUBTRACT, labelCell)
                }
            }
            else -> {
                val product = values.fold(1) { acc, value -> acc * value }
                val sum = values.sum()
                if (random.nextBoolean() && product <= 720) {
                    CageDef(id, cells, product, CageOperation.MULTIPLY, labelCell)
                } else {
                    CageDef(id, cells, sum, CageOperation.ADD, labelCell)
                }
            }
        }
    }

    private fun adjacentCells(cellIndex: Int, size: Int): List<Int> {
        val row = cellIndex / size
        val col = cellIndex % size
        val neighbors = mutableListOf<Int>()
        if (row > 0) neighbors.add((row - 1) * size + col)
        if (row + 1 < size) neighbors.add((row + 1) * size + col)
        if (col > 0) neighbors.add(row * size + (col - 1))
        if (col + 1 < size) neighbors.add(row * size + (col + 1))
        return neighbors
    }
}
