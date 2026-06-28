package com.reversi.engine

import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.ReversiLevelMode
import com.reversi.domain.model.ReversiPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReversiEngineTest {

    @Test
    fun standardBoard_hasFourDiscs() {
        val board = ReversiEngine.standardBoard()
        val discs = board.flatten().count { it != ReversiEngine.EMPTY }
        assertEquals(4, discs)
    }

    @Test
    fun placeDisc_flipsOpponentLine() {
        val level = TutorialLevels.getTutorialLevel(2)!!
        val game = ReversiEngine.createInitialGame(level)
        val move = ReversiEngine.legalMoves(game.board, ReversiPlayer.BLACK).first()
        val updated = ReversiEngine.placeDisc(game, move.first, move.second)
        assertNotNull(updated)
        assertEquals(game.moves + 1, updated!!.moves)
        assertTrue(updated.blackCount > game.blackCount)
    }

    @Test
    fun getHintMove_returnsLegalCoords() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = ReversiEngine.createInitialGame(level)
        val hint = ReversiEngine.getHintMove(game)
        assertNotNull(hint)
        assertTrue(ReversiEngine.isLegalMove(game.board, hint!!.first, hint.second, game.currentPlayer))
    }

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(ReversiEngine.validateLevel(level))
    }

    @Test
    fun tutorial_hasFiveLevels() {
        assertEquals(5, TutorialLevels.all.size)
    }

    @Test
    fun generatedLevel_isValid() {
        val level = ReversiGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(ReversiEngine.validateLevel(level))
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = ReversiGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = ReversiGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.initialBoard, b.initialBoard)
        assertEquals(a.mode, b.mode)
    }

    @Test
    fun standardLevel_usesStandardMode() {
        val level = ReversiGenerator.generate(1L, 1, Difficulty.EASY)
        assertEquals(ReversiLevelMode.STANDARD, level.mode)
    }
}
