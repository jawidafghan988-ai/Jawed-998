package com.example.game

import com.example.game.config.GameConfig
import com.example.game.engine.AttachedPin
import com.example.game.physics.AngleMath
import com.example.game.physics.CollisionResult
import com.example.game.physics.CollisionSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AngleMathAndCollisionTest {

  private val collisionSystem = CollisionSystem()

  @Test
  fun `normalizeAngle wraps positive, negative, and boundary angles into 0 to 360`() {
    assertEquals(0f, AngleMath.normalizeAngle(0f), 0.0001f)
    assertEquals(0f, AngleMath.normalizeAngle(360f), 0.0001f)
    assertEquals(0f, AngleMath.normalizeAngle(-360f), 0.0001f)
    assertEquals(355f, AngleMath.normalizeAngle(-5f), 0.0001f)
    assertEquals(45f, AngleMath.normalizeAngle(405f), 0.0001f)
    assertEquals(0f, AngleMath.normalizeAngle(-0.0f), 0.0001f)
  }

  @Test
  fun `shortestAngularDifference handles 0 and 360 boundary accurately`() {
    assertEquals(4f, AngleMath.shortestAngularDifference(358f, 2f), 0.0001f)
    assertEquals(4f, AngleMath.shortestAngularDifference(2f, 358f), 0.0001f)
    assertEquals(180f, AngleMath.shortestAngularDifference(0f, 180f), 0.0001f)
    assertEquals(10f, AngleMath.shortestAngularDifference(355f, 365f), 0.0001f)
  }

  @Test
  fun `collision is detected near 0 and 360 angular boundary`() {
    // Contact angle is 90 deg. Circle rotated to 92 deg; pin at localAngle 359 deg -> worldAngle 91 deg (1 deg away!)
    val existing = listOf(
      AttachedPin(id = 1, localAngleDeg = 359f, displayNumber = 1, isPreAttached = false)
    )
    val result = collisionSystem.evaluateStep(
      prevTipY = GameConfig.CORE_RADIUS + 0.05f,
      nextTipY = GameConfig.CORE_RADIUS - 0.02f,
      attachedPins = existing,
      circleAngleAtFraction = { 92f },
    )
    assertTrue("Expected collision across 0/360 boundary, got $result", result is CollisionResult.Collided)
    assertEquals(1, (result as CollisionResult.Collided).collidedPinId)
  }

  @Test
  fun `collision evaluates circle rotation at exact contact time rather than launch time`() {
    // At fraction 0 (start of frame) existing pin is safely away (world angle 80 deg, 10 deg away).
    // By contact fraction (1.0), circle has rotated 8 degrees CW so world angle is 88 deg (2 deg from 90 deg -> collision!).
    val existing = listOf(
      AttachedPin(id = 7, localAngleDeg = 80f, displayNumber = 1, isPreAttached = false)
    )
    val result = collisionSystem.evaluateStep(
      prevTipY = GameConfig.CORE_RADIUS + 0.04f,
      nextTipY = GameConfig.CORE_RADIUS - 0.01f,
      attachedPins = existing,
      circleAngleAtFraction = { fraction -> fraction * 8f },
    )
    assertTrue("Expected collision at contact time rotation", result is CollisionResult.Collided)
  }

  @Test
  fun `safe angular separation attaches pin at exact contact local angle`() {
    val existing = listOf(
      AttachedPin(id = 1, localAngleDeg = 0f, displayNumber = 1, isPreAttached = false)
    )
    val result = collisionSystem.evaluateStep(
      prevTipY = GameConfig.CORE_RADIUS + 0.04f,
      nextTipY = GameConfig.CORE_RADIUS - 0.02f,
      attachedPins = existing,
      circleAngleAtFraction = { 180f }, // existing pin at 180, contact at 90 -> 90 deg separation
    )
    assertTrue(result is CollisionResult.Attached)
    val attached = result as CollisionResult.Attached
    // localAngle = normalize(90 - 180) = 270
    assertEquals(270f, attached.localAngleDeg, 0.01f)
  }
}
