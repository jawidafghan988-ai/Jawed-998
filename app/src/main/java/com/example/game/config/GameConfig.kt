package com.example.game.config

/**
 * Centralized geometric, physics, and timing parameters in normalized world units.
 *
 * World coordinate system:
 * - Origin (0, 0) is the center of the rotating target circle.
 * - +X points right, +Y points downward (matching Android Canvas).
 * - Angle 0 deg is +X (right); 90 deg is +Y (bottom, facing the launcher).
 */
object GameConfig {
  // Target circle & pin geometry (normalized world units)
  const val CORE_RADIUS = 1.0f
  const val PIN_LENGTH = 1.45f
  const val PIN_HEAD_RADIUS = 0.145f
  const val PIN_SHAFT_HALF_WIDTH = 0.030f
  const val COLLISION_CLEARANCE = 0.015f

  // Contact & launcher positions along the +Y axis (angle = 90 deg)
  const val CONTACT_ANGLE_DEG = 90f
  const val LAUNCHER_TIP_Y = 3.45f
  const val PROJECTILE_SPEED_UNITS_PER_SEC = 19.5f

  // Fixed-step simulation timing
  const val FIXED_TIMESTEP_SEC = 1f / 120f
  const val MAX_FRAME_DELTA_SEC = 0.05f

  // Input debounce & state transition durations
  const val MIN_SHOT_INTERVAL_MS = 90L
  const val LEVEL_START_INTRO_SEC = 0.35f
  const val COLLISION_HOLD_SEC = 0.42f
  const val LEVEL_COMPLETE_ANIM_SEC = 0.55f

  // Level design constants
  const val TOTAL_DESIGNED_LEVELS = 100
  const val MAX_OCCUPANCY_RATIO = 0.72f

  // Derived safe angular clearance at the outer head radius
  // 2 * asin((2 * pinHeadRadius + clearance) / (2 * (coreRadius + pinLength)))
  val MIN_SAFE_ANGLE_DEG: Float = run {
    val headCenterRadius = CORE_RADIUS + PIN_LENGTH
    val minChord = (PIN_HEAD_RADIUS * 2f) + COLLISION_CLEARANCE
    val sinHalf = (minChord / (2f * headCenterRadius)).coerceIn(0f, 1f)
    Math.toDegrees(2.0 * kotlin.math.asin(sinHalf.toDouble())).toFloat()
  }
}
