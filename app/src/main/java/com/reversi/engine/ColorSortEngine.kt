package com.reversi.engine

import androidx.compose.ui.graphics.Color
import com.reversi.domain.model.ReversiGame
import com.reversi.domain.model.ReversiLevel
import com.reversi.domain.model.ReversiPlayer
import com.reversi.domain.model.GameStatus

object ReversiPalette {
    val blackDisc = Color(0xFF212121)
    val whiteDisc = Color(0xFFF5F5F5)
    val boardGreen = Color(0xFF1B5E20)
    val boardGreenLight = Color(0xFF2E7D32)
    val validMove = Color(0x804CAF50)
    val hintMove = Color(0xFFFFEB3B)

    fun colorForDisc(disc: Int): Color = when (disc) {
        ReversiEngine.BLACK -> blackDisc
        ReversiEngine.WHITE -> whiteDisc
        else -> Color.Transparent
    }
}

object ReversiEngine {

    const val SIZE = 8
    const val EMPTY = 0
    const val BLACK = 1
    const val WHITE = 2

    private val DIRECTIONS = listOf(
        -1 to -1, -1 to 0, -1 to 1,
        0 to -1, 0 to 1,
        1 to -1, 1 to 0, 1 to 1
    )

    fun createInitialGame(level: ReversiLevel): ReversiGame {
        val board = if (level.initialBoard.isNotEmpty()) {
            level.initialBoard.map { it.toList() }
        } else {
            standardBoard()
        }
        val counts = countDiscs(board)
        return ReversiGame(
            level = level,
            board = board,
            currentPlayer = ReversiPlayer.BLACK,
            blackCount = counts.first,
            whiteCount = counts.second
        )
    }

    fun standardBoard(): List<List<Int>> {
        val board = List(SIZE) { List(SIZE) { EMPTY } }.map { it.toMutableList() }.toMutableList()
        board[3][3] = WHITE
        board[3][4] = BLACK
        board[4][3] = BLACK
        board[4][4] = WHITE
        return board.map { it.toList() }
    }

    fun discOwner(disc: Int): ReversiPlayer? = when (disc) {
        BLACK -> ReversiPlayer.BLACK
        WHITE -> ReversiPlayer.WHITE
        else -> null
    }

    fun playerDisc(player: ReversiPlayer): Int = if (player == ReversiPlayer.BLACK) BLACK else WHITE

    fun opponentDisc(player: ReversiPlayer): Int = playerDisc(player.opponent())

    fun legalMoves(board: List<List<Int>>, player: ReversiPlayer): List<Pair<Int, Int>> {
        val moves = mutableListOf<Pair<Int, Int>>()
        for (row in 0 until SIZE) {
            for (col in 0 until SIZE) {
                if (isLegalMove(board, row, col, player)) {
                    moves.add(row to col)
                }
            }
        }
        return moves
    }

    fun isLegalMove(board: List<List<Int>>, row: Int, col: Int, player: ReversiPlayer): Boolean {
        if (row !in 0 until SIZE || col !in 0 until SIZE) return false
        if (board[row][col] != EMPTY) return false
        return flipsForMove(board, row, col, player).isNotEmpty()
    }

    fun flipsForMove(board: List<List<Int>>, row: Int, col: Int, player: ReversiPlayer): List<Pair<Int, Int>> {
        val disc = playerDisc(player)
        val opponent = opponentDisc(player)
        val flips = mutableListOf<Pair<Int, Int>>()
        for ((dr, dc) in DIRECTIONS) {
            val line = mutableListOf<Pair<Int, Int>>()
            var r = row + dr
            var c = col + dc
            while (r in 0 until SIZE && c in 0 until SIZE && board[r][c] == opponent) {
                line.add(r to c)
                r += dr
                c += dc
            }
            if (line.isNotEmpty() && r in 0 until SIZE && c in 0 until SIZE && board[r][c] == disc) {
                flips.addAll(line)
            }
        }
        return flips
    }

    fun onSquareClick(game: ReversiGame, row: Int, col: Int): ReversiGame {
        if (game.isCompleted) return game
        return placeDisc(game, row, col) ?: game
    }

    fun placeDisc(game: ReversiGame, row: Int, col: Int): ReversiGame? {
        if (!isLegalMove(game.board, row, col, game.currentPlayer)) return null
        val flips = flipsForMove(game.board, row, col, game.currentPlayer)
        val board = game.board.map { it.toMutableList() }.toMutableList()
        board[row][col] = playerDisc(game.currentPlayer)
        flips.forEach { (r, c) -> board[r][c] = playerDisc(game.currentPlayer) }
        val counts = countDiscs(board)
        var updated = game.copy(
            board = board.map { it.toList() },
            moves = game.moves + 1,
            blackCount = counts.first,
            whiteCount = counts.second,
            lastPlayedAt = System.currentTimeMillis()
        )
        updated = resolveNextTurn(updated)
        return updated
    }

    private fun resolveNextTurn(game: ReversiGame): ReversiGame {
        if (isBoardFull(game.board)) {
            return finishGame(game)
        }
        var nextPlayer = game.currentPlayer.opponent()
        if (legalMoves(game.board, nextPlayer).isEmpty()) {
            if (legalMoves(game.board, game.currentPlayer).isEmpty()) {
                return finishGame(game)
            }
            nextPlayer = game.currentPlayer
        }
        return game.copy(currentPlayer = nextPlayer)
    }

    private fun finishGame(game: ReversiGame): ReversiGame {
        val counts = countDiscs(game.board)
        val winner = when {
            counts.first > counts.second -> ReversiPlayer.BLACK
            counts.second > counts.first -> ReversiPlayer.WHITE
            else -> null
        }
        return game.copy(
            blackCount = counts.first,
            whiteCount = counts.second,
            winner = winner,
            status = GameStatus.COMPLETED,
            completedAt = System.currentTimeMillis()
        )
    }

    fun countDiscs(board: List<List<Int>>): Pair<Int, Int> {
        var black = 0
        var white = 0
        board.flatten().forEach { disc ->
            when (disc) {
                BLACK -> black++
                WHITE -> white++
            }
        }
        return black to white
    }

    private fun isBoardFull(board: List<List<Int>>): Boolean =
        board.flatten().none { it == EMPTY }

    fun validDestinations(game: ReversiGame): List<Pair<Int, Int>> =
        legalMoves(game.board, game.currentPlayer)

    fun isWon(game: ReversiGame): Boolean = game.winner != null || game.isCompleted

    fun getHintMove(game: ReversiGame): Pair<Int, Int>? {
        val moves = legalMoves(game.board, game.currentPlayer)
        if (moves.isEmpty()) return null
        return bestMove(game.board, game.currentPlayer, depth = 2)
    }

    fun applyHint(game: ReversiGame): ReversiGame {
        val move = getHintMove(game) ?: return game
        return placeDisc(game, move.first, move.second)
            ?.copy(hintsUsed = game.hintsUsed + 1) ?: game
    }

    fun validateLevel(level: ReversiLevel): Boolean {
        val board = if (level.initialBoard.isNotEmpty()) level.initialBoard else standardBoard()
        if (board.size != SIZE || board.any { it.size != SIZE }) return false
        return legalMoves(board, ReversiPlayer.BLACK).isNotEmpty() ||
            legalMoves(board, ReversiPlayer.WHITE).isNotEmpty()
    }

    fun optimalMoveCount(game: ReversiGame): Int = 1

    private fun bestMove(board: List<List<Int>>, player: ReversiPlayer, depth: Int): Pair<Int, Int> {
        val moves = legalMoves(board, player)
        if (moves.isEmpty()) return 0 to 0
        var best = moves.first()
        var bestScore = Int.MIN_VALUE
        for ((row, col) in moves) {
            val nextBoard = applyMoveToBoard(board, row, col, player)
            val score = if (depth <= 1) {
                evaluateBoard(nextBoard, player)
            } else {
                minimax(nextBoard, player.opponent(), depth - 1, player, Int.MIN_VALUE, Int.MAX_VALUE)
            }
            if (score > bestScore) {
                bestScore = score
                best = row to col
            }
        }
        return best
    }

    private fun minimax(
        board: List<List<Int>>,
        player: ReversiPlayer,
        depth: Int,
        maximizing: ReversiPlayer,
        alpha: Int,
        beta: Int
    ): Int {
        if (depth == 0 || isTerminal(board)) {
            return evaluateBoard(board, maximizing)
        }
        val moves = legalMoves(board, player)
        if (moves.isEmpty()) {
            val opponentMoves = legalMoves(board, player.opponent())
            if (opponentMoves.isEmpty()) return evaluateBoard(board, maximizing)
            return minimax(board, player.opponent(), depth - 1, maximizing, alpha, beta)
        }
        var a = alpha
        var b = beta
        if (player == maximizing) {
            var maxEval = Int.MIN_VALUE
            for ((row, col) in moves) {
                val next = applyMoveToBoard(board, row, col, player)
                maxEval = maxOf(maxEval, minimax(next, player.opponent(), depth - 1, maximizing, a, b))
                a = maxOf(a, maxEval)
                if (b <= a) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE
            for ((row, col) in moves) {
                val next = applyMoveToBoard(board, row, col, player)
                minEval = minOf(minEval, minimax(next, player.opponent(), depth - 1, maximizing, a, b))
                b = minOf(b, minEval)
                if (b <= a) break
            }
            return minEval
        }
    }

    private fun isTerminal(board: List<List<Int>>): Boolean =
        isBoardFull(board) ||
            (legalMoves(board, ReversiPlayer.BLACK).isEmpty() &&
                legalMoves(board, ReversiPlayer.WHITE).isEmpty())

    private fun evaluateBoard(board: List<List<Int>>, player: ReversiPlayer): Int {
        val counts = countDiscs(board)
        val mine = if (player == ReversiPlayer.BLACK) counts.first else counts.second
        val theirs = if (player == ReversiPlayer.BLACK) counts.second else counts.first
        val cornerWeight = 25
        val corners = listOf(0 to 0, 0 to 7, 7 to 0, 7 to 7)
        var score = (mine - theirs) * 10
        corners.forEach { (r, c) ->
            when (board[r][c]) {
                playerDisc(player) -> score += cornerWeight
                playerDisc(player.opponent()) -> score -= cornerWeight
            }
        }
        return score
    }

    private fun applyMoveToBoard(
        board: List<List<Int>>,
        row: Int,
        col: Int,
        player: ReversiPlayer
    ): List<List<Int>> {
        val flips = flipsForMove(board, row, col, player)
        val next = board.map { it.toMutableList() }.toMutableList()
        next[row][col] = playerDisc(player)
        flips.forEach { (r, c) -> next[r][c] = playerDisc(player) }
        return next.map { it.toList() }
    }
}
