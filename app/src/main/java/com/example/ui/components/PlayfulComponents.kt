package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.PlayerCharacter
import com.example.game.SymbolStyle
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BgRainbowBottom
import com.example.ui.theme.BgRainbowLowerMid
import com.example.ui.theme.BgRainbowMid
import com.example.ui.theme.BgRainbowTop
import com.example.ui.theme.BgRainbowUpperMid
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.LionBorder
import com.example.ui.theme.LionSoftBg
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PandaBorder
import com.example.ui.theme.PandaSoftBg
import com.example.ui.theme.RainbowLavender
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowPeach
import com.example.ui.theme.RainbowPink
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RainbowSkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rainbow_sky")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud_drift"
    )
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_twinkle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BgRainbowTop,
                        BgRainbowUpperMid,
                        BgRainbowMid,
                        BgRainbowLowerMid,
                        BgRainbowBottom
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft glowing pastel clouds drifting gently
            val cloudOffset = (drift - 0.5f) * w * 0.08f
            drawFluffyCloud(
                center = Offset(w * 0.16f + cloudOffset, h * 0.12f),
                scale = w * 0.0011f,
                alpha = 0.34f
            )
            drawFluffyCloud(
                center = Offset(w * 0.84f - cloudOffset, h * 0.20f),
                scale = w * 0.00095f,
                alpha = 0.30f
            )
            drawFluffyCloud(
                center = Offset(w * 0.18f - cloudOffset * 0.8f, h * 0.86f),
                scale = w * 0.0012f,
                alpha = 0.26f
            )
            drawFluffyCloud(
                center = Offset(w * 0.86f + cloudOffset * 0.7f, h * 0.78f),
                scale = w * 0.0010f,
                alpha = 0.28f
            )

            // Twinkling playful sparkles
            val starPoints = listOf(
                Triple(0.10f, 0.28f, 11f),
                Triple(0.90f, 0.34f, 13f),
                Triple(0.08f, 0.62f, 10f),
                Triple(0.92f, 0.60f, 12f),
                Triple(0.28f, 0.08f, 9f),
                Triple(0.74f, 0.92f, 11f)
            )
            starPoints.forEachIndexed { idx, (fx, fy, radius) ->
                val localAlpha = if (idx % 2 == 0) twinkle else 1.45f - twinkle
                drawFourPointSparkle(
                    center = Offset(w * fx, h * fy),
                    radius = radius.dp.toPx() * 0.55f,
                    color = CloudWhite.copy(alpha = (localAlpha * 0.65f).coerceIn(0.2f, 0.85f))
                )
            }
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFluffyCloud(
    center: Offset,
    scale: Float,
    alpha: Float
) {
    val color = CloudWhite.copy(alpha = alpha)
    val base = 70f * scale.coerceIn(0.55f, 1.4f)
    drawCircle(color = color, radius = base * 0.78f, center = Offset(center.x - base * 0.75f, center.y + base * 0.15f))
    drawCircle(color = color, radius = base * 1.05f, center = Offset(center.x, center.y - base * 0.12f))
    drawCircle(color = color, radius = base * 0.82f, center = Offset(center.x + base * 0.82f, center.y + base * 0.14f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

@Composable
fun RainbowArcGraphic(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val colors = listOf(
            RainbowPink,
            RainbowPeach,
            RainbowSun,
            RainbowMint,
            RainbowSky,
            RainbowLavender
        )
        val strokeWidth = (size.height / 7.5f).coerceAtLeast(4f)
        colors.forEachIndexed { index, color ->
            val inset = index * strokeWidth * 0.92f + strokeWidth / 2f
            val arcWidth = size.width - inset * 2f
            val arcHeight = (size.height - inset) * 2f
            if (arcWidth > 0f && arcHeight > 0f) {
                drawArc(
                    color = color,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(arcWidth, arcHeight),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun ToyButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = CloudWhite,
    icon: ImageVector? = null,
    height: Dp = 60.dp,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "toy_button_scale"
    )
    val lipOffset = if (isPressed) 2.dp else 6.dp
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .height(height + 6.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = CloudWhite.copy(alpha = 0.35f)),
                onClick = onClick
            )
    ) {
        // 3D toy base shadow lip
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp)
                .clip(shape)
                .background(shadowColor)
        )
        // Main glossy button face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = lipOffset)
                .offset(y = if (isPressed) 4.dp else 0.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            containerColor.copy(alpha = 1f),
                            containerColor
                        )
                    )
                )
                .border(
                    width = 2.5.dp,
                    color = CloudWhite.copy(alpha = 0.65f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Top subtle candy shine
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .height(8.dp)
                    .fillMaxSize(0.75f)
                    .clip(CircleShape)
                    .background(CloudWhite.copy(alpha = 0.25f))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = contentColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RoundActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CloudWhite.copy(alpha = 0.94f),
    iconTint: Color = DeepPlumInk,
    borderColor: Color = CloudWhite,
    testTag: String = ""
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = 5.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun AudioToggleButtons(
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundActionIconButton(
            icon = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
            contentDescription = stringResource(
                if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
            ),
            onClick = onToggleSound,
            containerColor = if (soundEnabled) CloudWhite.copy(alpha = 0.95f) else CloudWhite.copy(alpha = 0.65f),
            iconTint = if (soundEnabled) BerryPink else MutedPlumInk,
            borderColor = if (soundEnabled) BerryPink.copy(alpha = 0.45f) else CloudWhite,
            testTag = "toggle_sound_button"
        )
    }
}

@Composable
fun BackTopButton(
    onClick: () -> Unit,
    isHomeIcon: Boolean = false,
    testTag: String = "back_button"
) {
    RoundActionIconButton(
        icon = if (isHomeIcon) Icons.Rounded.Home else Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = stringResource(
            if (isHomeIcon) R.string.cd_home_button else R.string.cd_back_button
        ),
        onClick = onClick,
        iconTint = DeepPlumInk,
        testTag = testTag
    )
}

@Composable
fun CharacterAvatarSticker(
    character: PlayerCharacter,
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 3.dp,
    highlightBorder: Boolean = false
) {
    val drawableRes = when (character) {
        PlayerCharacter.LION -> R.drawable.img_lion_avatar_1796555772701
        PlayerCharacter.PANDA -> R.drawable.img_panda_avatar_1796555773940
    }
    val bgColor = when (character) {
        PlayerCharacter.LION -> LionSoftBg
        PlayerCharacter.PANDA -> PandaSoftBg
    }
    val borderColor = when {
        highlightBorder -> GoldStar
        character == PlayerCharacter.LION -> LionBorder
        else -> PandaBorder
    }
    val cd = stringResource(
        when (character) {
            PlayerCharacter.LION -> R.string.cd_lion_avatar
            PlayerCharacter.PANDA -> R.string.cd_panda_avatar
        }
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = if (highlightBorder) 8.dp else 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .border(width = borderWidth, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = cd,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun ClassicSymbolGraphic(
    character: PlayerCharacter,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)
        val stroke = (minDim * 0.22f).coerceAtLeast(6f)
        val shadowOffset = (minDim * 0.05f).coerceAtLeast(2f)

        if (character == PlayerCharacter.LION) {
            // Chunky glossy Cross (X)
            val pad = minDim * 0.20f
            val x1 = (w - minDim) / 2f + pad
            val y1 = (h - minDim) / 2f + pad
            val x2 = (w + minDim) / 2f - pad
            val y2 = (h + minDim) / 2f - pad

            val xGradient = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7A30), Color(0xFFFF4D8D)),
                start = Offset(x1, y1),
                end = Offset(x2, y2)
            )
            val shadowColor = Color(0xFFC81D62).copy(alpha = 0.35f)

            // Soft 3D bottom shadow
            drawLine(
                color = shadowColor,
                start = Offset(x1, y1 + shadowOffset),
                end = Offset(x2, y2 + shadowOffset),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = shadowColor,
                start = Offset(x2, y1 + shadowOffset),
                end = Offset(x1, y2 + shadowOffset),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            // Main candy X bars
            drawLine(
                brush = xGradient,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                brush = xGradient,
                start = Offset(x2, y1),
                end = Offset(x1, y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            // Glossy top shine
            val shineStroke = stroke * 0.24f
            drawLine(
                color = CloudWhite.copy(alpha = 0.45f),
                start = Offset(x1 + stroke * 0.08f, y1 - stroke * 0.14f),
                end = Offset(x2 - stroke * 0.28f, y2 - stroke * 0.50f),
                strokeWidth = shineStroke,
                cap = StrokeCap.Round
            )
        } else {
            // Chunky glossy Zero (O)
            val radius = minDim * 0.31f
            val center = Offset(w / 2f, h / 2f)
            val oGradient = Brush.linearGradient(
                colors = listOf(Color(0xFF22D3EE), Color(0xFF0FA99D)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            )
            val shadowColor = Color(0xFF0A7D74).copy(alpha = 0.32f)

            // Soft 3D bottom shadow
            drawCircle(
                color = shadowColor,
                radius = radius,
                center = Offset(center.x, center.y + shadowOffset),
                style = Stroke(width = stroke)
            )
            // Main candy O ring
            drawCircle(
                brush = oGradient,
                radius = radius,
                center = center,
                style = Stroke(width = stroke)
            )
            // Glossy top arc shine
            drawArc(
                color = CloudWhite.copy(alpha = 0.52f),
                startAngle = 210f,
                sweepAngle = 78f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = stroke * 0.24f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun PlayerTokenSticker(
    character: PlayerCharacter,
    symbolStyle: SymbolStyle,
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 3.dp,
    highlightBorder: Boolean = false
) {
    when (symbolStyle) {
        SymbolStyle.ANIMALS -> {
            CharacterAvatarSticker(
                character = character,
                size = size,
                modifier = modifier,
                borderWidth = borderWidth,
                highlightBorder = highlightBorder
            )
        }
        SymbolStyle.CLASSIC_XO -> {
            val bgColor = when (character) {
                PlayerCharacter.LION -> LionSoftBg
                PlayerCharacter.PANDA -> PandaSoftBg
            }
            val borderColor = when {
                highlightBorder -> GoldStar
                character == PlayerCharacter.LION -> BerryPink
                else -> PandaBorder
            }
            Box(
                modifier = modifier
                    .size(size)
                    .shadow(elevation = if (highlightBorder) 8.dp else 4.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(width = borderWidth, color = borderColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                ClassicSymbolGraphic(
                    character = character,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(size * 0.14f)
                )
            }
        }
        SymbolStyle.SUNU_PAPA -> {
            val drawableRes = when (character) {
                PlayerCharacter.LION -> R.drawable.img_face_sunu
                PlayerCharacter.PANDA -> R.drawable.img_face_papa
            }
            val borderColor = when {
                highlightBorder -> GoldStar
                character == PlayerCharacter.LION -> LionBorder
                else -> PandaBorder
            }
            val cd = stringResource(
                when (character) {
                    PlayerCharacter.LION -> R.string.cd_face_sunu
                    PlayerCharacter.PANDA -> R.string.cd_face_papa
                }
            )
            Box(
                modifier = modifier
                    .size(size)
                    .shadow(elevation = if (highlightBorder) 8.dp else 4.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(CloudWhite)
                    .border(width = borderWidth, color = borderColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = cd,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
fun RainbowGameTitle(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RainbowArcGraphic(
            modifier = Modifier
                .width(if (compact) 74.dp else 104.dp)
                .height(if (compact) 34.dp else 46.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = if (compact) {
                MaterialTheme.typography.headlineMedium
            } else {
                MaterialTheme.typography.displayMedium
            },
            color = DeepPlumInk,
            textAlign = TextAlign.Center
        )
    }
}
