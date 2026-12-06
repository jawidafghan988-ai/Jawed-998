package com.example.game.input

import com.example.game.config.GameConfig

/**
 * Guards player launch input against accidental double-taps and invalid state firing.
 */
class InputManager(
  private val minShotIntervalMs: Long = GameConfig.MIN_SHOT_INTERVAL_MS,
) {
  private var lastAcceptedShotTimeMs: Long = -1L

  fun tryAcceptShot(
    nowMs: Long,
    canShootInCurrentState: Boolean,
    hasActiveProjectile: Boolean,
    hasRemainingPins: Boolean,
  ): Boolean {
    if (!canShootInCurrentState || hasActiveProjectile || !hasRemainingPins) {
      return false
    }
    if (lastAcceptedShotTimeMs >= 0L && (nowMs - lastAcceptedShotTimeMs) < minShotIntervalMs) {
      return false
    }
    lastAcceptedShotTimeMs = nowMs
    return true
  }

  fun reset() {
    lastAcceptedShotTimeMs = -1L
  }
}
