package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.AiDifficulty
import com.example.game.GameMode
import com.example.game.GameResult
import com.example.game.GameUiState
import com.example.game.PlayerCharacter
import com.example.game.SymbolStyle
import com.example.ui.components.AudioToggleButtons
import com.example.ui.components.BackTopButton
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.ClassicSymbolGraphic
import com.example.ui.components.PlayerTokenSticker
import com.example.ui.components.RainbowSkyBackground
import com.example.ui.components.RoundActionIconButton
import com.example.ui.components.ToyButton
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CellEmptyBg
import com.example.ui.theme.CellEmptyBorder
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.GrapePurpleShadow
import com.example.ui.theme.LionBorder
import com.example.ui.theme.LionDark
import com.example.ui.theme.LionSoftBg
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PandaBorder
import com.example.ui.theme.PandaDark
import com.example.ui.theme.PandaSoftBg
import com.example.ui.theme.RainbowLavender
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowPink
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.SkyBlueAction
import com.example.ui.theme.SkyBlueShadow
import com.example.ui.theme.WinGlowGold

@Composable
fun GameScreen(
    uiState: GameUiState,
    onCellClick: (Int) -> Unit,
    onNewGame: () -> Unit,
    onRequestResetScore: () -> Unit,
    onDismissResetScore: () -> Unit,
    onConfirmResetScore: () -> Unit,
    onDismissCelebration: () -> Unit,
    onBackToSetup: () -> Unit,
    onGoHome: () -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler(onBack = onBackToSetup)

    val winningIndices = (uiState.result as? GameResult.Win)?.winningLine.orEmpty()
    val hasWinner = uiState.result is GameResult.Win

    Box(modifier = Modifier.fillMaxSize()) {
        RainbowSkyBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Bar: Home, Setup/Mode Pill, Audio Toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BackTopButton(
                                onClick = onGoHome,
                                isHomeIcon = true,
                                testTag = "game_home_button"
                            )
                            RoundActionIconButton(
                                icon = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.action_change_mode),
                                onClick = onBackToSetup,
                                iconTint = SkyBlueShadow,
                                testTag = "game_mode_settings_button"
                            )
                        }

                        ModeBadgePill(
                            gameMode = uiState.gameMode,
                            difficulty = uiState.difficulty
                        )

                        AudioToggleButtons(
                            soundEnabled = uiState.soundEnabled,
                            onToggleSound = onToggleSound
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Scoreboard Card
                    ScoreboardPanel(
                        symbolStyle = uiState.symbolStyle,
                        lionWins = uiState.scores.lionWins,
                        draws = uiState.scores.draws,
                        pandaWins = uiState.scores.pandaWins,
                        activeTurn = if (uiState.result is GameResult.InProgress) uiState.currentTurn else null,
                        gameMode = uiState.gameMode,
                        humanPlayer = uiState.humanPlayer
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Active Turn / Status Banner
                    TurnStatusPill(
                        symbolStyle = uiState.symbolStyle,
                        currentTurn = uiState.currentTurn,
                        result = uiState.result,
                        isComputerThinking = uiState.isComputerThinking
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Large 3x3 Rainbow-Framed Toy Game Board
                    GameBoardGrid(
                        symbolStyle = uiState.symbolStyle,
                        board = uiState.board,
                        roundId = uiState.roundId,
                        winningIndices = winningIndices,
                        hasWinner = hasWinner,
                        isInteractive = uiState.result is GameResult.InProgress &&
                            !uiState.isComputerThinking &&
                            !uiState.isComputersTurn,
                        onCellClick = onCellClick
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Bottom Action Buttons: New Game & Reset Score
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToyButton(
                            text = stringResource(R.string.action_new_game),
                            onClick = onNewGame,
                            containerColor = SkyBlueAction,
                            shadowColor = SkyBlueShadow,
                            icon = Icons.Rounded.Refresh,
                            height = 56.dp,
                            testTag = "new_game_button",
                            modifier = Modifier.weight(1f)
                        )
                        ToyButton(
                            text = stringResource(R.string.action_reset_score),
                            onClick = onRequestResetScore,
                            containerColor = GrapePurple,
                            shadowColor = GrapePurpleShadow,
                            icon = Icons.Rounded.RestartAlt,
                            height = 56.dp,
                            testTag = "reset_score_button",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        // Big Confetti + Stars Celebration Screen
        AnimatedVisibility(
            visible = uiState.showCelebration && uiState.result !is GameResult.InProgress,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(200))
        ) {
            CelebrationOverlay(
                result = uiState.result,
                symbolStyle = uiState.symbolStyle,
                gameMode = uiState.gameMode,
                humanPlayer = uiState.humanPlayer,
                onPlayAgain = onNewGame,
                onGoHome = onGoHome,
                onDismiss = onDismissCelebration
            )
        }

        // Reset Score Confirmation Dialog
        if (uiState.showResetScoreDialog) {
            AlertDialog(
                onDismissRequest = onDismissResetScore,
                shape = RoundedCornerShape(28.dp),
                containerColor = CloudWhite,
                title = {
                    Text(
                        text = stringResource(R.string.reset_dialog_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepPlumInk
                    )
                },
                text = {
                    Text(
                        text = when (uiState.symbolStyle) {
                            SymbolStyle.ANIMALS -> stringResource(R.string.reset_dialog_message)
                            SymbolStyle.CLASSIC_XO -> stringResource(R.string.reset_dialog_xo_message)
                            SymbolStyle.SUNU_PAPA -> stringResource(R.string.reset_dialog_family_message)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedPlumInk
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onConfirmResetScore,
                        colors = ButtonDefaults.buttonColors(containerColor = BerryPink),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("confirm_reset_score_button")
                    ) {
                        Text(
                            text = stringResource(R.string.reset_dialog_confirm),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = onDismissResetScore,
                        modifier = Modifier.testTag("cancel_reset_score_button")
                    ) {
                        Text(
                            text = stringResource(R.string.reset_dialog_cancel),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepPlumInk
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ModeBadgePill(
    gameMode: GameMode,
    difficulty: AiDifficulty
) {
    val label = when (gameMode) {
        GameMode.TWO_PLAYER -> stringResource(R.string.mode_two_player)
        GameMode.VS_COMPUTER -> {
            val diffName = when (difficulty) {
                AiDifficulty.EASY -> stringResource(R.string.difficulty_easy)
                AiDifficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
                AiDifficulty.HARD -> stringResource(R.string.difficulty_hard)
            }
            "${stringResource(R.string.character_computer)} • $diffName"
        }
    }

    Surface(
        shape = CircleShape,
        color = CloudWhite.copy(alpha = 0.90f),
        border = BorderStroke(2.dp, CloudWhite),
        shadowElevation = 4.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = DeepPlumInk,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ScoreboardPanel(
    symbolStyle: SymbolStyle,
    lionWins: Int,
    draws: Int,
    pandaWins: Int,
    activeTurn: PlayerCharacter?,
    gameMode: GameMode,
    humanPlayer: PlayerCharacter
) {
    val defaultP1 = when (symbolStyle) {
        SymbolStyle.ANIMALS -> stringResource(R.string.home_lion_score_label)
        SymbolStyle.CLASSIC_XO -> stringResource(R.string.classic_x_label)
        SymbolStyle.SUNU_PAPA -> stringResource(R.string.family_sunu_label)
    }
    val defaultP2 = when (symbolStyle) {
        SymbolStyle.ANIMALS -> stringResource(R.string.home_panda_score_label)
        SymbolStyle.CLASSIC_XO -> stringResource(R.string.classic_o_label)
        SymbolStyle.SUNU_PAPA -> stringResource(R.string.family_papa_label)
    }

    val lionSub = if (gameMode == GameMode.VS_COMPUTER) {
        if (humanPlayer == PlayerCharacter.LION) stringResource(R.string.character_you)
        else stringResource(R.string.character_computer)
    } else {
        defaultP1
    }

    val pandaSub = if (gameMode == GameMode.VS_COMPUTER) {
        if (humanPlayer == PlayerCharacter.PANDA) stringResource(R.string.character_you)
        else stringResource(R.string.character_computer)
    } else {
        defaultP2
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerScoreCard(
            character = PlayerCharacter.LION,
            symbolStyle = symbolStyle,
            label = lionSub,
            score = lionWins,
            isActive = activeTurn == PlayerCharacter.LION,
            bgColor = LionSoftBg,
            accentColor = LionDark,
            borderColor = LionBorder,
            testTag = "score_lion_card",
            modifier = Modifier.weight(1.15f)
        )

        // Draws Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CloudWhite.copy(alpha = 0.94f),
            border = BorderStroke(2.dp, RainbowLavender.copy(alpha = 0.65f)),
            shadowElevation = 5.dp,
            modifier = Modifier
                .weight(0.85f)
                .testTag("score_draws_card")
        ) {
            Column(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = GrapePurple,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(R.string.home_draws_score_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedPlumInk
                )
                Text(
                    text = draws.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = GrapePurple
                )
            }
        }

        PlayerScoreCard(
            character = PlayerCharacter.PANDA,
            symbolStyle = symbolStyle,
            label = pandaSub,
            score = pandaWins,
            isActive = activeTurn == PlayerCharacter.PANDA,
            bgColor = PandaSoftBg,
            accentColor = PandaDark,
            borderColor = PandaBorder,
            testTag = "score_panda_card",
            modifier = Modifier.weight(1.15f)
        )
    }
}

@Composable
private fun PlayerScoreCard(
    character: PlayerCharacter,
    symbolStyle: SymbolStyle,
    label: String,
    score: Int,
    isActive: Boolean,
    bgColor: Color,
    accentColor: Color,
    borderColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val cardScale by animateFloatAsState(
        targetValue = if (isActive) 1.05f else 0.97f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "score_active_scale"
    )
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isActive) bgColor else CloudWhite.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (isActive) 3.5.dp else 2.dp,
            color = if (isActive) borderColor else borderColor.copy(alpha = 0.35f)
        ),
        shadowElevation = if (isActive) 9.dp else 4.dp,
        modifier = modifier
            .scale(cardScale)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            PlayerTokenSticker(
                character = character,
                symbolStyle = symbolStyle,
                size = 44.dp,
                borderWidth = 2.5.dp,
                highlightBorder = isActive
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedPlumInk,
                    maxLines = 1
                )
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }
        }
    }
}

@Composable
private fun TurnStatusPill(
    symbolStyle: SymbolStyle,
    currentTurn: PlayerCharacter,
    result: GameResult,
    isComputerThinking: Boolean
) {
    val text = when (result) {
        is GameResult.Win -> when (symbolStyle) {
            SymbolStyle.ANIMALS -> when (result.winner) {
                PlayerCharacter.LION -> stringResource(R.string.status_lion_wins)
                PlayerCharacter.PANDA -> stringResource(R.string.status_panda_wins)
            }
            SymbolStyle.CLASSIC_XO -> when (result.winner) {
                PlayerCharacter.LION -> stringResource(R.string.status_x_wins)
                PlayerCharacter.PANDA -> stringResource(R.string.status_o_wins)
            }
            SymbolStyle.SUNU_PAPA -> when (result.winner) {
                PlayerCharacter.LION -> stringResource(R.string.status_sunu_wins)
                PlayerCharacter.PANDA -> stringResource(R.string.status_papa_wins)
            }
        }
        GameResult.Draw -> stringResource(R.string.status_draw)
        GameResult.InProgress -> {
            if (isComputerThinking) {
                val activeName = when (symbolStyle) {
                    SymbolStyle.ANIMALS -> if (currentTurn == PlayerCharacter.LION) {
                        stringResource(R.string.home_lion_score_label)
                    } else {
                        stringResource(R.string.home_panda_score_label)
                    }
                    SymbolStyle.CLASSIC_XO -> if (currentTurn == PlayerCharacter.LION) {
                        stringResource(R.string.classic_x_label)
                    } else {
                        stringResource(R.string.classic_o_label)
                    }
                    SymbolStyle.SUNU_PAPA -> if (currentTurn == PlayerCharacter.LION) {
                        stringResource(R.string.family_sunu_label)
                    } else {
                        stringResource(R.string.family_papa_label)
                    }
                }
                "$activeName ${stringResource(R.string.turn_computer_thinking)}"
            } else {
                when (symbolStyle) {
                    SymbolStyle.ANIMALS -> when (currentTurn) {
                        PlayerCharacter.LION -> stringResource(R.string.turn_lion)
                        PlayerCharacter.PANDA -> stringResource(R.string.turn_panda)
                    }
                    SymbolStyle.CLASSIC_XO -> when (currentTurn) {
                        PlayerCharacter.LION -> stringResource(R.string.turn_x)
                        PlayerCharacter.PANDA -> stringResource(R.string.turn_o)
                    }
                    SymbolStyle.SUNU_PAPA -> when (currentTurn) {
                        PlayerCharacter.LION -> stringResource(R.string.turn_sunu)
                        PlayerCharacter.PANDA -> stringResource(R.string.turn_papa)
                    }
                }
            }
        }
    }

    val pillColor by animateColorAsState(
        targetValue = when (result) {
            is GameResult.Win -> GoldGlow
            GameResult.Draw -> CloudWhite
            GameResult.InProgress -> if (currentTurn == PlayerCharacter.LION) LionSoftBg else PandaSoftBg
        },
        animationSpec = tween(250),
        label = "turn_pill_color"
    )
    val textColor = when (result) {
        is GameResult.Win -> DeepPlumInk
        GameResult.Draw -> GrapePurple
        GameResult.InProgress -> if (currentTurn == PlayerCharacter.LION) LionDark else PandaDark
    }

    Surface(
        shape = CircleShape,
        color = pillColor.copy(alpha = 0.96f),
        border = BorderStroke(2.5.dp, CloudWhite),
        shadowElevation = 6.dp,
        modifier = Modifier.testTag("turn_status_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (result is GameResult.InProgress) {
                PlayerTokenSticker(
                    character = currentTurn,
                    symbolStyle = symbolStyle,
                    size = 28.dp,
                    borderWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (result is GameResult.Win) LionDark else GrapePurple,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GameBoardGrid(
    symbolStyle: SymbolStyle,
    board: List<PlayerCharacter?>,
    roundId: Int,
    winningIndices: List<Int>,
    hasWinner: Boolean,
    isInteractive: Boolean,
    onCellClick: (Int) -> Unit
) {
    val rainbowFrameBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                RainbowPink,
                RainbowPeach,
                GoldStar,
                RainbowMint,
                RainbowSky,
                RainbowLavender
            )
        )
    }

    // Outer rainbow sticker frame
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .aspectRatio(1f)
            .shadow(elevation = 14.dp, shape = RoundedCornerShape(34.dp))
            .clip(RoundedCornerShape(34.dp))
            .background(rainbowFrameBrush)
            .padding(5.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(CloudWhite.copy(alpha = 0.96f))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        val occupant = board[index]
                        val isWinningCell = index in winningIndices
                        GameBoardCell(
                            index = index,
                            roundId = roundId,
                            symbolStyle = symbolStyle,
                            occupant = occupant,
                            isWinningCell = isWinningCell,
                            dimmed = hasWinner && !isWinningCell,
                            clickable = isInteractive && occupant == null,
                            onClick = { onCellClick(index) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameBoardCell(
    index: Int,
    roundId: Int,
    symbolStyle: SymbolStyle,
    occupant: PlayerCharacter?,
    isWinningCell: Boolean,
    dimmed: Boolean,
    clickable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Smooth pop and bounce entrance animation for every move
    val popScale = remember(roundId, index) { Animatable(0f) }
    val wobbleRotation = remember(roundId, index) { Animatable(0f) }

    LaunchedEffect(occupant, roundId) {
        if (occupant != null) {
            popScale.snapTo(0.45f)
            wobbleRotation.snapTo(if (occupant == PlayerCharacter.LION) -10f else 10f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        } else {
            popScale.snapTo(0f)
        }
    }

    LaunchedEffect(occupant, roundId) {
        if (occupant != null) {
            wobbleRotation.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        }
    }

    // Glowing + pulsing animation for winning cells
    val infiniteTransition = rememberInfiniteTransition(label = "win_glow_$index")
    val winPulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "win_scale"
    )
    val winGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "win_glow_alpha"
    )

    val tileBgColor = when {
        isWinningCell -> GoldGlow.copy(alpha = 0.65f + 0.35f * winGlowAlpha)
        occupant == PlayerCharacter.LION -> LionSoftBg
        occupant == PlayerCharacter.PANDA -> PandaSoftBg
        else -> CellEmptyBg
    }

    val tileBorderColor = when {
        isWinningCell -> WinGlowGold
        occupant == PlayerCharacter.LION -> LionBorder
        occupant == PlayerCharacter.PANDA -> PandaBorder
        else -> CellEmptyBorder
    }

    val tileNumber = index + 1
    val cellDescription = when (occupant) {
        null -> stringResource(R.string.cd_cell_empty, tileNumber)
        PlayerCharacter.LION -> stringResource(
            when (symbolStyle) {
                SymbolStyle.ANIMALS -> R.string.cd_cell_lion
                SymbolStyle.CLASSIC_XO -> R.string.cd_cell_x
                SymbolStyle.SUNU_PAPA -> R.string.cd_cell_sunu
            },
            tileNumber
        )
        PlayerCharacter.PANDA -> stringResource(
            when (symbolStyle) {
                SymbolStyle.ANIMALS -> R.string.cd_cell_panda
                SymbolStyle.CLASSIC_XO -> R.string.cd_cell_o
                SymbolStyle.SUNU_PAPA -> R.string.cd_cell_papa
            },
            tileNumber
        )
    }

    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .scale(if (isWinningCell) winPulseScale else 1f)
            .alpha(if (dimmed) 0.62f else 1f)
            .shadow(
                elevation = if (isWinningCell) 12.dp else if (occupant != null) 4.dp else 1.dp,
                shape = shape,
                ambientColor = if (isWinningCell) GoldStar else DeepPlumInk,
                spotColor = if (isWinningCell) GoldStar else DeepPlumInk
            )
            .clip(shape)
            .background(
                brush = if (isWinningCell) {
                    Brush.radialGradient(
                        colors = listOf(CloudWhite, tileBgColor, GoldStar.copy(alpha = 0.45f))
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(tileBgColor, tileBgColor))
                }
            )
            .border(
                width = if (isWinningCell) 4.dp else 2.5.dp,
                color = tileBorderColor,
                shape = shape
            )
            .testTag("board_cell_$index")
            .semantics { contentDescription = cellDescription }
            .clickable(
                enabled = clickable,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = BerryPink.copy(alpha = 0.25f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (occupant != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp)
                    .scale(popScale.value)
                    .rotate(wobbleRotation.value),
                contentAlignment = Alignment.Center
            ) {
                when (symbolStyle) {
                    SymbolStyle.ANIMALS -> {
                        val drawableRes = when (occupant) {
                            PlayerCharacter.LION -> R.drawable.img_lion_avatar_1796555772701
                            PlayerCharacter.PANDA -> R.drawable.img_panda_avatar_1796555773940
                        }
                        Image(
                            painter = painterResource(id = drawableRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    SymbolStyle.CLASSIC_XO -> {
                        ClassicSymbolGraphic(
                            character = occupant,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                    }
                    SymbolStyle.SUNU_PAPA -> {
                        val drawableRes = when (occupant) {
                            PlayerCharacter.LION -> R.drawable.img_face_sunu
                            PlayerCharacter.PANDA -> R.drawable.img_face_papa
                        }
                        Image(
                            painter = painterResource(id = drawableRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }
        }

        if (isWinningCell) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GoldStar,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(22.dp)
                    .scale(winPulseScale)
            )
        }
    }
}
