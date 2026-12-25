package com.example.game.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class Sfx {
    STEP, HIT, CRIT, MISS, HURT, GOLD, ITEM, DRINK, READ, DOOR, SECRET,
    TRAP, LEVEL_UP, STAIRS, BOSS, ZAP, DEATH, VICTORY, CLICK
}

class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile var enabled: Boolean = true

    fun play(sfx: Sfx) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val pcm = synth(sfx, sampleRate)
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
                    .setBufferSizeInBytes(maxOf(pcm.size * 2, 2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val ms = (pcm.size * 1000L / sampleRate) + 40L
                Thread.sleep(ms)
                track.release()
            }
        }
    }

    private fun synth(sfx: Sfx, sr: Int): ShortArray = when (sfx) {
        Sfx.STEP -> tone(sr, 0.035f, 150f, 95f, noise = 0.25f, vol = 0.14f)
        Sfx.CLICK -> tone(sr, 0.03f, 620f, 440f, square = true, vol = 0.12f)
        Sfx.HIT -> tone(sr, 0.09f, 220f, 80f, noise = 0.45f, vol = 0.28f)
        Sfx.CRIT -> concat(
            tone(sr, 0.06f, 520f, 280f, square = true, vol = 0.26f),
            tone(sr, 0.11f, 260f, 70f, noise = 0.5f, vol = 0.3f)
        )
        Sfx.MISS -> tone(sr, 0.07f, 380f, 190f, vol = 0.12f)
        Sfx.HURT -> tone(sr, 0.14f, 170f, 65f, square = true, noise = 0.3f, vol = 0.32f)
        Sfx.GOLD -> concat(
            tone(sr, 0.05f, 987f, 987f, square = true, vol = 0.18f),
            tone(sr, 0.11f, 1318f, 1318f, square = true, vol = 0.2f)
        )
        Sfx.ITEM -> tone(sr, 0.08f, 540f, 760f, square = true, vol = 0.18f)
        Sfx.DRINK -> concat(
            tone(sr, 0.06f, 320f, 520f, vol = 0.22f),
            tone(sr, 0.08f, 440f, 680f, vol = 0.22f)
        )
        Sfx.READ -> concat(
            tone(sr, 0.07f, 440f, 660f, vol = 0.2f),
            tone(sr, 0.1f, 660f, 880f, vol = 0.22f)
        )
        Sfx.DOOR -> tone(sr, 0.1f, 180f, 110f, noise = 0.4f, vol = 0.2f)
        Sfx.SECRET -> concat(
            tone(sr, 0.07f, 523f, 523f, square = true, vol = 0.18f),
            tone(sr, 0.07f, 659f, 659f, square = true, vol = 0.18f),
            tone(sr, 0.14f, 784f, 1046f, square = true, vol = 0.2f)
        )
        Sfx.TRAP -> tone(sr, 0.16f, 300f, 90f, square = true, noise = 0.35f, vol = 0.28f)
        Sfx.ZAP -> tone(sr, 0.13f, 980f, 240f, square = true, noise = 0.2f, vol = 0.2f)
        Sfx.STAIRS -> concat(
            tone(sr, 0.08f, 440f, 392f, square = true, vol = 0.16f),
            tone(sr, 0.08f, 349f, 293f, square = true, vol = 0.16f),
            tone(sr, 0.12f, 261f, 196f, square = true, vol = 0.18f)
        )
        Sfx.LEVEL_UP -> concat(
            tone(sr, 0.08f, 523f, 523f, square = true, vol = 0.2f),
            tone(sr, 0.08f, 659f, 659f, square = true, vol = 0.2f),
            tone(sr, 0.08f, 784f, 784f, square = true, vol = 0.2f),
            tone(sr, 0.22f, 1046f, 1046f, square = true, vol = 0.24f)
        )
        Sfx.BOSS -> concat(
            tone(sr, 0.18f, 146f, 130f, square = true, vol = 0.24f),
            tone(sr, 0.28f, 110f, 73f, square = true, noise = 0.15f, vol = 0.28f)
        )
        Sfx.DEATH -> concat(
            tone(sr, 0.18f, 293f, 220f, square = true, vol = 0.22f),
            tone(sr, 0.18f, 220f, 165f, square = true, vol = 0.22f),
            tone(sr, 0.35f, 146f, 65f, square = true, noise = 0.1f, vol = 0.24f)
        )
        Sfx.VICTORY -> concat(
            tone(sr, 0.1f, 523f, 523f, square = true, vol = 0.22f),
            tone(sr, 0.1f, 659f, 659f, square = true, vol = 0.22f),
            tone(sr, 0.1f, 784f, 784f, square = true, vol = 0.22f),
            tone(sr, 0.1f, 659f, 659f, square = true, vol = 0.2f),
            tone(sr, 0.34f, 1046f, 1046f, square = true, vol = 0.26f)
        )
    }

    private fun tone(
        sr: Int,
        durationSec: Float,
        fStart: Float,
        fEnd: Float,
        square: Boolean = false,
        noise: Float = 0f,
        vol: Float = 0.25f
    ): ShortArray {
        val n = (sr * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toFloat() / n
            val freq = fStart + (fEnd - fStart) * t
            phase += 2.0 * PI * freq / sr
            val wave = if (square) (if (sin(phase) >= 0) 0.7 else -0.7) else sin(phase)
            val mixed = if (noise > 0f) {
                wave * (1f - noise) + (Random.nextFloat() * 2f - 1f) * noise
            } else wave
            val env = (1f - t).coerceIn(0f, 1f) * if (t < 0.05f) t / 0.05f else 1f
            out[i] = (mixed * env * vol * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun concat(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val out = ShortArray(total)
        var pos = 0
        for (a in arrays) {
            a.copyInto(out, pos)
            pos += a.size
        }
        return out
    }
}
