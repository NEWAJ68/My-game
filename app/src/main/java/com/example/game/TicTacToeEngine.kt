package com.example.game

import kotlin.random.Random

object TicTacToeEngine {

    val WINNING_COMBINATIONS: List<List<Int>> = listOf(
        listOf(0, 1, 2), // Top row
        listOf(3, 4, 5), // Middle row
        listOf(6, 7, 8), // Bottom row
        listOf(0, 3, 6), // Left column
        listOf(1, 4, 7), // Middle column
        listOf(2, 5, 8), // Right column
        listOf(0, 4, 8), // Main diagonal
        listOf(2, 4, 6)  // Anti-diagonal
    )

    fun evaluateBoard(board: List<PlayerCharacter?>): GameResult {
        require(board.size == 9) { "Board must have exactly 9 cells" }
        for (line in WINNING_COMBINATIONS) {
            val first = board[line[0]]
            if (first != null && first == board[line[1]] && first == board[line[2]]) {
                return GameResult.Win(winner = first, winningLine = line)
            }
        }
        return if (board.none { it == null }) {
            GameResult.Draw
        } else {
            GameResult.InProgress
        }
    }

    fun chooseAiMove(
        board: List<PlayerCharacter?>,
        aiPlayer: PlayerCharacter,
        difficulty: AiDifficulty,
        random: Random = Random.Default
    ): Int? {
        val available = board.indices.filter { board[it] == null }
        if (available.isEmpty()) return null

        return when (difficulty) {
            AiDifficulty.EASY -> chooseEasyMove(board, aiPlayer, available, random)
            AiDifficulty.MEDIUM -> chooseMediumMove(board, aiPlayer, available, random)
            AiDifficulty.HARD -> chooseBestMinimaxMove(board, aiPlayer, random)
        }
    }

    private fun chooseEasyMove(
        board: List<PlayerCharacter?>,
        aiPlayer: PlayerCharacter,
        available: List<Int>,
        random: Random
    ): Int {
        // Playful & friendly for young children: mostly random, occasional smart move
        if (random.nextFloat() < 0.25f) {
            findImmediateWinningMove(board, aiPlayer)?.let { return it }
        }
        return available[random.nextInt(available.size)]
    }

    private fun chooseMediumMove(
        board: List<PlayerCharacter?>,
        aiPlayer: PlayerCharacter,
        available: List<Int>,
        random: Random
    ): Int {
        // Always grab an immediate win
        findImmediateWinningMove(board, aiPlayer)?.let { return it }

        // Usually block an immediate loss (75% chance)
        if (random.nextFloat() < 0.75f) {
            findImmediateWinningMove(board, aiPlayer.opponent())?.let { return it }
        }

        // Half the time play optimally, half the time pick a fun strategic or random tile
        return if (random.nextFloat() < 0.45f) {
            chooseBestMinimaxMove(board, aiPlayer, random) ?: available[random.nextInt(available.size)]
        } else {
            val preferred = listOf(4, 0, 2, 6, 8).filter { it in available }
            if (preferred.isNotEmpty() && random.nextFloat() < 0.6f) {
                preferred[random.nextInt(preferred.size)]
            } else {
                available[random.nextInt(available.size)]
            }
        }
    }

    private fun findImmediateWinningMove(
        board: List<PlayerCharacter?>,
        player: PlayerCharacter
    ): Int? {
        val mutable = board.toMutableList()
        for (i in 0 until 9) {
            if (mutable[i] == null) {
                mutable[i] = player
                val res = evaluateBoard(mutable)
                mutable[i] = null
                if (res is GameResult.Win && res.winner == player) {
                    return i
                }
            }
        }
        return null
    }

    private fun chooseBestMinimaxMove(
        board: List<PlayerCharacter?>,
        aiPlayer: PlayerCharacter,
        random: Random
    ): Int? {
        val available = board.indices.filter { board[it] == null }
        if (available.isEmpty()) return null

        // Fast opening shortcut on empty board: pick center or a corner
        if (available.size == 9) {
            val openings = listOf(4, 0, 2, 6, 8)
            return openings[random.nextInt(openings.size)]
        }

        val mutable = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (index in available) {
            mutable[index] = aiPlayer
            val score = minimax(
                board = mutable,
                depth = 0,
                isMaximizing = false,
                aiPlayer = aiPlayer,
                humanPlayer = aiPlayer.opponent(),
                alphaInit = Int.MIN_VALUE,
                betaInit = Int.MAX_VALUE
            )
            mutable[index] = null

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(index)
            } else if (score == bestScore) {
                bestMoves.add(index)
            }
        }

        return bestMoves.ifEmpty { available }.let { it[random.nextInt(it.size)] }
    }

    private fun minimax(
        board: MutableList<PlayerCharacter?>,
        depth: Int,
        isMaximizing: Boolean,
        aiPlayer: PlayerCharacter,
        humanPlayer: PlayerCharacter,
        alphaInit: Int,
        betaInit: Int
    ): Int {
        when (val result = evaluateBoard(board)) {
            is GameResult.Win -> {
                return if (result.winner == aiPlayer) 10 - depth else depth - 10
            }
            GameResult.Draw -> return 0
            GameResult.InProgress -> Unit
        }

        var alpha = alphaInit
        var beta = betaInit

        return if (isMaximizing) {
            var maxEval = Int.MIN_VALUE
            for (i in 0 until 9) {
                if (board[i] == null) {
                    board[i] = aiPlayer
                    val eval = minimax(board, depth + 1, false, aiPlayer, humanPlayer, alpha, beta)
                    board[i] = null
                    if (eval > maxEval) maxEval = eval
                    if (eval > alpha) alpha = eval
                    if (beta <= alpha) break
                }
            }
            maxEval
        } else {
            var minEval = Int.MAX_VALUE
            for (i in 0 until 9) {
                if (board[i] == null) {
                    board[i] = humanPlayer
                    val eval = minimax(board, depth + 1, true, aiPlayer, humanPlayer, alpha, beta)
                    board[i] = null
                    if (eval < minEval) minEval = eval
                    if (eval < beta) beta = eval
                    if (beta <= alpha) break
                }
            }
            minEval
        }
    }
}
