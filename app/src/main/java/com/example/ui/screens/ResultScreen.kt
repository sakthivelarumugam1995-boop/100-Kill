package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.RoundResult
import com.example.game.StageCatalog
import com.example.game.formatFightTime
import com.example.ui.theme.IonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PulseEmerald
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltAmber

@Composable
fun ResultScreen(
    result: RoundResult,
    currentCoins: Int,
    currentStrengthPercent: Int,
    onUpgradeStrength: () -> Unit,
    onNextStage: () -> Unit,
    onRetry: () -> Unit,
    onOpenStages: () -> Unit,
    onHome: () -> Unit,
    hasRatedApp: Boolean = false,
    onOpenFeedback: () -> Unit = {},
) {
    BackHandler { onHome() }

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.58f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "resultPop",
    )

    val previewCrest = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_victory_crest_1798097889524)
    } else {
        null
    }

    val accent = if (result.victory) VoltAmber else SignalCrimson
    val hasNext = result.victory && result.stage.stageNumber < StageCatalog.TOTAL_STAGES
    val nextStage = if (hasNext) StageCatalog.getStage(result.stage.stageNumber + 1) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.18f), ObsidianVoid, ObsidianVoid)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp)
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Emblem
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .scale(scale),
                contentAlignment = Alignment.Center,
            ) {
                if (result.victory) {
                    AsyncImage(
                        model = R.drawable.img_victory_crest_1798097889524,
                        contentDescription = stringResource(R.string.cd_victory_crest),
                        placeholder = previewCrest,
                        error = previewCrest,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(SignalCrimson.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (result.lostByTimeout) Icons.Rounded.TimerOff else Icons.Rounded.SportsMma,
                            contentDescription = null,
                            tint = SignalCrimson,
                            modifier = Modifier.size(56.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = when {
                    result.isChampionClear -> stringResource(R.string.status_champion)
                    result.victory -> stringResource(R.string.status_stage_clear)
                    result.lostByTimeout -> stringResource(R.string.status_time_out)
                    else -> stringResource(R.string.status_knocked_out)
                },
                style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 2.sp),
                color = if (result.victory) VoltAmber else SignalCrimson,
            )
            Text(
                text = "STAGE ${result.stage.stageNumber} · ${result.stage.opponentName} (${result.stage.strengthPercent}% STR)",
                style = MaterialTheme.typography.labelMedium,
                color = IonCyan,
            )

            // Bonus badges
            if (result.victory) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (result.koByThreeHitCombo) {
                        BonusTag("3-HIT FINISH", VoltAmber)
                    }
                    if (result.isFlawless) {
                        BonusTag("FLAWLESS", PulseEmerald)
                    }
                    if (result.parriesLanded > 0) {
                        BonusTag("PARRY x${result.parriesLanded}", IonCyan)
                    }
                }
                if (result.titleAwarded != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    BonusTag("TITLE: ${result.titleAwarded}", VoltAmber)
                }
                if (result.finishingSkillName.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "FINISHED WITH ${result.finishingSkillName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IonCyan,
                    )
                }

                // Stage Clear Rewards: +1000 / +1500 / +10000 Coins & Fighting Skill!
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = VoltAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, VoltAmber.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VoltAmber, modifier = Modifier.size(18.dp))
                                Text(
                                    text = when {
                                        result.isChampionClear -> "GRAND CHAMPION REWARD"
                                        result.rewardBoostApplied -> "STAGE REWARD (+50%)"
                                        else -> "STAGE REWARD"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VoltAmber,
                                )
                            }
                            Text("+${result.coinsEarned} COINS", style = MaterialTheme.typography.labelLarge, color = VoltAmber)
                        }
                        if (result.skillUnlocked != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = IonCyan, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(
                                        text = if (result.skillsEarnedCount > 1) {
                                            "+${result.skillsEarnedCount} SKILLS: ${result.skillUnlocked.name.uppercase()} (+50% BONUS)"
                                        } else {
                                            "SKILL: ${result.skillUnlocked.name.uppercase()} (LV ${result.skillLevelAfter})"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IonCyan,
                                    )
                                    Text(
                                        text = result.skillUnlocked.bonusSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                        if (currentCoins >= 500) {
                            OutlinedButton(
                                onClick = onUpgradeStrength,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("result_upgrade_str_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PulseEmerald),
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = PulseEmerald, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "+5% STR ($currentStrengthPercent% → ${currentStrengthPercent + 5}%) · 500 COINS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PulseEmerald,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Stats Grid
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricBox("ROUND TIME", formatFightTime(result.elapsedSeconds), VoltAmber, Modifier.weight(1f))
                        MetricBox("OPP STRENGTH", "${result.stage.strengthPercent}%", SignalCrimson, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricBox("YOUR COINS", "$currentCoins", VoltAmber, Modifier.weight(1f))
                        MetricBox(
                            "NEXT STAGE",
                            if (nextStage != null) "STG ${nextStage.stageNumber} (${nextStage.strengthPercent}%)" else "MAX",
                            IonCyan,
                            Modifier.weight(1f),
                        )
                    }
                }
            }

            if (!result.victory) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (result.lostByTimeout) {
                        "100-second limit expired! Chain 3-hit combos (-20% HP each) to drop your foe fast."
                    } else {
                        "Tip: Hold GUARD right as they glow to parry & land a 3-hit (-20%) combo!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (hasNext) {
                Button(
                    onClick = onNextStage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("next_stage_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalCrimson, contentColor = TextPrimary),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.action_next_stage)} · ${nextStage?.stageNumber}",
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp, fontWeight = FontWeight.Bold),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            } else {
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("retry_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalCrimson, contentColor = TextPrimary),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_retry),
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpenStages,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("result_stages_button"),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.FormatListNumbered, contentDescription = null, tint = IonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("STAGES", style = MaterialTheme.typography.labelLarge, color = IonCyan)
                }
                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_button"),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("HOME", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, if (hasRatedApp) PulseEmerald.copy(alpha = 0.45f) else VoltAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (hasRatedApp) PulseEmerald else VoltAmber,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (hasRatedApp) "Thanks for rating 100 Kill!" else "Enjoying the bout?",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenFeedback,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("result_feedback_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (hasRatedApp) IonCyan.copy(alpha = 0.6f) else VoltAmber.copy(alpha = 0.7f)),
                    ) {
                        Text(
                            text = if (hasRatedApp) "FEEDBACK" else "RATE / FEEDBACK",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (hasRatedApp) IonCyan else VoltAmber,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun BonusTag(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun MetricBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = ObsidianElevated) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = color, maxLines = 1)
        }
    }
}
