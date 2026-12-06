package com.example.game.rotation

import com.example.game.physics.AngleMath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class RotationDirection(val sign: Float) {
  CLOCKWISE(1f),
  COUNTERCLOCKWISE(-1f),
}

enum class RotationBehavior {
  CONSTANT,
  GRADUAL_ACCELERATION,
  GRADUAL_DECELERATION,
  DIRECTION_REVERSAL,
  VARIABLE_SPEED,
  PULSE_WAVE,
}

data class RotationProfile(
  val baseSpeedDegPerSec: Float,
  val secondarySpeedDegPerSec: Float = baseSpeedDegPerSec,
  val direction: RotationDirection = RotationDirection.CLOCKWISE,
  val behavior: RotationBehavior = RotationBehavior.CONSTANT,
  val cyclePeriodSec: Float = 4.0f,
)

/**
 * Time-based, framerate-independent rotation simulation for the central circle.
 */
class RotationController {
  var currentAngleDeg: Float = 0f
    private set

  var elapsedSec: Float = 0f
    private set

  var currentAngularVelocityDegPerSec: Float = 0f
    private set

  var isPaused: Boolean = false
    private set

  private var profile: RotationProfile = RotationProfile(baseSpeedDegPerSec = 65f)

  fun configure(
    profile: RotationProfile,
    initialAngleDeg: Float = 0f,
  ) {
    this.profile = profile
    this.currentAngleDeg = AngleMath.normalizeAngle(initialAngleDeg)
    this.elapsedSec = 0f
    this.isPaused = false
    this.currentAngularVelocityDegPerSec = computeAngularVelocityAt(0f)
  }

  fun pause() {
    isPaused = true
  }

  fun resume() {
    isPaused = false
  }

  fun step(dtSec: Float) {
    if (isPaused || dtSec <= 0f) return
    val nextTime = elapsedSec + dtSec
    val midTime = elapsedSec + dtSec * 0.5f
    val midVelocity = computeAngularVelocityAt(midTime)
    currentAngleDeg = AngleMath.normalizeAngle(currentAngleDeg + midVelocity * dtSec)
    elapsedSec = nextTime
    currentAngularVelocityDegPerSec = computeAngularVelocityAt(nextTime)
  }

  /**
   * Pure preview of what the circle angle will be [dtSec] ahead from current state without mutating state.
   */
  fun previewAngleAfter(dtSec: Float): Float {
    if (isPaused || dtSec <= 0f) return currentAngleDeg
    val midVelocity = computeAngularVelocityAt(elapsedSec + dtSec * 0.5f)
    return AngleMath.normalizeAngle(currentAngleDeg + midVelocity * dtSec)
  }

  fun computeAngularVelocityAt(timeSec: Float): Float {
    val dir = profile.direction.sign
    val base = profile.baseSpeedDegPerSec
    val secondary = profile.secondarySpeedDegPerSec
    val period = profile.cyclePeriodSec.coerceAtLeast(1.2f)

    return when (profile.behavior) {
      RotationBehavior.CONSTANT -> dir * base

      RotationBehavior.GRADUAL_ACCELERATION -> {
        // Smoothly ramps from base toward secondary over cyclePeriodSec, then gently holds/waves
        val progress = (timeSec / period).coerceIn(0f, 1f)
        val eased = 0.5f * (1f - cos(PI * progress).toFloat())
        val speed = base + (secondary - base) * eased
        dir * speed
      }

      RotationBehavior.GRADUAL_DECELERATION -> {
        // Smoothly decelerates from base down to secondary, then cycles gently back up
        val phase = ((timeSec % period) / period) * 2f * PI.toFloat()
        val wave = 0.5f * (1f + cos(phase))
        val speed = secondary + (base - secondary) * wave
        dir * speed
      }

      RotationBehavior.DIRECTION_REVERSAL -> {
        // Smooth cosine reversal through zero velocity, keeping reversal readable and fair
        val omega = (2f * PI.toFloat()) / period
        val wave = cos(omega * timeSec)
        val shaped = kotlin.math.sign(wave) * kotlin.math.abs(wave).let { kotlin.math.sqrt(it) }
        dir * base * shaped
      }

      RotationBehavior.VARIABLE_SPEED -> {
        val omega = (2f * PI.toFloat()) / period
        val wave = 0.5f * (1f + sin(omega * timeSec))
        val minS = minOf(base, secondary)
        val maxS = maxOf(base, secondary)
        dir * (minS + (maxS - minS) * wave)
      }

      RotationBehavior.PULSE_WAVE -> {
        // Rhythmic slow-window / surge-window pattern
        val omega = (2f * PI.toFloat()) / period
        val s = sin(omega * timeSec)
        val factor = 0.55f + 0.45f * s
        dir * base * factor
      }
    }
  }
}
