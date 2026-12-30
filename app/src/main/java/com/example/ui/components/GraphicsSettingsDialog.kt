package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GraphicsQuality
import com.example.game.GraphicsSettings
import com.example.game.RenderMode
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
fun GraphicsSettingsDialog(
    settings: GraphicsSettings,
    soundEnabled: Boolean,
    onSelectPreset: (GraphicsQuality) -> Unit,
    onUpdateSettings: (GraphicsSettings) -> Unit,
    onToggleSound: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.84f))
            .safeDrawingPadding()
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianBorder),
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = IonCyan,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.6.sp),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_settings),
                            tint = TextSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_render_mode),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = IonCyan,
                )
                Spacer(modifier = Modifier.height(8.dp))

                // 2D / 3D Rendering Mode Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RenderMode.entries.forEach { mode ->
                        val selected = settings.renderMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(renderMode = mode)) }
                                .testTag("render_mode_${mode.label.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) SignalCrimson.copy(alpha = 0.22f) else ObsidianElevated,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) SignalCrimson else ObsidianBorder,
                            ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = if (mode == RenderMode.MODE_3D) Icons.Rounded.ViewInAr else Icons.Rounded.Layers,
                                    contentDescription = null,
                                    tint = if (selected) SignalCrimson else TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${mode.label} MODE",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                    ),
                                    color = if (selected) TextPrimary else TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = settings.renderMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.settings_graphics_quality),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = VoltAmber,
                )
                Spacer(modifier = Modifier.height(8.dp))

                // 4-Tier Quality Preset Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GraphicsQuality.entries.forEach { quality ->
                        val selected = settings.quality == quality
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPreset(quality) }
                                .testTag("gfx_preset_${quality.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) IonCyan.copy(alpha = 0.20f) else ObsidianElevated,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) IonCyan else ObsidianBorder,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = quality.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp,
                                    ),
                                    color = if (selected) IonCyan else TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = settings.quality.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))

                SettingsSwitchRow(
                    icon = Icons.Rounded.ViewInAr,
                    title = stringResource(R.string.settings_reflections_3d),
                    subtitle = "Glossy mat fighter reflections in 3D mode",
                    checked = settings.floorReflections3D && settings.is3DEnabled,
                    tag = "toggle_reflections_3d",
                    onCheckedChange = { enabled ->
                        onUpdateSettings(
                            settings.copy(
                                renderMode = if (enabled) RenderMode.MODE_3D else settings.renderMode,
                                floorReflections3D = enabled,
                            )
                        )
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.LightMode,
                    title = stringResource(R.string.settings_spotlights),
                    subtitle = "Volumetric beams, bokeh & aura glow",
                    checked = settings.spotlightsAndGlow,
                    tag = "toggle_spotlights",
                    onCheckedChange = { onUpdateSettings(settings.copy(spotlightsAndGlow = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.Groups,
                    title = stringResource(R.string.settings_crowd),
                    subtitle = "Cheering fans & camera shutter flashes",
                    checked = settings.animatedCrowd,
                    tag = "toggle_crowd",
                    onCheckedChange = { onUpdateSettings(settings.copy(animatedCrowd = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.settings_particles),
                    subtitle = "Hit sparks, shockwaves & confetti",
                    checked = settings.particlesAndSparks,
                    tag = "toggle_particles",
                    onCheckedChange = { onUpdateSettings(settings.copy(particlesAndSparks = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.settings_shake),
                    subtitle = "Impact camera shake & KO flashes",
                    checked = settings.screenShakeAndFlash,
                    tag = "toggle_shake",
                    onCheckedChange = { onUpdateSettings(settings.copy(screenShakeAndFlash = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    title = stringResource(R.string.settings_sound),
                    subtitle = "Bell, punches, roars & fanfare SFX",
                    checked = soundEnabled,
                    tag = "toggle_sound",
                    onCheckedChange = { onToggleSound() },
                )

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_done_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalCrimson),
                ) {
                    Text(
                        text = stringResource(R.string.action_done),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.4.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(12.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.dp, ObsidianBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) PulseEmerald else TextMuted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextPrimary,
                    checkedTrackColor = PulseEmerald,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = ObsidianSurface,
                ),
            )
        }
    }
}
