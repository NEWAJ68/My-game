package com.example.game

enum class PlayerCharacter {
    LION,
    PANDA;

    fun opponent(): PlayerCharacter = when (this) {
        LION -> PANDA
        PANDA -> LION
    }
}

enum class GameMode {
    TWO_PLAYER,
    VS_COMPUTER
}

enum class AiDifficulty {
    EASY,
    MEDIUM,
    HARD
}

enum class SymbolStyle {
    ANIMALS,
    CLASSIC_XO,
    SUNU_PAPA
}

enum class AppScreen {
    LOADING,
    HOME,
    SETUP,
    GAME
}

data class ScoreBoard(
    val lionWins: Int = 0,
    val pandaWins: Int = 0,
    val draws: Int = 0
)

sealed class GameResult {
    data object InProgress : GameResult()
    data class Win(
        val winner: PlayerCharacter,
        val winningLine: List<Int>
    ) : GameResult()
    data object Draw : GameResult()
}

data class GameUiState(
    val screen: AppScreen = AppScreen.LOADING,
    val symbolStyle: SymbolStyle = SymbolStyle.ANIMALS,
    val board: List<PlayerCharacter?> = List(9) { null },
    val currentTurn: PlayerCharacter = PlayerCharacter.LION,
    val startingPlayer: PlayerCharacter = PlayerCharacter.LION,
    val humanPlayer: PlayerCharacter = PlayerCharacter.LION,
    val gameMode: GameMode = GameMode.TWO_PLAYER,
    val difficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val result: GameResult = GameResult.InProgress,
    val isComputerThinking: Boolean = false,
    val showCelebration: Boolean = false,
    val showResetScoreDialog: Boolean = false,
    val animalScores: ScoreBoard = ScoreBoard(),
    val classicScores: ScoreBoard = ScoreBoard(),
    val familyScores: ScoreBoard = ScoreBoard(),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val lastMovedIndex: Int? = null,
    val roundId: Int = 1
) {
    val scores: ScoreBoard
        get() = when (symbolStyle) {
            SymbolStyle.ANIMALS -> animalScores
            SymbolStyle.CLASSIC_XO -> classicScores
            SymbolStyle.SUNU_PAPA -> familyScores
        }

    val computerPlayer: PlayerCharacter
        get() = humanPlayer.opponent()

    val isComputersTurn: Boolean
        get() = gameMode == GameMode.VS_COMPUTER &&
            result is GameResult.InProgress &&
            currentTurn == computerPlayer
}
