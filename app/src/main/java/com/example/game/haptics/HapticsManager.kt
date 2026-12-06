package com.example.game.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

interface HapticFeedbackPlayer {
  fun onAttach()
  fun onCollision()
  fun onLevelComplete()
  fun setEnabled(enabled: Boolean)
}

/**
 * Tactile vibration feedback using Android Vibrator/VibratorManager with safe API-level fallbacks.
 */
class HapticsManager(
  context: Context,
) : HapticFeedbackPlayer {
  @Volatile private var enabled: Boolean = true

  private val vibrator: Vibrator? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      vm?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
  } catch (_: Exception) {
    null
  }

  override fun setEnabled(enabled: Boolean) {
    this.enabled = enabled
  }

  override fun onAttach() {
    vibrateOneShot(14L, 85)
  }

  override fun onCollision() {
    vibrateOneShot(55L, 210)
  }

  override fun onLevelComplete() {
    vibrateOneShot(28L, 140)
  }

  private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
    if (!enabled) return
    val v = vibrator ?: return
    try {
      if (!v.hasVibrator()) return
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(durationMs)
      }
    } catch (_: Exception) {
    }
  }
}
