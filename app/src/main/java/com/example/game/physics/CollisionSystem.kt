package com.example.game.physics

import com.example.game.config.GameConfig
import com.example.game.engine.AttachedPin
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

sealed class CollisionResult {
  data object StillTraveling : CollisionResult()

  data class Attached(
    val localAngleDeg: Float,
    val circleAngleAtContactDeg: Float,
  ) : CollisionResult()

  data class Collided(
    val collidedPinId: Int,
    val impactTipY: Float,
    val impactX: Float,
    val impactY: Float,
    val circleAngleAtImpactDeg: Float,
  ) : CollisionResult()
}

/**
 * Exact geometric collision detector for radial pins attached to a rotating circle.
 * Evaluates swept projectile movement, head-to-head distance, tip-to-shaft distance,
 * and normalized angular clearance at exact contact time across the 0/360 boundary.
 */
class CollisionSystem(
  private val coreRadius: Float = GameConfig.CORE_RADIUS,
  private val pinLength: Float = GameConfig.PIN_LENGTH,
  private val pinHeadRadius: Float = GameConfig.PIN_HEAD_RADIUS,
  private val pinShaftHalfWidth: Float = GameConfig.PIN_SHAFT_HALF_WIDTH,
  private val clearance: Float = GameConfig.COLLISION_CLEARANCE,
  private val contactAngleDeg: Float = GameConfig.CONTACT_ANGLE_DEG,
  private val minSafeAngleDeg: Float = GameConfig.MIN_SAFE_ANGLE_DEG,
) {

  /**
   * Evaluates projectile motion from [prevTipY] to [nextTipY] over a frame where the circle
   * rotates according to [circleAngleAtFraction] (fraction in [0f, 1f]).
   */
  fun evaluateStep(
    prevTipY: Float,
    nextTipY: Float,
    attachedPins: List<AttachedPin>,
    circleAngleAtFraction: (Float) -> Float,
  ): CollisionResult {
    val reachesTarget = nextTipY <= coreRadius
    val travelSpan = prevTipY - nextTipY

    val contactFraction = if (reachesTarget && travelSpan > 1e-6f) {
      ((prevTipY - coreRadius) / travelSpan).coerceIn(0f, 1f)
    } else {
      1f
    }

    // Check swept intermediate samples up to contactFraction so fast projectiles never tunnel
    val sweepSteps = 4
    for (i in 1..sweepSteps) {
      val fraction = (i.toFloat() / sweepSteps.toFloat()) * contactFraction
      val sampleTipY = prevTipY - (prevTipY - nextTipY) * fraction
      val clampedTipY = sampleTipY.coerceAtLeast(coreRadius)
      val sampleCircleAngle = circleAngleAtFraction(fraction)

      val hitPin = findGeometricOverlap(
        tipY = clampedTipY,
        circleAngleDeg = sampleCircleAngle,
        attachedPins = attachedPins,
      )
      if (hitPin != null) {
        return CollisionResult.Collided(
          collidedPinId = hitPin.pin.id,
          impactTipY = clampedTipY,
          impactX = hitPin.impactX,
          impactY = hitPin.impactY,
          circleAngleAtImpactDeg = sampleCircleAngle,
        )
      }
    }

    if (!reachesTarget) {
      return CollisionResult.StillTraveling
    }

    // Exact contact evaluation at tipY == coreRadius using exact circle rotation at contact time
    val angleAtContact = circleAngleAtFraction(contactFraction)
    val angularConflict = findAngularConflict(
      circleAngleDeg = angleAtContact,
      attachedPins = attachedPins,
    )
    if (angularConflict != null) {
      return CollisionResult.Collided(
        collidedPinId = angularConflict.id,
        impactTipY = coreRadius,
        impactX = 0f,
        impactY = coreRadius,
        circleAngleAtImpactDeg = angleAtContact,
      )
    }

    val localAngle = AngleMath.normalizeAngle(contactAngleDeg - angleAtContact)
    return CollisionResult.Attached(
      localAngleDeg = localAngle,
      circleAngleAtContactDeg = angleAtContact,
    )
  }

  /**
   * Checks direct angular conflict between a newly attaching pin at [contactAngleDeg]
   * and all existing [attachedPins] given [circleAngleDeg].
   */
  fun findAngularConflict(
    circleAngleDeg: Float,
    attachedPins: List<AttachedPin>,
  ): AttachedPin? {
    var closestPin: AttachedPin? = null
    var smallestDiff = Float.MAX_VALUE
    for (pin in attachedPins) {
      val worldAngle = AngleMath.normalizeAngle(circleAngleDeg + pin.localAngleDeg)
      val diff = AngleMath.shortestAngularDifference(contactAngleDeg, worldAngle)
      if (diff < minSafeAngleDeg && diff < smallestDiff) {
        smallestDiff = diff
        closestPin = pin
      }
    }
    return closestPin
  }

  private data class OverlapHit(
    val pin: AttachedPin,
    val impactX: Float,
    val impactY: Float,
  )

  private fun findGeometricOverlap(
    tipY: Float,
    circleAngleDeg: Float,
    attachedPins: List<AttachedPin>,
  ): OverlapHit? {
    val headCenterRadius = coreRadius + pinLength
    // Quick vertical culling: if projectile tip is below the maximum outer extent of all heads,
    // no geometric overlap is possible yet.
    if (tipY > headCenterRadius + pinHeadRadius + clearance) {
      return null
    }

    val incomingHeadY = tipY + pinLength
    val headCollisionDist = (pinHeadRadius * 2f) + clearance
    val shaftToHeadDist = pinHeadRadius + pinShaftHalfWidth + (clearance * 0.5f)
    val shaftToShaftDist = (pinShaftHalfWidth * 2f) + (clearance * 0.5f)

    for (pin in attachedPins) {
      val worldAngle = AngleMath.normalizeAngle(circleAngleDeg + pin.localAngleDeg)
      val rad = Math.toRadians(worldAngle.toDouble())
      val ux = cos(rad).toFloat()
      val uy = sin(rad).toFloat()

      val headX = headCenterRadius * ux
      val headY = headCenterRadius * uy

      // 1. Existing pin head vs incoming projectile vertical segment [tipY .. incomingHeadY] at x=0
      val clampedIncomingY = headY.coerceIn(tipY, incomingHeadY)
      val distSegmentToHead = hypot(headX, headY - clampedIncomingY)
      val threshold = if (clampedIncomingY == incomingHeadY) headCollisionDist else shaftToHeadDist
      if (distSegmentToHead < threshold) {
        return OverlapHit(
          pin = pin,
          impactX = headX * 0.5f,
          impactY = (headY + clampedIncomingY) * 0.5f,
        )
      }

      // 2. Incoming projectile tip vs existing pin shaft segment [coreRadius .. headCenterRadius]
      val tipProjection = tipY * uy
      if (tipProjection in coreRadius..headCenterRadius) {
        val shaftX = tipProjection * ux
        val shaftY = tipProjection * uy
        val distTipToShaft = hypot(-shaftX, tipY - shaftY)
        if (distTipToShaft < shaftToShaftDist) {
          return OverlapHit(
            pin = pin,
            impactX = shaftX * 0.5f,
            impactY = (tipY + shaftY) * 0.5f,
          )
        }
      }
    }
    return null
  }
}
