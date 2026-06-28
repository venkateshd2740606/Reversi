package com.reversi.engine

import com.reversi.domain.model.ReversiLevel
import com.reversi.domain.model.ReversiLevelMode
import com.reversi.domain.model.Difficulty

object TutorialLevels {

    val all: List<ReversiLevel> = listOf(
        level1Opening(),
        level2SingleFlip(),
        level3LineFlip(),
        level4DiagonalFlip(),
        level5CornerPlay()
    )

    fun getTutorialLevel(index: Int): ReversiLevel? = all.getOrNull(index)

    private fun emptyBoard(): MutableList<MutableList<Int>> =
        List(ReversiEngine.SIZE) { List(ReversiEngine.SIZE) { ReversiEngine.EMPTY } }
            .map { it.toMutableList() }
            .toMutableList()

    private fun level1Opening(): ReversiLevel = ReversiLevel(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        initialBoard = ReversiEngine.standardBoard(),
        mode = ReversiLevelMode.STANDARD
    )

    private fun level2SingleFlip(): ReversiLevel {
        val board = emptyBoard()
        board[3][3] = ReversiEngine.WHITE
        board[3][4] = ReversiEngine.BLACK
        board[4][3] = ReversiEngine.BLACK
        board[4][4] = ReversiEngine.WHITE
        board[2][3] = ReversiEngine.WHITE
        return ReversiLevel(
            seed = 2,
            levelNumber = 2,
            difficulty = Difficulty.BEGINNER,
            isTutorial = true,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }

    private fun level3LineFlip(): ReversiLevel {
        val board = emptyBoard()
        board[3][2] = ReversiEngine.WHITE
        board[3][3] = ReversiEngine.WHITE
        board[3][4] = ReversiEngine.WHITE
        board[3][5] = ReversiEngine.BLACK
        board[4][3] = ReversiEngine.BLACK
        return ReversiLevel(
            seed = 3,
            levelNumber = 3,
            difficulty = Difficulty.EASY,
            isTutorial = true,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }

    private fun level4DiagonalFlip(): ReversiLevel {
        val board = emptyBoard()
        board[2][2] = ReversiEngine.WHITE
        board[3][3] = ReversiEngine.WHITE
        board[4][4] = ReversiEngine.WHITE
        board[3][4] = ReversiEngine.BLACK
        board[4][3] = ReversiEngine.BLACK
        board[5][5] = ReversiEngine.BLACK
        return ReversiLevel(
            seed = 4,
            levelNumber = 4,
            difficulty = Difficulty.EASY,
            isTutorial = true,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }

    private fun level5CornerPlay(): ReversiLevel {
        val board = emptyBoard()
        board[0][1] = ReversiEngine.WHITE
        board[1][0] = ReversiEngine.WHITE
        board[1][1] = ReversiEngine.BLACK
        board[2][2] = ReversiEngine.BLACK
        board[0][0] = ReversiEngine.EMPTY
        return ReversiLevel(
            seed = 5,
            levelNumber = 5,
            difficulty = Difficulty.MEDIUM,
            isTutorial = true,
            initialBoard = board.map { it.toList() },
            mode = ReversiLevelMode.PUZZLE
        )
    }
}
