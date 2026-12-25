package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine {

    private val sampleRate = 22050
    private val executor = Executors.newFixedThreadPool(2)
    private val activeTracks = AtomicInteger(0)

    @Volatile
    var enabled: Boolean = true

    private val jabSamples by lazy { generatePunchImpact(210.0, 75.0, 0.085, 0.28, noiseAmt = 0.55) }
    private val crossSamples by lazy { generatePunchImpact(165.0, 48.0, 0.135, 0.36, noiseAmt = 0.60) }
    private val koUppercutSamples by lazy { generateKoExplosion() }
    private val blockSamples by lazy { generatePunchImpact(115.0, 52.0, 0.075, 0.22, noiseAmt = 0.35) }
    private val parrySamples by lazy { generateBell(listOf(880.0, 1320.0), 0.26, 0.24) }
    private val slipSamples by lazy { generateWhoosh(0.11, 0.16) }
    private val bellStartSamples by lazy { generateDoubleBell() }
    private val playerHitSamples by lazy { generatePunchImpact(130.0, 38.0, 0.18, 0.34, noiseAmt = 0.52) }
    private val whiffSamples by lazy { generateWhoosh(0.08, 0.11) }
    private val kickSamples by lazy { generateKickImpact() }
    private val slamSamples by lazy { generateSlamImpact() }
    private val skillSelectSamples by lazy { generateBell(listOf(659.25, 987.77), 0.14, 0.16) }
    private val victoryFanfareSamples by lazy { generateVictoryFanfare() }
    private val beastRoarSamples by lazy { generateBeastRoar() }
    private val biteSamples by lazy { generateBiteSnap() }
    private val lifeShieldSamples by lazy { generateLifeShieldChime() }
    private val shieldDeflectSamples by lazy { generateBell(listOf(784.0, 1174.66, 1568.0), 0.22, 0.26) }

    fun playJab() = play(jabSamples)
    fun playCross() = play(crossSamples)
    fun playUppercutKo() = play(koUppercutSamples)
    fun playBlock() = play(blockSamples)
    fun playParry() = play(parrySamples)
    fun playSlip() = play(slipSamples)
    fun playBell() = play(bellStartSamples)
    fun playPlayerHit() = play(playerHitSamples)
    fun playWhiff() = play(whiffSamples)
    fun playKick() = play(kickSamples)
    fun playSlam() = play(slamSamples)
    fun playSkillSelect() = play(skillSelectSamples)
    fun playVictoryFanfare() = play(victoryFanfareSamples)
    fun playBeastRoar() = play(beastRoarSamples)
    fun playBite() = play(biteSamples)
    fun playLifeShield() = play(lifeShieldSamples)
    fun playShieldDeflect() = play(shieldDeflectSamples)

    private fun play(samples: ShortArray) {
        if (!enabled) return
        if (activeTracks.get() >= 4) return
        activeTracks.incrementAndGet()
        executor.execute {
            try {
                runCatching {
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(samples.size * 2)
                        .build()
                    track.write(samples, 0, samples.size)
                    track.play()
                    val durationMs = (samples.size * 1000L / sampleRate) + 40L
                    Thread.sleep(durationMs)
                    track.stop()
                    track.release()
                }
            } finally {
                activeTracks.decrementAndGet()
            }
        }
    }

    private fun generatePunchImpact(
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        volume: Double,
        noiseAmt: Double,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val data = ShortArray(count)
        var phase = 0.0
        var seed = 42
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = (seed.toDouble() / 0x3fffffff) - 1.0
            val thump = sin(phase) * (1.0 - noiseAmt)
            val snap = noise * noiseAmt * exp(-t * 14.0)
            val env = exp(-t * 6.0)
            val value = (thump * env + snap) * volume
            data[i] = (value * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun generateWhoosh(durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val data = ShortArray(count)
        var seed = 99
        var last = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val raw = (seed.toDouble() / 0x3fffffff) - 1.0
            last = last * 0.72 + raw * 0.28
            val env = sin(t * PI)
            data[i] = (last * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun generateBell(freqs: List<Double>, durationSec: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val data = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val sec = i.toDouble() / sampleRate
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * sec)
            }
            val env = exp(-t * 4.5)
            data[i] = ((sum / freqs.size) * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return data
    }

    private fun generateDoubleBell(): ShortArray {
        val one = generateBell(listOf(1046.5, 1568.0, 2093.0), 0.16, 0.20)
        val gap = (sampleRate * 0.06).toInt()
        val combined = ShortArray(one.size * 2 + gap)
        System.arraycopy(one, 0, combined, 0, one.size)
        System.arraycopy(one, 0, combined, one.size + gap, one.size)
        return combined
    }

    private fun generateKoExplosion(): ShortArray {
        val impact = generatePunchImpact(190.0, 34.0, 0.48, 0.38, noiseAmt = 0.58)
        val bell = generateBell(listOf(987.7, 1480.0), 0.45, 0.16)
        val count = maxOf(impact.size, bell.size)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val a = if (i < impact.size) impact[i].toInt() else 0
            val b = if (i < bell.size) bell[i].toInt() else 0
            out[i] = (a + b).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateKickImpact(): ShortArray {
        val whoosh = generateWhoosh(0.08, 0.18)
        val snap = generatePunchImpact(240.0, 58.0, 0.16, 0.36, noiseAmt = 0.65)
        val out = ShortArray(whoosh.size + snap.size / 2)
        for (i in whoosh.indices) out[i] = whoosh[i]
        val offset = whoosh.size / 2
        for (i in snap.indices) {
            val idx = offset + i
            if (idx >= out.size) break
            out[idx] = (out[idx].toInt() + snap[i].toInt())
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSlamImpact(): ShortArray {
        val low = generatePunchImpact(140.0, 28.0, 0.34, 0.42, noiseAmt = 0.48)
        val crack = generatePunchImpact(360.0, 90.0, 0.12, 0.20, noiseAmt = 0.72)
        val out = ShortArray(low.size)
        for (i in low.indices) {
            val b = if (i < crack.size) crack[i].toInt() else 0
            out[i] = (low[i].toInt() + b)
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateVictoryFanfare(): ShortArray {
        val notes = listOf(
            generateBell(listOf(523.25, 659.25), 0.18, 0.18),
            generateBell(listOf(659.25, 783.99), 0.18, 0.18),
            generateBell(listOf(783.99, 1046.5), 0.22, 0.20),
            generateBell(listOf(1046.5, 1318.5, 1568.0), 0.52, 0.24),
        )
        val gap = (sampleRate * 0.04).toInt()
        val total = notes.sumOf { it.size } + gap * (notes.size - 1)
        val out = ShortArray(total)
        var pos = 0
        notes.forEachIndexed { idx, arr ->
            System.arraycopy(arr, 0, out, pos, arr.size)
            pos += arr.size + if (idx < notes.lastIndex) gap else 0
        }
        return out
    }

    private fun generateBeastRoar(): ShortArray {
        val durationSec = 0.55
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        var modPhase = 0.0
        var seed = 777
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val baseFreq = 128.0 - 52.0 * t
            modPhase += 2.0 * PI * 28.0 / sampleRate
            phase += 2.0 * PI * (baseFreq + sin(modPhase) * 14.0) / sampleRate
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = (seed.toDouble() / 0x3fffffff) - 1.0
            val growl = sin(phase) * 0.65 + noise * 0.35
            val env = sin(t * PI) * (0.75 + 0.25 * sin(modPhase))
            out[i] = (growl * env * 0.42 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateBiteSnap(): ShortArray {
        val crunch = generatePunchImpact(520.0, 68.0, 0.14, 0.42, noiseAmt = 0.78)
        val thud = generatePunchImpact(140.0, 40.0, 0.18, 0.32, noiseAmt = 0.45)
        val out = ShortArray(maxOf(crunch.size, thud.size))
        for (i in out.indices) {
            val a = if (i < crunch.size) crunch[i].toInt() else 0
            val b = if (i < thud.size) thud[i].toInt() else 0
            out[i] = (a + b).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateLifeShieldChime(): ShortArray {
        val parts = listOf(
            generateBell(listOf(523.25, 659.25), 0.14, 0.20),
            generateBell(listOf(659.25, 783.99), 0.14, 0.22),
            generateBell(listOf(1046.5, 1318.5), 0.34, 0.24),
        )
        val gap = (sampleRate * 0.025).toInt()
        val total = parts.sumOf { it.size } + gap * (parts.size - 1)
        val out = ShortArray(total)
        var pos = 0
        parts.forEachIndexed { idx, arr ->
            System.arraycopy(arr, 0, out, pos, arr.size)
            pos += arr.size + if (idx < parts.lastIndex) gap else 0
        }
        return out
    }

    fun release() {
        executor.shutdownNow()
    }
}
