package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.PlayerCharacter
import com.example.game.ScoreBoard
import com.example.game.SymbolStyle
import com.example.ui.components.AudioToggleButtons
import com.example.ui.components.PlayerTokenSticker
import com.example.ui.components.RainbowArcGraphic
import com.example.ui.components.RainbowGameTitle
import com.example.ui.components.RainbowSkyBackground
import com.example.ui.components.ToyButton
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.LionBorder
import com.example.ui.theme.LionDark
import com.example.ui.theme.LionSoftBg
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PandaBorder
import com.example.ui.theme.PandaDark
import com.example.ui.theme.PandaSoftBg
import com.example.ui.theme.PlayGreen
import com.example.ui.theme.PlayGreenShadow
import com.example.ui.theme.RainbowLavender
import com.example.ui.theme.RainbowPink
import com.example.ui.theme.RainbowSky
import com.example.ui.theme.RainbowSun
import com.example.ui.theme.SkyBlueAction

@Composable
fun HomeScreen(
    symbolStyle: SymbolStyle,
    scores: ScoreBoard,
    soundEnabled: Boolean,
    onSelectSymbolStyle: (SymbolStyle) -> Unit,
    onPlayClick: () -> Unit,
    onToggleSound: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "home_motion")
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "play_pulse"
    )

    val p1Label = when (symbolStyle) {
        SymbolStyle.ANIMALS -> stringResource(R.string.home_lion_score_label)
        SymbolStyle.CLASSIC_XO -> stringResource(R.string.classic_x_label)
        SymbolStyle.SUNU_PAPA -> stringResource(R.string.family_sunu_label)
    }
    val p2Label = when (symbolStyle) {
        SymbolStyle.ANIMALS -> stringResource(R.string.home_panda_score_label)
        SymbolStyle.CLASSIC_XO -> stringResource(R.string.classic_o_label)
        SymbolStyle.SUNU_PAPA -> stringResource(R.string.family_papa_label)
    }

    RainbowSkyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Audio Control Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AudioToggleButtons(
                        soundEnabled = soundEnabled,
                        onToggleSound = onToggleSound
                    )
                }

                // Title & Choose Game Style Header Pill
                RainbowGameTitle(compact = true)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = CloudWhite.copy(alpha = 0.90f),
                    border = BorderStroke(2.dp, BerryPink.copy(alpha = 0.30f))
                ) {
                    Text(
                        text = stringResource(R.string.home_choose_style_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BerryPink,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Picture Card 1: Lion & Panda (Cute Animals)
                StylePictureCard(
                    imageRes = R.drawable.img_hero_mascots_1796555775763,
                    imageDescription = stringResource(R.string.home_hero_desc),
                    title = stringResource(R.string.style_animals_title),
                    subtitle = stringResource(R.string.style_animals_sub),
                    accentColor = LionBorder,
                    selected = symbolStyle == SymbolStyle.ANIMALS,
                    onClick = { onSelectSymbolStyle(SymbolStyle.ANIMALS) },
                    testTag = "home_style_animals_box"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Picture Card 2: Cross & Zero (Classic X & O) — matching illustrated design
                StylePictureCard(
                    imageRes = R.drawable.img_hero_classic_xo_1796557767807,
                    imageDescription = stringResource(R.string.home_classic_hero_desc),
                    title = stringResource(R.string.style_classic_title),
                    subtitle = stringResource(R.string.style_classic_sub),
                    accentColor = SkyBlueAction,
                    selected = symbolStyle == SymbolStyle.CLASSIC_XO,
                    onClick = { onSelectSymbolStyle(SymbolStyle.CLASSIC_XO) },
                    testTag = "home_style_classic_box"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Picture Card 3: SUNU & PAPA (Personal Family Edition)
                FamilyStylePictureCard(
                    selected = symbolStyle == SymbolStyle.SUNU_PAPA,
                    onClick = { onSelectSymbolStyle(SymbolStyle.SUNU_PAPA) },
                    testTag = "home_style_family_box"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Saved Local Score Ribbon (adapts to selected style)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CloudWhite.copy(alpha = 0.93f),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeScoreBadge(
                            label = p1Label,
                            value = scores.lionWins,
                            tintBg = LionSoftBg,
                            valueColor = LionDark,
                            leading = {
                                PlayerTokenSticker(
                                    character = PlayerCharacter.LION,
                                    symbolStyle = symbolStyle,
                                    size = 34.dp,
                                    borderWidth = 2.dp
                                )
                            }
                        )
                        HomeScoreBadge(
                            label = stringResource(R.string.home_draws_score_label),
                            value = scores.draws,
                            tintBg = GrapePurple.copy(alpha = 0.12f),
                            valueColor = GrapePurple,
                            leading = {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(GoldStar.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = GrapePurple,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        )
                        HomeScoreBadge(
                            label = p2Label,
                            value = scores.pandaWins,
                            tintBg = PandaSoftBg,
                            valueColor = PandaDark,
                            leading = {
                                PlayerTokenSticker(
                                    character = PlayerCharacter.PANDA,
                                    symbolStyle = symbolStyle,
                                    size = 34.dp,
                                    borderWidth = 2.dp
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Big Joyful PLAY Button
                ToyButton(
                    text = stringResource(R.string.home_play_button),
                    onClick = onPlayClick,
                    containerColor = PlayGreen,
                    shadowColor = PlayGreenShadow,
                    icon = Icons.Rounded.PlayArrow,
                    height = 64.dp,
                    testTag = "home_play_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(playPulse)
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun StylePictureCard(
    @DrawableRes imageRes: Int,
    imageDescription: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "style_picture_scale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = CloudWhite,
        border = BorderStroke(
            width = if (selected) 4.5.dp else 3.dp,
            color = if (selected) PlayGreen else CloudWhite
        ),
        shadowElevation = if (selected) 12.dp else 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = imageDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle bottom gradient scrim for crisp label readability
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(66.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                DeepPlumInk.copy(alpha = 0.55f)
                            )
                        )
                    )
            )

            // Selected Green Badge at Top-Right
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = PlayGreen,
                    border = BorderStroke(2.dp, CloudWhite),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CloudWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.style_selected_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = CloudWhite
                        )
                    }
                }
            }

            // Playful Floating Style Title Pill at Bottom-Left
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CloudWhite.copy(alpha = 0.95f),
                    border = BorderStroke(2.dp, accentColor),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepPlumInk
                        )
                        Text(
                            text = "• $subtitle",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedPlumInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyStylePictureCard(
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "family_picture_scale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = CloudWhite,
        border = BorderStroke(
            width = if (selected) 4.5.dp else 3.dp,
            color = if (selected) PlayGreen else CloudWhite
        ),
        shadowElevation = if (selected) 12.dp else 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            RainbowPink.copy(alpha = 0.55f),
                            RainbowSun.copy(alpha = 0.65f),
                            RainbowSky.copy(alpha = 0.60f),
                            RainbowLavender.copy(alpha = 0.60f)
                        )
                    )
                )
        ) {
            // Rainbow arc decoration in upper sky
            RainbowArcGraphic(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .size(width = 160.dp, height = 66.dp)
            )

            // SUNU & PAPA real portraits side-by-side
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 26.dp, start = 20.dp, end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerTokenSticker(
                        character = PlayerCharacter.LION,
                        symbolStyle = SymbolStyle.SUNU_PAPA,
                        size = 86.dp,
                        borderWidth = 4.dp,
                        highlightBorder = selected
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = LionSoftBg,
                        border = BorderStroke(1.5.dp, LionBorder)
                    ) {
                        Text(
                            text = stringResource(R.string.family_sunu_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = LionDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = CloudWhite.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = BerryPink,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(24.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerTokenSticker(
                        character = PlayerCharacter.PANDA,
                        symbolStyle = SymbolStyle.SUNU_PAPA,
                        size = 86.dp,
                        borderWidth = 4.dp,
                        highlightBorder = selected
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = PandaSoftBg,
                        border = BorderStroke(1.5.dp, PandaBorder)
                    ) {
                        Text(
                            text = stringResource(R.string.family_papa_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = PandaDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Selected Green Badge at Top-Right
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = PlayGreen,
                    border = BorderStroke(2.dp, CloudWhite),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CloudWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.style_selected_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = CloudWhite
                        )
                    }
                }
            }

            // Floating Style Title Pill at Bottom-Left
            Surface(
                shape = CircleShape,
                color = CloudWhite.copy(alpha = 0.95f),
                border = BorderStroke(2.dp, BerryPink),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.style_family_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DeepPlumInk
                    )
                    Text(
                        text = "• ${stringResource(R.string.style_family_sub)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedPlumInk
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScoreBadge(
    label: String,
    value: Int,
    tintBg: Color,
    valueColor: Color,
    leading: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(tintBg)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        leading()
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedPlumInk
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = valueColor
            )
        }
    }
}
