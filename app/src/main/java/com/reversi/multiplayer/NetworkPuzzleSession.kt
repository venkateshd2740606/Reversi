package com.reversi.multiplayer

import com.reversi.domain.model.ReversiGame
import com.reversi.domain.model.ReversiPlayer
import com.reversi.domain.model.Difficulty
import com.reversi.domain.model.MultiplayerMode
import com.reversi.domain.model.MultiplayerSession
import com.reversi.domain.model.P2PRole
import com.reversi.engine.ReversiEngine
import com.reversi.engine.ReversiGenerator
import com.reversi.network.P2PMessage
import com.reversi.network.P2PSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkPuzzleSession @Inject constructor(
    private val p2pSessionManager: P2PSessionManager
) {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: ReversiGame? = null
    private var localName = "Player 1"
    private var remoteName = "Player 2"
    private var isMyTurn = false

    val isLocalTurn: Boolean get() = isMyTurn

    suspend fun startAsHost(localPlayer: String, remotePlayer: String, difficulty: Difficulty) {
        localName = localPlayer
        remoteName = remotePlayer
        val seed = System.currentTimeMillis()
        val level = ReversiGenerator.generate(seed, 1, difficulty)
        val game = ReversiEngine.createInitialGame(level)
        sharedGame = game
        isMyTurn = true
        publishSession(difficulty, seed, isActive = true)
        p2pSessionManager.send(
            P2PMessage.gameStart(
                levelSeed = seed,
                levelNumber = 1,
                hostName = localName,
                difficulty = difficulty.name
            )
        )
    }

    fun getGame(): ReversiGame? = sharedGame

    suspend fun applyLocalMove(row: Int, col: Int): ReversiGame? {
        if (!isMyTurn) return null
        val game = sharedGame ?: return null
        val updated = ReversiEngine.placeDisc(game, row, col) ?: return null
        sharedGame = updated
        if (!updated.isCompleted && updated.currentPlayer == ReversiPlayer.WHITE) {
            isMyTurn = false
            publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
        }
        p2pSessionManager.send(P2PMessage.move("move:$row:$col"))
        return updated
    }

    suspend fun onRemoteMessage(message: P2PMessage): ReversiGame? {
        return when (message.type) {
            P2PMessage.TYPE_GAME_START -> {
                val seed = message.levelSeed ?: return null
                val levelNumber = message.levelNumber ?: 1
                val difficulty = message.difficulty?.let {
                    runCatching { Difficulty.valueOf(it) }.getOrNull()
                } ?: Difficulty.MEDIUM
                val level = ReversiGenerator.generate(seed, levelNumber, difficulty)
                val game = ReversiEngine.createInitialGame(level)
                sharedGame = game
                isMyTurn = false
                remoteName = message.playerName ?: remoteName
                publishSession(difficulty, seed, isActive = true)
                game
            }
            P2PMessage.TYPE_MOVE -> {
                if (isMyTurn) return sharedGame
                val parts = message.movePayload?.removePrefix("move:")?.split(":") ?: return null
                if (parts.size != 2) return null
                val row = parts[0].toIntOrNull() ?: return null
                val col = parts[1].toIntOrNull() ?: return null
                val game = sharedGame ?: return null
                val updated = ReversiEngine.placeDisc(game, row, col) ?: return null
                sharedGame = updated
                if (!updated.isCompleted && updated.currentPlayer == ReversiPlayer.BLACK) {
                    isMyTurn = true
                    publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
                }
                updated
            }
            P2PMessage.TYPE_RESIGN -> {
                isMyTurn = false
                sharedGame
            }
            else -> sharedGame
        }
    }

    suspend fun resign() {
        p2pSessionManager.send(P2PMessage.resign())
    }

    fun onRoundWon(localWon: Boolean) {
        val session = _session.value ?: return
        val newLocal = session.localScore + if (localWon) 1 else 0
        val newRemote = session.remoteScore + if (localWon) 0 else 1
        val newLevel = ReversiGenerator.generate(
            session.seed + newLocal + newRemote,
            newLocal + newRemote + 1,
            session.difficulty
        )
        sharedGame = ReversiEngine.createInitialGame(newLevel)
        isMyTurn = if (localWon) {
            p2pSessionManager.role.value != P2PRole.HOST
        } else {
            p2pSessionManager.role.value == P2PRole.HOST
        }
        _session.value = session.copy(
            localScore = newLocal,
            remoteScore = newRemote,
            activePlayerName = if (isMyTurn) localName else remoteName
        )
    }

    fun end() {
        _session.value = null
        sharedGame = null
        isMyTurn = false
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.LOCAL_P2P,
            localPlayerName = localName,
            remotePlayerName = remoteName,
            activePlayerName = if (isMyTurn) localName else remoteName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
