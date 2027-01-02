package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import com.example.game.SkillCatalog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.game.BoxingEngine
import com.example.game.BoxingHudSnapshot
import com.example.game.GraphicsQuality
import com.example.game.GraphicsSettings
import com.example.game.SavedProgress
import com.example.game.formatFightTime
import com.example.ui.components.BoxingRingCanvas
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.GraphicsSettingsDialog
import com.example.ui.components.PerformanceMonitorOverlay
import com.example.ui.components.RateFeedbackDialog
import com.example.ui.components.TutorialsDialog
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
fun BoxingGameScreen(
    engine: BoxingEngine,
    hud: BoxingHudSnapshot,
    soundEnabled: Boolean,
    onSyncHud: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onPunch: () -> Unit,
    onSlip: () -> Unit,
    onGuardChanged: (Boolean) -> Unit,
    onActivateLifeShield: () -> Unit,
    onMoveDirChanged: (Float) -> Unit,
    onSelectSkill: (Int) -> Unit,
    onDismissPrecaution: () -> Unit,
    onRestart: () -> Unit,
    onExitHome: () -> Unit,
    graphicsSettings: GraphicsSettings = GraphicsSettings(),
    onSelectGraphicsPreset: (GraphicsQuality) -> Unit = {},
    onUpdateGraphicsSettings: (GraphicsSettings) -> Unit = {},
    progress: SavedProgress = SavedProgress(graphicsSettings = graphicsSettings, soundEnabled = soundEnabled),
    onOpenStages: (() -> Unit)? = null,
    onOpenGym: (() -> Unit)? = null,
    onRated: (Int) -> Unit = {},
    onFeedbackSent: (Int) -> Unit = {},
    onConfirmExit: (() -> Unit)? = null,
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    var showSkillPicker by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showTutorials by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showExitDialog -> showExitDialog = false
            showFeedback -> showFeedback = false
            showTutorials -> showTutorials = false
            showSettings -> showSettings = false
            showSkillPicker -> {
                showSkillPicker = false
                onTogglePause()
            }
            else -> onTogglePause()
        }
    }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        var hudTimer = 0f
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 1f / 60f else (nanos - lastNanos) / 1_000_000_000f
                lastNanos = nanos
                engine.step(dt)
                frameTick++
                hudTimer += dt
                if (hudTimer >= 0.04f) {
                    hudTimer = 0f
                    onSyncHud()
                }
            }
        }
    }

    // Track holdable control interactions cleanly
    val leftInteraction = remember { MutableInteractionSource() }
    val rightInteraction = remember { MutableInteractionSource() }
    val guardInteraction = remember { MutableInteractionSource() }
    val leftPressed by leftInteraction.collectIsPressedAsState()
    val rightPressed by rightInteraction.collectIsPressedAsState()
    val guardPressed by guardInteraction.collectIsPressedAsState()

    LaunchedEffect(leftPressed, rightPressed) {
        val dir = when {
            leftPressed && !rightPressed -> -1f
            rightPressed && !leftPressed -> 1f
            else -> 0f
        }
        onMoveDirChanged(dir)
    }
    LaunchedEffect(guardPressed) {
        onGuardChanged(guardPressed)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Full-screen Boxing Ring Canvas (tap ring to punch, drag left/right to footwork!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onPunch() })
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val d = (dragAmount.x / 10f).coerceIn(-1f, 1f)
                            onMoveDirChanged(d)
                        },
                        onDragEnd = { onMoveDirChanged(0f) },
                        onDragCancel = { onMoveDirChanged(0f) },
                    )
                }
        ) {
            BoxingRingCanvas(
                engine = engine,
                frameTickProvider = { frameTick },
                graphicsSettings = graphicsSettings,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Top Boxing Fight HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Stage & Strength Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val urgent = hud.timeRemainingSeconds <= 30f
                val warning = hud.timeRemainingSeconds <= 60f
                val clockColor = when {
                    urgent -> SignalCrimson
                    warning -> VoltAmber
                    else -> TextPrimary
                }
                Column(horizontalAlignment = Alignment.Start) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, if (urgent) SignalCrimson else ObsidianBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "STG ${hud.stageNumber}/100",
                                style = MaterialTheme.typography.labelLarge,
                                color = VoltAmber,
                            )
                            Text(
                                text = formatFightTime(hud.timeRemainingSeconds),
                                style = MaterialTheme.typography.labelLarge,
                                color = clockColor,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(154.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ObsidianElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((hud.timeRemainingSeconds / BoxingEngine.ROUND_DURATION_SECONDS).coerceIn(0f, 1f))
                                .height(3.dp)
                                .background(if (urgent) SignalCrimson else if (warning) VoltAmber else IonCyan)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("game_sound_button")) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_toggle_sound),
                            tint = if (soundEnabled) IonCyan else TextMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(onClick = onTogglePause, modifier = Modifier.testTag("pause_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.cd_pause_game),
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            if (graphicsSettings.showPerformanceMonitor) {
                Spacer(modifier = Modifier.height(4.dp))
                PerformanceMonitorOverlay(graphicsSettings = graphicsSettings)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Dual Fighter HP Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Player Bar with Actor Avatar
                val actorPreview = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_actor_head_1798098599260)
                } else {
                    null
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.img_actor_head_1798098599260,
                        contentDescription = "Actor fighter avatar",
                        placeholder = actorPreview,
                        error = actorPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("YOU ${hud.playerStrengthPercent}%", style = MaterialTheme.typography.labelSmall, color = IonCyan)
                            Text("${hud.playerHp}/${hud.playerMaxHp}", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(ObsidianElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((hud.playerHp.toFloat() / hud.playerMaxHp).coerceIn(0f, 1f))
                                    .height(10.dp)
                                    .background(if (hud.playerHp > 30) IonCyan else SignalCrimson)
                            )
                        }
                        if (hud.lifeShieldTimeRemaining > 0f) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(ObsidianElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((hud.lifeShieldTimeRemaining / BoxingEngine.LIFE_SHIELD_DURATION_SEC).coerceIn(0f, 1f))
                                        .height(4.dp)
                                        .background(PulseEmerald)
                                )
                            }
                        }
                    }
                }

                // VS Badge
                Text(
                    text = "VS",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                )

                // Opponent Bar with exact Strength % (+ BEAST MODE alert!)
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (hud.isOpponentBeastMode) "BEAST! ${hud.opponentHp}" else "${hud.opponentHp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hud.isOpponentBeastMode) SignalCrimson else TextPrimary,
                        )
                        Text(
                            text = "${hud.opponentStrengthPercent}% STR",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hud.isOpponentBeastMode) SignalCrimson else VoltAmber,
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(ObsidianElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((hud.opponentHp.toFloat() / hud.opponentMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f))
                                .height(10.dp)
                                .align(Alignment.CenterEnd)
                                .background(if (hud.isOpponentBeastMode) SignalCrimson else Color(hud.opponentTier.primaryColorArgb))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3-CONSECUTIVE-PUNCH KO TRACKER STRIP
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianSurface.copy(alpha = 0.85f),
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        hud.consecutiveHits == 2 -> VoltAmber
                        hud.consecutiveHits == 1 -> SignalCrimson
                        else -> ObsidianBorder
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = when (hud.consecutiveHits) {
                            1 -> "1/3 · KEEP STRIKING"
                            2 -> "3rd = -20% OPP!"
                            else -> "3-HIT COMBO = -20% OPP"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = when (hud.consecutiveHits) {
                            1 -> SignalCrimson
                            2 -> VoltAmber
                            else -> TextSecondary
                        },
                    )
                    repeat(3) { i ->
                        val active = i < hud.consecutiveHits
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active && i == 2 -> VoltAmber
                                        active -> SignalCrimson
                                        else -> ObsidianElevated
                                    }
                                )
                        )
                    }
                }
            }

            // Round Banner or Opponent Name + Live Skill Picker Chip
            AnimatedVisibility(visible = hud.roundBanner.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Text(
                    text = hud.roundBanner,
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 2.sp),
                    color = VoltAmber,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            if (hud.roundBanner.isEmpty()) {
                Text(
                    text = "${hud.opponentName} · ${hud.opponentTier.animalName} · ${hud.opponentTier.instinctName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(hud.opponentTier.primaryColorArgb),
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            val skillColor = Color(hud.equippedSkill.accentColorArgb)
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        if (!hud.paused) onTogglePause()
                        showSkillPicker = true
                    }
                    .testTag("in_ring_skill_chip"),
                shape = RoundedCornerShape(50),
                color = ObsidianSurface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, skillColor.copy(alpha = 0.85f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Switch fighting skill", tint = skillColor, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${hud.equippedSkill.name.uppercase()} · SWITCH SKILL",
                        style = MaterialTheme.typography.labelSmall,
                        color = skillColor,
                    )
                }
            }
        }

        // Bottom Boxing Controls Deck
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            // Left cluster: Footwork + Guard + Slip
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Hold Guard Button
                    Surface(
                        modifier = Modifier
                            .size(width = 78.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = guardInteraction,
                                indication = null,
                                onClick = {},
                            )
                            .testTag("guard_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (hud.isGuarding) IonCyan.copy(alpha = 0.28f) else ObsidianSurface.copy(alpha = 0.88f),
                        border = BorderStroke(
                            width = if (hud.isGuarding || hud.isOpponentTelegraphing) 2.dp else 1.dp,
                            color = when {
                                hud.isGuarding -> IonCyan
                                hud.isOpponentTelegraphing -> VoltAmber
                                else -> ObsidianBorder
                            },
                        ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Shield,
                                contentDescription = stringResource(R.string.cd_guard_button),
                                tint = if (hud.isGuarding) IonCyan else if (hud.isOpponentTelegraphing) VoltAmber else TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.action_guard),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hud.isGuarding) IonCyan else TextSecondary,
                            )
                        }
                    }

                    // Slip Dodge Button
                    Surface(
                        modifier = Modifier
                            .size(width = 74.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = hud.slipReadyFraction >= 0.99f, onClick = onSlip)
                            .testTag("slip_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (hud.slipReadyFraction >= 0.99f) ObsidianElevated else ObsidianSurface.copy(alpha = 0.6f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (hud.slipReadyFraction >= 0.99f) PulseEmerald else ObsidianBorder,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.Rounded.FastRewind,
                                contentDescription = stringResource(R.string.cd_slip_button),
                                tint = if (hud.slipReadyFraction >= 0.99f) PulseEmerald else TextMuted,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.action_slip),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hud.slipReadyFraction >= 0.99f) PulseEmerald else TextMuted,
                            )
                        }
                    }
                }

                // Step Left / Right Footwork Pads
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(width = 78.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(interactionSource = leftInteraction, indication = null, onClick = {})
                            .testTag("move_left_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (leftPressed) ObsidianElevated else ObsidianSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, if (leftPressed) IonCyan else ObsidianBorder),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.cd_move_left),
                                tint = TextPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(width = 74.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(interactionSource = rightInteraction, indication = null, onClick = {})
                            .testTag("move_right_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (rightPressed) ObsidianElevated else ObsidianSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, if (rightPressed) IonCyan else ObsidianBorder),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.cd_move_right),
                                tint = TextPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                }
            }

            // Right side: Life Shield (during Beast Mode) + HUGE PUNCH / K.O.! Button
            val finisherArmed = hud.consecutiveHits == 2
            val punchColor = if (finisherArmed) VoltAmber else SignalCrimson
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AnimatedVisibility(
                    visible = hud.isOpponentBeastMode || hud.lifeShieldTimeRemaining > 0f,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val shieldActive = hud.lifeShieldTimeRemaining > 0f
                    val secsLeft = kotlin.math.ceil(hud.lifeShieldTimeRemaining.toDouble()).toInt().coerceAtLeast(0)
                    val shieldAccent = when {
                        shieldActive -> PulseEmerald
                        hud.canActivateLifeShield -> PulseEmerald
                        else -> TextMuted
                    }
                    Surface(
                        modifier = Modifier
                            .height(50.dp)
                            .widthIn(min = 108.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                enabled = hud.canActivateLifeShield && !shieldActive,
                                onClick = onActivateLifeShield,
                            )
                            .testTag("life_shield_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            shieldActive -> PulseEmerald.copy(alpha = 0.24f)
                            hud.canActivateLifeShield -> ObsidianSurface.copy(alpha = 0.92f)
                            else -> ObsidianSurface.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = if (shieldActive || hud.canActivateLifeShield) 1.8.dp else 1.dp,
                            color = shieldAccent,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = stringResource(R.string.cd_life_shield),
                                tint = shieldAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = if (shieldActive) "SHIELD ${secsLeft}s" else stringResource(R.string.action_life_shield),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = shieldAccent,
                                )
                                Text(
                                    text = when {
                                        shieldActive -> "BITE IMMUNE"
                                        hud.canActivateLifeShield -> "-20% HP · 30s"
                                        else -> "NEED >${hud.lifeShieldHpCost} HP"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (shieldActive) TextPrimary else TextSecondary,
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(punchColor.copy(alpha = 0.24f))
                        .clickable(onClick = onPunch)
                        .testTag("punch_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6.dp.toPx()
                        drawCircle(color = ObsidianBorder, style = Stroke(width = stroke))
                        val sweep = ((hud.consecutiveHits + 1).coerceAtMost(3) / 3f) * 360f
                        drawArc(
                            color = punchColor,
                            startAngle = -90f,
                            sweepAngle = if (hud.consecutiveHits == 0) 360f else sweep,
                            useCenter = false,
                            topLeft = Offset(stroke * 0.5f, stroke * 0.5f),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SportsMma,
                            contentDescription = stringResource(R.string.cd_punch_button),
                            tint = if (finisherArmed) VoltAmber else TextPrimary,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = when (hud.consecutiveHits) {
                                0 -> "KNOCK 1/3"
                                1 -> "KNOCK 2/3"
                                else -> "-20%!!"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            color = if (finisherArmed) VoltAmber else TextPrimary,
                        )
                    }
                }
            }
        }

        // Pause Overlay (hidden while skill picker or graphics settings is open)
        AnimatedVisibility(visible = hud.paused && !showSkillPicker && !showSettings, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.80f))
                    .safeDrawingPadding(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .widthIn(max = 360.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, ObsidianBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.status_paused),
                            style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 2.sp),
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "STAGE ${hud.stageNumber} · OPP STR ${hud.opponentStrengthPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = VoltAmber,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onTogglePause,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("resume_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalCrimson),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showSettings = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_settings_button"),
                            border = BorderStroke(1.dp, IonCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = IonCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "GRAPHICS · ${graphicsSettings.renderMode.label} · ${graphicsSettings.quality.label}",
                                style = MaterialTheme.typography.labelLarge,
                                color = IonCyan,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onRestart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_restart_button"),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = TextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_restart), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onExitHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pause_home_button"),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_home), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = showSettings, enter = fadeIn(), exit = fadeOut()) {
            GraphicsSettingsDialog(
                settings = graphicsSettings,
                soundEnabled = soundEnabled,
                progress = progress,
                onSelectPreset = onSelectGraphicsPreset,
                onUpdateSettings = onUpdateGraphicsSettings,
                onToggleSound = onToggleSound,
                onNavigateHome = onExitHome,
                onNavigateStages = onOpenStages,
                onNavigateGym = onOpenGym,
                onOpenTutorials = { showTutorials = true },
                onOpenFeedback = { showFeedback = true },
                onRequestExit = onConfirmExit?.let { { showExitDialog = true } },
                onDismiss = { showSettings = false },
            )
        }

        AnimatedVisibility(visible = showTutorials, enter = fadeIn(), exit = fadeOut()) {
            TutorialsDialog(
                highContrastMode = graphicsSettings.highContrastMode,
                reduceMotion = graphicsSettings.reduceMotion,
                onDismiss = { showTutorials = false },
            )
        }

        AnimatedVisibility(visible = showFeedback, enter = fadeIn(), exit = fadeOut()) {
            RateFeedbackDialog(
                progress = progress,
                onRated = onRated,
                onFeedbackSent = onFeedbackSent,
                onDismiss = { showFeedback = false },
            )
        }

        AnimatedVisibility(visible = showExitDialog, enter = fadeIn(), exit = fadeOut()) {
            ExitConfirmationDialog(
                progress = progress,
                onStay = { showExitDialog = false },
                onConfirmExit = { onConfirmExit?.invoke() ?: onExitHome() },
            )
        }

        // In-Ring Fighting Skill Picker Overlay
        AnimatedVisibility(visible = showSkillPicker, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.88f))
                    .safeDrawingPadding(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 28.dp)
                        .widthIn(max = 420.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.5.dp, IonCyan.copy(alpha = 0.6f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "SELECT FIGHTING SKILL",
                                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.5.sp),
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "SWITCH INSTANTLY TO DOMINATE THE RING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IonCyan,
                                )
                            }
                            IconButton(
                                onClick = {
                                    showSkillPicker = false
                                    if (hud.paused) onTogglePause()
                                },
                                modifier = Modifier.testTag("close_skill_picker_button"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close skill picker", tint = TextPrimary)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(390.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(SkillCatalog.skills, key = { it.id }) { skill ->
                                val active = skill.id == hud.equippedSkill.id
                                val accent = Color(skill.accentColorArgb)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onSelectSkill(skill.id)
                                            showSkillPicker = false
                                            if (hud.paused) onTogglePause()
                                        }
                                        .testTag("ring_skill_${skill.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) accent.copy(alpha = 0.18f) else ObsidianElevated,
                                    border = BorderStroke(if (active) 1.8.dp else 1.dp, if (active) accent else ObsidianBorder),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${skill.name} (${skill.style})",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary,
                                            )
                                            Text(
                                                text = skill.bonusSummary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                            )
                                        }
                                        if (active) {
                                            Text(text = "ACTIVE", style = MaterialTheme.typography.labelSmall, color = accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pre-Stage Beast Mode Precaution Note (shown ONLY on Stages 1..40!)
        AnimatedVisibility(visible = hud.awaitingPrecaution, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.86f))
                    .safeDrawingPadding(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 390.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(2.dp, SignalCrimson),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SignalCrimson.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Beast mode precaution warning",
                                tint = VoltAmber,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "PRECAUTION NOTE",
                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 2.sp),
                            color = VoltAmber,
                        )
                        Text(
                            text = "STAGE ${hud.stageNumber} · ${hud.opponentName} (${hud.opponentTier.animalName})",
                            style = MaterialTheme.typography.labelSmall,
                            color = IonCyan,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SignalCrimson.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SignalCrimson.copy(alpha = 0.55f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "BEAST MODE AT <30% HP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SignalCrimson,
                                )
                                Text(
                                    text = "When ${hud.opponentTier.animalName}'s health drops below 30%, Beast Mode activates! It lunges to BITE you with razor teeth and powerful animal instinct (1.45× damage).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Defense: SLIP or PARRY to counter — or activate LIFE SHIELD (-20% HP) for 30s bite immunity!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PulseEmerald,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Warning shown through Stage 40. From Stage 41+, Beast Mode is a surprise attack.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onDismissPrecaution,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("precaution_ready_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SignalCrimson,
                                contentColor = TextPrimary,
                            ),
                        ) {
                            Icon(Icons.Rounded.SportsMma, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "I'M READY · START FIGHT",
                                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                            )
                        }
                    }
                }
            }
        }
    }
}
