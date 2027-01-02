package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.game.GraphicsQuality
import com.example.game.GraphicsSettings
import com.example.game.SavedProgress
import com.example.game.StageCatalog
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.GraphicsSettingsDialog
import com.example.ui.components.RateFeedbackDialog
import com.example.ui.components.TutorialsDialog
import com.example.util.AppActions
import com.example.ui.theme.IonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltAmber

@Composable
fun HomeScreen(
    progress: SavedProgress,
    onFightNow: () -> Unit,
    onOpenStages: () -> Unit,
    onOpenGym: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectGraphicsPreset: (GraphicsQuality) -> Unit = {},
    onUpdateGraphicsSettings: (GraphicsSettings) -> Unit = {},
    onRated: (Int) -> Unit = {},
    onFeedbackSent: (Int) -> Unit = {},
    onConfirmExit: () -> Unit = {},
) {
    val context = LocalContext.current
    var showSettings by remember { mutableStateOf(false) }
    var showTutorials by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showSettings -> showSettings = false
            showTutorials -> showTutorials = false
            showFeedback -> showFeedback = false
            showExitDialog -> showExitDialog = false
            else -> showExitDialog = true
        }
    }

    val reduceMotion = progress.graphicsSettings.reduceMotion
    val highContrast = progress.graphicsSettings.highContrastMode
    val infinite = rememberInfiniteTransition(label = "fightPulse")
    val rawCtaScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.032f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ctaPulse",
    )
    val ctaScale = if (reduceMotion) 1f else rawCtaScale

    val nextStage = remember(progress.highestUnlockedStage, progress.effectiveStrengthPercent) {
        StageCatalog.getStage(progress.highestUnlockedStage, progress.effectiveStrengthPercent)
    }
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_boxing_ring_hero_1798098183712)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        AsyncImage(
            model = R.drawable.img_boxing_ring_hero_1798098183712,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = 0.65f),
                        0.36f to ObsidianVoid.copy(alpha = 0.35f),
                        0.72f to ObsidianVoid.copy(alpha = 0.85f),
                        1.0f to ObsidianVoid,
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp)
                .widthIn(max = 500.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (progress.isKingOfBoxing) VoltAmber.copy(alpha = 0.22f) else ObsidianSurface.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, if (progress.isKingOfBoxing) VoltAmber else SignalCrimson.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (progress.isKingOfBoxing) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "King of Boxing title",
                                tint = VoltAmber,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SignalCrimson)
                            )
                        }
                        Text(
                            text = if (progress.isKingOfBoxing) "KING OF BOXING" else "RING CHAMPIONSHIP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (progress.isKingOfBoxing) VoltAmber else TextPrimary,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { showSettings = true },
                        shape = RoundedCornerShape(50),
                        color = ObsidianSurface.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("home_render_badge"),
                    ) {
                        Text(
                            text = "${progress.graphicsSettings.renderMode.label} · ${progress.graphicsSettings.quality.label}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = IonCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    IconButton(
                        onClick = { showSettings = true },
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = TextPrimary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("home_sound_button"),
                    ) {
                        Icon(
                            imageVector = if (progress.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_toggle_sound),
                            tint = if (progress.soundEnabled) IonCyan else TextMuted,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(42.dp))

            Text(
                text = stringResource(R.string.game_title_num),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 90.sp,
                    lineHeight = 82.sp,
                    letterSpacing = (-2).sp,
                ),
                color = SignalCrimson,
            )
            Text(
                text = stringResource(R.string.game_title_word),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 40.sp,
                    letterSpacing = 12.sp,
                ),
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.game_tagline),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.2.sp),
                color = IonCyan,
            )

            Spacer(modifier = Modifier.height(34.dp))

            // Next bout preview card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface.copy(alpha = if (highContrast) 0.96f else 0.88f),
                border = BorderStroke(if (highContrast) 1.6.dp else 1.dp, if (highContrast) TextPrimary else ObsidianBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "NEXT BOUT · STAGE ${nextStage.stageNumber} / 100",
                                style = MaterialTheme.typography.labelSmall,
                                color = VoltAmber,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = nextStage.opponentName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SignalCrimson.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, SignalCrimson),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "STR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SignalCrimson,
                                )
                                Text(
                                    text = "${nextStage.strengthPercent}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        HomeStat("CLEARED", "${progress.clearedStagesCount}/100", IonCyan)
                        Box(modifier = Modifier.width(1.dp).height(26.dp).background(ObsidianBorder))
                        HomeStat(
                            if (progress.hasStage80PowerBoost) "STR (+30%)" else "YOUR STR",
                            "${progress.effectiveStrengthPercent}%",
                            VoltAmber,
                        )
                        Box(modifier = Modifier.width(1.dp).height(26.dp).background(ObsidianBorder))
                        HomeStat("COINS", "${progress.coins}", VoltAmber)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "STYLE: ${progress.equippedSkill.name.uppercase()} (${progress.equippedSkill.style.uppercase()})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(progress.equippedSkill.accentColorArgb),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Fight CTA
            Button(
                onClick = onFightNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .scale(ctaScale)
                    .testTag("fight_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SignalCrimson,
                    contentColor = TextPrimary,
                ),
            ) {
                Icon(Icons.Rounded.SportsMma, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${stringResource(R.string.action_fight)} · STAGE ${nextStage.stageNumber}",
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.4.sp, fontWeight = FontWeight.Bold),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Secondary actions: Gym & 100 Stages
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenGym,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("gym_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (progress.canUpgradeStrength) 1.5.dp else 1.dp,
                        color = if (progress.canUpgradeStrength) VoltAmber else ObsidianBorder,
                    ),
                ) {
                    Icon(
                        if (progress.canUpgradeStrength) Icons.Rounded.MonetizationOn else Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        tint = VoltAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (progress.canUpgradeStrength) "UPGRADE!" else "GYM",
                        style = MaterialTheme.typography.labelLarge,
                        color = VoltAmber,
                    )
                }

                OutlinedButton(
                    onClick = onOpenStages,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("stages_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, IonCyan.copy(alpha = 0.6f)),
                ) {
                    Icon(Icons.Rounded.FormatListNumbered, contentDescription = null, tint = IonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "100 STAGES",
                        style = MaterialTheme.typography.labelLarge,
                        color = IonCyan,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tutorials, Rate & Share quick utility row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { showTutorials = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_tutorials_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IonCyan.copy(alpha = if (highContrast) 0.95f else 0.48f)),
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = stringResource(R.string.cd_tutorials), tint = IonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "LEARN",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (highContrast) TextPrimary else IonCyan,
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = { showFeedback = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_rate_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, VoltAmber.copy(alpha = if (highContrast) 0.95f else 0.48f)),
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = stringResource(R.string.cd_rate), tint = VoltAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (progress.hasRatedApp) "RATED" else "RATE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (highContrast) TextPrimary else VoltAmber,
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = {
                        AppActions.shareApp(
                            context = context,
                            clearedStages = progress.clearedStagesCount,
                            isKingOfBoxing = progress.isKingOfBoxing,
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_share_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ObsidianBorder.copy(alpha = if (highContrast) 1f else 0.85f)),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share), tint = TextPrimary, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "SHARE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "${stringResource(R.string.control_hint)} · v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = if (highContrast) TextSecondary else TextMuted,
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showSettings) {
            GraphicsSettingsDialog(
                settings = progress.graphicsSettings,
                soundEnabled = progress.soundEnabled,
                progress = progress,
                onSelectPreset = onSelectGraphicsPreset,
                onUpdateSettings = onUpdateGraphicsSettings,
                onToggleSound = onToggleSound,
                onNavigateStages = onOpenStages,
                onNavigateGym = onOpenGym,
                onOpenTutorials = { showTutorials = true },
                onOpenFeedback = { showFeedback = true },
                onRequestExit = { showExitDialog = true },
                onDismiss = { showSettings = false },
            )
        }

        if (showTutorials) {
            TutorialsDialog(
                highContrastMode = highContrast,
                reduceMotion = reduceMotion,
                onDismiss = { showTutorials = false },
            )
        }

        if (showFeedback) {
            RateFeedbackDialog(
                progress = progress,
                onRated = onRated,
                onFeedbackSent = onFeedbackSent,
                onDismiss = { showFeedback = false },
            )
        }

        if (showExitDialog) {
            ExitConfirmationDialog(
                progress = progress,
                onStay = { showExitDialog = false },
                onConfirmExit = onConfirmExit,
            )
        }
    }
}

@Composable
private fun HomeStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = color)
    }
}
