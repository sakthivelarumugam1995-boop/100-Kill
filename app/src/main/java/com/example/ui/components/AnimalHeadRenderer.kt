package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.FighterTier
import com.example.ui.theme.IonCyan
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoltAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawAnimalHead(
    tier: FighterTier,
    headX: Float,
    headY: Float,
    dir: Float,
    scale: Float,
    flash: Boolean,
    trimColor: Color,
    primaryColor: Color,
    path: Path,
) {
    val ivory = if (flash) TextPrimary else Color(0xFFFFF5E4)
    val ivoryShadow = if (flash) TextPrimary else Color(0xFFCBBBA2)
    val gumColor = if (flash) TextPrimary else Color(0xFF5A1622)
    val nostrilColor = Color(0xFF0A0C10)

    when (tier) {
        FighterTier.ROOKIE -> {
            // === REALISTIC WOLF ===
            val furLight = if (flash) TextPrimary else Color(0xFF8C97AB)
            val furMid = if (flash) TextPrimary else Color(0xFF4C576D)
            val furDark = if (flash) TextPrimary else Color(0xFF1F2533)
            val cream = if (flash) TextPrimary else Color(0xFFE0E5F0)

            // Back ear (deeply shaded)
            path.reset()
            path.moveTo(headX - 18f * scale * dir, headY - 12f * scale)
            path.lineTo(headX - 13f * scale * dir, headY - 40f * scale)
            path.lineTo(headX - 1f * scale * dir, headY - 17f * scale)
            path.close()
            drawPath(path, color = furDark)
            path.reset()
            path.moveTo(headX - 14f * scale * dir, headY - 16f * scale)
            path.lineTo(headX - 12f * scale * dir, headY - 33f * scale)
            path.lineTo(headX - 5f * scale * dir, headY - 18f * scale)
            path.close()
            drawPath(path, color = Color(0xFF3E2D33))

            // Front ear with fur rim
            path.reset()
            path.moveTo(headX - 2f * scale * dir, headY - 16f * scale)
            path.lineTo(headX + 6f * scale * dir, headY - 38f * scale)
            path.lineTo(headX + 16f * scale * dir, headY - 12f * scale)
            path.close()
            drawPath(
                path,
                brush = Brush.verticalGradient(listOf(furLight, furMid, furDark), startY = headY - 38f * scale, endY = headY - 12f * scale),
            )
            path.reset()
            path.moveTo(headX + 2f * scale * dir, headY - 17f * scale)
            path.lineTo(headX + 6f * scale * dir, headY - 31f * scale)
            path.lineTo(headX + 12f * scale * dir, headY - 15f * scale)
            path.close()
            drawPath(path, color = Color(0xFF5A3F45))

            // Cheek ruff fur tufts
            path.reset()
            path.moveTo(headX - 22f * scale * dir, headY - 10f * scale)
            path.lineTo(headX - 30f * scale * dir, headY - 2f * scale)
            path.lineTo(headX - 24f * scale * dir, headY + 6f * scale)
            path.lineTo(headX - 31f * scale * dir, headY + 13f * scale)
            path.lineTo(headX - 18f * scale * dir, headY + 20f * scale)
            path.lineTo(headX + 4f * scale * dir, headY + 22f * scale)
            path.lineTo(headX + 16f * scale * dir, headY + 6f * scale)
            path.lineTo(headX + 10f * scale * dir, headY - 18f * scale)
            path.close()
            drawPath(path, brush = Brush.radialGradient(listOf(furMid, furDark), center = Offset(headX - 8f * dir * scale, headY), radius = 34f * scale))

            // Sculpted cranium with radial fur shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(furLight, furMid, furDark),
                    center = Offset(headX + 3f * dir * scale, headY - 8f * scale),
                    radius = 27f * scale,
                ),
                radius = 23.5f * scale,
                center = Offset(headX, headY),
            )

            // Tapered wolf snout with bridge shading
            path.reset()
            path.moveTo(headX + 6f * dir * scale, headY - 7f * scale)
            path.quadraticTo(headX + 20f * dir * scale, headY - 6f * scale, headX + 37f * dir * scale, headY + 2f * scale)
            path.lineTo(headX + 34f * dir * scale, headY + 11f * scale)
            path.quadraticTo(headX + 18f * dir * scale, headY + 11f * scale, headX + 2f * dir * scale, headY + 10f * scale)
            path.close()
            drawPath(
                path,
                brush = Brush.verticalGradient(listOf(furLight, cream), startY = headY - 7f * scale, endY = headY + 11f * scale),
            )
            // Snarl gumline + lower jaw
            path.reset()
            path.moveTo(headX + 8f * dir * scale, headY + 10f * scale)
            path.lineTo(headX + 32f * dir * scale, headY + 10f * scale)
            path.lineTo(headX + 27f * dir * scale, headY + 18f * scale)
            path.lineTo(headX + 8f * dir * scale, headY + 17f * scale)
            path.close()
            drawPath(path, color = gumColor)
            path.reset()
            path.moveTo(headX + 4f * dir * scale, headY + 14f * scale)
            path.lineTo(headX + 29f * dir * scale, headY + 16f * scale)
            path.lineTo(headX + 24f * dir * scale, headY + 22f * scale)
            path.lineTo(headX + 2f * dir * scale, headY + 20f * scale)
            path.close()
            drawPath(path, color = furMid)

            // Curved ivory wolf fangs
            drawCurvedFang(path, headX + 25f * dir * scale, headY + 9.5f * scale, 9f * scale, 3.8f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 19f * dir * scale, headY + 9.5f * scale, 6f * scale, 2.8f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 22f * dir * scale, headY + 17.5f * scale, 5.5f * scale, 2.6f * scale, down = false, ivory, ivoryShadow)

            // Glossy wet black nose with specular dot
            drawOval(
                color = nostrilColor,
                topLeft = Offset(headX + 30f * dir * scale - if (dir < 0) 9f * scale else 0f, headY - 1f * scale),
                size = Size(9f * scale, 7f * scale),
            )
            drawCircle(color = TextPrimary.copy(alpha = 0.6f), radius = 1.6f * scale, center = Offset(headX + 34f * dir * scale, headY + 0.8f * scale))

            // Fierce amber predator eye with slit pupil & catchlight
            drawPredatorEye(
                cx = headX + 11f * dir * scale,
                cy = headY - 5.5f * scale,
                radius = 4.9f * scale,
                irisColor = VoltAmber,
                pupilColor = Color.Black,
                slit = true,
            )
            // Furrowed brow shadow
            drawLine(
                color = furDark,
                start = Offset(headX + 1f * dir * scale, headY - 13f * scale),
                end = Offset(headX + 19f * dir * scale, headY - 8f * scale),
                strokeWidth = 3.8f * scale,
                cap = StrokeCap.Round,
            )
            // Whisker speckles
            for (i in 0..2) {
                drawCircle(color = furDark.copy(alpha = 0.55f), radius = 1.0f * scale, center = Offset(headX + (20f + i * 4f) * dir * scale, headY + (5f + (i % 2) * 2f) * scale))
            }
        }

        FighterTier.CONTENDER -> {
            // === REALISTIC BULL ===
            val hideLight = if (flash) TextPrimary else Color(0xFF8A5236)
            val hideMid = if (flash) TextPrimary else Color(0xFF56301E)
            val hideDark = if (flash) TextPrimary else Color(0xFF28150D)
            val muzzleColor = if (flash) TextPrimary else Color(0xFF3A241C)

            // Broad curved bull horns with bone-to-obsidian tip gradient
            path.reset()
            path.moveTo(headX - 16f * scale * dir, headY - 16f * scale)
            path.quadraticTo(headX - 40f * scale * dir, headY - 22f * scale, headX - 30f * scale * dir, headY - 46f * scale)
            path.quadraticTo(headX - 22f * scale * dir, headY - 26f * scale, headX - 6f * scale * dir, headY - 20f * scale)
            path.close()
            drawPath(
                path,
                brush = Brush.verticalGradient(listOf(Color(0xFF1F1C18), ivory, ivoryShadow), startY = headY - 46f * scale, endY = headY - 16f * scale),
            )
            path.reset()
            path.moveTo(headX + 10f * scale * dir, headY - 18f * scale)
            path.quadraticTo(headX + 39f * scale * dir, headY - 24f * scale, headX + 32f * scale * dir, headY - 46f * scale)
            path.quadraticTo(headX + 20f * scale * dir, headY - 24f * scale, headX + 2f * scale * dir, headY - 19f * scale)
            path.close()
            drawPath(
                path,
                brush = Brush.verticalGradient(listOf(Color(0xFF1F1C18), ivory, ivoryShadow), startY = headY - 46f * scale, endY = headY - 18f * scale),
            )

            // Side ears
            drawOval(color = hideDark, topLeft = Offset(headX - 28f * scale, headY - 12f * scale), size = Size(14f * scale, 10f * scale))
            drawOval(color = hideMid, topLeft = Offset(headX + 14f * scale, headY - 12f * scale), size = Size(14f * scale, 10f * scale))

            // Massive muscular bovine skull
            path.reset()
            path.moveTo(headX - 24f * scale, headY - 22f * scale)
            path.quadraticTo(headX, headY - 30f * scale, headX + 24f * scale, headY - 22f * scale)
            path.lineTo(headX + 26f * scale, headY + 12f * scale)
            path.quadraticTo(headX + 12f * scale, headY + 26f * scale, headX, headY + 26f * scale)
            path.quadraticTo(headX - 18f * scale, headY + 25f * scale, headX - 26f * scale, headY + 10f * scale)
            path.close()
            drawPath(
                path,
                brush = Brush.radialGradient(
                    colors = listOf(hideLight, hideMid, hideDark),
                    center = Offset(headX + 6f * dir * scale, headY - 10f * scale),
                    radius = 34f * scale,
                ),
            )

            // Curly dark forehead tuft
            drawOval(color = hideDark, topLeft = Offset(headX - 14f * scale, headY - 26f * scale), size = Size(28f * scale, 12f * scale))

            // Heavy sculpted wet muzzle
            val mx = headX + (if (dir < 0) -30f else -4f) * scale
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(hideMid, muzzleColor, Color(0xFF1A0E0A)), startY = headY - 2f * scale, endY = headY + 24f * scale),
                topLeft = Offset(mx, headY - 2f * scale),
                size = Size(35f * scale, 26f * scale),
                cornerRadius = CornerRadius(11f * scale, 11f * scale),
            )
            // Deep flaring nostrils
            drawOval(color = nostrilColor, topLeft = Offset(headX + 19f * dir * scale - 4f * scale, headY + 6f * scale), size = Size(8f * scale, 6f * scale))
            drawOval(color = nostrilColor, topLeft = Offset(headX + 8f * dir * scale - 3.5f * scale, headY + 6.5f * scale), size = Size(7f * scale, 5.5f * scale))
            // Nose highlight sheen
            drawOval(color = TextPrimary.copy(alpha = 0.22f), topLeft = Offset(mx + 8f * scale, headY + 1f * scale), size = Size(16f * scale, 4f * scale))

            // Metallic brass nose ring with shadow & highlight
            val ringCenter = Offset(headX + 24f * dir * scale, headY + 20f * scale)
            drawCircle(color = Color(0xFF6B4700), radius = 8f * scale, center = ringCenter, style = Stroke(width = 4.2f * scale))
            drawCircle(color = VoltAmber, radius = 8f * scale, center = ringCenter, style = Stroke(width = 2.6f * scale))
            drawCircle(color = TextPrimary.copy(alpha = 0.7f), radius = 1.6f * scale, center = Offset(ringCenter.x - 4f * scale, ringCenter.y - 5f * scale))

            // Glowing enraged crimson eye beneath armored brow
            drawPredatorEye(
                cx = headX + 10f * dir * scale,
                cy = headY - 8.5f * scale,
                radius = 5.2f * scale,
                irisColor = SignalCrimson,
                pupilColor = VoltAmber,
                slit = false,
            )
            drawLine(
                color = hideDark,
                start = Offset(headX - 1f * dir * scale, headY - 16f * scale),
                end = Offset(headX + 21f * dir * scale, headY - 11f * scale),
                strokeWidth = 5.2f * scale,
                cap = StrokeCap.Round,
            )
        }

        FighterTier.IRON_JAW -> {
            // === REALISTIC TIGER ===
            val coatLight = if (flash) TextPrimary else Color(0xFFFFAE42)
            val coatMid = if (flash) TextPrimary else Color(0xFFE06E12)
            val coatDark = if (flash) TextPrimary else Color(0xFF8C3B08)
            val stripe = if (flash) TextPrimary else Color(0xFF17110E)
            val cream = if (flash) TextPrimary else Color(0xFFF6EFE2)

            // Rounded velvety feline ears
            for (ei in 0..1) {
                val ex = if (ei == 0) -18f else 16f
                drawCircle(color = coatMid, radius = 10.5f * scale, center = Offset(headX + ex * scale, headY - 20f * scale))
                drawCircle(color = stripe, radius = 6.2f * scale, center = Offset(headX + ex * scale, headY - 20f * scale))
                drawCircle(color = cream.copy(alpha = 0.7f), radius = 2.5f * scale, center = Offset(headX + ex * scale, headY - 22f * scale))
            }

            // Cheekbone fur ruff
            path.reset()
            path.moveTo(headX - 24f * scale, headY - 6f * scale)
            path.lineTo(headX - 31f * scale, headY + 4f * scale)
            path.lineTo(headX - 24f * scale, headY + 13f * scale)
            path.lineTo(headX - 10f * scale, headY + 22f * scale)
            path.lineTo(headX + 12f * scale, headY + 22f * scale)
            path.lineTo(headX + 27f * scale, headY + 10f * scale)
            path.lineTo(headX + 24f * scale, headY - 8f * scale)
            path.close()
            drawPath(path, color = cream)

            // Rich radial-shaded tiger head
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(coatLight, coatMid, coatDark),
                    center = Offset(headX + 4f * dir * scale, headY - 8f * scale),
                    radius = 29f * scale,
                ),
                radius = 24.5f * scale,
                center = Offset(headX, headY),
            )

            // Organic tapering black tiger stripes on forehead & cheek
            for (s in -1..1) {
                val sx = headX + s * 8f * scale
                drawLine(
                    color = stripe,
                    start = Offset(sx - 2f * scale, headY - 23f * scale),
                    end = Offset(sx + 1f * scale, headY - 11f * scale),
                    strokeWidth = 3.2f * scale,
                    cap = StrokeCap.Round,
                )
            }
            drawLine(color = stripe, start = Offset(headX - 19f * dir * scale, headY - 4f * scale), end = Offset(headX - 7f * dir * scale, headY + 1f * scale), strokeWidth = 3.4f * scale, cap = StrokeCap.Round)
            drawLine(color = stripe, start = Offset(headX - 21f * dir * scale, headY + 5f * scale), end = Offset(headX - 9f * dir * scale, headY + 7f * scale), strokeWidth = 3.0f * scale, cap = StrokeCap.Round)

            // White feline muzzle pads & snarling mouth
            drawOval(
                brush = Brush.verticalGradient(listOf(cream, Color(0xFFD5CCB8)), startY = headY, endY = headY + 23f * scale),
                topLeft = Offset(headX + (if (dir < 0) -31f else -1f) * scale, headY + 0.5f * scale),
                size = Size(33f * scale, 22.5f * scale),
            )
            drawOval(
                color = gumColor,
                topLeft = Offset(headX + (if (dir < 0) -27f else 6f) * scale, headY + 9f * scale),
                size = Size(21f * scale, 12f * scale),
            )
            // Curved tiger fangs
            drawCurvedFang(path, headX + 20f * dir * scale, headY + 9f * scale, 8.5f * scale, 3.6f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 14f * dir * scale, headY + 9f * scale, 6f * scale, 2.8f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 17f * dir * scale, headY + 20f * scale, 5.5f * scale, 2.5f * scale, down = false, ivory, ivoryShadow)

            // Pink-rimmed dark feline nose
            drawOval(color = Color(0xFF1A1214), topLeft = Offset(headX + 25f * dir * scale - 4.5f * scale, headY + 1f * scale), size = Size(9f * scale, 7f * scale))
            drawCircle(color = TextPrimary.copy(alpha = 0.5f), radius = 1.4f * scale, center = Offset(headX + 26f * dir * scale, headY + 2.5f * scale))

            // Fine white whiskers
            for (wi in -1..1) {
                drawLine(
                    color = cream.copy(alpha = 0.85f),
                    start = Offset(headX + 20f * dir * scale, headY + (6f + wi * 2.5f) * scale),
                    end = Offset(headX + (38f + kotlin.math.abs(wi) * 2f) * dir * scale, headY + (4f + wi * 4.8f) * scale),
                    strokeWidth = 1.2f * scale,
                    cap = StrokeCap.Round,
                )
            }

            // Razor ice-blue predator eye with slit pupil
            drawPredatorEye(
                cx = headX + 10f * dir * scale,
                cy = headY - 6f * scale,
                radius = 5.3f * scale,
                irisColor = IonCyan,
                pupilColor = Color.Black,
                slit = true,
            )
            drawLine(color = stripe, start = Offset(headX + 2f * dir * scale, headY - 12f * scale), end = Offset(headX + 18f * dir * scale, headY - 9f * scale), strokeWidth = 3.2f * scale, cap = StrokeCap.Round)
        }

        FighterTier.APEX_TITAN -> {
            // === REALISTIC SILVERBACK GORILLA ===
            val furLight = if (flash) TextPrimary else Color(0xFF4D576B)
            val furDark = if (flash) TextPrimary else Color(0xFF1C202B)
            val skinLight = if (flash) TextPrimary else Color(0xFF333947)
            val skinDark = if (flash) TextPrimary else Color(0xFF12151C)

            // Broad human-like ape ear
            drawCircle(color = skinDark, radius = 9.5f * scale, center = Offset(headX - 18f * dir * scale, headY - 4f * scale))
            drawCircle(color = skinLight, radius = 5f * scale, center = Offset(headX - 18f * dir * scale, headY - 4f * scale))

            // Massive sagittal crest furred dome
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(furLight, furDark),
                    center = Offset(headX - 2f * dir * scale, headY - 14f * scale),
                    radius = 32f * scale,
                ),
                radius = 27f * scale,
                center = Offset(headX, headY - 2f * scale),
            )
            // Silverback crown sheen
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF8C9BB5), Color(0xFF3A4354)), startY = headY - 30f * scale, endY = headY - 12f * scale),
                topLeft = Offset(headX - 19f * scale, headY - 29f * scale),
                size = Size(38f * scale, 16f * scale),
            )

            // Sculpted leathery dark face mask
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(skinLight, skinDark),
                    center = Offset(headX + 10f * dir * scale, headY + 2f * scale),
                    radius = 25f * scale,
                ),
                topLeft = Offset(headX + (if (dir < 0) -29f else -7f) * scale, headY - 12f * scale),
                size = Size(36f * scale, 34f * scale),
            )

            // Heavy overhanging brow ridge casting shadow
            drawLine(color = skinDark, start = Offset(headX - 2f * dir * scale, headY - 12f * scale), end = Offset(headX + 21f * dir * scale, headY - 9f * scale), strokeWidth = 6.5f * scale, cap = StrokeCap.Round)
            drawLine(color = skinLight.copy(alpha = 0.6f), start = Offset(headX, headY - 14.5f * scale), end = Offset(headX + 19f * dir * scale, headY - 12f * scale), strokeWidth = 2f * scale, cap = StrokeCap.Round)

            // Broad flared nostrils
            drawOval(color = nostrilColor, topLeft = Offset(headX + 19f * dir * scale - 3.5f * scale, headY + 1f * scale), size = Size(6.5f * scale, 4.5f * scale))
            drawOval(color = nostrilColor, topLeft = Offset(headX + 10f * dir * scale - 3f * scale, headY + 1.5f * scale), size = Size(6f * scale, 4f * scale))

            // Snarling roaring mouth + conical ivory canine tusks
            drawRoundRect(
                color = gumColor,
                topLeft = Offset(headX + (if (dir < 0) -26f else 2f) * scale, headY + 7.5f * scale),
                size = Size(24f * scale, 12f * scale),
                cornerRadius = CornerRadius(4.5f * scale, 4.5f * scale),
            )
            drawCurvedFang(path, headX + 19f * dir * scale, headY + 8f * scale, 7.5f * scale, 3.8f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 11f * dir * scale, headY + 8f * scale, 7f * scale, 3.5f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 15f * dir * scale, headY + 19f * scale, 5.5f * scale, 3.0f * scale, down = false, ivory, ivoryShadow)

            // Fierce deep-set crimson eye
            drawPredatorEye(
                cx = headX + 11f * dir * scale,
                cy = headY - 4.5f * scale,
                radius = 5.0f * scale,
                irisColor = SignalCrimson,
                pupilColor = Color.Black,
                slit = false,
            )
        }

        FighterTier.CYBER_CHAMP -> {
            // === REALISTIC GOLDEN LION ===
            val maneOuter = if (flash) TextPrimary else Color(0xFF5A161E)
            val maneMid = if (flash) TextPrimary else primaryColor
            val maneHighlight = if (flash) TextPrimary else Color(0xFFFFD566)
            val furLight = if (flash) TextPrimary else Color(0xFFF3B749)
            val furMid = if (flash) TextPrimary else Color(0xFFC47D1A)
            val cream = if (flash) TextPrimary else Color(0xFFF6EADB)

            // Back thick mahogany mane layer
            val spikes = 14
            path.reset()
            for (i in 0 until spikes * 2) {
                val a = i * (PI.toFloat() / spikes)
                val rr = (if (i % 2 == 0) 41f else 28f) * scale
                val px = headX + cos(a) * rr
                val py = headY + sin(a) * rr
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = maneOuter)
            // Mid golden-crimson mane layer rotated half-step for fluffy 3D volume
            path.reset()
            for (i in 0 until spikes * 2) {
                val a = i * (PI.toFloat() / spikes) + (PI.toFloat() / spikes) * 0.5f
                val rr = (if (i % 2 == 0) 34f else 24f) * scale
                val px = headX + cos(a) * rr
                val py = headY + sin(a) * rr
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(
                path,
                brush = Brush.radialGradient(listOf(maneHighlight, maneMid, maneOuter), center = Offset(headX, headY - 6f * scale), radius = 38f * scale),
            )

            // Noble tawny lion face
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(furLight, furMid),
                    center = Offset(headX + 4f * dir * scale, headY - 7f * scale),
                    radius = 27f * scale,
                ),
                radius = 23.5f * scale,
                center = Offset(headX, headY),
            )

            // Cream muzzle pads & dark chin
            drawOval(
                brush = Brush.verticalGradient(listOf(cream, Color(0xFFD9C7AC)), startY = headY, endY = headY + 22f * scale),
                topLeft = Offset(headX + (if (dir < 0) -29f else -3f) * scale, headY + 1f * scale),
                size = Size(32f * scale, 21f * scale),
            )
            drawOval(color = gumColor, topLeft = Offset(headX + (if (dir < 0) -25f else 5f) * scale, headY + 9.5f * scale), size = Size(20f * scale, 10.5f * scale))
            drawCurvedFang(path, headX + 19f * dir * scale, headY + 9.5f * scale, 8f * scale, 3.5f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 13f * dir * scale, headY + 9.5f * scale, 5.5f * scale, 2.5f * scale, down = true, ivory, ivoryShadow)
            drawOval(color = Color(0xFF1A120E), topLeft = Offset(headX + 24f * dir * scale - 4.5f * scale, headY + 1.5f * scale), size = Size(9f * scale, 7f * scale))
            drawCircle(color = TextPrimary.copy(alpha = 0.55f), radius = 1.4f * scale, center = Offset(headX + 25f * dir * scale, headY + 3f * scale))

            // Fine whiskers
            for (wi in -1..1) {
                drawLine(color = cream.copy(alpha = 0.8f), start = Offset(headX + 18f * dir * scale, headY + (7f + wi * 2.5f) * scale), end = Offset(headX + 35f * dir * scale, headY + (5.5f + wi * 4.5f) * scale), strokeWidth = 1.1f * scale, cap = StrokeCap.Round)
            }

            // Regal golden eye
            drawPredatorEye(
                cx = headX + 10f * dir * scale,
                cy = headY - 6f * scale,
                radius = 5.4f * scale,
                irisColor = trimColor,
                pupilColor = Color.Black,
                slit = true,
            )
            drawGoldCrown(cx = headX, baseY = headY - 19f * scale, width = 26f * scale, height = 16f * scale, path = path)
        }

        FighterTier.KING_KONG -> {
            // === REALISTIC COLOSSAL KING KONG (Stages 91–100 Final Titan Bosses) ===
            val furLight = if (flash) TextPrimary else Color(0xFF3E3845)
            val furDark = if (flash) TextPrimary else Color(0xFF121016)
            val skinLight = if (flash) TextPrimary else Color(0xFF2B2330)
            val skinDark = if (flash) TextPrimary else Color(0xFF0E0B12)
            val gold = if (flash) TextPrimary else Color(0xFFFFD700)

            // Menacing primal rim aura
            drawCircle(
                brush = Brush.radialGradient(listOf(SignalCrimson.copy(alpha = 0.34f), Color.Transparent), center = Offset(headX, headY - 2f * scale), radius = 48f * scale),
                radius = 48f * scale,
                center = Offset(headX, headY - 2f * scale),
            )

            // Ear
            drawCircle(color = skinDark, radius = 10.5f * scale, center = Offset(headX - 22f * dir * scale, headY - 2f * scale))
            drawCircle(color = skinLight, radius = 5.8f * scale, center = Offset(headX - 22f * dir * scale, headY - 2f * scale))

            // Massive bristling titan cranium
            drawCircle(
                brush = Brush.radialGradient(listOf(furLight, furDark), center = Offset(headX - 2f * dir * scale, headY - 14f * scale), radius = 38f * scale),
                radius = 31f * scale,
                center = Offset(headX, headY - 2f * scale),
            )
            // Crimson-tinted royal crest fur
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF7D1B2E), Color(0xFF2B0E18)), startY = headY - 33f * scale, endY = headY - 14f * scale),
                topLeft = Offset(headX - 25f * scale, headY - 32f * scale),
                size = Size(50f * scale, 18f * scale),
            )

            // Sculpted shadowed face mask
            drawOval(
                brush = Brush.radialGradient(listOf(skinLight, skinDark), center = Offset(headX + 10f * dir * scale, headY + 2f * scale), radius = 28f * scale),
                topLeft = Offset(headX + (if (dir < 0) -33f else -9f) * scale, headY - 13f * scale),
                size = Size(42f * scale, 38f * scale),
            )

            // Battle scar across brow & cheek!
            drawLine(color = Color(0xFFB85462), start = Offset(headX + 18f * dir * scale, headY - 12f * scale), end = Offset(headX + 4f * dir * scale, headY + 4f * scale), strokeWidth = 2.0f * scale, cap = StrokeCap.Round)

            // Heavy overhanging brow
            drawLine(color = furDark, start = Offset(headX - 2f * dir * scale, headY - 15f * scale), end = Offset(headX + 24f * dir * scale, headY - 10f * scale), strokeWidth = 7.2f * scale, cap = StrokeCap.Round)

            // Broad flared nostrils
            drawOval(color = nostrilColor, topLeft = Offset(headX + 22f * dir * scale - 4f * scale, headY + 1f * scale), size = Size(8f * scale, 5.2f * scale))
            drawOval(color = nostrilColor, topLeft = Offset(headX + 11f * dir * scale - 3.5f * scale, headY + 1.5f * scale), size = Size(7f * scale, 4.8f * scale))

            // Roaring cavernous jaw with deep crimson palate & giant curved tusks
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF28020A), gumColor), startY = headY + 7f * scale, endY = headY + 23f * scale),
                topLeft = Offset(headX + (if (dir < 0) -30f else 2f) * scale, headY + 7.5f * scale),
                size = Size(28f * scale, 15.5f * scale),
                cornerRadius = CornerRadius(5f * scale, 5f * scale),
            )
            drawCurvedFang(path, headX + 22f * dir * scale, headY + 8f * scale, 9.5f * scale, 4.6f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 12f * dir * scale, headY + 8f * scale, 9f * scale, 4.4f * scale, down = true, ivory, ivoryShadow)
            drawCurvedFang(path, headX + 17f * dir * scale, headY + 22f * scale, 7.5f * scale, 3.6f * scale, down = false, ivory, ivoryShadow)

            // Blazing titan eyes
            drawPredatorEye(
                cx = headX + 12f * dir * scale,
                cy = headY - 5f * scale,
                radius = 6.2f * scale,
                irisColor = SignalCrimson,
                pupilColor = gold,
                slit = false,
            )

            // Colossal metallic gold crown
            drawGoldCrown(cx = headX, baseY = headY - 25f * scale, width = 42f * scale, height = 30f * scale, fill = gold, stroke = SignalCrimson, path = path)
        }
    }
}

private fun DrawScope.drawPredatorEye(
    cx: Float,
    cy: Float,
    radius: Float,
    irisColor: Color,
    pupilColor: Color,
    slit: Boolean,
) {
    // Dark socket occlusion rim
    drawCircle(color = Color.Black.copy(alpha = 0.72f), radius = radius * 1.28f, center = Offset(cx, cy))
    // Glowing radial iris
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.8f), irisColor, irisColor.copy(alpha = 0.5f)),
            center = Offset(cx, cy - radius * 0.15f),
            radius = radius * 1.15f,
        ),
        radius = radius,
        center = Offset(cx, cy),
    )
    if (slit) {
        drawOval(
            color = pupilColor,
            topLeft = Offset(cx - radius * 0.24f, cy - radius * 0.75f),
            size = Size(radius * 0.48f, radius * 1.5f),
        )
    } else {
        drawCircle(color = pupilColor, radius = radius * 0.46f, center = Offset(cx, cy))
    }
    // Crisp specular eye catchlight
    drawCircle(color = TextPrimary, radius = radius * 0.24f, center = Offset(cx - radius * 0.30f, cy - radius * 0.30f))
}

private fun DrawScope.drawCurvedFang(
    path: Path,
    baseX: Float,
    baseY: Float,
    length: Float,
    halfWidth: Float,
    down: Boolean,
    ivory: Color,
    shadow: Color,
) {
    val tipY = if (down) baseY + length else baseY - length
    path.reset()
    path.moveTo(baseX - halfWidth, baseY)
    path.quadraticTo(baseX - halfWidth * 0.4f, (baseY + tipY) * 0.5f, baseX + halfWidth * 0.15f, tipY)
    path.quadraticTo(baseX + halfWidth * 0.65f, (baseY + tipY) * 0.5f, baseX + halfWidth, baseY)
    path.close()
    drawPath(
        path,
        brush = Brush.horizontalGradient(listOf(ivory, shadow), startX = baseX - halfWidth, endX = baseX + halfWidth),
    )
    drawPath(path, color = Color(0xFF3A1A14).copy(alpha = 0.45f), style = Stroke(width = 0.8f))
}

internal fun DrawScope.drawGoldCrown(
    cx: Float,
    baseY: Float,
    width: Float,
    height: Float,
    fill: Color = Color(0xFFFFD700),
    stroke: Color = Color(0xFF8C5A00),
    path: Path,
) {
    val halfW = width * 0.5f
    path.reset()
    path.moveTo(cx - halfW, baseY)
    path.lineTo(cx - halfW * 0.92f, baseY - height * 0.78f)
    path.lineTo(cx - halfW * 0.42f, baseY - height * 0.36f)
    path.lineTo(cx, baseY - height)
    path.lineTo(cx + halfW * 0.42f, baseY - height * 0.36f)
    path.lineTo(cx + halfW * 0.92f, baseY - height * 0.78f)
    path.lineTo(cx + halfW, baseY)
    path.close()
    drawPath(
        path,
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFF2A6), fill, Color(0xFFB88000)),
            startY = baseY - height,
            endY = baseY,
        ),
    )
    drawPath(path, color = stroke, style = Stroke(width = 1.9f))
    // Gemstones with specular dots
    drawCircle(color = SignalCrimson, radius = 2.6f, center = Offset(cx, baseY - height * 0.25f))
    drawCircle(color = TextPrimary, radius = 0.9f, center = Offset(cx - 0.8f, baseY - height * 0.30f))
    drawCircle(color = IonCyan, radius = 2.0f, center = Offset(cx - halfW * 0.46f, baseY - height * 0.22f))
    drawCircle(color = IonCyan, radius = 2.0f, center = Offset(cx + halfW * 0.46f, baseY - height * 0.22f))
}

internal fun DrawScope.drawBeastBiteJaws(
    cx: Float,
    cy: Float,
    progress: Float, // 1.0 = wide open lunge, 0.0 = snapped shut!
    path: Path,
) {
    val gap = (progress * 34f).coerceIn(2f, 34f)
    val jawW = 74f
    val toothColor = Color(0xFFFFF6E5)
    val toothShadow = Color(0xFFCBBBA2)

    // Crimson bite impact ring & glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(SignalCrimson.copy(alpha = (progress * 0.28f).coerceIn(0f, 0.28f)), Color.Transparent),
            center = Offset(cx, cy),
            radius = 58f,
        ),
        radius = 58f,
        center = Offset(cx, cy),
    )
    drawCircle(
        color = SignalCrimson.copy(alpha = (progress * 0.6f).coerceIn(0f, 0.6f)),
        radius = 50f - progress * 8f,
        center = Offset(cx, cy),
        style = Stroke(width = 4.2f),
    )

    // Upper crimson gum arch + 4 curved razor fangs
    val left = cx - jawW * 0.5f
    val topY = cy - gap - 18f
    drawRoundRect(
        color = Color(0xFF4F0714),
        topLeft = Offset(left - 2f, topY - 10f),
        size = Size(jawW + 4f, 14f),
        cornerRadius = CornerRadius(7f, 7f),
    )
    for (i in 0 until 4) {
        val fx = left + (i + 0.5f) * (jawW / 4f)
        val fangLen = if (i == 0 || i == 3) 27f else 17f
        val hw = if (i == 0 || i == 3) 6.5f else 5f
        drawCurvedFang(path, fx, topY + 2f, fangLen, hw, down = true, toothColor, toothShadow)
    }

    // Lower crimson gum arch + 4 curved razor fangs
    val botY = cy + gap + 18f
    drawRoundRect(
        color = Color(0xFF4F0714),
        topLeft = Offset(left - 2f, botY - 4f),
        size = Size(jawW + 4f, 14f),
        cornerRadius = CornerRadius(7f, 7f),
    )
    for (i in 0 until 4) {
        val fx = left + (i + 0.5f) * (jawW / 4f)
        val fangLen = if (i == 0 || i == 3) 27f else 17f
        val hw = if (i == 0 || i == 3) 6.5f else 5f
        drawCurvedFang(path, fx, botY - 2f, fangLen, hw, down = false, toothColor, toothShadow)
    }
}
