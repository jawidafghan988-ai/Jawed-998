package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager as AndroidAudioManager
import android.media.AudioTrack
import android.os.Build
import java.util.EnumMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundCue(val minIntervalMs: Long) {
  PIN_LAUNCH(45L),
  PIN_ATTACH(50L),
  COLLISION(140L),
  LEVEL_COMPLETE(250L),
  BUTTON_CLICK(45L),
  PAUSE(80L),
  RESUME(80L),
  LEVEL_TRANSITION(120L),
}

interface SoundPlayer {
  fun play(cue: SoundCue)
  fun updateSettings(
    soundEnabled: Boolean,
    soundVolume: Float,
    ambientEnabled: Boolean,
    ambientVolume: Float,
  )
  fun setAmbientActive(active: Boolean)
  fun onAppBackground()
  fun release()
}

/**
 * Original procedural cyber-minimalist audio synthesizer built on Android AudioTrack.
 * Generates 16-bit PCM waveforms in memory with zero external/copyrighted assets.
 */
class AudioManager(
  context: Context,
) : SoundPlayer {
  private val sampleRate = 44100
  private val executor = Executors.newSingleThreadExecutor()
  private val buffers = EnumMap<SoundCue, ShortArray>(SoundCue::class.java)
  private val lastPlayedMs = EnumMap<SoundCue, Long>(SoundCue::class.java)
  private val activeTracks = mutableListOf<AudioTrack>()

  @Volatile private var soundEnabled = true
  @Volatile private var soundVolume = 0.85f
  @Volatile private var ambientEnabled = true
  @Volatile private var ambientVolume = 0.35f
  @Volatile private var ambientShouldPlay = false
  @Volatile private var released = false

  private var ambientTrack: AudioTrack? = null
  private val appContext = context.applicationContext

  init {
    executor.execute {
      if (!released) {
        synthesizeAllCues()
      }
    }
  }

  override fun updateSettings(
    soundEnabled: Boolean,
    soundVolume: Float,
    ambientEnabled: Boolean,
    ambientVolume: Float,
  ) {
    this.soundEnabled = soundEnabled
    this.soundVolume = soundVolume.coerceIn(0f, 1f)
    this.ambientEnabled = ambientEnabled
    this.ambientVolume = ambientVolume.coerceIn(0f, 1f)
    syncAmbientPlayback()
  }

  override fun setAmbientActive(active: Boolean) {
    ambientShouldPlay = active
    syncAmbientPlayback()
  }

  override fun onAppBackground() {
    pauseAmbient()
  }

  override fun play(cue: SoundCue) {
    if (released || !soundEnabled || soundVolume <= 0.01f) return
    val now = System.currentTimeMillis()
    val prev = lastPlayedMs[cue] ?: 0L
    if (now - prev < cue.minIntervalMs) return
    lastPlayedMs[cue] = now

    val vol = soundVolume
    executor.execute {
      if (released) return@execute
      val samples = buffers[cue] ?: return@execute
      playBuffer(samples, vol)
    }
  }

  private fun syncAmbientPlayback() {
    executor.execute {
      if (released) return@execute
      if (ambientEnabled && ambientShouldPlay && ambientVolume > 0.01f) {
        startOrUpdateAmbient(ambientVolume)
      } else {
        pauseAmbientInternal()
      }
    }
  }

  private fun pauseAmbient() {
    executor.execute { pauseAmbientInternal() }
  }

  private fun pauseAmbientInternal() {
    try {
      ambientTrack?.let { track ->
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.pause()
        }
      }
    } catch (_: Exception) {
    }
  }

  private fun startOrUpdateAmbient(volume: Float) {
    try {
      if (ambientTrack == null) {
        val loopSamples = buildAmbientPulseLoop()
        val byteLen = loopSamples.size * 2
        val track = createStaticTrack(byteLen, loop = true, loopSamples.size) ?: return
        track.write(loopSamples, 0, loopSamples.size)
        ambientTrack = track
      }
      ambientTrack?.let { track ->
        setTrackVolume(track, volume * 0.28f)
        if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
          track.play()
        }
      }
    } catch (_: Exception) {
    }
  }

  private fun playBuffer(samples: ShortArray, volume: Float) {
    try {
      cleanupFinishedTracks()
      val track = createStaticTrack(samples.size * 2, loop = false, frameCount = samples.size) ?: return
      track.write(samples, 0, samples.size)
      setTrackVolume(track, volume)
      track.play()
      activeTracks.add(track)
    } catch (_: Exception) {
      // Gracefully ignore in environments without audio hardware (e.g. Robolectric JVM tests)
    }
  }

  private fun cleanupFinishedTracks() {
    val iter = activeTracks.iterator()
    while (iter.hasNext()) {
      val t = iter.next()
      try {
        if (t.playState == AudioTrack.PLAYSTATE_STOPPED || t.playbackHeadPosition >= t.bufferSizeInFrames) {
          t.stop()
          t.release()
          iter.remove()
        }
      } catch (_: Exception) {
        iter.remove()
      }
    }
  }

  private fun createStaticTrack(
    bufferBytes: Int,
    loop: Boolean,
    frameCount: Int,
  ): AudioTrack? {
    return try {
      val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
      val format = AudioFormat.Builder()
        .setSampleRate(sampleRate)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()

      val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        AudioTrack.Builder()
          .setAudioAttributes(attrs)
          .setAudioFormat(format)
          .setBufferSizeInBytes(bufferBytes)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
      } else {
        @Suppress("DEPRECATION")
        AudioTrack(
          AndroidAudioManager.STREAM_MUSIC,
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
          bufferBytes,
          AudioTrack.MODE_STATIC,
        )
      }
      if (loop) {
        track.setLoopPoints(0, frameCount, -1)
      }
      track
    } catch (_: Exception) {
      null
    }
  }

  private fun setTrackVolume(track: AudioTrack, volume: Float) {
    try {
      track.setVolume(volume.coerceIn(0f, 1f))
    } catch (_: Exception) {
    }
  }

  override fun release() {
    released = true
    executor.execute {
      try {
        activeTracks.forEach { t ->
          runCatching {
            t.stop()
            t.release()
          }
        }
        activeTracks.clear()
        ambientTrack?.let { t ->
          runCatching {
            t.stop()
            t.release()
          }
        }
        ambientTrack = null
      } catch (_: Exception) {
      }
    }
    executor.shutdown()
  }

  private fun synthesizeAllCues() {
    buffers[SoundCue.PIN_LAUNCH] = synthesizeLaunch()
    buffers[SoundCue.PIN_ATTACH] = synthesizeAttach()
    buffers[SoundCue.COLLISION] = synthesizeCollision()
    buffers[SoundCue.LEVEL_COMPLETE] = synthesizeLevelComplete()
    buffers[SoundCue.BUTTON_CLICK] = synthesizeButtonClick()
    buffers[SoundCue.PAUSE] = synthesizeTwoTone(580.0, 390.0, 0.085)
    buffers[SoundCue.RESUME] = synthesizeTwoTone(390.0, 620.0, 0.085)
    buffers[SoundCue.LEVEL_TRANSITION] = synthesizeTransition()
  }

  private fun synthesizeLaunch(): ShortArray {
    val durSec = 0.055
    val n = (sampleRate * durSec).toInt()
    val out = ShortArray(n)
    val rng = Random(42)
    var phase = 0.0
    for (i in 0 until n) {
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / n
      val freq = 420.0 + 680.0 * norm
      phase += 2.0 * PI * freq / sampleRate
      val env = exp(-norm * 6.0) * (1.0 - exp(-norm * 45.0))
      val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.14 * exp(-norm * 14.0)
      val sample = (sin(phase) * 0.55 + noise) * env * 0.6
      out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
    return out
  }

  private fun synthesizeAttach(): ShortArray {
    val durSec = 0.095
    val n = (sampleRate * durSec).toInt()
    val out = ShortArray(n)
    for (i in 0 until n) {
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / n
      val env = exp(-norm * 7.5) * (1.0 - exp(-norm * 80.0))
      val f1 = sin(2.0 * PI * 660.0 * t)
      val f2 = sin(2.0 * PI * 990.0 * t) * 0.45
      val f3 = sin(2.0 * PI * 1320.0 * t) * 0.22
      val sample = (f1 + f2 + f3) * env * 0.42
      out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
    return out
  }

  private fun synthesizeCollision(): ShortArray {
    val durSec = 0.24
    val n = (sampleRate * durSec).toInt()
    val out = ShortArray(n)
    val rng = Random(99)
    for (i in 0 until n) {
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / n
      val env = exp(-norm * 5.2)
      val low = sin(2.0 * PI * (135.0 - 55.0 * norm) * t)
      val harsh = sin(2.0 * PI * 212.0 * t) * 0.5 + sin(2.0 * PI * 227.0 * t) * 0.5
      val burst = (rng.nextDouble() * 2.0 - 1.0) * 0.32 * exp(-norm * 12.0)
      val sample = (low * 0.55 + harsh * 0.45 + burst) * env * 0.72
      out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
    return out
  }

  private fun synthesizeLevelComplete(): ShortArray {
    val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5 E5 G5 C6
    val noteDur = 0.09
    val tailDur = 0.22
    val totalSamples = (sampleRate * (notes.size * noteDur + tailDur)).toInt()
    val out = DoubleArray(totalSamples)

    notes.forEachIndexed { idx, freq ->
      val startSample = (idx * noteDur * sampleRate).toInt()
      val len = ((noteDur + tailDur) * sampleRate).toInt()
      for (j in 0 until len) {
        val pos = startSample + j
        if (pos >= totalSamples) break
        val t = j.toDouble() / sampleRate
        val norm = j.toDouble() / len
        val env = exp(-norm * 4.5) * (1.0 - exp(-norm * 60.0))
        val tone = sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)
        out[pos] += tone * env * 0.28
      }
    }

    return ShortArray(totalSamples) { i ->
      (out[i] * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
  }

  private fun synthesizeButtonClick(): ShortArray {
    val durSec = 0.022
    val n = (sampleRate * durSec).toInt()
    return ShortArray(n) { i ->
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / n
      val env = exp(-norm * 11.0)
      val sample = sin(2.0 * PI * 920.0 * t) * env * 0.35
      (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
  }

  private fun synthesizeTwoTone(fStart: Double, fEnd: Double, durSec: Double): ShortArray {
    val n = (sampleRate * durSec).toInt()
    val half = n / 2
    return ShortArray(n) { i ->
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / n
      val freq = if (i < half) fStart else fEnd
      val env = exp(-norm * 5.0) * (1.0 - exp(-norm * 50.0))
      val sample = sin(2.0 * PI * freq * t) * env * 0.36
      (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
  }

  private fun synthesizeTransition(): ShortArray {
    val durSec = 0.14
    val n = (sampleRate * durSec).toInt()
    var phase = 0.0
    return ShortArray(n) { i ->
      val norm = i.toDouble() / n
      val freq = 340.0 + 360.0 * norm
      phase += 2.0 * PI * freq / sampleRate
      val env = sin(PI * norm) * exp(-norm * 2.2)
      val sample = sin(phase) * env * 0.32
      (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
  }

  private fun buildAmbientPulseLoop(): ShortArray {
    val durSec = 2.0
    val n = (sampleRate * durSec).toInt()
    return ShortArray(n) { i ->
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / n
      val pulse = 0.55 + 0.45 * sin(2.0 * PI * norm)
      val drone = sin(2.0 * PI * 110.0 * t) * 0.65 + sin(2.0 * PI * 165.0 * t) * 0.35
      val sample = drone * pulse * 0.25
      (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
    }
  }
}
