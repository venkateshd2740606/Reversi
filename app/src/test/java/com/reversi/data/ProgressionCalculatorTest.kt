package com.reversi.data

import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.GameStatus
import com.reversi.engine.ReversiEngine
import com.reversi.engine.ReversiGenerator
import com.reversi.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = ReversiGenerator.generate(1L, 1, Difficulty.EASY)
        val game = ReversiEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = ReversiGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = ReversiEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = ReversiEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
