package com.example.ui.components

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.game.BoxerGhost
import com.example.game.BoxerPose
import com.example.game.BoxerRuntime
import com.example.game.BoxingEngine
import com.example.game.FighterTier
import com.example.game.GraphicsQuality
import com.example.game.GraphicsSettings
import com.example.ui.theme.IonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PulseEmerald
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoltAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BoxingRingCanvas(
    engine: BoxingEngine,
    frameTickProvider: () -> Long,
    modifier: Modifier = Modifier,
    graphicsSettings: GraphicsSettings = GraphicsSettings(),
) {
    val context = LocalContext.current
    val sampleSize = graphicsSettings.quality.bitmapSampleSize
    val actorHeadBitmap: ImageBitmap? = remember(context, sampleSize) {
        runCatching {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = if (sampleSize == 1) android.graphics.Bitmap.Config.ARGB_8888 else android.graphics.Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.img_actor_head_1798098599260,
                opts,
            )?.asImageBitmap()
        }.getOrNull()
    }
    val popupPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isSubpixelText = true
            isFilterBitmap = true
            setShadowLayer(12f, 0f, 3f, 0xF0000000.toInt())
        }
    }
    val matTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isSubpixelText = true
        }
    }
    // Pre-computed atmospheric dust motes scaled for 1080p Full HD depth bokeh
    val dustCount = graphicsSettings.quality.dustMoteCount
    val dustSeeds = remember(dustCount) {
        List(dustCount) { i ->
            FloatArray(3).apply {
                this[0] = (i * 23.7f) % BoxingEngine.WORLD_W
                this[1] = 75f + (i * 39.3f) % 340f
                this[2] = 0.6f + (i % 5) * 0.25f
            }
        }
    }
    val backdropBrush = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF04060C),
            0.38f to Color(0xFF0D1426),
            0.68f to Color(0xFF090C16),
            1.0f to ObsidianVoid,
        )
    }
    val matBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1F283E), Color(0xFF141B2D), Color(0xFF0E1322)),
            startY = 408f,
            endY = 516f,
        )
    }
    val apronBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF240D17), Color(0xFF090B12)),
            startY = 516f,
            endY = 562f,
        )
    }
    val postBrush = remember {
        Brush.horizontalGradient(listOf(Color(0xFF1A2233), Color(0xFF3A4966), Color(0xFF1A2233)))
    }
    val scratchRopePath = remember { Path() }
    val scratchBeamPath = remember { Path() }
    val scratchPath = remember { Path() }
    val staticMatPath = remember {
        Path().apply {
            moveTo(18f, 408f)
            lineTo(402f, 408f)
            lineTo(456f, 516f)
            lineTo(-36f, 516f)
            close()
        }
    }
    val staticTrimPath = remember {
        Path().apply {
            moveTo(38f, 420f)
            lineTo(382f, 420f)
            lineTo(430f, 506f)
            lineTo(-10f, 506f)
            close()
        }
    }
    val staticApronPath = remember {
        Path().apply {
            moveTo(-36f, 516f)
            lineTo(456f, 516f)
            lineTo(450f, 568f)
            lineTo(-30f, 568f)
            close()
        }
    }

    val is3D = graphicsSettings.is3DEnabled
    val isUltra = graphicsSettings.quality == GraphicsQuality.ULTRA
    val hdFilterQuality = when (graphicsSettings.quality) {
        GraphicsQuality.LOW -> FilterQuality.Low
        GraphicsQuality.BALANCED -> FilterQuality.Medium
        GraphicsQuality.HIGH, GraphicsQuality.ULTRA -> FilterQuality.High
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                // Read frameTick inside GPU layer so 3D camera updates smoothly with zero Compose recompositions
                if (frameTickProvider() < 0L) return@graphicsLayer
                if (is3D) {
                    val cam = computeArenaCamera3D(
                        engine = engine,
                        is3DEnabled = true,
                        enableShake = graphicsSettings.effectiveShakeAndFlash,
                    )
                    cameraDistance = 18f * density
                    rotationX = cam.tiltXDeg
                    rotationY = cam.yawYDeg
                    scaleX = cam.zoom
                    scaleY = cam.zoom
                    translationX = cam.panX
                    translationY = cam.panY
                } else {
                    rotationX = 0f
                    rotationY = 0f
                    scaleX = 1f
                    scaleY = 1f
                    translationX = 0f
                    translationY = 0f
                }
            }
    ) {
        val readTick = frameTickProvider()
        if (readTick < 0L) return@Canvas

        val w = size.width
        val h = size.height

        drawRect(brush = backdropBrush)

        val sx = w / BoxingEngine.WORLD_W
        val sy = h / BoxingEngine.WORLD_H
        val unit = minOf(sx, sy * 1.02f)
        val offsetX = (w - BoxingEngine.WORLD_W * unit) * 0.5f
        val offsetY = (h - BoxingEngine.WORLD_H * unit) * 0.34f

        val cam = computeArenaCamera3D(
            engine = engine,
            is3DEnabled = is3D,
            enableShake = graphicsSettings.effectiveShakeAndFlash,
        )

        val shakeX = if (graphicsSettings.effectiveShakeAndFlash && engine.shakeMagnitude > 0.2f) {
            sin(engine.globalTime * 87f) * engine.shakeMagnitude
        } else 0f
        val shakeY = if (graphicsSettings.effectiveShakeAndFlash && engine.shakeMagnitude > 0.2f) {
            cos(engine.globalTime * 73f) * engine.shakeMagnitude
        } else 0f

        val visibleLeft = (-offsetX) / unit - 52f
        val visibleRight = (w - offsetX) / unit + 52f
        val visibleTop = (-offsetY) / unit - 52f
        val visibleBottom = (h - offsetY) / unit + 52f

        drawContext.canvas.save()
        drawContext.canvas.translate(offsetX + shakeX, offsetY + shakeY)
        drawContext.canvas.scale(unit, unit)

        if (is3D) {
            drawArenaDepthGeometry3D(
                engine = engine,
                visibleLeft = visibleLeft,
                visibleRight = visibleRight,
                visibleTop = visibleTop,
                perspectiveShiftX = cam.perspectiveShiftX,
                isUltra = isUltra,
                path = scratchPath,
            )
        }

        drawBokehDepthLights1080p(
            globalTime = engine.globalTime,
            visibleLeft = visibleLeft,
            visibleRight = visibleRight,
            quality = graphicsSettings.quality,
        )

        drawArenaCrowdAndSpotlights(
            engine = engine,
            dustSeeds = dustSeeds,
            beamPath = scratchBeamPath,
            visibleLeft = visibleLeft,
            visibleRight = visibleRight,
            visibleTop = visibleTop,
            graphicsSettings = graphicsSettings,
        )
        drawBoxingRingPlatform(
            engine = engine,
            matTextPaint = matTextPaint,
            matBrush = matBrush,
            apronBrush = apronBrush,
            postBrush = postBrush,
            ropePath = scratchRopePath,
            matPath = staticMatPath,
            trimPath = staticTrimPath,
            apronPath = staticApronPath,
            visibleLeft = visibleLeft,
            visibleRight = visibleRight,
            visibleBottom = visibleBottom,
            is3D = is3D,
            scratchPath = scratchPath,
        )

        // Overhead championship spotlight beam over the winner after KO/timeout
        if (engine.finished && graphicsSettings.spotlightsAndGlow) {
            val winnerX = if (engine.player.pose == BoxerPose.VICTORY) engine.player.x else engine.opponent.x
            val beamColor = if (engine.player.pose == BoxerPose.VICTORY) VoltAmber else SignalCrimson
            scratchBeamPath.reset()
            scratchBeamPath.moveTo(winnerX - 18f, visibleTop)
            scratchBeamPath.lineTo(winnerX + 18f, visibleTop)
            scratchBeamPath.lineTo(winnerX + 98f, BoxingEngine.FLOOR_Y + 24f)
            scratchBeamPath.lineTo(winnerX - 98f, BoxingEngine.FLOOR_Y + 24f)
            scratchBeamPath.close()
            drawPath(
                scratchBeamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(beamColor.copy(alpha = 0.28f), beamColor.copy(alpha = 0.08f), Color.Transparent),
                    startY = visibleTop,
                    endY = BoxingEngine.FLOOR_Y + 24f,
                ),
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(beamColor.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(winnerX, BoxingEngine.FLOOR_Y + 6f),
                    radius = 86f,
                ),
                topLeft = Offset(winnerX - 86f, BoxingEngine.FLOOR_Y - 18f),
                size = Size(172f, 48f),
            )
        }

        // 3D glossy canvas reflections directly under both fighters (1080p / 3D Mode)
        if (is3D && graphicsSettings.floorReflections3D) {
            val reflectionBoost = if (isUltra) 1.25f else 1.0f
            drawFloorSpecularReflection3D(
                cx = engine.opponent.x,
                floorY = BoxingEngine.FLOOR_Y,
                width = 44f + engine.currentStage.stageNumber * 0.08f,
                jumpY = engine.opponent.jumpY,
                accentColor = Color(engine.currentStage.tier.primaryColorArgb),
                intensity = reflectionBoost,
            )
            drawFloorSpecularReflection3D(
                cx = engine.player.x,
                floorY = BoxingEngine.FLOOR_Y,
                width = 40f,
                jumpY = engine.player.jumpY,
                accentColor = Color(engine.equippedSkill.accentColorArgb),
                intensity = reflectionBoost,
            )
        }

        // Floor contact shadows (scale realistically with airborne height)
        val playerShadowScale = (1f - (engine.player.jumpY / 110f)).coerceIn(0.45f, 1f)
        drawFighterShadow(engine.player.x, BoxingEngine.FLOOR_Y + 6f, 38f * playerShadowScale)
        val oppShadowScale = (1f - (engine.opponent.jumpY / 110f)).coerceIn(0.48f, 1f)
        drawFighterShadow(engine.opponent.x, BoxingEngine.FLOOR_Y + 6f, (41f + engine.currentStage.stageNumber * 0.08f) * oppShadowScale)

        // Opponent boxer
        val oppPrimary = Color(engine.currentStage.tier.primaryColorArgb)
        val oppAccent = Color(engine.currentStage.tier.accentColorArgb)
        val oppTrunks = Color(engine.currentStage.tier.trunkColorArgb)
        val oppScale = when (engine.currentStage.tier) {
            FighterTier.KING_KONG -> 1.28f
            else -> 1.04f + (engine.currentStage.stageNumber / 100f) * 0.14f
        }

        val oppSkinTone = when (engine.currentStage.tier) {
            FighterTier.ROOKIE -> Color(0xFFB58268)
            FighterTier.CONTENDER -> Color(0xFF9C6044)
            FighterTier.IRON_JAW -> Color(0xFFCC8C52)
            FighterTier.APEX_TITAN -> Color(0xFF4A4046)
            FighterTier.CYBER_CHAMP -> Color(0xFFD19645)
            FighterTier.KING_KONG -> Color(0xFF332A36)
        }
        val oppSkinLite = when (engine.currentStage.tier) {
            FighterTier.ROOKIE -> Color(0xFFD6A488)
            FighterTier.CONTENDER -> Color(0xFFBD8062)
            FighterTier.IRON_JAW -> Color(0xFFE6AC72)
            FighterTier.APEX_TITAN -> Color(0xFF6B5E66)
            FighterTier.CYBER_CHAMP -> Color(0xFFE8B465)
            FighterTier.KING_KONG -> Color(0xFF524457)
        }
        drawBoxer(
            boxer = engine.opponent,
            baseY = BoxingEngine.FLOOR_Y,
            scaleFactor = oppScale,
            skinColor = oppSkinTone,
            skinHighlight = oppSkinLite,
            gloveColor = oppPrimary,
            trimColor = oppAccent,
            trunkColor = oppTrunks,
            isOpponent = true,
            tier = engine.currentStage.tier,
            actorBitmap = null,
            stageNumber = engine.currentStage.stageNumber,
            globalTime = engine.globalTime,
            skillAccent = oppPrimary,
            showCrown = false,
            scratchPath = scratchPath,
            filterQuality = hdFilterQuality,
        )

        // Floating 3-consecutive-hit KO pip meter above opponent
        if (!engine.finished && !engine.isIntroActive) {
            drawThreeHitKoPips(
                cx = engine.opponent.x,
                y = BoxingEngine.FLOOR_Y - 212f * oppScale,
                hits = engine.consecutiveHits,
                timerFrac = if (engine.consecutiveHits > 0) (engine.consecutiveTimer / BoxingEngine.CONSECUTIVE_WINDOW_SEC) else 0f,
                isStunned = engine.opponent.pose == BoxerPose.STUNNED,
                globalTime = engine.globalTime,
            )
        }

        // Motion-blur ghost afterimages behind the player during slips & aerial finishers
        if (graphicsSettings.particlesAndSparks) {
            for (ghost in engine.ghosts) {
                drawGhostSilhouette(ghost, BoxingEngine.FLOOR_Y, scratchPath)
            }
        }

        // Player boxer (Actor Face + equipped skill accent aura + King of Boxing crown!)
        val playerAccent = Color(engine.equippedSkill.accentColorArgb)
        drawBoxer(
            boxer = engine.player,
            baseY = BoxingEngine.FLOOR_Y,
            scaleFactor = 1.02f,
            skinColor = Color(0xFFD99E76),
            skinHighlight = Color(0xFFF0BE97),
            gloveColor = playerAccent,
            trimColor = TextPrimary,
            trunkColor = Color(0xFF0A2A3B),
            isOpponent = false,
            tier = FighterTier.ROOKIE,
            actorBitmap = actorHeadBitmap,
            stageNumber = 0,
            globalTime = engine.globalTime,
            skillAccent = playerAccent,
            showCrown = engine.isKingOfBoxing,
            scratchPath = scratchPath,
            filterQuality = hdFilterQuality,
        )

        drawFrontApronTrim(engine)
        if (is3D) {
            drawForegroundTurnbucklePosts3D(perspectiveShiftX = cam.perspectiveShiftX)
        }

        // Giant snapping Beast Bite jaws animation when opponent bites!
        if (engine.opponent.biteJawsTimer > 0f) {
            val prog = (engine.opponent.biteJawsTimer / 0.46f).coerceIn(0f, 1f)
            val biteX = (engine.player.x + engine.opponent.x) * 0.5f - 8f
            drawBeastBiteJaws(cx = biteX, cy = BoxingEngine.FLOOR_Y - 126f, progress = prog, path = scratchPath)
        }

        // Shockwave rings
        if (graphicsSettings.particlesAndSparks) {
            for (wave in engine.shockwaves) {
                val alpha = (wave.life / wave.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(wave.colorArgb).copy(alpha = alpha * 0.88f),
                    radius = wave.radius,
                    center = Offset(wave.x, wave.y),
                    style = Stroke(width = wave.strokeWidth * (0.35f + 0.65f * alpha)),
                )
            }

            // Sparks, sweat droplets, dust & spinning confetti rectangles
            for (pt in engine.particles) {
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                val c = Color(pt.colorArgb).copy(alpha = alpha)
                if (pt.isConfetti) {
                    rotate(degrees = pt.rotation, pivot = Offset(pt.x, pt.y)) {
                        drawRect(
                            color = c,
                            topLeft = Offset(pt.x - pt.size * 0.6f, pt.y - pt.size * 0.35f),
                            size = Size(pt.size * 1.2f, pt.size * 0.7f),
                        )
                    }
                } else {
                    drawCircle(
                        color = c,
                        radius = pt.size * (0.45f + 0.55f * alpha),
                        center = Offset(pt.x, pt.y),
                    )
                }
            }
        }

        // Kinetic floating combat popups
        for (pop in engine.popups) {
            val alpha = (pop.life / pop.maxLife).coerceIn(0f, 1f)
            val aInt = (alpha * 255).toInt().coerceIn(0, 255)
            val rgb = (pop.colorArgb and 0x00FFFFFFL).toInt()
            popupPaint.color = (aInt shl 24) or rgb
            popupPaint.textSize = 20f * pop.scale * (0.94f + (1f - alpha) * 0.22f)
            drawContext.canvas.nativeCanvas.drawText(pop.text, pop.x, pop.y, popupPaint)
        }

        drawContext.canvas.restore()

        // Screen impact flash
        if (graphicsSettings.effectiveShakeAndFlash && engine.flashAlpha > 0.01f) {
            drawRect(
                color = Color(engine.flashColorArgb).copy(alpha = engine.flashAlpha.coerceIn(0f, 0.52f)),
            )
        }

        // Cinematic peripheral edge vignette (pulses crimson on Beast Mode or player <30% HP!)
        val lowPlayerHp = engine.player.maxHp > 0 && engine.player.hp.toFloat() / engine.player.maxHp < 0.30f
        val dangerActive = !engine.finished && (engine.opponent.beastMode || lowPlayerHp)
        if (dangerActive) {
            val pulse = 0.14f + 0.10f * sin(engine.globalTime * 10f)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, SignalCrimson.copy(alpha = pulse)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.65f,
                )
            )
        } else {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.36f)),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = maxOf(w, h) * 0.72f,
                )
            )
        }

        // Kinetic finisher speed lines during big KO impact bursts
        if (graphicsSettings.effectiveShakeAndFlash && engine.spotlightFlash > 0.42f) {
            val lineAlpha = ((engine.spotlightFlash - 0.42f) * 0.6f).coerceIn(0f, 0.36f)
            val cx = w * 0.5f
            val cy = h * 0.44f
            for (s in 0 until 12) {
                val a = s * (PI.toFloat() / 6f) + 0.12f
                val inner = minOf(w, h) * 0.32f
                val outer = maxOf(w, h) * 0.72f
                drawLine(
                    color = VoltAmber.copy(alpha = lineAlpha),
                    start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
                    end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawArenaCrowdAndSpotlights(
    engine: BoxingEngine,
    dustSeeds: List<FloatArray>,
    beamPath: Path,
    visibleLeft: Float,
    visibleRight: Float,
    visibleTop: Float,
    graphicsSettings: GraphicsSettings,
) {
    val ultraBoost = if (graphicsSettings.quality == GraphicsQuality.ULTRA) 1.28f else 1f
    val boost = (1f + engine.spotlightFlash * 0.90f) * ultraBoost
    val sway = if (graphicsSettings.spotlightsAndGlow) sin(engine.globalTime * 0.9f) * 20f else 0f
    val cheer = graphicsSettings.animatedCrowd && (engine.finished || engine.consecutiveHits >= 2)
    val crowdTime = if (graphicsSettings.animatedCrowd) engine.globalTime else 0f
    val spanW = (visibleRight - visibleLeft).coerceAtLeast(BoxingEngine.WORLD_W)
    val trussY = visibleTop.coerceAtLeast(-20f) + 28f

    // Overhead steel stadium lighting truss gantry spanning FULL screen width
    drawRect(color = Color(0xFF0B0F18), topLeft = Offset(visibleLeft, trussY), size = Size(spanW, 18f))
    drawLine(color = Color(0xFF28344E), start = Offset(visibleLeft, trussY), end = Offset(visibleRight, trussY), strokeWidth = 2f)
    drawLine(color = Color(0xFF1F2A42), start = Offset(visibleLeft, trussY + 18f), end = Offset(visibleRight, trussY + 18f), strokeWidth = 2f)
    // Truss X-bracing
    var tx = visibleLeft
    while (tx < visibleRight) {
        drawLine(color = Color(0xFF1B2438), start = Offset(tx, trussY), end = Offset(tx + 24f, trussY + 18f), strokeWidth = 1.6f)
        drawLine(color = Color(0xFF1B2438), start = Offset(tx + 24f, trussY), end = Offset(tx, trussY + 18f), strokeWidth = 1.6f)
        tx += 28f
    }

    // Stadium floodlight lamps across entire ceiling rig
    val lampCount = 7
    for (i in 0 until lampCount) {
        val lx = visibleLeft + (i + 0.5f) * (spanW / lampCount)
        val lampColor = when {
            i == lampCount / 2 -> VoltAmber
            i % 2 == 0 -> IonCyan
            else -> SignalCrimson
        }
        if (graphicsSettings.spotlightsAndGlow) {
            drawCircle(color = lampColor.copy(alpha = (0.28f * boost).coerceAtMost(0.68f)), radius = 18f * ultraBoost, center = Offset(lx, trussY + 20f))
        }
        drawCircle(color = TextPrimary.copy(alpha = (0.85f * boost).coerceAtMost(1f)), radius = 5.5f, center = Offset(lx, trussY + 20f))
    }

    if (graphicsSettings.spotlightsAndGlow) {
        // Wide cinematic volumetric spotlight cones (reusing cached Path!)
        val beamYStart = trussY + 18f
        beamPath.reset()
        beamPath.moveTo(46f, beamYStart)
        beamPath.lineTo(138f, beamYStart)
        beamPath.lineTo(260f + sway, BoxingEngine.FLOOR_Y + 34f)
        beamPath.lineTo(-40f + sway * 0.4f, BoxingEngine.FLOOR_Y + 34f)
        beamPath.close()
        drawPath(
            beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    IonCyan.copy(alpha = (0.18f * boost).coerceAtMost(0.42f)),
                    IonCyan.copy(alpha = 0.015f),
                ),
                startY = beamYStart,
                endY = BoxingEngine.FLOOR_Y,
            ),
        )

        beamPath.reset()
        beamPath.moveTo(282f, beamYStart)
        beamPath.lineTo(374f, beamYStart)
        beamPath.lineTo(460f - sway * 0.4f, BoxingEngine.FLOOR_Y + 34f)
        beamPath.lineTo(160f - sway, BoxingEngine.FLOOR_Y + 34f)
        beamPath.close()
        drawPath(
            beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    SignalCrimson.copy(alpha = (0.18f * boost).coerceAtMost(0.42f)),
                    SignalCrimson.copy(alpha = 0.015f),
                ),
                startY = beamYStart,
                endY = BoxingEngine.FLOOR_Y,
            ),
        )

        // Warm center ring hero spotlight cone illuminating fighters sharply
        beamPath.reset()
        beamPath.moveTo(BoxingEngine.WORLD_W * 0.5f - 36f, beamYStart)
        beamPath.lineTo(BoxingEngine.WORLD_W * 0.5f + 36f, beamYStart)
        beamPath.lineTo(BoxingEngine.WORLD_W * 0.5f + 165f, BoxingEngine.FLOOR_Y + 28f)
        beamPath.lineTo(BoxingEngine.WORLD_W * 0.5f - 165f, BoxingEngine.FLOOR_Y + 28f)
        beamPath.close()
        drawPath(
            beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    TextPrimary.copy(alpha = (0.10f * boost).coerceAtMost(0.28f)),
                    VoltAmber.copy(alpha = 0.01f),
                ),
                startY = beamYStart,
                endY = BoxingEngine.FLOOR_Y,
            ),
        )
    }

    // Distant glowing arena upper-tier LED perimeter ribbon spanning FULL width
    drawRect(color = Color(0xFF0A0E17), topLeft = Offset(visibleLeft, 294f), size = Size(spanW, 18f))
    drawLine(color = SignalCrimson.copy(alpha = 0.52f), start = Offset(visibleLeft, 298f), end = Offset(visibleRight, 298f), strokeWidth = 2.5f)
    drawLine(color = IonCyan.copy(alpha = 0.42f), start = Offset(visibleLeft, 308f), end = Offset(visibleRight, 308f), strokeWidth = 2f)

    // Deep atmospheric crowd haze behind stands
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, Color(0xFF0D1426).copy(alpha = 0.65f), Color(0xFF090C14)),
            startY = 260f,
            endY = 415f,
        ),
        topLeft = Offset(visibleLeft, 260f),
        size = Size(spanW, 155f),
    )

    // Tier 1 (upper far crowd) spanning edge-to-edge
    var cx = visibleLeft + 8f
    var idx = 0
    while (cx < visibleRight) {
        val bob = if (graphicsSettings.animatedCrowd) {
            sin(crowdTime * (if (cheer) 10f else 1.8f) + idx * 0.8f) * (if (cheer) 4.5f else 1.4f)
        } else 0f
        drawCircle(color = Color(0xFF0C101C), radius = 8.5f, center = Offset(cx, 322f + (idx % 2) * 7f + bob))
        cx += 15f
        idx++
    }

    // Tier 2 (mid stands crowd) spanning edge-to-edge
    cx = visibleLeft + 4f
    idx = 0
    while (cx < visibleRight) {
        val bob = if (graphicsSettings.animatedCrowd) {
            sin(crowdTime * (if (cheer) 11.5f else 2.2f) + idx * 1.0f) * (if (cheer) 5.5f else 2.0f)
        } else 0f
        val by = 338f + (idx % 2) * 8f + bob
        drawCircle(color = Color(0xFF101624), radius = 10.5f, center = Offset(cx, by))
        drawOval(color = Color(0xFF0D121E), topLeft = Offset(cx - 11f, by + 5f), size = Size(22f, 18f))
        cx += 18f
        idx++
    }

    // Tier 3 (front ringside crowd with cheering hands, warm phone lights & camera shutter flashes!)
    cx = visibleLeft + 6f
    idx = 0
    while (cx < visibleRight) {
        val bob = if (graphicsSettings.animatedCrowd) {
            val bobSpeed = if (cheer) 13f else 2.5f
            val bobAmp = if (cheer) 6.5f else 2.6f
            sin(crowdTime * bobSpeed + idx * 1.15f) * bobAmp
        } else 0f
        val by = 356f + (idx % 3) * 9f + bob
        drawCircle(color = Color(0xFF151D2D), radius = 12.2f, center = Offset(cx, by))
        drawOval(color = Color(0xFF111826), topLeft = Offset(cx - 13.5f, by + 6f), size = Size(27f, 22f))
        if (cheer && idx % 2 == 0) {
            drawLine(
                color = Color(0xFF1B2438),
                start = Offset(cx - 8f, by + 6f),
                end = Offset(cx - 14f, by - 16f + sin(crowdTime * 14f + idx) * 4f),
                strokeWidth = 3.6f,
                cap = StrokeCap.Round,
            )
        }
        if (graphicsSettings.animatedCrowd) {
            val flashPhase = sin(crowdTime * (3.1f + (idx % 5) * 0.7f) + idx * 3.7f)
            if (flashPhase > 0.92f) {
                drawCircle(
                    color = TextPrimary.copy(alpha = (flashPhase - 0.92f) * 10f),
                    radius = 6f,
                    center = Offset(cx, by - 26f - (idx % 4) * 20f),
                )
            } else if (idx % 3 == 0) {
                val flicker = 0.24f + 0.22f * sin(crowdTime * 3.8f + idx * 2.1f)
                drawCircle(
                    color = if (idx % 2 == 0) VoltAmber.copy(alpha = flicker) else TextPrimary.copy(alpha = flicker * 0.65f),
                    radius = 2.2f,
                    center = Offset(cx, by - 40f - (idx % 4) * 18f),
                )
            }
        }
        cx += 20f
        idx++
    }

    // Subtle floating dust motes catching spotlight beams
    if (graphicsSettings.spotlightsAndGlow) {
        for (mote in dustSeeds) {
            val mx = (mote[0] + sin(engine.globalTime * mote[2] + mote[1]) * 18f)
            val my = mote[1] + cos(engine.globalTime * 0.6f * mote[2]) * 10f
            drawCircle(
                color = TextPrimary.copy(alpha = 0.16f + 0.08f * sin(engine.globalTime * 2f + mote[0])),
                radius = 1.6f * mote[2],
                center = Offset(mx, my),
            )
        }
    }
}

private fun DrawScope.drawBoxingRingPlatform(
    engine: BoxingEngine,
    matTextPaint: Paint,
    matBrush: Brush,
    apronBrush: Brush,
    postBrush: Brush,
    ropePath: Path,
    matPath: Path,
    trimPath: Path,
    apronPath: Path,
    visibleLeft: Float,
    visibleRight: Float,
    visibleBottom: Float,
    is3D: Boolean,
    scratchPath: Path,
) {
    val backLeft = 18f
    val backRight = 402f
    val backY = 408f
    val frontLeft = -36f
    val frontRight = 456f
    val frontY = 516f
    val apronBottomY = 568f
    val spanW = (visibleRight - visibleLeft).coerceAtLeast(BoxingEngine.WORLD_W)

    // Full-width dark ringside arena floor below the platform
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0A0D16), Color(0xFF05070C)),
            startY = frontY,
            endY = visibleBottom.coerceAtLeast(apronBottomY + 80f),
        ),
        topLeft = Offset(visibleLeft, backY + 34f),
        size = Size(spanW, (visibleBottom - backY).coerceAtLeast(240f)),
    )

    val vib = sin(engine.globalTime * 54f) * engine.ropeVibration * 7.5f

    // Realistic Steel Corner Turnbuckle Posts with metallic cap & bolt plates
    drawRect(brush = postBrush, topLeft = Offset(backLeft - 10f, backY - 128f), size = Size(18f, 134f))
    drawRoundRect(color = Color(0xFF4A5B7C), topLeft = Offset(backLeft - 12f, backY - 134f), size = Size(22f, 9f), cornerRadius = CornerRadius(3f, 3f))
    drawRect(brush = postBrush, topLeft = Offset(backRight - 8f, backY - 128f), size = Size(18f, 134f))
    drawRoundRect(color = Color(0xFF4A5B7C), topLeft = Offset(backRight - 10f, backY - 134f), size = Size(22f, 9f), cornerRadius = CornerRadius(3f, 3f))

    // Braided 3-color ring ropes with specular highlight & damped harmonic flex
    val ropeHeights = floatArrayOf(backY - 104f, backY - 69f, backY - 34f)
    val ropeColors = listOf(SignalCrimson, TextPrimary.copy(alpha = 0.88f), IonCyan)

    ropeHeights.forEachIndexed { idx, ry ->
        val wave = vib * if (idx == 1) -0.85f else 1f
        ropePath.reset()
        ropePath.moveTo(backLeft, ry)
        ropePath.quadraticTo(BoxingEngine.WORLD_W * 0.5f, ry + wave, backRight, ry)
        // Shadow under rope
        drawPath(ropePath, color = Color.Black.copy(alpha = 0.45f), style = Stroke(width = 9.5f, cap = StrokeCap.Round))
        drawPath(ropePath, color = ropeColors[idx].copy(alpha = 0.25f), style = Stroke(width = 8f, cap = StrokeCap.Round))
        drawPath(ropePath, color = ropeColors[idx], style = Stroke(width = 5f, cap = StrokeCap.Round))
        // Crisp top specular sheen on braided tape
        drawPath(ropePath, color = Color.White.copy(alpha = 0.30f), style = Stroke(width = 1.4f, cap = StrokeCap.Round))

        // Side perspective ropes reaching wide off the edges
        drawLine(color = ropeColors[idx].copy(alpha = 0.82f), start = Offset(backLeft, ry), end = Offset(frontLeft + 8f, ry + 58f), strokeWidth = 4.2f)
        drawLine(color = ropeColors[idx].copy(alpha = 0.82f), start = Offset(backRight, ry), end = Offset(frontRight - 8f, ry + 58f), strokeWidth = 4.2f)

        // Padded leather turnbuckle cushions
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(IonCyan, Color(0xFF0A4A60)), startY = ry - 6f, endY = ry + 6f),
            topLeft = Offset(backLeft - 11f, ry - 6.5f),
            size = Size(18f, 13f),
            cornerRadius = CornerRadius(3.5f, 3.5f),
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SignalCrimson, Color(0xFF5A0A1B)), startY = ry - 6f, endY = ry + 6f),
            topLeft = Offset(backRight - 7f, ry - 6.5f),
            size = Size(18f, 13f),
            cornerRadius = CornerRadius(3.5f, 3.5f),
        )
    }

    // Wide 2.5D Boxing Ring Canvas Mat (cached Path & Brush)
    drawPath(matPath, brush = matBrush)

    // Realistic arena overhead spotlight reflection pool on canvas center
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(TextPrimary.copy(alpha = 0.14f), IonCyan.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(BoxingEngine.WORLD_W * 0.5f, 456f),
            radius = 152f,
        ),
        topLeft = Offset(BoxingEngine.WORLD_W * 0.5f - 152f, 412f),
        size = Size(304f, 88f),
    )

    // Woven canvas perspective grid (horizontal & vertical weave lines)
    for (g in 1..5) {
        val t = g / 6f
        val gy = backY + (frontY - backY) * t
        val gl = backLeft + (frontLeft - backLeft) * t
        val gr = backRight + (frontRight - backRight) * t
        drawLine(color = TextPrimary.copy(alpha = 0.045f), start = Offset(gl, gy), end = Offset(gr, gy), strokeWidth = 1f)
    }
    for (v in 1..7) {
        val t = v / 8f
        val bx = backLeft + (backRight - backLeft) * t
        val fx = frontLeft + (frontRight - frontLeft) * t
        drawLine(color = TextPrimary.copy(alpha = 0.032f), start = Offset(bx, backY), end = Offset(fx, frontY), strokeWidth = 1f)
    }

    // Inner championship canvas trim
    drawPath(trimPath, color = IonCyan.copy(alpha = 0.28f), style = Stroke(width = 2.2f))

    // Center Ring Championship Emblem
    val centerGlow = if (engine.isKingOfBoxing) Color(0xFFFFD700) else SignalCrimson
    drawOval(
        color = centerGlow.copy(alpha = 0.30f),
        topLeft = Offset(BoxingEngine.WORLD_W * 0.5f - 78f, 440f),
        size = Size(156f, 48f),
        style = Stroke(width = 3f),
    )
    matTextPaint.color = if (engine.isKingOfBoxing) 0x55FFD700 else 0x33FFFFFF
    matTextPaint.textSize = 26f
    drawContext.canvas.nativeCanvas.drawText(
        if (engine.isKingOfBoxing) "KING" else "100 KILL",
        BoxingEngine.WORLD_W * 0.5f,
        473f,
        matTextPaint,
    )

    // Raised Platform Apron / Skirt with 3D beveled depth sides, drop shadow & LED rim
    if (is3D) {
        drawRingApronDepthSides3D(
            backLeft = backLeft,
            backRight = backRight,
            backY = backY,
            frontLeft = frontLeft,
            frontRight = frontRight,
            frontY = frontY,
            apronBottomY = apronBottomY,
            path = scratchPath,
        )
    }
    drawPath(apronPath, brush = apronBrush)
    drawLine(color = SignalCrimson.copy(alpha = 0.92f), start = Offset(frontLeft, frontY), end = Offset(frontRight, frontY), strokeWidth = 4f)
    drawLine(color = IonCyan.copy(alpha = 0.45f), start = Offset(frontLeft + 6f, apronBottomY), end = Offset(frontRight - 6f, apronBottomY), strokeWidth = 2f)
    // Ambient platform floor occlusion shadow
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent), startY = apronBottomY, endY = apronBottomY + 28f),
        topLeft = Offset(frontLeft + 6f, apronBottomY),
        size = Size(frontRight - frontLeft - 12f, 28f),
    )
}

private fun DrawScope.drawFrontApronTrim(engine: BoxingEngine) {
    // Wide corner anchors framing the outer ring apron
    drawRect(color = Color(0xFF1A2233), topLeft = Offset(-44f, 492f), size = Size(18f, 76f))
    drawRect(color = Color(0xFF1A2233), topLeft = Offset(446f, 492f), size = Size(18f, 76f))
    if (engine.spotlightFlash > 0.05f) {
        drawCircle(
            color = VoltAmber.copy(alpha = engine.spotlightFlash * 0.16f),
            radius = 220f,
            center = Offset(BoxingEngine.WORLD_W * 0.5f, 380f),
        )
    }
}

private fun DrawScope.drawFighterShadow(cx: Float, cy: Float, width: Float) {
    // Wide soft ambient arena shadow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.50f), Color.Transparent),
            center = Offset(cx, cy),
            radius = width * 1.18f,
        ),
        topLeft = Offset(cx - width * 1.18f, cy - 11f),
        size = Size(width * 2.36f, 22f),
    )
    // Tight dark contact occlusion directly under boots
    drawOval(
        color = Color.Black.copy(alpha = 0.52f),
        topLeft = Offset(cx - width * 0.62f, cy - 4.5f),
        size = Size(width * 1.24f, 9f),
    )
}

private fun DrawScope.drawGhostSilhouette(ghost: BoxerGhost, baseY: Float, path: Path) {
    val alpha = (ghost.life / ghost.maxLife).coerceIn(0f, 1f) * 0.30f
    val c = Color(ghost.colorArgb).copy(alpha = alpha)
    val y = baseY - ghost.jumpY
    val s = ghost.scale
    // Contoured athletic motion-blur silhouette (head + tapered torso + legs)
    drawCircle(color = c, radius = 20f * s, center = Offset(ghost.x, y - 142f * s))
    path.reset()
    path.moveTo(ghost.x - 24f * s, y - 118f * s)
    path.lineTo(ghost.x + 24f * s, y - 118f * s)
    path.lineTo(ghost.x + 16f * s, y - 62f * s)
    path.lineTo(ghost.x - 16f * s, y - 62f * s)
    path.close()
    drawPath(path, color = c)
    drawLine(color = c, start = Offset(ghost.x - 10f * s, y - 62f * s), end = Offset(ghost.x - 18f * s, y - 10f * s), strokeWidth = 13f * s, cap = StrokeCap.Round)
    drawLine(color = c, start = Offset(ghost.x + 10f * s, y - 62f * s), end = Offset(ghost.x + 18f * s, y - 10f * s), strokeWidth = 13f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawThreeHitKoPips(
    cx: Float,
    y: Float,
    hits: Int,
    timerFrac: Float,
    isStunned: Boolean,
    globalTime: Float,
) {
    val gap = 22f
    val startX = cx - gap
    for (i in 0 until 3) {
        val px = startX + i * gap
        val filled = i < hits
        val nextFinisher = i == 2 && hits == 2
        val pulse = if (nextFinisher) 1.15f + 0.16f * sin(globalTime * 18f) else 1f
        val r = 7.6f * pulse
        val fillColor = when {
            filled && i == 2 -> VoltAmber
            filled -> SignalCrimson
            nextFinisher -> VoltAmber.copy(alpha = 0.38f)
            else -> Color(0xFF192235)
        }
        drawCircle(color = fillColor, radius = r, center = Offset(px, y))
        drawCircle(
            color = if (filled || nextFinisher) VoltAmber else Color(0xFF3E4E6E),
            radius = r,
            center = Offset(px, y),
            style = Stroke(width = 2f),
        )
    }

    if (hits > 0 && timerFrac > 0f) {
        val barW = 58f
        drawRoundRect(color = Color(0xFF192235), topLeft = Offset(cx - barW * 0.5f, y + 12f), size = Size(barW, 3.6f), cornerRadius = CornerRadius(2f, 2f))
        drawRoundRect(color = if (hits == 2) VoltAmber else SignalCrimson, topLeft = Offset(cx - barW * 0.5f, y + 12f), size = Size(barW * timerFrac.coerceIn(0f, 1f), 3.6f), cornerRadius = CornerRadius(2f, 2f))
    }

    if (isStunned) {
        val starY = y - 16f
        for (s in 0 until 3) {
            val a = globalTime * 6.5f + s * (2f * PI.toFloat() / 3f)
            drawCircle(color = VoltAmber, radius = 3.8f, center = Offset(cx + cos(a) * 19f, starY + sin(a) * 5.5f))
        }
    }
}

private fun DrawScope.drawBoxer(
    boxer: BoxerRuntime,
    baseY: Float,
    scaleFactor: Float,
    skinColor: Color,
    skinHighlight: Color,
    gloveColor: Color,
    trimColor: Color,
    trunkColor: Color,
    isOpponent: Boolean,
    tier: FighterTier,
    actorBitmap: ImageBitmap?,
    stageNumber: Int,
    globalTime: Float,
    skillAccent: Color,
    showCrown: Boolean,
    scratchPath: Path,
    filterQuality: FilterQuality = FilterQuality.High,
) {
    val dir = if (boxer.facingRight) 1f else -1f
    val introWalk = boxer.pose == BoxerPose.INTRO && kotlin.math.abs(boxer.x - if (isOpponent) 272f else 148f) > 8f
    val bob = when (boxer.pose) {
        BoxerPose.IDLE, BoxerPose.MOVE -> sin(boxer.bobPhase) * 3.8f
        BoxerPose.INTRO -> sin(boxer.bobPhase * 1.4f) * if (introWalk) 5.2f else 4.2f
        BoxerPose.VICTORY -> sin(globalTime * 7.8f) * 3.5f
        else -> 0f
    }
    val breathe = if (boxer.pose == BoxerPose.IDLE || boxer.pose == BoxerPose.VICTORY) sin(boxer.bobPhase * 0.7f) * 1.8f else 0f
    val flash = boxer.hitFlash > 0.2f

    val knockAngle = boxer.knockDownProgress * 86f * (if (isOpponent) 1f else -1f)
    val knockDropY = boxer.knockDownProgress * 18f

    val bodyShiftX = boxer.x + boxer.staggerOffset
    val bodyShiftY = baseY + knockDropY - boxer.jumpY

    rotate(degrees = knockAngle, pivot = Offset(bodyShiftX, baseY)) {
        scale(scaleX = boxer.squashX, scaleY = boxer.squashY, pivot = Offset(bodyShiftX, bodyShiftY)) {
            rotate(degrees = if (!isOpponent) boxer.spinAngle else 0f, pivot = Offset(bodyShiftX, bodyShiftY - 82f * scaleFactor)) {
                val introCrouch = if (boxer.pose == BoxerPose.INTRO && !introWalk && isOpponent &&
                    (tier == FighterTier.ROOKIE || tier == FighterTier.IRON_JAW || tier == FighterTier.CONTENDER)
                ) 12f * scaleFactor else 0f
                val hipY = bodyShiftY - 62f * scaleFactor + bob + boxer.crouchAmount * 0.55f + introCrouch * 0.5f
                val shoulderY = bodyShiftY - 120f * scaleFactor + bob + boxer.crouchAmount - breathe + introCrouch
                val lean = when (boxer.pose) {
                    BoxerPose.PUNCH_LEFT, BoxerPose.PUNCH_RIGHT, BoxerPose.HOOK, BoxerPose.ELBOW -> 14f * dir
                    BoxerPose.UPPERCUT, BoxerPose.PALM_THRUST -> 18f * dir
                    BoxerPose.HEADBUTT -> 32f * dir
                    BoxerPose.BEAST_BITE -> 40f * dir
                    BoxerPose.FLYING_KNEE -> 24f * dir
                    BoxerPose.KICK, BoxerPose.SPIN_KICK -> -12f * dir
                    BoxerPose.SLAM -> 26f * dir
                    BoxerPose.WINDUP -> if (isOpponent && tier == FighterTier.CONTENDER) 22f * dir else -16f * dir
                    BoxerPose.HIT -> -18f * dir
                    BoxerPose.SLIP -> -24f * dir
                    BoxerPose.BLOCK -> -5f * dir
                    BoxerPose.STUNNED -> sin(globalTime * 14f) * 6f
                    BoxerPose.VICTORY -> -6f * dir + sin(globalTime * 5.2f) * 4f
                    BoxerPose.INTRO -> when {
                        introWalk -> 10f * dir
                        isOpponent && tier == FighterTier.CONTENDER -> 20f * dir + sin(globalTime * 14f) * 5f
                        isOpponent && (tier == FighterTier.ROOKIE || tier == FighterTier.IRON_JAW) -> 16f * dir
                        isOpponent -> -8f * dir + sin(globalTime * 10f) * 4f
                        else -> sin(globalTime * 13f) * 7f
                    }
                    else -> 4f * dir
                }

                // Intense pulsing crimson Beast Mode rage aura or Victory Champion Aura!
                if (boxer.pose == BoxerPose.VICTORY) {
                    val vPulse = 0.24f + 0.14f * sin(globalTime * 10f)
                    val vColor = if (isOpponent) SignalCrimson else VoltAmber
                    drawCircle(color = vColor.copy(alpha = vPulse), radius = 84f * scaleFactor, center = Offset(bodyShiftX, shoulderY + 4f))
                    drawCircle(color = vColor.copy(alpha = vPulse * 1.1f), radius = 64f * scaleFactor + sin(globalTime * 12f) * 6f, center = Offset(bodyShiftX, shoulderY + 4f), style = Stroke(width = 3.4f))
                } else if (isOpponent && boxer.beastMode && boxer.pose != BoxerPose.KNOCKED_OUT) {
                    val beastPulse = 0.28f + 0.16f * sin(globalTime * 22f)
                    drawCircle(color = SignalCrimson.copy(alpha = beastPulse), radius = 78f * scaleFactor, center = Offset(bodyShiftX, shoulderY + 4f))
                    drawCircle(color = VoltAmber.copy(alpha = beastPulse * 0.6f), radius = 58f * scaleFactor, center = Offset(bodyShiftX, shoulderY + 4f), style = Stroke(width = 3.2f))
                } else if (isOpponent && stageNumber >= 40 && boxer.pose != BoxerPose.KNOCKED_OUT) {
                    val auraAlpha = 0.14f + 0.08f * sin(globalTime * 7f)
                    drawCircle(color = gloveColor.copy(alpha = auraAlpha), radius = 62f * scaleFactor, center = Offset(bodyShiftX, shoulderY + 12f))
                } else if (!isOpponent && showCrown) {
                    val goldAlpha = 0.12f + 0.06f * sin(globalTime * 5f)
                    drawCircle(color = Color(0xFFFFD700).copy(alpha = goldAlpha), radius = 56f * scaleFactor, center = Offset(bodyShiftX, shoulderY + 10f))
                }

                if (isOpponent && boxer.pose == BoxerPose.WINDUP) {
                    val pulse = 0.65f + 0.35f * sin(globalTime * 28f)
                    drawCircle(color = SignalCrimson.copy(alpha = 0.42f * pulse), radius = 48f * scaleFactor, center = Offset(bodyShiftX + 24f * scaleFactor, shoulderY - 6f))
                }

                val skin = if (flash) TextPrimary else skinColor
                val skinLite = if (flash) TextPrimary else skinHighlight
                val glove = if (flash) TextPrimary else gloveColor

                // Laced high-top boxing boots (drawn behind/under leg ends)
                val bootColor = if (isOpponent) gloveColor else Color(0xFF101B2D)
                val bootTrim = if (isOpponent) trimColor else skillAccent

                // Articulated Muscular Legs with thighs, knees & tapered calves
                val stride = when {
                    boxer.pose == BoxerPose.MOVE || introWalk -> sin(globalTime * 13f) * 14f
                    boxer.pose == BoxerPose.INTRO && isOpponent && tier == FighterTier.CONTENDER -> sin(globalTime * 18f) * 8f
                    boxer.pose == BoxerPose.VICTORY -> 6f * scaleFactor
                    else -> 0f
                }
                val backFoot = Offset(bodyShiftX - (18f + stride) * dir * scaleFactor, bodyShiftY - 8f)
                val backKnee = Offset((bodyShiftX - 10f * dir * scaleFactor + backFoot.x) * 0.5f + 4f * dir, (hipY + backFoot.y) * 0.5f)
                drawArticulatedLimb(Offset(bodyShiftX - 10f * dir * scaleFactor, hipY), backKnee, backFoot, skin.copy(alpha = 0.9f), skinLite.copy(alpha = 0.9f), 15.5f * scaleFactor, rimColor = if (isOpponent) SignalCrimson else IonCyan)

                val frontFoot: Offset
                val frontKnee: Offset
                when (boxer.pose) {
                    BoxerPose.KICK -> {
                        frontKnee = Offset(bodyShiftX + 38f * dir * scaleFactor, hipY - 14f * scaleFactor)
                        frontFoot = Offset(bodyShiftX + 86f * dir * scaleFactor, hipY - 26f * scaleFactor)
                        drawPunchTrail(Offset(bodyShiftX + 10f * dir * scaleFactor, hipY - 6f), frontFoot, skillAccent)
                    }
                    BoxerPose.SPIN_KICK -> {
                        frontKnee = Offset(bodyShiftX + 42f * dir * scaleFactor, hipY - 26f * scaleFactor)
                        frontFoot = Offset(bodyShiftX + 94f * dir * scaleFactor, hipY - 46f * scaleFactor)
                        drawArc(
                            color = skillAccent.copy(alpha = 0.65f),
                            startAngle = -140f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(bodyShiftX - 64f, hipY - 72f),
                            size = Size(138f, 92f),
                            style = Stroke(width = 8f, cap = StrokeCap.Round),
                        )
                    }
                    BoxerPose.FLYING_KNEE -> {
                        frontKnee = Offset(bodyShiftX + 54f * dir * scaleFactor, hipY - 36f * scaleFactor)
                        frontFoot = Offset(bodyShiftX + 26f * dir * scaleFactor, hipY - 2f * scaleFactor)
                        drawPunchTrail(Offset(bodyShiftX - 6f * dir * scaleFactor, hipY + 10f), frontKnee, skillAccent)
                    }
                    else -> {
                        frontFoot = Offset(bodyShiftX + (18f + stride) * dir * scaleFactor, bodyShiftY - 8f)
                        frontKnee = Offset((bodyShiftX + 10f * dir * scaleFactor + frontFoot.x) * 0.5f + 5f * dir, (hipY + frontFoot.y) * 0.5f)
                    }
                }
                drawArticulatedLimb(Offset(bodyShiftX + 10f * dir * scaleFactor, hipY), frontKnee, frontFoot, skin, skinLite, 16.5f * scaleFactor, rimColor = if (isOpponent) SignalCrimson else IonCyan)

                // Laced Boxing Boots
                drawBoot(backFoot, bootColor, bootTrim, scaleFactor, dir)
                drawBoot(frontFoot, bootColor, bootTrim, scaleFactor, dir)

                // Realistic Satin Boxing Trunks with waistband, sheen & side trim
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            if (flash) TextPrimary else trunkColor.copy(alpha = 1f),
                            if (flash) TextPrimary else Color(0xFF0A0F1A),
                        ),
                        startY = hipY - 14f * scaleFactor,
                        endY = hipY + 19f * scaleFactor,
                    ),
                    topLeft = Offset(bodyShiftX - 24.5f * scaleFactor, hipY - 14f * scaleFactor),
                    size = Size(49f * scaleFactor, 32f * scaleFactor),
                    cornerRadius = CornerRadius(7f * scaleFactor, 7f * scaleFactor),
                )
                // Satin diagonal highlight fold
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                        startX = bodyShiftX - 20f * scaleFactor,
                        endX = bodyShiftX + 20f * scaleFactor,
                    ),
                    topLeft = Offset(bodyShiftX - 20f * scaleFactor, hipY - 5f * scaleFactor),
                    size = Size(40f * scaleFactor, 20f * scaleFactor),
                    cornerRadius = CornerRadius(5f * scaleFactor, 5f * scaleFactor),
                )
                // Side racing stripe & thick championship waistband
                drawLine(color = trimColor, start = Offset(bodyShiftX - 22f * scaleFactor, hipY - 6f * scaleFactor), end = Offset(bodyShiftX - 22f * scaleFactor, hipY + 16f * scaleFactor), strokeWidth = 3f * scaleFactor)
                drawLine(color = trimColor, start = Offset(bodyShiftX + 22f * scaleFactor, hipY - 6f * scaleFactor), end = Offset(bodyShiftX + 22f * scaleFactor, hipY + 16f * scaleFactor), strokeWidth = 3f * scaleFactor)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(trimColor, trimColor.copy(alpha = 0.65f)), startY = hipY - 15f * scaleFactor, endY = hipY - 7f * scaleFactor),
                    topLeft = Offset(bodyShiftX - 24.5f * scaleFactor, hipY - 15f * scaleFactor),
                    size = Size(49f * scaleFactor, 8.5f * scaleFactor),
                    cornerRadius = CornerRadius(3f * scaleFactor, 3f * scaleFactor),
                )
                // Belt buckle / patch
                drawRoundRect(
                    color = Color(0xFF0A0D14).copy(alpha = 0.85f),
                    topLeft = Offset(bodyShiftX - 9f * scaleFactor, hipY - 14f * scaleFactor),
                    size = Size(18f * scaleFactor, 7f * scaleFactor),
                    cornerRadius = CornerRadius(2f * scaleFactor, 2f * scaleFactor),
                )

                // Sculpted Muscular Torso (V-taper lats, traps, pecs, abs, sweat sheen & arena rim light!)
                val torsoCenterX = bodyShiftX + lean * 0.45f
                scratchPath.reset()
                scratchPath.moveTo(torsoCenterX - 18f * scaleFactor, shoulderY - 9f * scaleFactor)
                scratchPath.lineTo(torsoCenterX + 18f * scaleFactor, shoulderY - 9f * scaleFactor)
                scratchPath.lineTo(torsoCenterX + 27f * scaleFactor, shoulderY + 4f * scaleFactor)
                scratchPath.lineTo(torsoCenterX - 27f * scaleFactor, shoulderY + 4f * scaleFactor)
                scratchPath.close()
                drawPath(scratchPath, color = skin)

                scratchPath.reset()
                scratchPath.moveTo(torsoCenterX - 28f * scaleFactor, shoulderY)
                scratchPath.quadraticTo(torsoCenterX, shoulderY - 5f * scaleFactor, torsoCenterX + 28f * scaleFactor, shoulderY)
                scratchPath.quadraticTo(torsoCenterX + 25f * scaleFactor, (shoulderY + hipY) * 0.46f, bodyShiftX + 19f * scaleFactor, hipY - 12f * scaleFactor)
                scratchPath.lineTo(bodyShiftX - 19f * scaleFactor, hipY - 12f * scaleFactor)
                scratchPath.quadraticTo(torsoCenterX - 25f * scaleFactor, (shoulderY + hipY) * 0.46f, torsoCenterX - 28f * scaleFactor, shoulderY)
                scratchPath.close()
                drawPath(
                    scratchPath,
                    brush = Brush.horizontalGradient(
                        colors = if (dir > 0) listOf(skin, skinLite, skin.copy(alpha = 0.92f)) else listOf(skin.copy(alpha = 0.92f), skinLite, skin),
                        startX = torsoCenterX - 28f * scaleFactor,
                        endX = torsoCenterX + 28f * scaleFactor,
                    ),
                )
                // Arena rim-lighting outline along lit torso flank
                val rim = if (isOpponent) SignalCrimson else IonCyan
                drawPath(scratchPath, color = Color.Black.copy(alpha = 0.34f), style = Stroke(width = 1.9f))
                drawLine(
                    color = rim.copy(alpha = 0.48f),
                    start = Offset(torsoCenterX + 26f * dir * scaleFactor, shoulderY + 3f * scaleFactor),
                    end = Offset(bodyShiftX + 18f * dir * scaleFactor, hipY - 14f * scaleFactor),
                    strokeWidth = 2.0f * scaleFactor,
                    cap = StrokeCap.Round,
                )

                // Sculpted Pectoral Plates & Sweat Sheen
                val pecY = shoulderY + 13f * scaleFactor
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = if (flash) 0.5f else 0.16f), Color.Transparent),
                        center = Offset(torsoCenterX - 10f * scaleFactor, pecY - 2f * scaleFactor),
                        radius = 14f * scaleFactor,
                    ),
                    topLeft = Offset(torsoCenterX - 21f * scaleFactor, pecY - 8f * scaleFactor),
                    size = Size(20f * scaleFactor, 15f * scaleFactor),
                )
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = if (flash) 0.5f else 0.16f), Color.Transparent),
                        center = Offset(torsoCenterX + 10f * scaleFactor, pecY - 2f * scaleFactor),
                        radius = 14f * scaleFactor,
                    ),
                    topLeft = Offset(torsoCenterX + 1f * scaleFactor, pecY - 8f * scaleFactor),
                    size = Size(20f * scaleFactor, 15f * scaleFactor),
                )
                // Under-pec shadow curves & sternum groove
                drawArc(color = Color.Black.copy(alpha = 0.30f), startAngle = 15f, sweepAngle = 150f, useCenter = false, topLeft = Offset(torsoCenterX - 20f * scaleFactor, pecY + 1f * scaleFactor), size = Size(19f * scaleFactor, 9f * scaleFactor), style = Stroke(width = 1.9f * scaleFactor))
                drawArc(color = Color.Black.copy(alpha = 0.30f), startAngle = 15f, sweepAngle = 150f, useCenter = false, topLeft = Offset(torsoCenterX + 1f * scaleFactor, pecY + 1f * scaleFactor), size = Size(19f * scaleFactor, 9f * scaleFactor), style = Stroke(width = 1.9f * scaleFactor))
                drawLine(color = Color.Black.copy(alpha = 0.25f), start = Offset(torsoCenterX, shoulderY + 6f * scaleFactor), end = Offset(torsoCenterX, hipY - 17f * scaleFactor), strokeWidth = 1.8f * scaleFactor)

                // Sculpted 6-pack abs segments
                for (row in 0..2) {
                    val ay = shoulderY + (26f + row * 9f) * scaleFactor
                    drawLine(color = Color.Black.copy(alpha = 0.18f), start = Offset(torsoCenterX - 10f * scaleFactor, ay), end = Offset(torsoCenterX + 10f * scaleFactor, ay), strokeWidth = 1.6f * scaleFactor, cap = StrokeCap.Round)
                }

                // Neck with collar shadow
                val headX = bodyShiftX + lean * 0.85f
                val headY = shoulderY - 26f * scaleFactor
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(skin, skinLite, skin), startX = torsoCenterX - 10f * scaleFactor, endX = torsoCenterX + 10f * scaleFactor),
                    topLeft = Offset(torsoCenterX - 9.5f * scaleFactor, shoulderY - 14f * scaleFactor),
                    size = Size(19f * scaleFactor, 18f * scaleFactor),
                    cornerRadius = CornerRadius(4f * scaleFactor, 4f * scaleFactor),
                )
                drawOval(color = Color.Black.copy(alpha = 0.28f), topLeft = Offset(torsoCenterX - 10f * scaleFactor, shoulderY - 13f * scaleFactor), size = Size(20f * scaleFactor, 7f * scaleFactor))

                // Rounded Deltoid Shoulder Caps
                drawCircle(brush = Brush.radialGradient(listOf(skinLite, skin), center = Offset(torsoCenterX - 24f * scaleFactor, shoulderY + 2f * scaleFactor), radius = 14f * scaleFactor), radius = 11.5f * scaleFactor, center = Offset(torsoCenterX - 22f * scaleFactor, shoulderY + 4f * scaleFactor))
                drawCircle(brush = Brush.radialGradient(listOf(skinLite, skin), center = Offset(torsoCenterX + 24f * scaleFactor, shoulderY + 2f * scaleFactor), radius = 14f * scaleFactor), radius = 11.5f * scaleFactor, center = Offset(torsoCenterX + 22f * scaleFactor, shoulderY + 4f * scaleFactor))

                // Head (Realistic feathered actor portrait OR sculpted animal boss head)
                if (!isOpponent) {
                    drawActorHead(headX, headY, scaleFactor, skin, actorBitmap, flash, skillAccent, showCrown, scratchPath, filterQuality)
                } else {
                    drawAnimalHead(tier, headX, headY, dir, scaleFactor, flash, trimColor, gloveColor, scratchPath)
                }

                // Pose-specific Glove Targets & Motion Arcs
                val backGloveOffset: Offset
                val frontGloveOffset: Offset
                when (boxer.pose) {
                    BoxerPose.PUNCH_LEFT -> {
                        backGloveOffset = Offset(torsoCenterX + 86f * dir * scaleFactor, shoulderY + 2f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 12f * dir * scaleFactor, shoulderY + 14f * scaleFactor)
                        drawPunchTrail(Offset(torsoCenterX + 18f * dir * scaleFactor, shoulderY + 2f), backGloveOffset, gloveColor)
                    }
                    BoxerPose.PUNCH_RIGHT -> {
                        backGloveOffset = Offset(torsoCenterX + 8f * dir * scaleFactor, shoulderY + 12f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 94f * dir * scaleFactor, shoulderY)
                        drawPunchTrail(Offset(torsoCenterX + 14f * dir * scaleFactor, shoulderY), frontGloveOffset, VoltAmber)
                    }
                    BoxerPose.UPPERCUT -> {
                        backGloveOffset = Offset(torsoCenterX + 12f * dir * scaleFactor, shoulderY + 14f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 78f * dir * scaleFactor, shoulderY - 40f * scaleFactor)
                        drawPunchTrail(Offset(torsoCenterX + 20f * dir * scaleFactor, shoulderY + 28f), frontGloveOffset, skillAccent)
                    }
                    BoxerPose.HOOK -> {
                        backGloveOffset = Offset(torsoCenterX + 82f * dir * scaleFactor, shoulderY + 6f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 16f * dir * scaleFactor, shoulderY + 16f * scaleFactor)
                        drawArc(
                            color = skillAccent.copy(alpha = 0.72f),
                            startAngle = if (dir > 0) -65f else 115f,
                            sweepAngle = 125f,
                            useCenter = false,
                            topLeft = Offset(torsoCenterX + if (dir > 0) 6f else -96f, shoulderY - 18f),
                            size = Size(90f, 52f),
                            style = Stroke(width = 10f, cap = StrokeCap.Round),
                        )
                    }
                    BoxerPose.ELBOW -> {
                        backGloveOffset = Offset(torsoCenterX + 14f * dir * scaleFactor, shoulderY - 10f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 52f * dir * scaleFactor, shoulderY - 12f * scaleFactor)
                        drawPunchTrail(Offset(torsoCenterX + 16f * dir * scaleFactor, shoulderY + 18f), Offset(torsoCenterX + 68f * dir * scaleFactor, shoulderY - 18f), skillAccent)
                    }
                    BoxerPose.PALM_THRUST -> {
                        backGloveOffset = Offset(torsoCenterX + 78f * dir * scaleFactor, shoulderY + 2f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 92f * dir * scaleFactor, shoulderY + 8f * scaleFactor)
                        drawCircle(color = skillAccent.copy(alpha = 0.45f), radius = 24f * scaleFactor, center = frontGloveOffset, style = Stroke(width = 4f))
                        drawPunchTrail(Offset(torsoCenterX + 18f * dir * scaleFactor, shoulderY + 4f), frontGloveOffset, skillAccent)
                    }
                    BoxerPose.SLAM -> {
                        backGloveOffset = Offset(torsoCenterX + 56f * dir * scaleFactor, shoulderY + 34f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 64f * dir * scaleFactor, shoulderY + 42f * scaleFactor)
                        drawPunchTrail(Offset(torsoCenterX + 10f * dir * scaleFactor, headY - 20f), frontGloveOffset, skillAccent)
                    }
                    BoxerPose.HEADBUTT -> {
                        backGloveOffset = Offset(torsoCenterX - 18f * dir * scaleFactor, shoulderY + 18f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX - 6f * dir * scaleFactor, shoulderY + 26f * scaleFactor)
                        drawCircle(color = skillAccent.copy(alpha = 0.65f), radius = 22f * scaleFactor, center = Offset(headX + 20f * dir, headY), style = Stroke(width = 5f))
                    }
                    BoxerPose.BEAST_BITE -> {
                        // Arms swept back wide like a lunging predator clamping with fangs!
                        backGloveOffset = Offset(torsoCenterX - 28f * dir * scaleFactor, shoulderY + 6f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX - 18f * dir * scaleFactor, shoulderY + 24f * scaleFactor)
                        drawPunchTrail(Offset(headX - 18f * dir, headY), Offset(headX + 42f * dir, headY + 4f), SignalCrimson)
                    }
                    BoxerPose.WINDUP -> {
                        if (isOpponent && (tier == FighterTier.APEX_TITAN || tier == FighterTier.KING_KONG)) {
                            val beat = sin(globalTime * (if (tier == FighterTier.KING_KONG) 32f else 28f)) * 16f
                            backGloveOffset = Offset(torsoCenterX + 12f * dir * scaleFactor, shoulderY + 28f * scaleFactor + beat)
                            frontGloveOffset = Offset(torsoCenterX - 6f * dir * scaleFactor, shoulderY + 28f * scaleFactor - beat)
                        } else {
                            backGloveOffset = Offset(torsoCenterX - 30f * dir * scaleFactor, shoulderY - 6f * scaleFactor)
                            frontGloveOffset = Offset(torsoCenterX + 24f * dir * scaleFactor, shoulderY + 12f * scaleFactor)
                        }
                    }
                    BoxerPose.BLOCK -> {
                        backGloveOffset = Offset(headX + 22f * dir * scaleFactor, headY + 4f * scaleFactor)
                        frontGloveOffset = Offset(headX + 16f * dir * scaleFactor, headY + 10f * scaleFactor)
                    }
                    BoxerPose.SLIP -> {
                        backGloveOffset = Offset(torsoCenterX - 10f * dir * scaleFactor, shoulderY + 10f * scaleFactor)
                        frontGloveOffset = Offset(torsoCenterX + 16f * dir * scaleFactor, shoulderY + 18f * scaleFactor)
                    }
                    BoxerPose.INTRO -> {
                        if (introWalk) {
                            // Confident corner walk-in guard pump
                            val pump = sin(globalTime * 13f) * 9f
                            backGloveOffset = Offset(torsoCenterX + 18f * dir * scaleFactor, shoulderY + 10f * scaleFactor + pump)
                            frontGloveOffset = Offset(torsoCenterX + 24f * dir * scaleFactor, shoulderY + 14f * scaleFactor - pump)
                        } else if (!isOpponent) {
                            // Player energetic shadowboxing warm-up jabs & guard rhythm!
                            val jabPhase = sin(globalTime * 16f)
                            val backExtend = if (jabPhase > 0.25f) (jabPhase - 0.25f) * 62f else 0f
                            val frontExtend = if (jabPhase < -0.25f) (-jabPhase - 0.25f) * 62f else 0f
                            backGloveOffset = Offset(torsoCenterX + (18f + backExtend) * dir * scaleFactor, shoulderY + 4f * scaleFactor)
                            frontGloveOffset = Offset(torsoCenterX + (14f + frontExtend) * dir * scaleFactor, shoulderY + 12f * scaleFactor)
                            if (backExtend > 16f) drawPunchTrail(Offset(torsoCenterX + 14f * dir, shoulderY + 4f), backGloveOffset, skillAccent)
                            if (frontExtend > 16f) drawPunchTrail(Offset(torsoCenterX + 14f * dir, shoulderY + 12f), frontGloveOffset, VoltAmber)
                        } else when (tier) {
                            FighterTier.APEX_TITAN, FighterTier.KING_KONG -> {
                                // Massive alternating chest-pound taunt!
                                val beat = sin(globalTime * 22f) * 18f
                                backGloveOffset = Offset(torsoCenterX + 14f * dir * scaleFactor, shoulderY + 26f * scaleFactor + beat)
                                frontGloveOffset = Offset(torsoCenterX - 6f * dir * scaleFactor, shoulderY + 26f * scaleFactor - beat)
                            }
                            FighterTier.CYBER_CHAMP -> {
                                // Regal Lion roar arms-spread!
                                val sway = sin(globalTime * 9f) * 8f
                                backGloveOffset = Offset(torsoCenterX - 36f * dir * scaleFactor, headY - 22f * scaleFactor + sway)
                                frontGloveOffset = Offset(torsoCenterX + 36f * dir * scaleFactor, headY - 20f * scaleFactor - sway)
                            }
                            FighterTier.CONTENDER -> {
                                // Charging Bull snorting stance with pulled-back fists!
                                val pump = sin(globalTime * 16f) * 8f
                                backGloveOffset = Offset(torsoCenterX - 24f * dir * scaleFactor, shoulderY + 16f * scaleFactor + pump)
                                frontGloveOffset = Offset(torsoCenterX + 20f * dir * scaleFactor, shoulderY + 26f * scaleFactor - pump)
                            }
                            else -> {
                                // Wolf / Tiger predatory claw swipe taunt!
                                val swipe = sin(globalTime * 15f) * 18f
                                backGloveOffset = Offset(torsoCenterX + (26f + swipe) * dir * scaleFactor, shoulderY - 8f * scaleFactor)
                                frontGloveOffset = Offset(torsoCenterX + (22f - swipe) * dir * scaleFactor, shoulderY + 16f * scaleFactor)
                            }
                        }
                    }
                    BoxerPose.VICTORY -> {
                        if (isOpponent && (tier == FighterTier.APEX_TITAN || tier == FighterTier.KING_KONG)) {
                            // Colossal victorious chest-pound + sky roar!
                            val cycle = sin(globalTime * 8.5f)
                            if (cycle > 0f) {
                                val lift = cycle * 26f
                                backGloveOffset = Offset(torsoCenterX - 36f * dir * scaleFactor, headY - 28f * scaleFactor - lift)
                                frontGloveOffset = Offset(torsoCenterX + 36f * dir * scaleFactor, headY - 28f * scaleFactor - lift)
                            } else {
                                val beat = sin(globalTime * 26f) * 15f
                                backGloveOffset = Offset(torsoCenterX + 12f * dir * scaleFactor, shoulderY + 24f * scaleFactor + beat)
                                frontGloveOffset = Offset(torsoCenterX - 6f * dir * scaleFactor, shoulderY + 24f * scaleFactor - beat)
                            }
                        } else {
                            // Triumphant double champion fist pump high overhead!
                            val pumpA = sin(globalTime * 9.5f) * 10f
                            val pumpB = cos(globalTime * 9.5f) * 8f
                            backGloveOffset = Offset(torsoCenterX - 32f * dir * scaleFactor, headY - 40f * scaleFactor + pumpA)
                            frontGloveOffset = Offset(torsoCenterX + 32f * dir * scaleFactor, headY - 44f * scaleFactor + pumpB)
                        }
                    }
                    else -> {
                        backGloveOffset = Offset(torsoCenterX + 26f * dir * scaleFactor, shoulderY + 8f * scaleFactor + bob * 0.5f)
                        frontGloveOffset = Offset(torsoCenterX + 14f * dir * scaleFactor, shoulderY + 20f * scaleFactor - bob * 0.5f)
                    }
                }

                // Articulated muscular arms with shaded elbow, forearm & realistic leather boxing gloves
                val armRim = if (isOpponent) SignalCrimson else IonCyan
                val backShoulder = Offset(torsoCenterX - 16f * dir * scaleFactor, shoulderY + 7f)
                val backElbow = Offset((backShoulder.x + backGloveOffset.x) * 0.5f - 4f * dir, (backShoulder.y + backGloveOffset.y) * 0.5f + 10f)
                drawArticulatedLimb(backShoulder, backElbow, backGloveOffset, skin, skinLite, 12.5f * scaleFactor, rimColor = armRim)
                drawBoxingGlove(backGloveOffset, 16f * scaleFactor, glove, trimColor, dir)

                val frontShoulder = Offset(torsoCenterX + 16f * dir * scaleFactor, shoulderY + 8f)
                val frontElbow = Offset((frontShoulder.x + frontGloveOffset.x) * 0.5f - 4f * dir, (frontShoulder.y + frontGloveOffset.y) * 0.5f + 12f)
                drawArticulatedLimb(frontShoulder, frontElbow, frontGloveOffset, skin, skinLite, 13.5f * scaleFactor, rimColor = armRim)
                drawBoxingGlove(frontGloveOffset, 17f * scaleFactor, glove, trimColor, dir)

                // Opponent telegraph warning spark
                if (isOpponent && boxer.pose == BoxerPose.WINDUP) {
                    drawCircle(color = VoltAmber, radius = 6.5f, center = Offset(headX, headY - 36f * scaleFactor))
                    drawLine(color = VoltAmber, start = Offset(headX, headY - 48f * scaleFactor), end = Offset(headX, headY - 62f * scaleFactor), strokeWidth = 4.8f, cap = StrokeCap.Round)
                }

                // Player guard energy shield arc
                if (!isOpponent && boxer.pose == BoxerPose.BLOCK) {
                    drawArc(
                        color = IonCyan.copy(alpha = 0.78f),
                        startAngle = -55f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(headX - 8f, headY - 24f),
                        size = Size(58f, 94f),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                    )
                }

                // Player Life Shield dome (30s Beast Bite immunity!)
                if (!isOpponent && boxer.lifeShieldTimer > 0f && boxer.pose != BoxerPose.KNOCKED_OUT) {
                    val expiring = boxer.lifeShieldTimer <= 5f
                    val pulseFreq = if (expiring) 18f else 6f
                    val pulse = 0.72f + 0.28f * sin(globalTime * pulseFreq)
                    val shieldCenter = Offset(bodyShiftX, bodyShiftY - 94f * scaleFactor)
                    val shieldR = 72f * scaleFactor
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PulseEmerald.copy(alpha = 0.08f),
                                PulseEmerald.copy(alpha = 0.16f * pulse),
                                IonCyan.copy(alpha = 0.28f * pulse),
                            ),
                            center = shieldCenter,
                            radius = shieldR,
                        ),
                        radius = shieldR,
                        center = shieldCenter,
                    )
                    drawCircle(
                        color = PulseEmerald.copy(alpha = (0.78f * pulse).coerceIn(0.25f, 0.95f)),
                        radius = shieldR,
                        center = shieldCenter,
                        style = Stroke(width = 3.2f),
                    )
                    val spin = (globalTime * 72f) % 360f
                    for (seg in 0 until 3) {
                        drawArc(
                            color = IonCyan.copy(alpha = 0.85f * pulse),
                            startAngle = spin + seg * 120f,
                            sweepAngle = 44f,
                            useCenter = false,
                            topLeft = Offset(shieldCenter.x - shieldR - 6f, shieldCenter.y - shieldR - 6f),
                            size = Size((shieldR + 6f) * 2f, (shieldR + 6f) * 2f),
                            style = Stroke(width = 3.8f, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawActorHead(
    headX: Float,
    headY: Float,
    scale: Float,
    skin: Color,
    actorBitmap: ImageBitmap?,
    flash: Boolean,
    rimColor: Color,
    showCrown: Boolean,
    path: Path,
    filterQuality: FilterQuality = FilterQuality.High,
) {
    val headR = 28f * scale
    if (actorBitmap != null) {
        path.reset()
        path.addOval(Rect(headX - headR, headY - headR, headX + headR, headY + headR))
        // Soft drop shadow behind actor head to integrate onto muscular traps
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent), center = Offset(headX, headY + 2f), radius = headR + 6f),
            radius = headR + 6f,
            center = Offset(headX, headY + 2f),
        )
        clipPath(path) {
            drawImage(
                image = actorBitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(actorBitmap.width, actorBitmap.height),
                dstOffset = IntOffset((headX - headR * 1.12f).toInt(), (headY - headR * 1.05f).toInt()),
                dstSize = IntSize((headR * 2.24f).toInt(), (headR * 2.24f).toInt()),
                filterQuality = filterQuality,
            )
            // Soft feathered portrait edge vignette so the actor photo blends naturally into the arena lights
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.42f)),
                    center = Offset(headX, headY),
                    radius = headR,
                ),
                radius = headR,
                center = Offset(headX, headY),
            )
            if (flash) {
                drawRect(color = TextPrimary.copy(alpha = 0.65f), topLeft = Offset(headX - headR, headY - headR), size = Size(headR * 2f, headR * 2f))
            }
        }
        drawCircle(
            color = if (showCrown) Color(0xFFFFD700) else rimColor.copy(alpha = 0.82f),
            radius = headR,
            center = Offset(headX, headY),
            style = Stroke(width = 2.4f * scale),
        )
    } else {
        drawCircle(brush = Brush.radialGradient(listOf(skin.copy(alpha = 1f), Color(0xFF8C5D43)), center = Offset(headX + 5f, headY - 6f), radius = 26f * scale), radius = 21f * scale, center = Offset(headX, headY))
        drawRoundRect(color = Color(0xFF1F1A18), topLeft = Offset(headX - 20f * scale, headY - 22f * scale), size = Size(40f * scale, 13f * scale), cornerRadius = CornerRadius(6f, 6f))
        drawRoundRect(color = rimColor, topLeft = Offset(headX - 21f * scale, headY - 11f * scale), size = Size(42f * scale, 6f * scale), cornerRadius = CornerRadius(3f, 3f))
    }

    // Golden Crown for players who earned the "KING OF BOXING" title!
    if (showCrown) {
        drawGoldCrown(cx = headX, baseY = headY - headR + 3f, width = 34f * scale, height = 22f * scale, path = path)
    }
}

private fun DrawScope.drawArticulatedLimb(
    start: Offset,
    joint: Offset,
    end: Offset,
    color: Color,
    highlight: Color,
    width: Float,
    rimColor: Color,
) {
    // Deep ambient muscle contour
    drawLine(color = Color.Black.copy(alpha = 0.42f), start = start, end = joint, strokeWidth = width + 2.2f, cap = StrokeCap.Round)
    drawLine(color = Color.Black.copy(alpha = 0.42f), start = joint, end = end, strokeWidth = width * 0.90f + 2f, cap = StrokeCap.Round)
    // Upper muscle belly (bicep / thigh)
    drawLine(color = color, start = start, end = joint, strokeWidth = width, cap = StrokeCap.Round)
    val upperMid = Offset((start.x + joint.x) * 0.5f, (start.y + joint.y) * 0.5f)
    drawCircle(
        brush = Brush.radialGradient(listOf(highlight, color), center = upperMid, radius = width * 0.72f),
        radius = width * 0.56f,
        center = upperMid,
    )
    // Joint cap (elbow / knee)
    drawCircle(color = highlight.copy(alpha = 0.92f), radius = width * 0.45f, center = joint)
    // Lower limb (forearm / calf)
    drawLine(color = highlight, start = joint, end = end, strokeWidth = width * 0.84f, cap = StrokeCap.Round)
    // Subtle spotlight rim sheen
    drawLine(color = rimColor.copy(alpha = 0.25f), start = start, end = joint, strokeWidth = 1.6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBoot(center: Offset, baseColor: Color, trimColor: Color, scale: Float, dir: Float) {
    // High-top ankle collar
    drawRoundRect(
        color = baseColor,
        topLeft = Offset(center.x - 8f * scale, center.y - 12f * scale),
        size = Size(16f * scale, 12f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale),
    )
    // Main boot body with leather sheen
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(baseColor.copy(alpha = 1f), Color(0xFF070A12)), startY = center.y - 4f * scale, endY = center.y + 8f * scale),
        topLeft = Offset(center.x - 10f * scale + (if (dir < 0) -2f * scale else 0f), center.y - 4f * scale),
        size = Size(24f * scale, 12f * scale),
        cornerRadius = CornerRadius(5f * scale, 5f * scale),
    )
    // Rubber sole tread
    drawLine(
        color = trimColor,
        start = Offset(center.x - 9f * scale, center.y + 7f * scale),
        end = Offset(center.x + 12f * scale, center.y + 7f * scale),
        strokeWidth = 2.6f * scale,
        cap = StrokeCap.Round,
    )
    // Criss-cross white lace ticks
    for (li in 0..1) {
        val ly = center.y - (8f - li * 4f) * scale
        drawLine(color = TextPrimary.copy(alpha = 0.65f), start = Offset(center.x - 3f * scale, ly), end = Offset(center.x + 3f * scale, ly), strokeWidth = 1.2f * scale)
    }
}

private fun DrawScope.drawBoxingGlove(center: Offset, radius: Float, color: Color, cuffColor: Color, dir: Float) {
    // Outer shadow outline
    drawCircle(color = Color.Black.copy(alpha = 0.50f), radius = radius + 2.2f, center = center)
    // Tucked leather thumb mitt
    val thumbPos = Offset(center.x - radius * 0.42f * dir, center.y + radius * 0.25f)
    drawCircle(color = color.copy(alpha = 0.92f), radius = radius * 0.48f, center = thumbPos)
    drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = radius * 0.48f, center = thumbPos, style = Stroke(width = 1.4f))
    // Main padded leather knuckle dome with spotlight highlight
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.50f), color, Color.Black.copy(alpha = 0.42f)),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f),
            radius = radius * 1.45f,
        ),
        radius = radius,
        center = center,
    )
    // Glossy specular crescent
    drawArc(
        color = Color.White.copy(alpha = 0.42f),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.72f),
        size = Size(radius * 1.15f, radius * 1.15f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
    )
    // Taped leather wrist cuff with lace strap
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(cuffColor, cuffColor.copy(alpha = 0.6f)), startY = center.y + radius * 0.45f, endY = center.y + radius * 0.95f),
        topLeft = Offset(center.x - radius * 0.58f, center.y + radius * 0.45f),
        size = Size(radius * 1.16f, radius * 0.50f),
        cornerRadius = CornerRadius(3.5f, 3.5f),
    )
}

private fun DrawScope.drawPunchTrail(start: Offset, end: Offset, color: Color) {
    drawLine(color = color.copy(alpha = 0.48f), start = start, end = end, strokeWidth = 20f, cap = StrokeCap.Round)
    drawLine(color = TextPrimary.copy(alpha = 0.82f), start = start, end = end, strokeWidth = 6.5f, cap = StrokeCap.Round)
}
