package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Ultra-low-latency offline sound effects engine backed by Android SoundPool.
 * All sounds are synthesized once into lightweight cached WAV files so button taps,
 * moves, draws, and the rich polyphonic winner fanfare play with instant response.
 */
class KidsAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundEnabled: Boolean = true

    private var soundPool: SoundPool? = null

    @Volatile
    private var clickSoundId: Int = 0
    @Volatile
    private var lionMoveSoundId: Int = 0
    @Volatile
    private var pandaMoveSoundId: Int = 0
    @Volatile
    private var winFanfareSoundId: Int = 0
    @Volatile
    private var drawSoundId: Int = 0

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            scope.launch {
                val dir = File(appContext.cacheDir, "happy_ttt_sfx").apply { mkdirs() }
                clickSoundId = loadSynthSound(pool, File(dir, "click.wav")) {
                    synthesizeNotes(
                        listOf(ToneSpec(freq = 680.0, durationMs = 38, volume = 0.34, glideToFreq = 920.0))
                    )
                }
                lionMoveSoundId = loadSynthSound(pool, File(dir, "lion_move.wav")) {
                    synthesizeNotes(
                        listOf(
                            ToneSpec(freq = 523.25, durationMs = 55, volume = 0.38),
                            ToneSpec(freq = 659.25, durationMs = 90, volume = 0.40)
                        )
                    )
                }
                pandaMoveSoundId = loadSynthSound(pool, File(dir, "panda_move.wav")) {
                    synthesizeNotes(
                        listOf(
                            ToneSpec(freq = 587.33, durationMs = 55, volume = 0.38),
                            ToneSpec(freq = 783.99, durationMs = 90, volume = 0.40)
                        )
                    )
                }
                drawSoundId = loadSynthSound(pool, File(dir, "draw.wav")) {
                    synthesizeNotes(
                        listOf(
                            ToneSpec(freq = 440.0, durationMs = 110, volume = 0.34),
                            ToneSpec(freq = 392.0, durationMs = 110, volume = 0.32),
                            ToneSpec(freq = 493.88, durationMs = 180, volume = 0.35)
                        )
                    )
                }
                winFanfareSoundId = loadSynthSound(pool, File(dir, "win_fanfare_v2.wav")) {
                    synthesizeWinFanfare()
                }
            }
        } catch (_: Throwable) {
            // Gracefully ignore in headless unit test environments
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
    }

    fun playButtonClick() {
        playLoaded(clickSoundId, 0.85f)
    }

    fun playLionMove() {
        playLoaded(lionMoveSoundId, 0.95f)
    }

    fun playPandaMove() {
        playLoaded(pandaMoveSoundId, 0.95f)
    }

    fun playWinFanfare() {
        playLoaded(winFanfareSoundId, 1.0f)
    }

    fun playDrawSound() {
        playLoaded(drawSoundId, 0.90f)
    }

    private fun playLoaded(soundId: Int, volume: Float) {
        if (!soundEnabled || soundId == 0) return
        try {
            soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
        } catch (_: Throwable) {
            // Safe fallback
        }
    }

    private fun loadSynthSound(pool: SoundPool, file: File, generator: () -> ShortArray): Int {
        return try {
            if (!file.exists() || file.length() < 64L) {
                val pcm = generator()
                writeWavFile(file, pcm, sampleRate)
            }
            pool.load(file.absolutePath, 1)
        } catch (_: Throwable) {
            0
        }
    }

    private data class ToneSpec(
        val freq: Double,
        val durationMs: Int,
        val volume: Double = 0.34,
        val glideToFreq: Double? = null
    )

    private fun synthesizeNotes(notes: List<ToneSpec>): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        if (totalSamples <= 0) return ShortArray(0)

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (sampleRate * note.durationMs) / 1000
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count.coerceAtLeast(1)
                val currentFreq = if (note.glideToFreq != null) {
                    note.freq + (note.glideToFreq - note.freq) * progress
                } else {
                    note.freq
                }
                phase += 2.0 * PI * currentFreq / sampleRate

                val attack = (i.toDouble() / (sampleRate * 0.005)).coerceAtMost(1.0)
                val decay = exp(-progress * 3.6)
                val fadeOut = ((count - i).toDouble() / (sampleRate * 0.010)).coerceAtMost(1.0)
                val env = attack * decay * fadeOut

                val wave = sin(phase) + 0.24 * sin(2.0 * phase)
                val sample = (wave * note.volume * env * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[offset + i] = sample.toShort()
            }
            offset += count
        }
        return pcm
    }

    private fun synthesizeWinFanfare(): ShortArray {
        val totalDurationMs = 1850
        val totalSamples = (sampleRate * totalDurationMs) / 1000
        val mix = DoubleArray(totalSamples)

        // 1. Celebratory upbeat victory melody
        addPolyNote(mix, startMs = 0, durationMs = 115, freq = 523.25, volume = 0.36, style = VoiceStyle.FANFARE)
        addPolyNote(mix, startMs = 105, durationMs = 115, freq = 659.25, volume = 0.37, style = VoiceStyle.FANFARE)
        addPolyNote(mix, startMs = 210, durationMs = 115, freq = 783.99, volume = 0.39, style = VoiceStyle.FANFARE)
        addPolyNote(mix, startMs = 315, durationMs = 240, freq = 1046.50, volume = 0.44, style = VoiceStyle.FANFARE)

        addPolyNote(mix, startMs = 560, durationMs = 105, freq = 783.99, volume = 0.35, style = VoiceStyle.FANFARE)
        addPolyNote(mix, startMs = 660, durationMs = 105, freq = 880.00, volume = 0.37, style = VoiceStyle.FANFARE)
        addPolyNote(mix, startMs = 760, durationMs = 105, freq = 987.77, volume = 0.39, style = VoiceStyle.FANFARE)
        addPolyNote(mix, startMs = 860, durationMs = 920, freq = 1046.50, volume = 0.46, style = VoiceStyle.VICTORY_LEAD)

        // 2. Warm harmony chords underneath
        listOf(261.63, 329.63, 392.00).forEach { f ->
            addPolyNote(mix, startMs = 0, durationMs = 520, freq = f, volume = 0.14, style = VoiceStyle.WARM_CHORD)
        }
        listOf(349.23, 440.00).forEach { f ->
            addPolyNote(mix, startMs = 560, durationMs = 200, freq = f, volume = 0.13, style = VoiceStyle.WARM_CHORD)
        }
        listOf(392.00, 493.88, 587.33).forEach { f ->
            addPolyNote(mix, startMs = 755, durationMs = 130, freq = f, volume = 0.14, style = VoiceStyle.WARM_CHORD)
        }
        listOf(261.63, 329.63, 392.00, 523.25, 659.25, 783.99).forEach { f ->
            addPolyNote(mix, startMs = 860, durationMs = 940, freq = f, volume = 0.13, style = VoiceStyle.WARM_CHORD)
        }

        // 3. Cheerful party-popper burst
        addPartyPop(mix, startMs = 855, volume = 0.28)

        // 4. Shimmering ascending star-bell glissando
        val sparkleNotes = doubleArrayOf(1046.50, 1318.51, 1567.98, 1975.53, 2093.00, 2637.02, 3135.96)
        sparkleNotes.forEachIndexed { idx, freq ->
            addPolyNote(
                mix = mix,
                startMs = 890 + idx * 72,
                durationMs = 420,
                freq = freq,
                volume = 0.17,
                style = VoiceStyle.SPARKLE_BELL
            )
        }

        return ShortArray(totalSamples) { i ->
            val limited = tanh(mix[i] * 1.15)
            (limited * 0.92 * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private enum class VoiceStyle {
        FANFARE,
        VICTORY_LEAD,
        WARM_CHORD,
        SPARKLE_BELL
    }

    private fun addPolyNote(
        mix: DoubleArray,
        startMs: Int,
        durationMs: Int,
        freq: Double,
        volume: Double,
        style: VoiceStyle
    ) {
        val startIdx = (sampleRate * startMs) / 1000
        val count = (sampleRate * durationMs) / 1000
        if (startIdx >= mix.size || count <= 0) return
        val endIdx = minOf(mix.size, startIdx + count)

        var phase = 0.0
        for (idx in startIdx until endIdx) {
            val i = idx - startIdx
            val progress = i.toDouble() / count
            val t = i.toDouble() / sampleRate

            val instFreq = if (style == VoiceStyle.VICTORY_LEAD && progress > 0.18) {
                freq * (1.0 + 0.008 * sin(2.0 * PI * 5.6 * t))
            } else {
                freq
            }
            phase += 2.0 * PI * instFreq / sampleRate

            val env = when (style) {
                VoiceStyle.FANFARE -> {
                    val atk = (i / (sampleRate * 0.007)).coerceAtMost(1.0)
                    val dec = exp(-progress * 2.6)
                    val rel = ((count - i) / (sampleRate * 0.015)).coerceAtMost(1.0)
                    atk * dec * rel
                }
                VoiceStyle.VICTORY_LEAD -> {
                    val atk = (i / (sampleRate * 0.012)).coerceAtMost(1.0)
                    val dec = exp(-progress * 1.45)
                    val rel = ((count - i) / (sampleRate * 0.06)).coerceAtMost(1.0)
                    atk * dec * rel
                }
                VoiceStyle.WARM_CHORD -> {
                    val atk = (i / (sampleRate * 0.025)).coerceAtMost(1.0)
                    val dec = exp(-progress * 1.6)
                    val rel = ((count - i) / (sampleRate * 0.05)).coerceAtMost(1.0)
                    atk * dec * rel
                }
                VoiceStyle.SPARKLE_BELL -> {
                    val atk = (i / (sampleRate * 0.004)).coerceAtMost(1.0)
                    val dec = exp(-progress * 4.5)
                    atk * dec
                }
            }

            val wave = when (style) {
                VoiceStyle.FANFARE -> {
                    sin(phase) + 0.34 * sin(2.0 * phase) + 0.14 * sin(3.0 * phase)
                }
                VoiceStyle.VICTORY_LEAD -> {
                    sin(phase) + 0.38 * sin(2.0 * phase) + 0.18 * sin(3.0 * phase) + 0.08 * sin(4.0 * phase)
                }
                VoiceStyle.WARM_CHORD -> {
                    sin(phase) + 0.18 * sin(2.0 * phase)
                }
                VoiceStyle.SPARKLE_BELL -> {
                    sin(phase) + 0.42 * sin(2.756 * phase) * exp(-progress * 6.0)
                }
            }

            mix[idx] += wave * volume * env
        }
    }

    private fun addPartyPop(mix: DoubleArray, startMs: Int, volume: Double) {
        val startIdx = (sampleRate * startMs) / 1000
        val count = (sampleRate * 110) / 1000
        if (startIdx >= mix.size || count <= 0) return
        val endIdx = minOf(mix.size, startIdx + count)

        val rng = Random(2026)
        var phase = 0.0
        for (idx in startIdx until endIdx) {
            val i = idx - startIdx
            val progress = i.toDouble() / count
            val popFreq = 160.0 + 460.0 * (1.0 - exp(-progress * 8.0))
            phase += 2.0 * PI * popFreq / sampleRate
            val popBody = sin(phase) * exp(-progress * 9.0)
            val fizz = (rng.nextDouble() * 2.0 - 1.0) * exp(-progress * 11.0) * 0.35
            mix[idx] += (popBody + fizz) * volume
        }
    }

    private fun writeWavFile(file: File, pcm: ShortArray, rate: Int) {
        val dataSize = pcm.size * 2
        val byteRate = rate * 2
        val out = ByteArrayOutputStream(44 + dataSize)

        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }

        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeIntLE(36 + dataSize)
        out.write("WAVE".toByteArray(Charsets.US_ASCII))
        out.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeIntLE(16) // PCM chunk size
        writeShortLE(1) // PCM format
        writeShortLE(1) // Mono
        writeIntLE(rate)
        writeIntLE(byteRate)
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        out.write("data".toByteArray(Charsets.US_ASCII))
        writeIntLE(dataSize)

        for (sample in pcm) {
            writeShortLE(sample.toInt())
        }

        FileOutputStream(file).use { fos ->
            fos.write(out.toByteArray())
        }
    }

    fun release() {
        scope.cancel()
        try {
            soundPool?.release()
        } catch (_: Throwable) {
            // Safe cleanup
        }
        soundPool = null
    }
}
