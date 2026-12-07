package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.SoundMixLevels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time procedural ambient sound synthesizer using Android AudioTrack (22050 Hz PCM 16-bit).
 * Generates Soft Rain (band-pass pink noise), Ocean Surf (LFO-modulated low-pass noise),
 * Warm Ambient Pad (F-A-C harmonic sine triad), Forest Birds (periodic chirps),
 * and Zen Chimes (periodic pentatonic bells with exponential decay).
 */
class AmbientAudioEngine(private val scope: CoroutineScope) {

    companion object {
        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SIZE = 1024
        private val PENTATONIC = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0)
    }

    @Volatile private var targetVolume = 0.65f
    @Volatile private var isMuted = false
    @Volatile private var mix = SoundMixLevels(rain = 0.72f, birds = 0.55f, chimes = 0.15f, drone = 0.25f)

    private var synthJob: Job? = null
    private var audioTrack: AudioTrack? = null

    fun updateParams(volume: Float, muted: Boolean, mixLevels: SoundMixLevels) {
        targetVolume = volume.coerceIn(0f, 1f)
        isMuted = muted
        mix = mixLevels
    }

    fun start() {
        if (synthJob?.isActive == true) return
        synthJob = scope.launch(Dispatchers.Default) {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(CHUNK_SIZE * 4)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            audioTrack = track
            try {
                track.play()
                runSynthesisLoop(track)
            } catch (_: Exception) {
                // Gracefully exit if audio hardware is unavailable
            } finally {
                try {
                    track.pause()
                    track.flush()
                    track.release()
                } catch (_: Exception) {
                }
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    fun stop() {
        synthJob?.cancel()
        synthJob = null
    }

    private fun runSynthesisLoop(track: AudioTrack) {
        val pcm = ShortArray(CHUNK_SIZE)
        val rng = Random(System.currentTimeMillis())

        // Pink noise state
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0

        // Rain gentle band-pass state
        var rainLp = 0.0
        var rainHp = 0.0

        // Ocean LFO low-pass state
        var oceanLp = 0.0
        var oceanPhase = 0.0

        // Warm Ambient Pad phases (F3, A3, C4)
        var padP1 = 0.0
        var padP2 = 0.0
        var padP3 = 0.0

        // Bird chirp voice
        var birdActive = false
        var birdTime = 0.0
        var birdBaseFreq = 2500.0
        var birdPhase = 0.0
        var samplesUntilBird = (SAMPLE_RATE * 1.8).toInt()

        // Zen chime voice
        var chimeActive = false
        var chimeTime = 0.0
        var chimeFreq = 523.25
        var chimePhase = 0.0
        var samplesUntilChime = (SAMPLE_RATE * 2.5).toInt()

        // Smoothed gain parameters
        var curMaster = 0.0
        var curRain = 0.0
        var curOcean = 0.0
        var curDrone = 0.0
        var curBirds = 0.0
        var curChimes = 0.0

        val dt = 1.0 / SAMPLE_RATE
        val twoPi = 2.0 * PI

        while (synthJob?.isActive == true) {
            val m = mix
            val goalMaster = if (isMuted) 0.0 else targetVolume.toDouble()
            val goalRain = m.rain.toDouble()
            val goalOcean = m.ocean.toDouble()
            val goalDrone = m.drone.toDouble()
            val goalBirds = m.birds.toDouble()
            val goalChimes = m.chimes.toDouble()

            for (i in 0 until CHUNK_SIZE) {
                // Smooth gains to avoid clicks
                curMaster += (goalMaster - curMaster) * 0.0015
                curRain += (goalRain - curRain) * 0.001
                curOcean += (goalOcean - curOcean) * 0.001
                curDrone += (goalDrone - curDrone) * 0.001
                curBirds += (goalBirds - curBirds) * 0.001
                curChimes += (goalChimes - curChimes) * 0.001

                // White -> Pink noise
                val white = rng.nextDouble() * 2.0 - 1.0
                b0 = 0.997 * b0 + white * 0.029
                b1 = 0.985 * b1 + white * 0.032
                b2 = 0.950 * b2 + white * 0.048
                val pink = (b0 + b1 + b2 + white * 0.015) * 0.55

                // 1. Soft Rain (bandpass pink)
                rainLp += 0.24 * (pink - rainLp)
                rainHp += 0.045 * (rainLp - rainHp)
                val rainSample = (rainLp - rainHp) * 0.85

                // 2. Ocean Surf (low-pass modulated by 0.11 Hz wave)
                oceanPhase += twoPi * 0.11 * dt
                if (oceanPhase > twoPi) oceanPhase -= twoPi
                val oceanCutoff = 0.035 + 0.03 * (0.5 + 0.5 * sin(oceanPhase))
                oceanLp += oceanCutoff * (pink - oceanLp)
                val oceanSample = oceanLp * 1.45

                // 3. Warm Ambient Pad (F3 174.61, A3 220, C4 261.63)
                padP1 += twoPi * 174.61 * dt
                padP2 += twoPi * 220.00 * dt
                padP3 += twoPi * 261.63 * dt
                if (padP1 > twoPi) padP1 -= twoPi
                if (padP2 > twoPi) padP2 -= twoPi
                if (padP3 > twoPi) padP3 -= twoPi
                val droneSample = sin(padP1) * 0.14 + sin(padP2) * 0.085 + sin(padP3) * 0.085

                // 4. Forest Birds (periodic melodic chirp)
                var birdSample = 0.0
                if (!birdActive) {
                    samplesUntilBird--
                    if (samplesUntilBird <= 0) {
                        if (curBirds > 0.04 && rng.nextFloat() < 0.72f) {
                            birdActive = true
                            birdTime = 0.0
                            birdPhase = 0.0
                            birdBaseFreq = 2100.0 + rng.nextDouble() * 1350.0
                        }
                        samplesUntilBird = (SAMPLE_RATE * (1.8 + rng.nextDouble() * 2.6)).toInt()
                    }
                } else {
                    birdTime += dt
                    if (birdTime >= 0.27) {
                        birdActive = false
                    } else {
                        val freq = if (birdTime < 0.09) {
                            birdBaseFreq * (1.0 + 0.28 * (birdTime / 0.09))
                        } else {
                            birdBaseFreq * (1.28 - 0.36 * ((birdTime - 0.09) / 0.18))
                        }
                        birdPhase += twoPi * freq * dt
                        val env = if (birdTime < 0.04) {
                            birdTime / 0.04
                        } else {
                            exp(-12.0 * (birdTime - 0.04))
                        }
                        birdSample = sin(birdPhase) * env * 0.18
                    }
                }

                // 5. Zen Chimes (periodic pentatonic bell with long decay)
                var chimeSample = 0.0
                if (!chimeActive) {
                    samplesUntilChime--
                    if (samplesUntilChime <= 0) {
                        if (curChimes > 0.04 && rng.nextFloat() < 0.75f) {
                            chimeActive = true
                            chimeTime = 0.0
                            chimePhase = 0.0
                            chimeFreq = PENTATONIC[rng.nextInt(PENTATONIC.size)]
                        }
                        samplesUntilChime = (SAMPLE_RATE * (2.8 + rng.nextDouble() * 3.0)).toInt()
                    }
                } else {
                    chimeTime += dt
                    if (chimeTime >= 3.2) {
                        chimeActive = false
                    } else {
                        chimePhase += twoPi * chimeFreq * dt
                        val env = if (chimeTime < 0.05) {
                            chimeTime / 0.05
                        } else {
                            exp(-1.45 * (chimeTime - 0.05))
                        }
                        chimeSample = (sin(chimePhase) * 0.8 + sin(chimePhase * 2.0) * 0.2) * env * 0.22
                    }
                }

                val mixed = (
                    rainSample * curRain +
                        oceanSample * curOcean +
                        droneSample * curDrone +
                        birdSample * curBirds +
                        chimeSample * curChimes
                    ) * curMaster

                val clamped = mixed.coerceIn(-0.95, 0.95)
                pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }

            val written = track.write(pcm, 0, CHUNK_SIZE)
            if (written < 0) break
        }
    }
}
