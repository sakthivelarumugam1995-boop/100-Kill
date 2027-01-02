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
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.game.GraphicsQuality
import com.example.game.GraphicsSettings
import com.example.game.RenderMode
import com.example.game.SavedProgress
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
import com.example.util.AppActions

@Composable
fun GraphicsSettingsDialog(
    settings: GraphicsSettings,
    soundEnabled: Boolean,
    onSelectPreset: (GraphicsQuality) -> Unit,
    onUpdateSettings: (GraphicsSettings) -> Unit,
    onToggleSound: () -> Unit,
    onDismiss: () -> Unit,
    progress: SavedProgress = SavedProgress(graphicsSettings = settings, soundEnabled = soundEnabled),
    onNavigateHome: (() -> Unit)? = null,
    onNavigateStages: (() -> Unit)? = null,
    onNavigateGym: (() -> Unit)? = null,
    onOpenTutorials: () -> Unit = {},
    onOpenFeedback: () -> Unit = {},
    onRequestExit: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val highContrast = settings.highContrastMode

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.86f))
            .safeDrawingPadding()
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 440.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianSurface,
            border = BorderStroke(
                width = if (highContrast) 2.dp else 1.dp,
                color = if (highContrast) TextPrimary else ObsidianBorder,
            ),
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
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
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
                SectionLabel(text = stringResource(R.string.settings_render_mode), color = IonCyan)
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
                                width = if (selected || highContrast) 1.6.dp else 1.dp,
                                color = if (selected) SignalCrimson else if (highContrast) TextSecondary else ObsidianBorder,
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
                    text = if (settings.reduceMotion && settings.renderMode == RenderMode.MODE_3D) {
                        "3D camera parallax paused while Reduce Motion is active."
                    } else {
                        settings.renderMode.description
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))
                SectionLabel(text = stringResource(R.string.settings_graphics_quality), color = VoltAmber)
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
                                width = if (selected || highContrast) 1.5.dp else 1.dp,
                                color = if (selected) IonCyan else if (highContrast) TextSecondary else ObsidianBorder,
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
                    highContrast = highContrast,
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
                    highContrast = highContrast,
                    tag = "toggle_spotlights",
                    onCheckedChange = { onUpdateSettings(settings.copy(spotlightsAndGlow = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.Groups,
                    title = stringResource(R.string.settings_crowd),
                    subtitle = "Cheering fans & camera shutter flashes",
                    checked = settings.animatedCrowd,
                    highContrast = highContrast,
                    tag = "toggle_crowd",
                    onCheckedChange = { onUpdateSettings(settings.copy(animatedCrowd = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.settings_particles),
                    subtitle = "Hit sparks, shockwaves & confetti",
                    checked = settings.particlesAndSparks,
                    highContrast = highContrast,
                    tag = "toggle_particles",
                    onCheckedChange = { onUpdateSettings(settings.copy(particlesAndSparks = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.settings_shake),
                    subtitle = "Impact camera shake & KO flashes",
                    checked = settings.screenShakeAndFlash,
                    highContrast = highContrast,
                    tag = "toggle_shake",
                    onCheckedChange = { onUpdateSettings(settings.copy(screenShakeAndFlash = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    title = stringResource(R.string.settings_sound),
                    subtitle = "Bell, punches, roars & fanfare SFX",
                    checked = soundEnabled,
                    highContrast = highContrast,
                    tag = "toggle_sound",
                    onCheckedChange = { onToggleSound() },
                )

                // Accessibility & Performance Monitor Section
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = if (highContrast) TextSecondary else ObsidianBorder)
                Spacer(modifier = Modifier.height(12.dp))
                SectionLabel(text = stringResource(R.string.settings_section_accessibility), color = PulseEmerald)
                Spacer(modifier = Modifier.height(8.dp))

                SettingsSwitchRow(
                    icon = Icons.Rounded.Contrast,
                    title = stringResource(R.string.settings_high_contrast),
                    subtitle = "Sharper borders and boosted HUD visibility",
                    checked = settings.highContrastMode,
                    highContrast = highContrast,
                    tag = "toggle_high_contrast",
                    onCheckedChange = { onUpdateSettings(settings.copy(highContrastMode = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.AccessibilityNew,
                    title = stringResource(R.string.settings_reduce_motion),
                    subtitle = "Disables shake, flashes & 3D camera sway",
                    checked = settings.reduceMotion,
                    highContrast = highContrast,
                    tag = "toggle_reduce_motion",
                    onCheckedChange = { onUpdateSettings(settings.copy(reduceMotion = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.TouchApp,
                    title = stringResource(R.string.settings_haptics),
                    subtitle = "Tactile vibration on hits, slips & parries",
                    checked = settings.hapticsEnabled,
                    highContrast = highContrast,
                    tag = "toggle_haptics",
                    onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.Speed,
                    title = stringResource(R.string.settings_perf_monitor),
                    subtitle = "Live FPS, frame time & RAM HUD in ring",
                    checked = settings.showPerformanceMonitor,
                    highContrast = highContrast,
                    tag = "toggle_perf_monitor",
                    onCheckedChange = { onUpdateSettings(settings.copy(showPerformanceMonitor = it)) },
                )

                // Quick Navigation Enhancement Strip
                if (onNavigateHome != null || onNavigateStages != null || onNavigateGym != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = if (highContrast) TextSecondary else ObsidianBorder)
                    Spacer(modifier = Modifier.height(12.dp))
                    SectionLabel(text = stringResource(R.string.settings_section_navigation), color = IonCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (onNavigateHome != null) {
                            QuickActionTile(
                                icon = Icons.Rounded.Home,
                                label = "HOME",
                                tint = TextPrimary,
                                highContrast = highContrast,
                                tag = "settings_nav_home",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    onDismiss()
                                    onNavigateHome()
                                },
                            )
                        }
                        if (onNavigateStages != null) {
                            QuickActionTile(
                                icon = Icons.Rounded.FormatListNumbered,
                                label = "STAGES",
                                tint = IonCyan,
                                highContrast = highContrast,
                                tag = "settings_nav_stages",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    onDismiss()
                                    onNavigateStages()
                                },
                            )
                        }
                        if (onNavigateGym != null) {
                            QuickActionTile(
                                icon = Icons.Rounded.FitnessCenter,
                                label = "GYM",
                                tint = VoltAmber,
                                highContrast = highContrast,
                                tag = "settings_nav_gym",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    onDismiss()
                                    onNavigateGym()
                                },
                            )
                        }
                    }
                }

                // Tutorials, Rate, Share, Feedback & Safe Exit
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = if (highContrast) TextSecondary else ObsidianBorder)
                Spacer(modifier = Modifier.height(12.dp))
                SectionLabel(text = stringResource(R.string.settings_section_community), color = VoltAmber)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.PlayCircle,
                        label = stringResource(R.string.action_tutorials),
                        tint = IonCyan,
                        highContrast = highContrast,
                        tag = "settings_tutorials_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onOpenTutorials()
                        },
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Star,
                        label = if (progress.hasRatedApp) "RATED ★" else stringResource(R.string.action_rate_app),
                        tint = VoltAmber,
                        highContrast = highContrast,
                        tag = "settings_rate_button",
                        modifier = Modifier.weight(1f),
                        onClick = { AppActions.openPlayStoreListing(context) },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Share,
                        label = stringResource(R.string.action_share_app),
                        tint = PulseEmerald,
                        highContrast = highContrast,
                        tag = "settings_share_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            AppActions.shareApp(
                                context = context,
                                clearedStages = progress.clearedStagesCount,
                                isKingOfBoxing = progress.isKingOfBoxing,
                            )
                        },
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Feedback,
                        label = stringResource(R.string.action_feedback),
                        tint = IonCyan,
                        highContrast = highContrast,
                        tag = "settings_feedback_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onOpenFeedback()
                        },
                    )
                }

                if (onRequestExit != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onRequestExit()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_exit_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, SignalCrimson.copy(alpha = 0.72f)),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = stringResource(R.string.cd_exit),
                            tint = SignalCrimson,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_exit_app),
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                            color = SignalCrimson,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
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

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "100 KILL · v${BuildConfig.VERSION_NAME} · OFFLINE RING EDITION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold),
        color = color,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    highContrast: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = ObsidianElevated,
        border = BorderStroke(
            width = if (highContrast) 1.5.dp else 1.dp,
            color = if (highContrast) tint.copy(alpha = 0.85f) else ObsidianBorder,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                ),
                color = if (highContrast) TextPrimary else tint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    highContrast: Boolean,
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
        border = BorderStroke(
            width = if (highContrast) 1.5.dp else 1.dp,
            color = if (highContrast) (if (checked) PulseEmerald else TextSecondary) else ObsidianBorder,
        ),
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
