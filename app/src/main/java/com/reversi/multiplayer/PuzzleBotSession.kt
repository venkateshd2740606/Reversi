package com.reversi.multiplayer

import com.reversi.domain.model.ReversiGame
import com.reversi.domain.model.ReversiPlayer
import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.MultiplayerMode
import com.reversi.domain.model.MultiplayerSession
import com.reversi.engine.ReversiEngine
import com.reversi.engine.ReversiGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: ReversiGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = ReversiGenerator.generate(seed, 1, difficulty)
        playerGame = ReversiEngine.createInitialGame(level)
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): ReversiGame? = playerGame

    fun applyPlayerMove(row: Int, col: Int): ReversiGame? {
        val game = playerGame ?: return null
        val updated = ReversiEngine.placeDisc(game, row, col) ?: return null
        playerGame = updated
        return updated
    }

    fun applyBotMove(): ReversiGame? {
        val game = playerGame ?: return null
        if (game.currentPlayer != ReversiPlayer.WHITE || game.isCompleted) return game
        val move = ReversiEngine.getHintMove(game) ?: return game
        val updated = ReversiEngine.placeDisc(game, move.first, move.second) ?: return game
        playerGame = updated
        val session = _session.value
        if (session != null && updated.winner == ReversiPlayer.WHITE) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + 1,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = ReversiGenerator.generate(
            newSeed,
            session.localScore + session.remoteScore + 1,
            session.difficulty
        )
        playerGame = ReversiEngine.createInitialGame(level)
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
    }
}
