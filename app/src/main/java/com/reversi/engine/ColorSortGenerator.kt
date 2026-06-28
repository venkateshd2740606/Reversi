package com.reversi.engine

import com.reversi.domain.model.ReversiLevel
import com.reversi.domain.model.ReversiLevelMode
import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.GenerationProfile

object ReversiGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): ReversiLevel {
        val mode = if (levelNumber % 4 == 0) ReversiLevelMode.PUZZLE else ReversiLevelMode.STANDARD
        if (mode == ReversiLevelMode.STANDARD) {
            return ReversiLevel(
                seed = seed,
                levelNumber = levelNumber,
                difficulty = difficulty,
                initialBoard = ReversiEngine.standardBoard(),
                mode = ReversiLevelMode.STANDARD,
                isEndless = difficulty == Difficulty.ENDLESS
            )
        }
        return puzzleLevel(seed, levelNumber, difficulty, generationProfile)
    }

    fun generateForChallenge(seed: Long, levelNumber: Int, difficulty: Difficulty): ReversiLevel =
        generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Reversi Level\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    private fun puzzleLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): ReversiLevel {
        val puzzles = listOf(
            lineFlipPuzzle(),
            cornerPuzzle(),
            multiFlipPuzzle()
        )
        val index = ((levelNumber + seed.toInt() + profile.puzzleDepthModifier) % puzzles.size).let {
            if (it < 0) it + puzzles.size else it
        }
        return puzzles[index].copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty
        )
    }

    private fun emptyBoard(): List<List<Int>> =
        List(ReversiEngine.SIZE) { List(ReversiEngine.SIZE) { ReversiEngine.EMPTY } }

    private fun lineFlipPuzzle(): ReversiLevel {
        val board = emptyBoard().map { it.toMutableList() }.toMutableList()
        board[3][2] = ReversiEngine.WHITE
        board[3][3] = ReversiEngine.WHITE
        board[3][4] = ReversiEngine.WHITE
        board[3][5] = ReversiEngine.BLACK
        board[4][3] = ReversiEngine.BLACK
        return ReversiLevel(
            seed = 0,
            levelNumber = 1,
            difficulty = Difficulty.EASY,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }

    private fun cornerPuzzle(): ReversiLevel {
        val board = emptyBoard().map { it.toMutableList() }.toMutableList()
        board[0][1] = ReversiEngine.WHITE
        board[1][0] = ReversiEngine.WHITE
        board[1][1] = ReversiEngine.BLACK
        board[2][2] = ReversiEngine.BLACK
        return ReversiLevel(
            seed = 0,
            levelNumber = 2,
            difficulty = Difficulty.MEDIUM,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }

    private fun multiFlipPuzzle(): ReversiLevel {
        val board = emptyBoard().map { it.toMutableList() }.toMutableList()
        board[2][3] = ReversiEngine.WHITE
        board[3][2] = ReversiEngine.WHITE
        board[3][3] = ReversiEngine.BLACK
        board[3][4] = ReversiEngine.WHITE
        board[4][3] = ReversiEngine.WHITE
        board[4][4] = ReversiEngine.BLACK
        board[5][3] = ReversiEngine.BLACK
        return ReversiLevel(
            seed = 0,
            levelNumber = 3,
            difficulty = Difficulty.HARD,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }
}
