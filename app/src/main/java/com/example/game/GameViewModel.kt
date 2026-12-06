package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KidsAudioManager
import com.example.data.GamePreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    private val audioManager = KidsAudioManager(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiTurnJob: Job? = null
    private var celebrationDelayJob: Job? = null

    init {
        observePreferences()
        runLoadingSequence()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            repository.storedDataFlow.collect { stored ->
                audioManager.setSoundEnabled(stored.soundEnabled)
                _uiState.update { state ->
                    state.copy(
                        animalScores = stored.animalScores,
                        classicScores = stored.classicScores,
                        familyScores = stored.familyScores,
                        symbolStyle = stored.symbolStyle,
                        soundEnabled = stored.soundEnabled
                    )
                }
            }
        }
    }

    private fun runLoadingSequence() {
        viewModelScope.launch {
            delay(900L)
            _uiState.update { state ->
                if (state.screen == AppScreen.LOADING) {
                    state.copy(screen = AppScreen.HOME)
                } else {
                    state
                }
            }
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        audioManager.setSoundEnabled(next)
        if (next) {
            audioManager.playButtonClick()
        }
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun openSetup() {
        audioManager.playButtonClick()
        cancelPendingJobs()
        _uiState.update {
            it.copy(
                screen = AppScreen.SETUP,
                showCelebration = false,
                showResetScoreDialog = false
            )
        }
    }

    fun navigateHome() {
        audioManager.playButtonClick()
        cancelPendingJobs()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                isComputerThinking = false,
                showCelebration = false,
                showResetScoreDialog = false
            )
        }
    }

    fun navigateBack() {
        when (_uiState.value.screen) {
            AppScreen.GAME -> openSetup()
            AppScreen.SETUP -> navigateHome()
            AppScreen.HOME, AppScreen.LOADING -> Unit
        }
    }

    fun selectSymbolStyle(style: SymbolStyle) {
        audioManager.playButtonClick()
        _uiState.update { it.copy(symbolStyle = style) }
        viewModelScope.launch {
            repository.setSymbolStyle(style)
        }
    }

    fun selectGameMode(mode: GameMode) {
        audioManager.playButtonClick()
        _uiState.update { it.copy(gameMode = mode) }
    }

    fun selectHumanCharacter(character: PlayerCharacter) {
        audioManager.playButtonClick()
        _uiState.update { it.copy(humanPlayer = character) }
    }

    fun selectStartingPlayer(character: PlayerCharacter) {
        audioManager.playButtonClick()
        _uiState.update { it.copy(startingPlayer = character) }
    }

    fun selectDifficulty(difficulty: AiDifficulty) {
        audioManager.playButtonClick()
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun startGameFromSetup() {
        audioManager.playButtonClick()
        cancelPendingJobs()
        val current = _uiState.value
        val firstTurn = current.startingPlayer
        _uiState.update { state ->
            state.copy(
                screen = AppScreen.GAME,
                board = List(9) { null },
                currentTurn = firstTurn,
                result = GameResult.InProgress,
                isComputerThinking = false,
                showCelebration = false,
                showResetScoreDialog = false,
                lastMovedIndex = null,
                roundId = state.roundId + 1
            )
        }
        triggerAiMoveIfNeeded()
    }

    fun onCellClicked(index: Int) {
        if (index !in 0..8) return
        val state = _uiState.value
        if (state.screen != AppScreen.GAME) return
        if (state.result !is GameResult.InProgress) return
        if (state.isComputerThinking) return
        if (state.board[index] != null) return
        if (state.isComputersTurn) return

        applyMove(index = index, player = state.currentTurn)
    }

    private fun applyMove(index: Int, player: PlayerCharacter) {
        val current = _uiState.value
        if (current.board[index] != null || current.result !is GameResult.InProgress) return

        val updatedBoard = current.board.toMutableList().apply { this[index] = player }
        val evaluation = TicTacToeEngine.evaluateBoard(updatedBoard)

        when (player) {
            PlayerCharacter.LION -> audioManager.playLionMove()
            PlayerCharacter.PANDA -> audioManager.playPandaMove()
        }

        _uiState.update { state ->
            state.copy(
                board = updatedBoard,
                currentTurn = if (evaluation is GameResult.InProgress) player.opponent() else state.currentTurn,
                result = evaluation,
                isComputerThinking = false,
                lastMovedIndex = index
            )
        }

        val activeStyle = current.symbolStyle
        when (evaluation) {
            is GameResult.Win -> {
                viewModelScope.launch { repository.recordWin(evaluation.winner, activeStyle) }
                audioManager.playWinFanfare()
                celebrationDelayJob?.cancel()
                celebrationDelayJob = viewModelScope.launch {
                    delay(220L)
                    _uiState.update { it.copy(showCelebration = true) }
                }
            }
            GameResult.Draw -> {
                viewModelScope.launch { repository.recordDraw(activeStyle) }
                audioManager.playDrawSound()
                celebrationDelayJob?.cancel()
                celebrationDelayJob = viewModelScope.launch {
                    delay(200L)
                    _uiState.update { it.copy(showCelebration = true) }
                }
            }
            GameResult.InProgress -> {
                triggerAiMoveIfNeeded()
            }
        }
    }

    private fun triggerAiMoveIfNeeded() {
        val state = _uiState.value
        if (!state.isComputersTurn) return

        aiTurnJob?.cancel()
        _uiState.update { it.copy(isComputerThinking = true) }

        aiTurnJob = viewModelScope.launch {
            delay(180L)
            val latest = _uiState.value
            if (latest.screen != AppScreen.GAME || !latest.isComputersTurn) {
                _uiState.update { it.copy(isComputerThinking = false) }
                return@launch
            }
            val moveIndex = TicTacToeEngine.chooseAiMove(
                board = latest.board,
                aiPlayer = latest.computerPlayer,
                difficulty = latest.difficulty
            )
            if (moveIndex != null) {
                applyMove(index = moveIndex, player = latest.computerPlayer)
            } else {
                _uiState.update { it.copy(isComputerThinking = false) }
            }
        }
    }

    fun startNewGame() {
        audioManager.playButtonClick()
        cancelPendingJobs()
        val nextStarter = _uiState.value.startingPlayer.opponent()
        _uiState.update { state ->
            state.copy(
                board = List(9) { null },
                startingPlayer = nextStarter,
                currentTurn = nextStarter,
                result = GameResult.InProgress,
                isComputerThinking = false,
                showCelebration = false,
                lastMovedIndex = null,
                roundId = state.roundId + 1
            )
        }
        triggerAiMoveIfNeeded()
    }

    fun dismissCelebration() {
        audioManager.playButtonClick()
        _uiState.update { it.copy(showCelebration = false) }
    }

    fun requestResetScore() {
        audioManager.playButtonClick()
        _uiState.update { it.copy(showResetScoreDialog = true) }
    }

    fun dismissResetScore() {
        audioManager.playButtonClick()
        _uiState.update { it.copy(showResetScoreDialog = false) }
    }

    fun confirmResetScore() {
        audioManager.playButtonClick()
        val activeStyle = _uiState.value.symbolStyle
        _uiState.update { it.copy(showResetScoreDialog = false) }
        viewModelScope.launch {
            repository.resetScores(activeStyle)
        }
    }

    private fun cancelPendingJobs() {
        aiTurnJob?.cancel()
        aiTurnJob = null
        celebrationDelayJob?.cancel()
        celebrationDelayJob = null
    }

    override fun onCleared() {
        cancelPendingJobs()
        audioManager.release()
        super.onCleared()
    }
}
