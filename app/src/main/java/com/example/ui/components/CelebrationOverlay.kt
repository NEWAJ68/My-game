package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameResult
import com.example.game.PlayerCharacter
import com.example.game.SymbolStyle
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.LionDark
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PandaDark
import com.example.ui.theme.PlayGreen
import com.example.ui.theme.PlayGreenShadow
import com.example.ui.theme.RainbowLavender
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowPink
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import com.example.ui.theme.SkyBlueAction
import com.example.ui.theme.SkyBlueShadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startY: Float,
    val speedY: Float,
    val driftX: Float,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float,
    val isStar: Boolean
)

@Composable
fun CelebrationOverlay(
    result: GameResult,
    symbolStyle: SymbolStyle,
    gameMode: GameMode,
    humanPlayer: PlayerCharacter,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit,
    onDismiss: () -> Unit
) {
    val popScale = remember { Animatable(0.55f) }
    LaunchedEffect(result) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "celebration_motion")
    val mascotJump by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_jump"
    )
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "celebration_star_pulse"
    )

    val isWin = result is GameResult.Win
    val winner = (result as? GameResult.Win)?.winner

    val titleText = when (result) {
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
        GameResult.InProgress -> ""
    }

    val subtitleText = when (result) {
        is GameResult.Win -> {
            if (gameMode == GameMode.VS_COMPUTER && result.winner != humanPlayer) {
                stringResource(R.string.celebration_computer_win_subtitle)
            } else {
                stringResource(R.string.celebration_win_subtitle)
            }
        }
        GameResult.Draw -> when (symbolStyle) {
            SymbolStyle.ANIMALS -> stringResource(R.string.celebration_draw_subtitle)
            SymbolStyle.CLASSIC_XO -> stringResource(R.string.celebration_draw_xo_subtitle)
            SymbolStyle.SUNU_PAPA -> stringResource(R.string.celebration_draw_family_subtitle)
        }
        GameResult.InProgress -> ""
    }

    val accentColor = when (winner) {
        PlayerCharacter.LION -> LionDark
        PlayerCharacter.PANDA -> PandaDark
        null -> GrapePurple
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepPlumInk.copy(alpha = 0.45f))
            .testTag("celebration_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Animated colorful confetti and golden stars canvas
        ConfettiAndStarsLayer(
            pieceCount = if (isWin) 72 else 36,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(36.dp),
                color = CloudWhite,
                border = BorderStroke(4.dp, if (isWin) GoldStar else RainbowLavender),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .scale(popScale.value)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Close / inspect board button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .testTag("celebration_dismiss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = MutedPlumInk
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Sparkling stars crown row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = GoldStar,
                                modifier = Modifier
                                    .size(28.dp)
                                    .scale(starPulse)
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isWin) GoldStar.copy(alpha = 0.24f) else RainbowLavender.copy(alpha = 0.25f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (isWin) LionDark else GrapePurple,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(34.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = GoldStar,
                                modifier = Modifier
                                    .size(28.dp)
                                    .scale(starPulse)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bouncing Winner or Friendly Tie Duo
                        if (winner != null) {
                            PlayerTokenSticker(
                                character = winner,
                                symbolStyle = symbolStyle,
                                size = 112.dp,
                                borderWidth = 5.dp,
                                highlightBorder = true,
                                modifier = Modifier.offset(y = mascotJump.dp)
                            )
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerTokenSticker(
                                    character = PlayerCharacter.LION,
                                    symbolStyle = symbolStyle,
                                    size = 86.dp,
                                    borderWidth = 4.dp,
                                    modifier = Modifier.offset(y = mascotJump.dp)
                                )
                                PlayerTokenSticker(
                                    character = PlayerCharacter.PANDA,
                                    symbolStyle = symbolStyle,
                                    size = 86.dp,
                                    borderWidth = 4.dp,
                                    modifier = Modifier.offset(y = (-mascotJump - 12f).dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.displayMedium,
                            color = accentColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedPlumInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        ToyButton(
                            text = stringResource(R.string.action_play_again),
                            onClick = onPlayAgain,
                            containerColor = PlayGreen,
                            shadowColor = PlayGreenShadow,
                            icon = Icons.Rounded.Replay,
                            height = 60.dp,
                            testTag = "celebration_play_again_button",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        ToyButton(
                            text = stringResource(R.string.action_back_home),
                            onClick = onGoHome,
                            containerColor = SkyBlueAction,
                            shadowColor = SkyBlueShadow,
                            icon = Icons.Rounded.Home,
                            height = 52.dp,
                            testTag = "celebration_home_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfettiAndStarsLayer(
    pieceCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = remember {
        listOf(
            RainbowPink,
            BerryPink,
            RainbowPeach,
            RainbowSun,
            GoldStar,
            RainbowMint,
            RainbowSky,
            RainbowLavender,
            GrapePurple
        )
    }

    val pieces = remember(pieceCount) {
        val rng = Random(42)
        List(pieceCount) { idx ->
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startY = -rng.nextFloat() * 1.15f,
                speedY = 0.24f + rng.nextFloat() * 0.34f,
                driftX = (rng.nextFloat() - 0.5f) * 0.08f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                sizeDp = 9f + rng.nextFloat() * 9f,
                color = palette[idx % palette.size],
                rotationSpeed = (if (idx % 2 == 0) 1f else -1f) * (90f + rng.nextFloat() * 160f),
                isStar = idx % 4 == 0
            )
        }
    }

    var elapsedNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                elapsedNanos = now - startNanos
            }
        }
    }

    val elapsedSeconds = elapsedNanos / 1_000_000_000f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        for (piece in pieces) {
            val rawY = piece.startY + elapsedSeconds * piece.speedY
            val wrappedY = ((rawY % 1.35f) + 1.35f) % 1.35f - 0.15f
            val sway = sin(elapsedSeconds * 2.6f + piece.phase) * w * piece.driftX
            val x = (piece.xFraction * w + sway).coerceIn(0f, w)
            val y = wrappedY * h
            val pxSize = piece.sizeDp.dp.toPx()
            val angle = (elapsedSeconds * piece.rotationSpeed) % 360f

            rotate(degrees = angle, pivot = Offset(x, y)) {
                if (piece.isStar) {
                    drawFivePointStar(
                        center = Offset(x, y),
                        outerRadius = pxSize * 0.68f,
                        innerRadius = pxSize * 0.30f,
                        color = piece.color
                    )
                } else {
                    drawRect(
                        color = piece.color,
                        topLeft = Offset(x - pxSize * 0.5f, y - pxSize * 0.3f),
                        size = Size(pxSize, pxSize * 0.55f)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angleRad = Math.toRadians((i * 36.0) - 90.0)
        val px = center.x + (radius * cos(angleRad)).toFloat()
        val py = center.y + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path = path, color = color)
}
