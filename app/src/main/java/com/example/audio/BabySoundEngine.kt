package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency procedural baby sound synthesizer using AudioTrack PCM waveforms.
 * All tones use soft attack/release envelopes and gentle harmonics so there are
 * no harsh clicks, buzzing, or startling spikes.
 */
class BabySoundEngine {
    private val sampleRate = 24000
    private val executor = Executors.newFixedThreadPool(2)
    private val waveCache = ConcurrentHashMap<BabySoundType, ShortArray>()
    private val activeTracks = CopyOnWriteArrayList<AudioTrack>()

    @Volatile
    private var released = false

    fun warmUp() {
        executor.execute {
            BabySoundType.entries.forEach { type ->
                if (released) return@execute
                waveCache.getOrPut(type) { synthesize(type) }
            }
        }
    }

    fun play(type: BabySoundType, volume: Float) {
        if (released) return
        val safeVolume = volume.coerceIn(0f, 1f)
        if (safeVolume <= 0.01f) return

        executor.execute {
            if (released) return@execute
            val samples = waveCache.getOrPut(type) { synthesize(type) }
            playPcm(samples, safeVolume)
        }
    }

    /**
     * Immediately stops and releases all currently playing app audio.
     * Invoked when power/sleep keys are pressed or screen-off/shutdown broadcasts arrive.
     */
    fun silenceImmediately() {
        val snapshot = activeTracks.toList()
        activeTracks.clear()
        snapshot.forEach { track ->
            try {
                track.setVolume(0f)
                track.pause()
                track.flush()
                track.stop()
                track.release()
            } catch (_: IllegalStateException) {
                // Track already stopped or released.
            }
        }
    }

    fun release() {
        released = true
        silenceImmediately()
        executor.shutdownNow()
        waveCache.clear()
    }

    private fun playPcm(samples: ShortArray, volume: Float) {
        // Keep max concurrent voices bounded so mashing buttons stays pleasant.
        while (activeTracks.size >= MAX_VOICES) {
            val oldest = activeTracks.firstOrNull() ?: break
            activeTracks.remove(oldest)
            try {
                oldest.pause()
                oldest.stop()
                oldest.release()
            } catch (_: IllegalStateException) {
            }
        }

        val byteSize = samples.size * 2
        val track = try {
            AudioTrack.Builder()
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
                .setBufferSizeInBytes(byteSize)
                .build()
        } catch (_: Throwable) {
            return
        }

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            return
        }

        try {
            track.write(samples, 0, samples.size)
            track.setVolume(volume)
            activeTracks.add(track)
            track.setNotificationMarkerPosition(samples.size)
            track.setPlaybackPositionUpdateListener(
                object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack?) {
                        if (t != null) {
                            activeTracks.remove(t)
                            try {
                                t.stop()
                                t.release()
                            } catch (_: IllegalStateException) {
                            }
                        }
                    }

                    override fun onPeriodicNotification(t: AudioTrack?) = Unit
                }
            )
            track.play()
        } catch (_: IllegalStateException) {
            activeTracks.remove(track)
            track.release()
        }
    }

    private fun synthesize(type: BabySoundType): ShortArray = when (type) {
        BabySoundType.XYLOPHONE_DO -> renderXylophone(523.25)
        BabySoundType.XYLOPHONE_RE -> renderXylophone(587.33)
        BabySoundType.XYLOPHONE_MI -> renderXylophone(659.25)
        BabySoundType.XYLOPHONE_FA -> renderXylophone(698.46)
        BabySoundType.XYLOPHONE_SOL -> renderXylophone(783.99)
        BabySoundType.XYLOPHONE_LA -> renderXylophone(880.00)
        BabySoundType.XYLOPHONE_TI -> renderXylophone(987.77)
        BabySoundType.XYLOPHONE_HIGH_DO -> renderArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50), 0.065)
        BabySoundType.BUBBLE_POP -> renderBubblePop()
        BabySoundType.RUBBER_DUCK -> renderRubberDuck()
        BabySoundType.HAPPY_BOING -> renderBoing()
        BabySoundType.TWINKLE_BELL -> renderArpeggio(doubleArrayOf(1046.50, 1318.51, 1567.98), 0.075)
        BabySoundType.MUSIC_BOX -> renderArpeggio(doubleArrayOf(659.25, 783.99, 1046.50, 987.77, 783.99), 0.11)
        BabySoundType.RAINBOW_SWEEP -> renderRainbowSweep()
        BabySoundType.GIGGLE_CHIME -> renderGiggleChime()
        BabySoundType.SOFT_DRUM -> renderSoftBongo()
        BabySoundType.HARP_SPARKLE -> renderArpeggio(doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50), 0.055)
        BabySoundType.RATTLE_SHAKE -> renderRattleShake()
    }

    private fun renderXylophone(freq: Double): ShortArray {
        val duration = 0.42
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = smoothAttack(t, 0.006) * exp(-t * 7.8) * fadeOut(i, count)
            val tone =
                sin(2.0 * PI * freq * t) * 0.68 +
                    sin(2.0 * PI * freq * 2.0 * t) * 0.22 * exp(-t * 14.0) +
                    sin(2.0 * PI * freq * 3.98 * t) * 0.10 * exp(-t * 22.0)
            out[i] = toSample(tone * env * 0.68)
        }
        return out
    }

    private fun renderArpeggio(notes: DoubleArray, stepSec: Double): ShortArray {
        val noteDur = 0.34
        val totalDur = (notes.size - 1) * stepSec + noteDur
        val count = (totalDur * sampleRate).toInt()
        val mix = DoubleArray(count)
        notes.forEachIndexed { idx, freq ->
            val startIdx = (idx * stepSec * sampleRate).toInt()
            val len = (noteDur * sampleRate).toInt()
            for (j in 0 until len) {
                val dest = startIdx + j
                if (dest >= count) break
                val t = j.toDouble() / sampleRate
                val env = smoothAttack(t, 0.007) * exp(-t * 6.5) * fadeOut(j, len)
                mix[dest] += (sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 2.0 * t) * 0.24) * env
            }
        }
        val out = ShortArray(count)
        for (i in 0 until count) {
            out[i] = toSample(mix[i] * 0.42 * fadeOut(i, count))
        }
        return out
    }

    private fun renderBubblePop(): ShortArray {
        val duration = 0.22
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / duration
            val freq = 260.0 + 620.0 * p * p
            phase += 2.0 * PI * freq / sampleRate
            val env = smoothAttack(t, 0.005) * exp(-t * 16.0) * fadeOut(i, count)
            out[i] = toSample(sin(phase) * env * 0.72)
        }
        return out
    }

    private fun renderRubberDuck(): ShortArray {
        val duration = 0.34
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val burst = if (t < 0.16) t else (t - 0.18).coerceAtLeast(0.0)
            val active = if (t in 0.155..0.18) 0.12 else 1.0
            val freq = 640.0 + 180.0 * sin(2.0 * PI * 9.0 * burst) - 120.0 * (burst / 0.16).coerceAtMost(1.0)
            phase += 2.0 * PI * freq / sampleRate
            val localEnv = smoothAttack(burst, 0.008) * exp(-burst * 11.5)
            val nasal = sin(phase) * 0.62 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.13
            out[i] = toSample(nasal * localEnv * active * 0.52 * fadeOut(i, count))
        }
        return out
    }

    private fun renderBoing(): ShortArray {
        val duration = 0.42
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = 220.0 + 340.0 * (1.0 - exp(-t * 10.0)) + 45.0 * sin(2.0 * PI * 14.0 * t) * exp(-t * 3.0)
            phase += 2.0 * PI * freq / sampleRate
            val env = smoothAttack(t, 0.008) * exp(-t * 5.2) * fadeOut(i, count)
            val wave = sin(phase) * 0.78 + sin(phase * 2.0) * 0.18
            out[i] = toSample(wave * env * 0.62)
        }
        return out
    }

    private fun renderRainbowSweep(): ShortArray {
        val duration = 0.48
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val p = t / duration
            val freq = 360.0 + 760.0 * sin(PI * p * 0.85)
            phase += 2.0 * PI * freq / sampleRate
            val env = smoothAttack(t, 0.02) * (1.0 - p * 0.65) * fadeOut(i, count)
            val wave = sin(phase) * 0.7 + sin(phase * 1.5) * 0.25
            out[i] = toSample(wave * env * 0.46)
        }
        return out
    }

    private fun renderGiggleChime(): ShortArray {
        val notes = doubleArrayOf(783.99, 987.77, 880.00, 1174.66)
        return renderArpeggio(notes, 0.08)
    }

    private fun renderSoftBongo(): ShortArray {
        val duration = 0.28
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val freq = 195.0 - 75.0 * (1.0 - exp(-t * 18.0))
            phase += 2.0 * PI * freq / sampleRate
            val env = smoothAttack(t, 0.004) * exp(-t * 11.0) * fadeOut(i, count)
            out[i] = toSample((sin(phase) * 0.85 + sin(phase * 1.6) * 0.15) * env * 0.72)
        }
        return out
    }

    private fun renderRattleShake(): ShortArray {
        val duration = 0.30
        val count = (duration * sampleRate).toInt()
        val out = ShortArray(count)
        val rng = Random(42)
        var last = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val pulse = (0.45 + 0.55 * sin(2.0 * PI * 18.0 * t).coerceAtLeast(0.0))
            val env = smoothAttack(t, 0.01) * exp(-t * 5.8) * fadeOut(i, count)
            val noise = rng.nextDouble(-1.0, 1.0)
            // Simple gentle high-pass smoothing to sound like soft wooden shaker beads
            val filtered = (noise - last * 0.55) * 0.5
            last = noise
            val shimmer = sin(2.0 * PI * 1760.0 * t) * 0.18
            out[i] = toSample((filtered * pulse + shimmer * pulse) * env * 0.52)
        }
        return out
    }

    private fun smoothAttack(t: Double, attackSec: Double): Double =
        if (t < attackSec) t / attackSec else 1.0

    private fun fadeOut(index: Int, total: Int): Double {
        val tail = (sampleRate * 0.025).toInt().coerceAtLeast(1)
        val remaining = total - index
        return if (remaining < tail) remaining.toDouble() / tail else 1.0
    }

    private fun toSample(value: Double): Short =
        (value.coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt().toShort()

    private companion object {
        const val MAX_VOICES = 4
    }
}
