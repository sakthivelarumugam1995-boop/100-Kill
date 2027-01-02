package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.IonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PulseEmerald
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltAmber
import kotlin.math.sin

private data class TutorialLesson(
    val title: String,
    val badge: String,
    val summary: String,
    val tip: String,
    val accent: Color,
)

private val tutorialLessons = listOf(
    TutorialLesson(
        title = "3-Hit = -20% HP Combo",
        badge = "OFFENSE",
        summary = "Chain 3 consecutive knocks inside the combo window to trigger a guaranteed 20% burst against the opponent's max HP (5% + 5% + 10%).",
        tip = "Watch the 3 combo pips above the boss turn gold on hit #2!",
        accent = VoltAmber,
    ),
    TutorialLesson(
        title = "Slip, Guard & Counter",
        badge = "DEFENSE",
        summary = "Tap SLIP right as the rival flashes red to dodge cleanly and leave them open. Hold GUARD to reduce damage from heavy strikes.",
        tip = "Drag left or right on the ring canvas for quick footwork.",
        accent = IonCyan,
    ),
    TutorialLesson(
        title = "Beast Mode & Life Shield",
        badge = "SURVIVAL",
        summary = "Below 30% HP, bosses unleash Beast Bite fangs. Tap LIFE SHIELD to sacrifice 20% HP for 30 seconds of complete Bite immunity.",
        tip = "Stages 1–40 show a precaution warning; Stages 41+ strike by surprise!",
        accent = PulseEmerald,
    ),
    TutorialLesson(
        title = "2D / 3D & 1080p Quality",
        badge = "GRAPHICS",
        summary = "Switch anytime between classic 2D broadcast and dynamic 3D perspective arena with glossy mat reflections and crisp 1080p HD textures.",
        tip = "Enable Reduce Motion or Performance Monitor inside Game Settings.",
        accent = SignalCrimson,
    ),
)

@Composable
fun TutorialsDialog(
    highContrastMode: Boolean,
    reduceMotion: Boolean,
    onDismiss: () -> Unit,
) {
    var lessonIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(!reduceMotion) }
    var progress by remember { mutableFloatStateOf(0.25f) }
    val lesson = tutorialLessons[lessonIndex]

    LaunchedEffect(isPlaying, lessonIndex) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 1f / 60f else ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastNanos = nanos
                progress = (progress + dt / 4.2f) % 1f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.88f))
            .safeDrawingPadding()
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 440.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianSurface,
            border = BorderStroke(
                width = if (highContrastMode) 2.dp else 1.2.dp,
                color = if (highContrastMode) TextPrimary else lesson.accent.copy(alpha = 0.72f),
            ),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = lesson.accent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.tutorials_title),
                        style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.4.sp),
                        color = TextPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("tutorials_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close_settings), tint = TextSecondary)
                    }
                }

                // Chapter selector pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tutorialLessons.forEachIndexed { idx, item ->
                        val active = idx == lessonIndex
                        Surface(
                            onClick = {
                                lessonIndex = idx
                                progress = 0f
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tutorial_tab_$idx"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) item.accent.copy(alpha = 0.22f) else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) item.accent else ObsidianBorder),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${idx + 1}/4",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) item.accent else TextSecondary,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Animated live tutorial viewport (0 APK video bloat, 60 FPS offline!)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF070B14),
                    border = BorderStroke(1.2.dp, lesson.accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            when (lessonIndex) {
                                0 -> drawComboTutorial(progress)
                                1 -> drawDefenseTutorial(progress)
                                2 -> drawShieldTutorial(progress)
                                else -> drawRenderModeTutorial(progress)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ObsidianVoid.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, lesson.accent.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        ) {
                            Text(
                                text = lesson.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                color = lesson.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .testTag("tutorial_play_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause demo" else "Play demo",
                                tint = TextPrimary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = lesson.accent,
                    trackColor = ObsidianElevated,
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "PRO TIP: ${lesson.tip}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = lesson.accent,
                )

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            lessonIndex = (lessonIndex - 1 + tutorialLessons.size) % tutorialLessons.size
                            progress = 0f
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tutorial_prev_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PREV", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            if (lessonIndex < tutorialLessons.lastIndex) {
                                lessonIndex++
                                progress = 0f
                            } else {
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("tutorial_next_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = lesson.accent, contentColor = ObsidianVoid),
                    ) {
                        Text(
                            if (lessonIndex < tutorialLessons.lastIndex) "NEXT" else "READY TO FIGHT",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        if (lessonIndex < tutorialLessons.lastIndex) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawComboTutorial(t: Float) {
    val w = size.width
    val h = size.height
    drawLine(Color(0xFF1F2A42), Offset(24f, h * 0.78f), Offset(w - 24f, h * 0.78f), strokeWidth = 3f)

    val hitCount = when {
        t < 0.28f -> 1
        t < 0.56f -> 2
        else -> 3
    }
    val lunge = sin(t * Math.PI.toFloat() * 6f).coerceAtLeast(0f) * 28f
    val px = w * 0.30f + lunge
    val ox = w * 0.68f + (if (hitCount == 3 && t < 0.85f) 12f else 0f)
    val baseY = h * 0.78f

    // Player silhouette
    drawCircle(IonCyan, 14f, Offset(px, baseY - 62f))
    drawRoundRect(IonCyan.copy(alpha = 0.85f), Offset(px - 12f, baseY - 46f), Size(24f, 44f), CornerRadius(8f, 8f))
    drawCircle(VoltAmber, 9f, Offset(px + 26f + lunge * 0.45f, baseY - 38f))

    // Boss silhouette + HP bar shrink (-20% burst on hit 3!)
    drawCircle(SignalCrimson, 16f, Offset(ox, baseY - 64f))
    drawRoundRect(SignalCrimson.copy(alpha = 0.85f), Offset(ox - 15f, baseY - 46f), Size(30f, 44f), CornerRadius(8f, 8f))

    val hpFrac = when (hitCount) {
        1 -> 0.95f
        2 -> 0.90f
        else -> 0.80f
    }
    drawRoundRect(Color(0xFF1E2638), Offset(ox - 34f, baseY - 98f), Size(68f, 9f), CornerRadius(5f, 5f))
    drawRoundRect(SignalCrimson, Offset(ox - 34f, baseY - 98f), Size(68f * hpFrac, 9f), CornerRadius(5f, 5f))

    // 3 combo pips lighting up 1 -> 2 -> 3
    for (p in 0 until 3) {
        val lit = p < hitCount
        drawCircle(
            color = if (lit) VoltAmber else Color(0xFF2B354D),
            radius = if (hitCount == 3 && lit) 7.5f else 6f,
            center = Offset(ox - 20f + p * 20f, baseY - 114f),
        )
    }
    if (hitCount == 3) {
        drawCircle(
            color = VoltAmber.copy(alpha = (1f - (t - 0.56f) * 2.2f).coerceIn(0f, 0.7f)),
            radius = 24f + (t - 0.56f) * 80f,
            center = Offset(ox - 6f, baseY - 44f),
            style = Stroke(width = 4f),
        )
    }
}

private fun DrawScope.drawDefenseTutorial(t: Float) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.78f
    drawLine(Color(0xFF1F2A42), Offset(24f, baseY), Offset(w - 24f, baseY), strokeWidth = 3f)

    val telegraph = t in 0.15f..0.48f
    val dodge = t in 0.42f..0.72f
    val px = w * 0.34f - (if (dodge) 34f else 0f)
    val ox = w * 0.66f - (if (t in 0.40f..0.60f) 26f else 0f)

    if (telegraph) {
        drawCircle(
            color = SignalCrimson.copy(alpha = 0.55f),
            radius = 28f,
            center = Offset(ox, baseY - 58f),
            style = Stroke(width = 4f),
        )
    }
    if (dodge) {
        drawLine(
            color = IonCyan.copy(alpha = 0.55f),
            start = Offset(w * 0.34f, baseY - 34f),
            end = Offset(px + 12f, baseY - 34f),
            strokeWidth = 10f,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(IonCyan, 14f, Offset(px, baseY - 62f))
    drawRoundRect(IonCyan.copy(alpha = 0.85f), Offset(px - 12f, baseY - 46f), Size(24f, 44f), CornerRadius(8f, 8f))
    drawCircle(SignalCrimson, 16f, Offset(ox, baseY - 64f))
    drawRoundRect(SignalCrimson.copy(alpha = 0.85f), Offset(ox - 15f, baseY - 46f), Size(30f, 44f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawShieldTutorial(t: Float) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.78f
    drawLine(Color(0xFF1F2A42), Offset(24f, baseY), Offset(w - 24f, baseY), strokeWidth = 3f)

    val px = w * 0.34f
    val ox = w * 0.66f
    val shieldOn = t > 0.28f

    drawCircle(IonCyan, 14f, Offset(px, baseY - 62f))
    drawRoundRect(IonCyan.copy(alpha = 0.85f), Offset(px - 12f, baseY - 46f), Size(24f, 44f), CornerRadius(8f, 8f))
    if (shieldOn) {
        val pulse = 44f + sin(t * 20f) * 3f
        drawCircle(
            brush = Brush.radialGradient(listOf(PulseEmerald.copy(alpha = 0.28f), PulseEmerald.copy(alpha = 0.05f))),
            radius = pulse,
            center = Offset(px, baseY - 40f),
        )
        drawCircle(
            color = PulseEmerald,
            radius = pulse,
            center = Offset(px, baseY - 40f),
            style = Stroke(width = 3.5f),
        )
    }

    // Raging boss aura
    drawCircle(SignalCrimson.copy(alpha = 0.25f), 32f, Offset(ox, baseY - 46f))
    drawCircle(SignalCrimson, 16f, Offset(ox, baseY - 64f))
    drawRoundRect(SignalCrimson, Offset(ox - 15f, baseY - 46f), Size(30f, 44f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawRenderModeTutorial(t: Float) {
    val w = size.width
    val h = size.height
    val is3DPreview = t >= 0.45f
    val floorY = h * 0.72f

    if (is3DPreview) {
        // Perspective 3D vanishing lines + glossy reflection
        val vx = w * 0.5f
        val vy = h * 0.22f
        for (i in 0..4) {
            val x = w * (i / 4f)
            drawLine(IonCyan.copy(alpha = 0.26f), Offset(x, floorY + 26f), Offset(vx + (x - vx) * 0.3f, vy), strokeWidth = 2f)
        }
        drawOval(
            color = IonCyan.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.27f, floorY + 4f),
            size = Size(w * 0.16f, 22f),
        )
        drawOval(
            color = SignalCrimson.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.57f, floorY + 4f),
            size = Size(w * 0.16f, 22f),
        )
    } else {
        drawLine(Color(0xFF28344E), Offset(28f, floorY), Offset(w - 28f, floorY), strokeWidth = 3f)
    }
    drawCircle(IonCyan, 14f, Offset(w * 0.35f, floorY - 52f))
    drawRoundRect(IonCyan, Offset(w * 0.35f - 12f, floorY - 36f), Size(24f, 36f), CornerRadius(6f, 6f))
    drawCircle(SignalCrimson, 15f, Offset(w * 0.65f, floorY - 54f))
    drawRoundRect(SignalCrimson, Offset(w * 0.65f - 14f, floorY - 36f), Size(28f, 36f), CornerRadius(6f, 6f))
}
