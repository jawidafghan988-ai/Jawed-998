package com.example.game.physics

import kotlin.math.abs

/**
 * Pure angular math utilities operating in degrees with exact 0/360 wrap-around handling.
 */
object AngleMath {

  /**
   * Normalizes any angle in degrees into the canonical half-open interval [0f, 360f).
   */
  fun normalizeAngle(angleDeg: Float): Float {
    val mod = angleDeg % 360f
    val wrapped = if (mod < 0f) mod + 360f else mod
    return if (wrapped >= 360f || wrapped == -0.0f) 0f else wrapped
  }

  /**
   * Computes the shortest non-negative angular distance between two angles in [0f, 180f].
   */
  fun shortestAngularDifference(angleADeg: Float, angleBDeg: Float): Float {
    val normA = normalizeAngle(angleADeg)
    val normB = normalizeAngle(angleBDeg)
    val diff = abs(normA - normB)
    return if (diff > 180f) 360f - diff else diff
  }

  /**
   * Computes the signed shortest angular delta from [fromDeg] to [toDeg] in (-180f, 180f].
   * Positive values correspond to clockwise rotation in screen coordinates (+X right, +Y down).
   */
  fun signedAngularDifference(fromDeg: Float, toDeg: Float): Float {
    val diff = normalizeAngle(toDeg - fromDeg)
    return if (diff > 180f) diff - 360f else diff
  }
}
