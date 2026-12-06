package com.example

import com.example.game.AiDifficulty
import com.example.game.GameResult
import com.example.game.PlayerCharacter
import com.example.game.TicTacToeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TicTacToeEngineTest {

    @Test
    fun detectsAllEightWinningCombinations() {
        for (line in TicTacToeEngine.WINNING_COMBINATIONS) {
            val board = MutableList<PlayerCharacter?>(9) { null }
            line.forEach { board[it] = PlayerCharacter.LION }
            val result = TicTacToeEngine.evaluateBoard(board)
            assertTrue("Expected win for $line", result is GameResult.Win)
            val win = result as GameResult.Win
            assertEquals(PlayerCharacter.LION, win.winner)
            assertEquals(line, win.winningLine)
        }
    }

    @Test
    fun detectsDrawCorrectly() {
        val board = listOf(
            PlayerCharacter.LION, PlayerCharacter.PANDA, PlayerCharacter.LION,
            PlayerCharacter.LION, PlayerCharacter.PANDA, PlayerCharacter.PANDA,
            PlayerCharacter.PANDA, PlayerCharacter.LION, PlayerCharacter.LION
        )
        assertEquals(GameResult.Draw, TicTacToeEngine.evaluateBoard(board))
    }

    @Test
    fun hardAiTakesImmediateWin() {
        val board = listOf<PlayerCharacter?>(
            PlayerCharacter.PANDA, PlayerCharacter.PANDA, null,
            PlayerCharacter.LION, PlayerCharacter.LION, null,
            null, null, null
        )
        val move = TicTacToeEngine.chooseAiMove(
            board = board,
            aiPlayer = PlayerCharacter.PANDA,
            difficulty = AiDifficulty.HARD,
            random = Random(1)
        )
        assertEquals(2, move)
    }

    @Test
    fun hardAiBlocksImmediateOpponentWin() {
        val board = listOf<PlayerCharacter?>(
            PlayerCharacter.LION, PlayerCharacter.LION, null,
            null, PlayerCharacter.PANDA, null,
            null, null, null
        )
        val move = TicTacToeEngine.chooseAiMove(
            board = board,
            aiPlayer = PlayerCharacter.PANDA,
            difficulty = AiDifficulty.HARD,
            random = Random(1)
        )
        assertEquals(2, move)
    }

    @Test
    fun aiNeverSelectsOccupiedCellAndReturnsNullWhenFull() {
        val partialBoard = listOf<PlayerCharacter?>(
            PlayerCharacter.LION, PlayerCharacter.PANDA, PlayerCharacter.LION,
            PlayerCharacter.PANDA, null, PlayerCharacter.LION,
            PlayerCharacter.PANDA, PlayerCharacter.LION, PlayerCharacter.PANDA
        )
        for (difficulty in AiDifficulty.entries) {
            val move = TicTacToeEngine.chooseAiMove(partialBoard, PlayerCharacter.PANDA, difficulty, Random(7))
            assertNotNull(move)
            assertEquals(4, move)
        }

        val fullBoard = List<PlayerCharacter?>(9) { PlayerCharacter.LION }
        assertNull(TicTacToeEngine.chooseAiMove(fullBoard, PlayerCharacter.PANDA, AiDifficulty.EASY))
    }
}
