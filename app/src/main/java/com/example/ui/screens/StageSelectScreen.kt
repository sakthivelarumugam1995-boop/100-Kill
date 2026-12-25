package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.SavedProgress
import com.example.game.StageCatalog
import com.example.game.StageConfig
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
fun StageSelectScreen(
    progress: SavedProgress,
    onSelectStage: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val stages = remember(progress.effectiveStrengthPercent) {
        (1..StageCatalog.TOTAL_STAGES).map { StageCatalog.getStage(it, progress.effectiveStrengthPercent) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("stages_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "100 STAGES",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 2.sp),
                    color = TextPrimary,
                )
                Text(
                    text = "OPP STR: +100% / +200% / +300% / +500% OF PLAYER",
                    style = MaterialTheme.typography.labelSmall,
                    color = IonCyan,
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianBorder),
            ) {
                Text(
                    text = "${progress.clearedStagesCount}/100",
                    style = MaterialTheme.typography.labelLarge,
                    color = VoltAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(stages, key = { it.stageNumber }) { stage ->
                val unlocked = stage.stageNumber <= progress.highestUnlockedStage
                val cleared = stage.stageNumber <= progress.clearedStagesCount
                StageRowCard(
                    stage = stage,
                    unlocked = unlocked,
                    cleared = cleared,
                    onClick = { if (unlocked) onSelectStage(stage.stageNumber) },
                )
            }
        }
    }
}

@Composable
private fun StageRowCard(
    stage: StageConfig,
    unlocked: Boolean,
    cleared: Boolean,
    onClick: () -> Unit,
) {
    val tierColor = Color(stage.tier.primaryColorArgb)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("stage_card_${stage.stageNumber}"),
        shape = RoundedCornerShape(12.dp),
        color = if (unlocked) ObsidianSurface else ObsidianVoid,
        border = BorderStroke(
            width = if (unlocked && !cleared) 1.5.dp else 1.dp,
            color = when {
                cleared -> PulseEmerald.copy(alpha = 0.45f)
                unlocked -> SignalCrimson.copy(alpha = 0.85f)
                else -> ObsidianBorder.copy(alpha = 0.55f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (unlocked) tierColor.copy(alpha = 0.18f) else ObsidianElevated),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "%02d".format(stage.stageNumber),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (unlocked) tierColor else TextMuted,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stage.opponentName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) TextPrimary else TextMuted,
                )
                Text(
                    text = when {
                        stage.stageNumber == StageCatalog.TOTAL_STAGES -> "${stage.tier.animalName} · KING OF BOXING · 10,000 COINS"
                        stage.hasStage80Boost -> "${stage.tier.animalName} · ${stage.tier.title} · +30% PWR · +50% RWD"
                        else -> "${stage.tier.animalName} · ${stage.tier.title} · HIT DMG ${stage.hitDamage}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        stage.stageNumber == StageCatalog.TOTAL_STAGES -> VoltAmber
                        unlocked && stage.hasStage80Boost -> VoltAmber
                        unlocked -> TextSecondary
                        else -> TextMuted
                    },
                )
            }

            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 10.dp)) {
                Text(
                    text = "+${stage.strengthIncreasePercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) SignalCrimson else TextMuted,
                )
                Text(
                    text = "${stage.strengthPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (unlocked) VoltAmber else TextMuted,
                )
            }

            when {
                cleared -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Cleared",
                    tint = PulseEmerald,
                    modifier = Modifier.size(22.dp),
                )
                unlocked -> Icon(
                    imageVector = Icons.Rounded.SportsMma,
                    contentDescription = "Fight stage",
                    tint = SignalCrimson,
                    modifier = Modifier.size(22.dp),
                )
                else -> Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
