package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.AiDifficulty
import com.example.game.GameMode
import com.example.game.PlayerCharacter
import com.example.game.SymbolStyle
import com.example.ui.components.AudioToggleButtons
import com.example.ui.components.BackTopButton
import com.example.ui.components.PlayerTokenSticker
import com.example.ui.components.RainbowSkyBackground
import com.example.ui.components.ToyButton
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkShadow
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.LionBorder
import com.example.ui.theme.LionDark
import com.example.ui.theme.LionPrimary
import com.example.ui.theme.LionSoftBg
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PandaBorder
import com.example.ui.theme.PandaDark
import com.example.ui.theme.PandaPrimary
import com.example.ui.theme.PandaSoftBg
import com.example.ui.theme.PlayGreen
import com.example.ui.theme.SkyBlueAction

@Composable
fun PlayerSetupScreen(
    symbolStyle: SymbolStyle,
    selectedMode: GameMode,
    humanPlayer: PlayerCharacter,
    startingPlayer: PlayerCharacter,
    difficulty: AiDifficulty,
    soundEnabled: Boolean,
    onSelectMode: (GameMode) -> Unit,
    onSelectHumanCharacter: (PlayerCharacter) -> Unit,
    onSelectStartingPlayer: (PlayerCharacter) -> Unit,
    onSelectDifficulty: (AiDifficulty) -> Unit,
    onStartGame: () -> Unit,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler(onBack = onBack)

    RainbowSkyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackTopButton(onClick = onBack, testTag = "setup_back_button")
                    Text(
                        text = stringResource(R.string.setup_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepPlumInk
                    )
                    AudioToggleButtons(
                        soundEnabled = soundEnabled,
                        onToggleSound = onToggleSound
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Section 1: Game Mode
                SetupSectionCard(title = stringResource(R.string.setup_mode_section)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeOptionCard(
                            title = stringResource(R.string.mode_two_player),
                            subtitle = stringResource(R.string.mode_two_player_sub),
                            icon = Icons.Rounded.Groups,
                            accentColor = BerryPink,
                            selected = selectedMode == GameMode.TWO_PLAYER,
                            onClick = { onSelectMode(GameMode.TWO_PLAYER) },
                            testTag = "mode_two_player_card",
                            modifier = Modifier.weight(1f)
                        )
                        ModeOptionCard(
                            title = stringResource(R.string.mode_vs_computer),
                            subtitle = stringResource(R.string.mode_vs_computer_sub),
                            icon = Icons.Rounded.SmartToy,
                            accentColor = SkyBlueAction,
                            selected = selectedMode == GameMode.VS_COMPUTER,
                            onClick = { onSelectMode(GameMode.VS_COMPUTER) },
                            testTag = "mode_computer_card",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Character / Symbol Selection & Who Starts
                val charTitle = if (selectedMode == GameMode.VS_COMPUTER) {
                    when (symbolStyle) {
                        SymbolStyle.ANIMALS -> stringResource(R.string.setup_character_section)
                        SymbolStyle.CLASSIC_XO -> stringResource(R.string.setup_symbol_section)
                        SymbolStyle.SUNU_PAPA -> stringResource(R.string.setup_player_section)
                    }
                } else {
                    stringResource(R.string.setup_first_turn_section)
                }
                val p1Name = when (symbolStyle) {
                    SymbolStyle.ANIMALS -> stringResource(R.string.character_lion)
                    SymbolStyle.CLASSIC_XO -> stringResource(R.string.character_classic_x)
                    SymbolStyle.SUNU_PAPA -> stringResource(R.string.family_sunu_label)
                }
                val p2Name = when (symbolStyle) {
                    SymbolStyle.ANIMALS -> stringResource(R.string.character_panda)
                    SymbolStyle.CLASSIC_XO -> stringResource(R.string.character_classic_o)
                    SymbolStyle.SUNU_PAPA -> stringResource(R.string.family_papa_label)
                }
                SetupSectionCard(title = charTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val isLionHighlighted = if (selectedMode == GameMode.VS_COMPUTER) {
                            humanPlayer == PlayerCharacter.LION
                        } else {
                            startingPlayer == PlayerCharacter.LION
                        }
                        val lionBadge = if (selectedMode == GameMode.VS_COMPUTER) {
                            if (humanPlayer == PlayerCharacter.LION) {
                                stringResource(R.string.character_you)
                            } else {
                                stringResource(R.string.character_computer)
                            }
                        } else {
                            stringResource(R.string.character_player_one)
                        }
                        val pandaBadge = if (selectedMode == GameMode.VS_COMPUTER) {
                            if (humanPlayer == PlayerCharacter.PANDA) {
                                stringResource(R.string.character_you)
                            } else {
                                stringResource(R.string.character_computer)
                            }
                        } else {
                            stringResource(R.string.character_player_two)
                        }

                        CharacterChoiceCard(
                            character = PlayerCharacter.LION,
                            symbolStyle = symbolStyle,
                            name = p1Name,
                            roleBadge = lionBadge,
                            selected = isLionHighlighted,
                            onClick = {
                                if (selectedMode == GameMode.VS_COMPUTER) {
                                    onSelectHumanCharacter(PlayerCharacter.LION)
                                    onSelectStartingPlayer(PlayerCharacter.LION)
                                } else {
                                    onSelectStartingPlayer(PlayerCharacter.LION)
                                }
                            },
                            testTag = "select_lion_card",
                            modifier = Modifier.weight(1f)
                        )
                        CharacterChoiceCard(
                            character = PlayerCharacter.PANDA,
                            symbolStyle = symbolStyle,
                            name = p2Name,
                            roleBadge = pandaBadge,
                            selected = !isLionHighlighted,
                            onClick = {
                                if (selectedMode == GameMode.VS_COMPUTER) {
                                    onSelectHumanCharacter(PlayerCharacter.PANDA)
                                    onSelectStartingPlayer(PlayerCharacter.PANDA)
                                } else {
                                    onSelectStartingPlayer(PlayerCharacter.PANDA)
                                }
                            },
                            testTag = "select_panda_card",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Section 3: AI Difficulty (visible in Computer mode)
                AnimatedVisibility(
                    visible = selectedMode == GameMode.VS_COMPUTER,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        SetupSectionCard(title = stringResource(R.string.setup_difficulty_section)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DifficultyChipCard(
                                    label = stringResource(R.string.difficulty_easy),
                                    description = stringResource(R.string.difficulty_easy_desc),
                                    stars = 1,
                                    accentColor = PlayGreen,
                                    selected = difficulty == AiDifficulty.EASY,
                                    onClick = { onSelectDifficulty(AiDifficulty.EASY) },
                                    testTag = "difficulty_easy_card",
                                    modifier = Modifier.weight(1f)
                                )
                                DifficultyChipCard(
                                    label = stringResource(R.string.difficulty_medium),
                                    description = stringResource(R.string.difficulty_medium_desc),
                                    stars = 2,
                                    accentColor = LionPrimary,
                                    selected = difficulty == AiDifficulty.MEDIUM,
                                    onClick = { onSelectDifficulty(AiDifficulty.MEDIUM) },
                                    testTag = "difficulty_medium_card",
                                    modifier = Modifier.weight(1f)
                                )
                                DifficultyChipCard(
                                    label = stringResource(R.string.difficulty_hard),
                                    description = stringResource(R.string.difficulty_hard_desc),
                                    stars = 3,
                                    accentColor = GrapePurple,
                                    selected = difficulty == AiDifficulty.HARD,
                                    onClick = { onSelectDifficulty(AiDifficulty.HARD) },
                                    testTag = "difficulty_hard_card",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Big START GAME Button
                ToyButton(
                    text = stringResource(R.string.setup_start_game),
                    onClick = onStartGame,
                    containerColor = BerryPink,
                    shadowColor = BerryPinkShadow,
                    icon = Icons.Rounded.RocketLaunch,
                    height = 66.dp,
                    testTag = "start_game_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SetupSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = CloudWhite.copy(alpha = 0.93f),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = DeepPlumInk,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 0.98f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mode_scale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) accentColor.copy(alpha = 0.14f) else CloudWhite,
        border = BorderStroke(
            width = if (selected) 3.dp else 1.5.dp,
            color = if (selected) accentColor else DeepPlumInk.copy(alpha = 0.12f)
        ),
        shadowElevation = if (selected) 6.dp else 1.dp,
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (selected) accentColor else accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) CloudWhite else accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepPlumInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedPlumInk,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun CharacterChoiceCard(
    character: PlayerCharacter,
    symbolStyle: SymbolStyle,
    name: String,
    roleBadge: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 0.97f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "char_scale"
    )
    val bgTint = if (character == PlayerCharacter.LION) LionSoftBg else PandaSoftBg
    val borderAccent = if (character == PlayerCharacter.LION) LionBorder else PandaBorder
    val badgeColor = if (character == PlayerCharacter.LION) LionDark else PandaDark

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (selected) bgTint else CloudWhite,
        border = BorderStroke(
            width = if (selected) 3.5.dp else 1.5.dp,
            color = if (selected) borderAccent else DeepPlumInk.copy(alpha = 0.12f)
        ),
        shadowElevation = if (selected) 7.dp else 1.dp,
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) badgeColor else badgeColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = roleBadge,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) CloudWhite else badgeColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            PlayerTokenSticker(
                character = character,
                symbolStyle = symbolStyle,
                size = 76.dp,
                borderWidth = 3.dp,
                highlightBorder = selected
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepPlumInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DifficultyChipCard(
    label: String,
    description: String,
    stars: Int,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 0.97f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "diff_scale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accentColor.copy(alpha = 0.16f) else CloudWhite,
        border = BorderStroke(
            width = if (selected) 3.dp else 1.5.dp,
            color = if (selected) accentColor else DeepPlumInk.copy(alpha = 0.12f)
        ),
        shadowElevation = if (selected) 5.dp else 1.dp,
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.Center) {
                repeat(stars) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (selected) GoldStar else accentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DeepPlumInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.labelMedium,
                color = MutedPlumInk,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
