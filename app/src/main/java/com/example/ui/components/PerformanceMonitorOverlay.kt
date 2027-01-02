package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GraphicsSettings
import com.example.ui.theme.IonCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseEmerald
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltAmber

/**
 * Lightweight zero-allocation live performance HUD displaying FPS, frame ms, heap RAM, and render mode.
 */
@Composable
fun PerformanceMonitorOverlay(
    graphicsSettings: GraphicsSettings,
    modifier: Modifier = Modifier,
) {
    var displayFps by remember { mutableIntStateOf(60) }
    var displayFrameMs by remember { mutableFloatStateOf(16.6f) }
    var displayHeapMb by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val runtime = Runtime.getRuntime()
        val sampleWindow = FloatArray(30)
        var cursor = 0
        var filled = 0
        var lastNanos = 0L
        var uiRefreshTimer = 0f

        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dtMs = ((nanos - lastNanos) / 1_000_000f).coerceIn(1f, 200f)
                    sampleWindow[cursor] = dtMs
                    cursor = (cursor + 1) % sampleWindow.size
                    if (filled < sampleWindow.size) filled++
                    uiRefreshTimer += dtMs
                    if (uiRefreshTimer >= 350f && filled > 0) {
                        uiRefreshTimer = 0f
                        var sum = 0f
                        for (i in 0 until filled) sum += sampleWindow[i]
                        val avgMs = sum / filled
                        displayFrameMs = avgMs
                        displayFps = (1000f / avgMs).toInt().coerceIn(1, 240)
                        displayHeapMb = ((runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L)).toInt()
                    }
                }
                lastNanos = nanos
            }
        }
    }

    val fpsColor = when {
        displayFps >= 55 -> PulseEmerald
        displayFps >= 35 -> VoltAmber
        else -> SignalCrimson
    }

    Surface(
        modifier = modifier.testTag("performance_monitor_chip"),
        shape = RoundedCornerShape(8.dp),
        color = ObsidianSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, fpsColor.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "$displayFps FPS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                ),
                color = fpsColor,
            )
            Text(
                text = "${"%.1f".format(displayFrameMs)}ms",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                ),
                color = TextSecondary,
            )
            Text(
                text = "${displayHeapMb}MB",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                ),
                color = TextSecondary,
            )
            Text(
                text = "${graphicsSettings.renderMode.label}·${graphicsSettings.quality.label}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                ),
                color = IonCyan,
            )
        }
    }
}
