package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.game.BoxerPose
import com.example.game.BoxingEngine
import com.example.game.GraphicsQuality
import com.example.ui.theme.IonCyan
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoltAmber
import kotlin.math.cos
import kotlin.math.sin

internal data class ArenaCamera3D(
    val zoom: Float,
    val panX: Float,
    val panY: Float,
    val tiltXDeg: Float,
    val yawYDeg: Float,
    val perspectiveShiftX: Float,
)

internal fun computeArenaCamera3D(
    engine: BoxingEngine,
    is3DEnabled: Boolean,
    enableShake: Boolean,
): ArenaCamera3D {
    if (!is3DEnabled) {
        return ArenaCamera3D(
            zoom = 1f,
            panX = 0f,
            panY = 0f,
            tiltXDeg = 0f,
            yawYDeg = 0f,
            perspectiveShiftX = 0f,
        )
    }

    val midX = (engine.player.x + engine.opponent.x) * 0.5f
    val normalizedOffset = ((midX - BoxingEngine.WORLD_W * 0.5f) / 140f).coerceIn(-1f, 1f)
    val dramaZoom = when {
        engine.finished -> 1.07f
        engine.isIntroActive -> 1.035f + 0.012f * sin(engine.globalTime * 1.4f)
        engine.opponent.beastMode -> 1.045f + 0.012f * sin(engine.globalTime * 6.5f)
        engine.player.pose == BoxerPose.PUNCH_LEFT ||
            engine.player.pose == BoxerPose.PUNCH_RIGHT ||
            engine.player.pose == BoxerPose.UPPERCUT ||
            engine.player.pose == BoxerPose.HOOK ||
            engine.player.pose == BoxerPose.KICK ||
            engine.player.pose == BoxerPose.SPIN_KICK ||
            engine.player.pose == BoxerPose.FLYING_KNEE ||
            engine.player.pose == BoxerPose.ELBOW ||
            engine.player.pose == BoxerPose.SLAM ||
            engine.player.pose == BoxerPose.HEADBUTT ||
            engine.player.pose == BoxerPose.PALM_THRUST ||
            engine.player.pose == BoxerPose.SLIP -> 1.032f
        engine.spotlightFlash > 0.25f -> 1.055f
        else -> 1.018f + 0.006f * sin(engine.globalTime * 0.9f)
    }

    val shakeRot = if (enableShake && engine.shakeMagnitude > 0.3f) {
        sin(engine.globalTime * 58f) * (engine.shakeMagnitude * 0.14f).coerceAtMost(2.2f)
    } else 0f

    return ArenaCamera3D(
        zoom = dramaZoom,
        panX = -normalizedOffset * 18f,
        panY = if (engine.finished) -10f else -4f,
        tiltXDeg = 3.2f + if (engine.opponent.beastMode) 1.4f else 0f,
        yawYDeg = (-normalizedOffset * 4.8f) + shakeRot,
        perspectiveShiftX = -normalizedOffset * 14f,
    )
}

internal fun DrawScope.drawArenaDepthGeometry3D(
    engine: BoxingEngine,
    visibleLeft: Float,
    visibleRight: Float,
    visibleTop: Float,
    perspectiveShiftX: Float,
    isUltra: Boolean,
    path: Path,
) {
    val vanishX = BoxingEngine.WORLD_W * 0.5f + perspectiveShiftX * 1.35f
    val vanishY = 238f

    // Receding 3D ceiling structural rafters converging toward vanishing point
    val rafterCount = 9
    for (i in 0 until rafterCount) {
        val topX = visibleLeft + (visibleRight - visibleLeft) * (i / (rafterCount - 1f))
        val targetX = vanishX + (topX - vanishX) * 0.28f
        drawLine(
            color = Color(0xFF1A253D).copy(alpha = if (isUltra) 0.55f else 0.40f),
            start = Offset(topX, visibleTop),
            end = Offset(targetX, vanishY),
            strokeWidth = if (i == rafterCount / 2) 3.4f else 2.2f,
        )
    }

    // Left & right angled 3D stadium seating bowl wings
    val wingAlpha = if (engine.opponent.beastMode) 0.28f else 0.18f
    path.reset()
    path.moveTo(visibleLeft, 198f)
    path.lineTo(74f + perspectiveShiftX * 0.3f, 294f)
    path.lineTo(74f + perspectiveShiftX * 0.3f, 342f)
    path.lineTo(visibleLeft, 368f)
    path.close()
    drawPath(
        path,
        brush = Brush.horizontalGradient(
            listOf(IonCyan.copy(alpha = wingAlpha), Color(0xFF0A101E).copy(alpha = 0.65f)),
            startX = visibleLeft,
            endX = 80f,
        ),
    )

    path.reset()
    path.moveTo(visibleRight, 198f)
    path.lineTo(BoxingEngine.WORLD_W - 74f + perspectiveShiftX * 0.3f, 294f)
    path.lineTo(BoxingEngine.WORLD_W - 74f + perspectiveShiftX * 0.3f, 342f)
    path.lineTo(visibleRight, 368f)
    path.close()
    drawPath(
        path,
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF0A101E).copy(alpha = 0.65f), SignalCrimson.copy(alpha = wingAlpha)),
            startX = BoxingEngine.WORLD_W - 80f,
            endX = visibleRight,
        ),
    )

    // Side glowing perspective LED ribbons framing depth walls
    drawLine(
        color = IonCyan.copy(alpha = 0.45f),
        start = Offset(visibleLeft, 206f),
        end = Offset(74f + perspectiveShiftX * 0.3f, 294f),
        strokeWidth = 2.6f,
    )
    drawLine(
        color = SignalCrimson.copy(alpha = 0.45f),
        start = Offset(visibleRight, 206f),
        end = Offset(BoxingEngine.WORLD_W - 74f + perspectiveShiftX * 0.3f, 294f),
        strokeWidth = 2.6f,
    )

    // Soft 3D atmospheric depth horizon glow behind the ring ropes
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                if (engine.opponent.beastMode) SignalCrimson.copy(alpha = 0.24f) else IonCyan.copy(alpha = 0.16f),
                Color.Transparent,
            ),
            center = Offset(vanishX, 346f),
            radius = 230f,
        ),
        topLeft = Offset(vanishX - 230f, 232f),
        size = Size(460f, 228f),
    )
}

internal fun DrawScope.drawRingApronDepthSides3D(
    backLeft: Float,
    backRight: Float,
    backY: Float,
    frontLeft: Float,
    frontRight: Float,
    frontY: Float,
    apronBottomY: Float,
    path: Path,
) {
    // Left beveled 3D side skirt descending under the canvas
    path.reset()
    path.moveTo(backLeft, backY)
    path.lineTo(frontLeft, frontY)
    path.lineTo(frontLeft + 6f, apronBottomY)
    path.lineTo(backLeft + 2f, backY + 54f)
    path.close()
    drawPath(
        path,
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0A2A3B), Color(0xFF060912)),
            startY = backY,
            endY = apronBottomY,
        ),
    )
    drawLine(color = IonCyan.copy(alpha = 0.55f), start = Offset(backLeft, backY), end = Offset(frontLeft, frontY), strokeWidth = 2.6f)

    // Right beveled 3D side skirt descending under the canvas
    path.reset()
    path.moveTo(backRight, backY)
    path.lineTo(frontRight, frontY)
    path.lineTo(frontRight - 6f, apronBottomY)
    path.lineTo(backRight - 2f, backY + 54f)
    path.close()
    drawPath(
        path,
        brush = Brush.verticalGradient(
            listOf(Color(0xFF3A0E1B), Color(0xFF060912)),
            startY = backY,
            endY = apronBottomY,
        ),
    )
    drawLine(color = SignalCrimson.copy(alpha = 0.55f), start = Offset(backRight, backY), end = Offset(frontRight, frontY), strokeWidth = 2.6f)
}

internal fun DrawScope.drawFloorSpecularReflection3D(
    cx: Float,
    floorY: Float,
    width: Float,
    jumpY: Float,
    accentColor: Color,
    intensity: Float,
) {
    val altitudeFactor = (1f - jumpY / 135f).coerceIn(0.20f, 1f)
    val a = (0.24f * intensity * altitudeFactor).coerceIn(0f, 0.34f)
    val refH = (46f + 16f * altitudeFactor)
    // Vertical glossy canvas reflection smear directly beneath each fighter
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(accentColor.copy(alpha = a), accentColor.copy(alpha = a * 0.25f), Color.Transparent),
            startY = floorY + 2f,
            endY = floorY + refH,
        ),
        topLeft = Offset(cx - width * 0.72f, floorY + 2f),
        size = Size(width * 1.44f, refH),
    )
    // Subtle elongated specular torso silhouette reflection on the polished mat
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(TextPrimary.copy(alpha = a * 0.42f), Color.Transparent),
            center = Offset(cx, floorY + 12f),
            radius = width * 0.48f,
        ),
        topLeft = Offset(cx - width * 0.48f, floorY + 3f),
        size = Size(width * 0.96f, 22f),
    )
}

internal fun DrawScope.drawBokehDepthLights1080p(
    globalTime: Float,
    visibleLeft: Float,
    visibleRight: Float,
    quality: GraphicsQuality,
) {
    if (quality != GraphicsQuality.HIGH && quality != GraphicsQuality.ULTRA) return
    val spanW = (visibleRight - visibleLeft).coerceAtLeast(BoxingEngine.WORLD_W)
    val count = if (quality == GraphicsQuality.ULTRA) 12 else 7
    for (i in 0 until count) {
        val frac = (i + 0.5f) / count
        val bx = visibleLeft + frac * spanW + sin(globalTime * 0.35f + i * 1.7f) * 10f
        val by = 185f + (i % 3) * 38f + cos(globalTime * 0.45f + i * 1.3f) * 8f
        val radius = if (quality == GraphicsQuality.ULTRA) 24f + (i % 3) * 10f else 18f + (i % 2) * 8f
        val color = when (i % 3) {
            0 -> IonCyan
            1 -> SignalCrimson
            else -> VoltAmber
        }
        val pulse = 0.045f + 0.025f * sin(globalTime * 1.4f + i * 2.3f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = pulse), Color.Transparent),
                center = Offset(bx, by),
                radius = radius,
            ),
            radius = radius,
            center = Offset(bx, by),
        )
    }
}

internal fun DrawScope.drawForegroundTurnbucklePosts3D(
    perspectiveShiftX: Float,
) {
    val shift = perspectiveShiftX * 1.45f
    // Subtle angled outer corner poles giving genuine foreground parallax depth
    drawLine(
        color = Color(0xFF0A101D).copy(alpha = 0.85f),
        start = Offset(-36f + shift, 315f),
        end = Offset(-46f + shift, 565f),
        strokeWidth = 10f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = IonCyan.copy(alpha = 0.32f),
        start = Offset(-31f + shift, 315f),
        end = Offset(-41f + shift, 565f),
        strokeWidth = 1.8f,
    )
    drawLine(
        color = Color(0xFF0A101D).copy(alpha = 0.85f),
        start = Offset(BoxingEngine.WORLD_W + 36f + shift, 315f),
        end = Offset(BoxingEngine.WORLD_W + 46f + shift, 565f),
        strokeWidth = 10f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = SignalCrimson.copy(alpha = 0.32f),
        start = Offset(BoxingEngine.WORLD_W + 31f + shift, 315f),
        end = Offset(BoxingEngine.WORLD_W + 41f + shift, 565f),
        strokeWidth = 1.8f,
    )
}
