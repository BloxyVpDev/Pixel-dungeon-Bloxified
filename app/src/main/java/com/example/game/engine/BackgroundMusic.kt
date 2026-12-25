package com.example.game.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.ScreenState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

enum class MusicTrack {
    NONE,
    MENU,
    DUNGEON,
    BOSS
}

/**
 * 100% offline procedural background music engine.
 * Synthesizes warm, looping multi-voice fantasy tracks (harp/lute arpeggios,
 * soft flute lead with vibrato, warm bass, and subtle cavern echo) streamed
 * to [AudioTrack] in MODE_STREAM so playback is seamless and low-memory.
 */
class BackgroundMusic {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    @Volatile private var enabled: Boolean = true
    @Volatile private var paused: Boolean = false
    @Volatile private var desiredTrack: MusicTrack = MusicTrack.NONE
    @Volatile private var released: Boolean = false

    val currentTrack: MusicTrack
        get() = desiredTrack

    fun setEnabled(enabled: Boolean) {
        if (this.enabled == enabled) return
        this.enabled = enabled
        updatePlaybackState()
    }

    fun setTrack(track: MusicTrack) {
        if (desiredTrack == track) return
        desiredTrack = track
        updatePlaybackState()
    }

    fun pause() {
        if (paused) return
        paused = true
        updatePlaybackState()
    }

    fun resume() {
        if (!paused) return
        paused = false
        updatePlaybackState()
    }

    fun release() {
        released = true
        desiredTrack = MusicTrack.NONE
        stopStream()
        scope.cancel()
    }

    @Synchronized
    private fun updatePlaybackState() {
        val shouldPlay = !released && enabled && !paused && desiredTrack != MusicTrack.NONE
        if (shouldPlay) {
            if (playJob?.isActive != true) {
                startStream()
            }
        } else {
            stopStream()
        }
    }

    private fun startStream() {
        stopStream()
        playJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf * 2, 16384))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                val chunkSize = 1024
                val buffer = ShortArray(chunkSize)
                val synth = TrackSynth(sampleRate)
                var activeTrack = desiredTrack
                var fade = 0f
                synth.load(activeTrack)

                while (isActive && !released && enabled && !paused && desiredTrack != MusicTrack.NONE) {
                    val target = desiredTrack
                    var switching = target != activeTrack
                    var targetFade = if (switching) 0f else 1f

                    for (i in 0 until chunkSize) {
                        fade += (targetFade - fade) * 0.0022f
                        if (switching && fade < 0.01f) {
                            activeTrack = target
                            synth.load(activeTrack)
                            switching = false
                            targetFade = 1f
                        }
                        val sample = synth.nextSample() * fade
                        val limited = tanh((sample * 1.15f).toDouble()).toFloat()
                        buffer[i] = (limited * MASTER_GAIN * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }

                    val written = track.write(buffer, 0, chunkSize)
                    if (written < 0) break
                }
            } catch (_: Throwable) {
                // Swallow audio hardware errors (e.g., JVM unit tests or transient focus loss)
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.release()
                }
            }
        }
    }

    private fun stopStream() {
        val job = playJob
        playJob = null
        job?.cancel()
    }

    companion object {
        private const val MASTER_GAIN = 0.24f

        fun selectTrack(screen: ScreenState, hasBoss: Boolean): MusicTrack = when (screen) {
            ScreenState.TITLE,
            ScreenState.HERO_SELECT,
            ScreenState.GAME_OVER,
            ScreenState.VICTORY -> MusicTrack.MENU
            ScreenState.PLAYING -> if (hasBoss) MusicTrack.BOSS else MusicTrack.DUNGEON
        }
    }
}

private data class NoteStep(val midi: Int, val holdSteps: Int = 1)

private class MusicScore(
    val bpm: Float,
    val stepsPerBeat: Int,
    val totalBars: Int,
    val melody: List<Pair<Int, NoteStep>>, // stepIndex -> note
    val arp: List<Int>,                     // 1 MIDI note per step (0 = rest)
    val bass: List<Pair<Int, NoteStep>>,    // stepIndex -> note
    val percussive: Boolean,
    val echoWet: Float,
    val echoFeedback: Float,
    val leadGain: Float,
    val arpGain: Float,
    val bassGain: Float
) {
    val stepsPerBar: Int = stepsPerBeat * 4
    val totalSteps: Int = stepsPerBar * totalBars
    val melodyMap: Map<Int, NoteStep> = melody.toMap()
    val bassMap: Map<Int, NoteStep> = bass.toMap()
}

private class TrackSynth(private val sr: Int) {
    private var score: MusicScore = MusicLibrary.MENU
    private var sampleInStep = 0
    private var samplesPerStep = 1
    private var stepIndex = 0
    private var globalSample = 0L

    // Voices
    private var leadFreq = 0.0
    private var leadPhase = 0.0
    private var leadAge = 0
    private var leadDur = 1

    private var arpFreq = 0.0
    private var arpPhase = 0.0
    private var arpAge = 0
    private var arpDecay = 6.0f

    private var bassFreq = 0.0
    private var bassPhase = 0.0
    private var bassAge = 0
    private var bassDur = 1

    private var kickAge = 999999
    private var hatAge = 999999
    private val rng = Random(42)

    // Simple circular echo buffer (~260ms at 22050Hz)
    private val delayBuf = FloatArray((sr * 0.26f).toInt().coerceAtLeast(1))
    private var delayPos = 0

    fun load(track: MusicTrack) {
        score = when (track) {
            MusicTrack.MENU -> MusicLibrary.MENU
            MusicTrack.DUNGEON -> MusicLibrary.DUNGEON
            MusicTrack.BOSS -> MusicLibrary.BOSS
            MusicTrack.NONE -> MusicLibrary.MENU
        }
        val secPerStep = 60.0 / (score.bpm * score.stepsPerBeat)
        samplesPerStep = (secPerStep * sr).toInt().coerceAtLeast(64)
        sampleInStep = 0
        stepIndex = 0
        leadAge = leadDur
        arpAge = sr
        bassAge = bassDur
        kickAge = sr
        hatAge = sr
        delayBuf.fill(0f)
        delayPos = 0
    }

    fun nextSample(): Float {
        if (sampleInStep == 0) {
            triggerStep(stepIndex)
        }

        // --- Lead (warm flute/ocarina with subtle vibrato) ---
        var lead = 0f
        if (leadFreq > 0.0 && leadAge < leadDur) {
            val t = leadAge.toFloat() / leadDur.coerceAtLeast(1)
            val vib = sin(2.0 * PI * 5.2 * globalSample / sr) * 0.0045
            leadPhase += 2.0 * PI * leadFreq * (1.0 + vib) / sr
            val fundamental = sin(leadPhase)
            val harmonic2 = sin(leadPhase * 2.0) * 0.18
            val harmonic3 = sin(leadPhase * 3.0) * 0.06
            val attack = (leadAge / (sr * 0.045f)).coerceIn(0f, 1f)
            val release = ((1f - t) / 0.28f).coerceIn(0f, 1f)
            val env = attack * release
            lead = ((fundamental + harmonic2 + harmonic3) * env * score.leadGain).toFloat()
            leadAge++
        }

        // --- Harp / Lute Arpeggio (plucked triangle + overtone) ---
        var arp = 0f
        if (arpFreq > 0.0) {
            val sec = arpAge.toFloat() / sr
            if (sec < 1.2f) {
                arpPhase += 2.0 * PI * arpFreq / sr
                val tri = triangle(arpPhase)
                val pluck = sin(arpPhase * 2.0) * 0.22 * exp(-sec * 12f)
                val attack = (arpAge / (sr * 0.008f)).coerceIn(0f, 1f)
                val env = attack * exp(-sec * arpDecay)
                arp = ((tri * 0.8 + pluck) * env * score.arpGain).toFloat()
                arpAge++
            }
        }

        // --- Warm Bass (mellow sine + soft triangle) ---
        var bass = 0f
        if (bassFreq > 0.0 && bassAge < bassDur) {
            val t = bassAge.toFloat() / bassDur.coerceAtLeast(1)
            bassPhase += 2.0 * PI * bassFreq / sr
            val wave = sin(bassPhase) * 0.72 + triangle(bassPhase) * 0.28
            val attack = (bassAge / (sr * 0.02f)).coerceIn(0f, 1f)
            val sustain = if (score.percussive) exp(-t * 2.6f) else (1f - t * 0.45f)
            val release = ((1f - t) / 0.12f).coerceIn(0f, 1f)
            bass = (wave * attack * sustain * release * score.bassGain).toFloat()
            bassAge++
        }

        // --- Optional subtle percussion (BOSS track) ---
        var perc = 0f
        if (score.percussive) {
            if (kickAge < (sr * 0.14f).toInt()) {
                val sec = kickAge.toFloat() / sr
                val f = 105f * exp(-sec * 24f) + 38f
                val k = sin(2.0 * PI * f * sec).toFloat() * exp(-sec * 22f)
                perc += k * 0.36f
                kickAge++
            }
            if (hatAge < (sr * 0.045f).toInt()) {
                val sec = hatAge.toFloat() / sr
                val n = (rng.nextFloat() * 2f - 1f) * exp(-sec * 65f)
                perc += n * 0.09f
                hatAge++
            }
        }

        val dry = lead + arp + bass + perc

        // Subtle cavern echo on melodic voices
        val delayed = delayBuf[delayPos]
        delayBuf[delayPos] = (lead + arp * 0.85f) + delayed * score.echoFeedback
        delayPos = (delayPos + 1) % delayBuf.size

        sampleInStep++
        if (sampleInStep >= samplesPerStep) {
            sampleInStep = 0
            stepIndex = (stepIndex + 1) % score.totalSteps
        }
        globalSample++

        return dry + delayed * score.echoWet
    }

    private fun triggerStep(step: Int) {
        score.melodyMap[step]?.let { note ->
            if (note.midi > 0) {
                leadFreq = midiToFreq(note.midi)
                leadAge = 0
                leadDur = (note.holdSteps * samplesPerStep * 1.08f).toInt().coerceAtLeast(1)
            }
        }

        val arpMidi = score.arp.getOrElse(step) { 0 }
        if (arpMidi > 0) {
            arpFreq = midiToFreq(arpMidi)
            arpAge = 0
            arpDecay = if (score.percussive) 9.5f else 5.0f
        }

        score.bassMap[step]?.let { note ->
            if (note.midi > 0) {
                bassFreq = midiToFreq(note.midi)
                bassAge = 0
                bassDur = (note.holdSteps * samplesPerStep).toInt().coerceAtLeast(1)
            }
        }

        if (score.percussive) {
            val beatInBar = step % score.stepsPerBar
            if (beatInBar % 4 == 0 || beatInBar == 10 || beatInBar == 14) kickAge = 0
            if (beatInBar % 2 == 1) hatAge = 0
        }
    }

    private fun triangle(phase: Double): Double {
        val norm = (phase / (2.0 * PI)) % 1.0
        val p = if (norm < 0) norm + 1.0 else norm
        return 4.0 * abs(p - 0.5) - 1.0
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)
}

private object MusicLibrary {
    // 8-bar serene D-minor / Dorian title theme (~74 BPM, 2 steps per beat = 64 steps)
    val MENU: MusicScore by lazy {
        val chords = listOf(
            listOf(50, 57, 62, 65, 69, 65, 62, 57), // Dm
            listOf(46, 53, 58, 62, 65, 62, 58, 53), // Bb
            listOf(48, 55, 60, 64, 67, 64, 60, 55), // C
            listOf(45, 52, 57, 60, 64, 60, 57, 52), // Am
            listOf(50, 57, 62, 65, 69, 65, 62, 57), // Dm
            listOf(53, 60, 65, 69, 72, 69, 65, 60), // F
            listOf(43, 50, 55, 58, 62, 58, 55, 50), // Gm
            listOf(45, 52, 55, 61, 64, 61, 55, 52)  // A7
        )
        val arp = chords.flatten()
        val bass = listOf(
            0 to NoteStep(38, 8),
            8 to NoteStep(34, 8),
            16 to NoteStep(36, 8),
            24 to NoteStep(33, 8),
            32 to NoteStep(38, 8),
            40 to NoteStep(41, 8),
            48 to NoteStep(31, 8),
            56 to NoteStep(33, 8)
        )
        val melody = listOf(
            // Bar 1 (Dm)
            0 to NoteStep(74, 3), 3 to NoteStep(72, 1), 4 to NoteStep(69, 4),
            // Bar 2 (Bb)
            8 to NoteStep(70, 3), 11 to NoteStep(69, 1), 12 to NoteStep(65, 4),
            // Bar 3 (C)
            16 to NoteStep(67, 2), 18 to NoteStep(69, 2), 20 to NoteStep(72, 4),
            // Bar 4 (Am)
            24 to NoteStep(69, 6), 30 to NoteStep(64, 2),
            // Bar 5 (Dm)
            32 to NoteStep(74, 3), 35 to NoteStep(76, 1), 36 to NoteStep(77, 4),
            // Bar 6 (F)
            40 to NoteStep(76, 2), 42 to NoteStep(72, 2), 44 to NoteStep(69, 4),
            // Bar 7 (Gm)
            48 to NoteStep(70, 3), 51 to NoteStep(67, 1), 52 to NoteStep(69, 2), 54 to NoteStep(67, 2),
            // Bar 8 (A7)
            56 to NoteStep(64, 4), 60 to NoteStep(61, 2), 62 to NoteStep(64, 2)
        )
        MusicScore(
            bpm = 74f,
            stepsPerBeat = 2,
            totalBars = 8,
            melody = melody,
            arp = arp,
            bass = bass,
            percussive = false,
            echoWet = 0.28f,
            echoFeedback = 0.34f,
            leadGain = 0.34f,
            arpGain = 0.26f,
            bassGain = 0.30f
        )
    }

    // 8-bar atmospheric A-minor cavern exploration theme (~92 BPM, 2 steps per beat = 64 steps)
    val DUNGEON: MusicScore by lazy {
        val arp = listOf(
            // Bar 1 Am
            57, 60, 64, 0, 60, 64, 69, 0,
            // Bar 2 Em
            52, 55, 59, 0, 55, 59, 64, 0,
            // Bar 3 F
            53, 57, 60, 0, 57, 60, 65, 0,
            // Bar 4 G
            55, 59, 62, 0, 59, 62, 67, 0,
            // Bar 5 Am
            57, 64, 69, 0, 64, 60, 57, 0,
            // Bar 6 Dm
            50, 57, 62, 0, 65, 62, 57, 0,
            // Bar 7 F
            53, 60, 65, 0, 64, 60, 57, 0,
            // Bar 8 E
            52, 56, 59, 64, 59, 56, 52, 0
        )
        val bass = listOf(
            0 to NoteStep(45, 4), 4 to NoteStep(40, 4),
            8 to NoteStep(40, 4), 12 to NoteStep(35, 4),
            16 to NoteStep(41, 4), 20 to NoteStep(36, 4),
            24 to NoteStep(43, 4), 28 to NoteStep(38, 4),
            32 to NoteStep(45, 6), 38 to NoteStep(43, 2),
            40 to NoteStep(38, 4), 44 to NoteStep(41, 4),
            48 to NoteStep(41, 4), 52 to NoteStep(38, 4),
            56 to NoteStep(40, 6), 62 to NoteStep(44, 2)
        )
        val melody = listOf(
            // Gentle wandering cavern motif with breathing room
            0 to NoteStep(72, 2), 2 to NoteStep(71, 2), 4 to NoteStep(69, 4),
            10 to NoteStep(71, 2), 12 to NoteStep(72, 2), 14 to NoteStep(67, 2),
            16 to NoteStep(69, 3), 19 to NoteStep(65, 1), 20 to NoteStep(67, 4),
            28 to NoteStep(64, 4),
            32 to NoteStep(76, 3), 35 to NoteStep(74, 1), 36 to NoteStep(72, 4),
            40 to NoteStep(74, 2), 42 to NoteStep(77, 2), 44 to NoteStep(74, 4),
            48 to NoteStep(72, 2), 50 to NoteStep(69, 2), 52 to NoteStep(65, 4),
            56 to NoteStep(68, 3), 59 to NoteStep(71, 1), 60 to NoteStep(68, 4)
        )
        MusicScore(
            bpm = 92f,
            stepsPerBeat = 2,
            totalBars = 8,
            melody = melody,
            arp = arp,
            bass = bass,
            percussive = false,
            echoWet = 0.24f,
            echoFeedback = 0.30f,
            leadGain = 0.27f,
            arpGain = 0.24f,
            bassGain = 0.26f
        )
    }

    // 4-bar urgent E-harmonic-minor boss theme (~128 BPM, 4 steps per beat = 64 steps)
    val BOSS: MusicScore by lazy {
        val arp = listOf(
            // Bar 1 Em
            52, 55, 59, 64, 52, 55, 59, 67, 52, 55, 59, 64, 59, 55, 52, 55,
            // Bar 2 C
            48, 52, 55, 60, 48, 52, 55, 64, 48, 52, 55, 60, 55, 52, 48, 52,
            // Bar 3 Am / D#dim tension
            45, 48, 52, 57, 45, 48, 52, 60, 47, 51, 54, 59, 54, 51, 47, 51,
            // Bar 4 B7 -> Em turnaround
            47, 51, 54, 59, 47, 54, 57, 63, 52, 55, 59, 64, 67, 64, 59, 55
        )
        val bass = listOf(
            0 to NoteStep(40, 2), 4 to NoteStep(40, 2), 8 to NoteStep(40, 2), 12 to NoteStep(43, 2), 14 to NoteStep(42, 2),
            16 to NoteStep(36, 2), 20 to NoteStep(36, 2), 24 to NoteStep(36, 2), 28 to NoteStep(40, 2), 30 to NoteStep(39, 2),
            32 to NoteStep(33, 2), 36 to NoteStep(33, 2), 40 to NoteStep(35, 2), 44 to NoteStep(35, 2),
            48 to NoteStep(35, 2), 52 to NoteStep(35, 2), 56 to NoteStep(40, 4), 60 to NoteStep(43, 2), 62 to NoteStep(47, 2)
        )
        val melody = listOf(
            0 to NoteStep(76, 3), 3 to NoteStep(75, 1), 4 to NoteStep(76, 2), 6 to NoteStep(79, 2),
            8 to NoteStep(78, 4), 12 to NoteStep(76, 2), 14 to NoteStep(71, 2),
            16 to NoteStep(72, 3), 19 to NoteStep(71, 1), 20 to NoteStep(72, 2), 22 to NoteStep(76, 2),
            24 to NoteStep(74, 4), 28 to NoteStep(72, 4),
            32 to NoteStep(69, 2), 34 to NoteStep(72, 2), 36 to NoteStep(76, 4),
            40 to NoteStep(75, 2), 42 to NoteStep(71, 2), 44 to NoteStep(78, 4),
            48 to NoteStep(79, 3), 51 to NoteStep(78, 1), 52 to NoteStep(75, 4),
            56 to NoteStep(76, 6), 62 to NoteStep(71, 2)
        )
        MusicScore(
            bpm = 128f,
            stepsPerBeat = 4,
            totalBars = 4,
            melody = melody,
            arp = arp,
            bass = bass,
            percussive = true,
            echoWet = 0.16f,
            echoFeedback = 0.22f,
            leadGain = 0.30f,
            arpGain = 0.22f,
            bassGain = 0.34f
        )
    }
}
