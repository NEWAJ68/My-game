package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.PlayerSetupScreen
import com.example.ui.theme.HappyTicTacToeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HappyTicTacToeTheme {
                HappyTicTacToeApp()
            }
        }
    }
}

@Composable
fun HappyTicTacToeApp(
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.screen,
        transitionSpec = {
            (fadeIn(animationSpec = tween(120)) + scaleIn(initialScale = 0.98f, animationSpec = tween(120)))
                .togetherWith(fadeOut(animationSpec = tween(90)))
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.LOADING -> {
                LoadingScreen()
            }
            AppScreen.HOME -> {
                HomeScreen(
                    symbolStyle = uiState.symbolStyle,
                    scores = uiState.scores,
                    soundEnabled = uiState.soundEnabled,
                    onSelectSymbolStyle = viewModel::selectSymbolStyle,
                    onPlayClick = viewModel::openSetup,
                    onToggleSound = viewModel::toggleSound
                )
            }
            AppScreen.SETUP -> {
                PlayerSetupScreen(
                    symbolStyle = uiState.symbolStyle,
                    selectedMode = uiState.gameMode,
                    humanPlayer = uiState.humanPlayer,
                    startingPlayer = uiState.startingPlayer,
                    difficulty = uiState.difficulty,
                    soundEnabled = uiState.soundEnabled,
                    onSelectMode = viewModel::selectGameMode,
                    onSelectHumanCharacter = viewModel::selectHumanCharacter,
                    onSelectStartingPlayer = viewModel::selectStartingPlayer,
                    onSelectDifficulty = viewModel::selectDifficulty,
                    onStartGame = viewModel::startGameFromSetup,
                    onBack = viewModel::navigateHome,
                    onToggleSound = viewModel::toggleSound
                )
            }
            AppScreen.GAME -> {
                GameScreen(
                    uiState = uiState,
                    onCellClick = viewModel::onCellClicked,
                    onNewGame = viewModel::startNewGame,
                    onRequestResetScore = viewModel::requestResetScore,
                    onDismissResetScore = viewModel::dismissResetScore,
                    onConfirmResetScore = viewModel::confirmResetScore,
                    onDismissCelebration = viewModel::dismissCelebration,
                    onBackToSetup = viewModel::openSetup,
                    onGoHome = viewModel::navigateHome,
                    onToggleSound = viewModel::toggleSound
                )
            }
        }
    }
}
