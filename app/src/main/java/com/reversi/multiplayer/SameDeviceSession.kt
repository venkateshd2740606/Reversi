package com.reversi.multiplayer

import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.MultiplayerMode
import com.reversi.domain.model.MultiplayerSession
import com.reversi.domain.model.ReversiGame
import com.reversi.domain.model.ReversiPlayer
import com.reversi.engine.ReversiEngine
import com.reversi.engine.ReversiGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SameDeviceSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: ReversiGame? = null
    private var playerOneName = "Player 1"
    private var playerTwoName = "Player 2"

    fun start(playerOne: String, playerTwo: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerOneName = playerOne
        playerTwoName = playerTwo
        val level = ReversiGenerator.generate(seed, 1, difficulty)
        sharedGame = ReversiEngine.createInitialGame(level)
        publishSession(difficulty, seed, isActive = true)
    }

    fun getActiveGame(): ReversiGame? = sharedGame

    fun applySquareClick(row: Int, col: Int): ReversiGame? {
        val game = sharedGame ?: return null
        val updated = ReversiEngine.placeDisc(game, row, col) ?: return game

        if (updated.isCompleted) {
            val session = _session.value ?: return updated
            val blackWon = updated.winner == ReversiPlayer.BLACK
            val newLocalScore = session.localScore + if (blackWon) 1 else 0
            val newRemoteScore = session.remoteScore + if (blackWon) 0 else 1
            val newLevel = ReversiGenerator.generate(
                session.seed + newLocalScore + newRemoteScore,
                newLocalScore + newRemoteScore + 1,
                session.difficulty
            )
            sharedGame = ReversiEngine.createInitialGame(newLevel)
            _session.value = session.copy(
                localScore = newLocalScore,
                remoteScore = newRemoteScore,
                activePlayerName = playerOneName
            )
            return updated
        }

        sharedGame = updated
        publishSession(
            difficulty = _session.value?.difficulty ?: Difficulty.MEDIUM,
            seed = _session.value?.seed ?: System.currentTimeMillis(),
            isActive = true
        )
        return updated
    }

    fun end() {
        _session.value = null
        sharedGame = null
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        val game = sharedGame
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerOneName,
            remotePlayerName = playerTwoName,
            activePlayerName = if (game?.currentPlayer == ReversiPlayer.BLACK) playerOneName else playerTwoName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
