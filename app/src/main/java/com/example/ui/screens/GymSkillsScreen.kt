package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FightingSkill
import com.example.game.SavedProgress
import com.example.game.SkillCatalog
import com.example.game.SkillCategory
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
fun GymSkillsScreen(
    progress: SavedProgress,
    onUpgradeStrength: () -> Unit,
    onSelectSkill: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var selectedCategory by remember { mutableStateOf(SkillCategory.ALL) }
    val filteredSkills = remember(selectedCategory) {
        if (selectedCategory == SkillCategory.ALL) {
            SkillCatalog.skills
        } else {
            SkillCatalog.skills.filter { it.category == selectedCategory }
        }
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
                modifier = Modifier.testTag("gym_back_button"),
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
                    text = "GYM & SKILLS",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 2.sp),
                    color = TextPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (progress.isKingOfBoxing) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = VoltAmber, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = if (progress.isKingOfBoxing) SkillCatalog.KING_OF_BOXING_TITLE else "TAP ANY SKILL TO EQUIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltAmber,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VoltAmber.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, VoltAmber),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VoltAmber, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${progress.coins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = VoltAmber,
                    )
                }
            }
        }

        // Strength Exchange Hero Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.5.dp, if (progress.canUpgradeStrength) VoltAmber else ObsidianBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SignalCrimson.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = SignalCrimson, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text(
                                text = if (progress.hasStage80PowerBoost) "PLAYER STRENGTH (+30% SURGE)" else "PLAYER STRENGTH",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (progress.hasStage80PowerBoost) PulseEmerald else TextMuted,
                            )
                            Text(
                                text = "${progress.effectiveStrengthPercent}% → ${if (progress.hasStage80PowerBoost) ((progress.strengthPercent + 5) * 1.30f).toInt() else progress.strengthPercent + 5}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(progress.equippedSkill.accentColorArgb).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(progress.equippedSkill.accentColorArgb)),
                    ) {
                        Text(
                            text = progress.equippedSkill.name.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(progress.equippedSkill.accentColorArgb),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onUpgradeStrength,
                    enabled = progress.canUpgradeStrength,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upgrade_strength_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltAmber,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = ObsidianElevated,
                        disabledContentColor = TextMuted,
                    ),
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (progress.canUpgradeStrength) "UPGRADE +5% STRENGTH · 500 COINS" else "NEED ${500 - progress.coins} MORE COINS",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        // Discipline Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkillCategory.entries.forEach { cat ->
                val active = selectedCategory == cat
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedCategory = cat }
                        .testTag("skill_filter_${cat.name.lowercase()}"),
                    shape = RoundedCornerShape(50),
                    color = if (active) IonCyan.copy(alpha = 0.2f) else ObsidianSurface,
                    border = BorderStroke(1.dp, if (active) IonCyan else ObsidianBorder),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) IonCyan else TextSecondary,
                        )
                    }
                }
            }
        }

        // Skills Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ALL FIGHTING SKILLS (${filteredSkills.size})",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                color = IonCyan,
            )
            Text(
                text = "EQUIP TO USE IN RING",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filteredSkills, key = { it.id }) { skill ->
                val level = SkillCatalog.levelOf(skill.id, progress.totalSkillsEarned)
                val equipped = skill.id == progress.selectedSkillId
                SkillRowCard(
                    skill = skill,
                    level = level,
                    equipped = equipped,
                    onSelect = { onSelectSkill(skill.id) },
                )
            }
        }
    }
}

@Composable
private fun SkillRowCard(
    skill: FightingSkill,
    level: Int,
    equipped: Boolean,
    onSelect: () -> Unit,
) {
    val accent = Color(skill.accentColorArgb)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag("skill_card_${skill.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (equipped) accent.copy(alpha = 0.14f) else ObsidianSurface,
        border = BorderStroke(
            width = if (equipped) 2.dp else 1.dp,
            color = if (equipped) accent else ObsidianBorder,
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = if (equipped) 0.28f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (equipped) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                    contentDescription = if (equipped) "Equipped" else "Equip skill",
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = skill.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = "LV $level",
                        style = MaterialTheme.typography.labelSmall,
                        color = PulseEmerald,
                    )
                }
                Text(
                    text = "${skill.style.uppercase()} · ${if (skill.breaksGuard) "GUARD BREAK · " else ""}${skill.bonusSummary}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (equipped) accent else ObsidianElevated,
            ) {
                Text(
                    text = if (equipped) "ACTIVE" else "EQUIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (equipped) ObsidianVoid else TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
