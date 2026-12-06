package com.example.game

import com.example.game.level.DifficultyTier
import com.example.game.level.LevelGenerator
import com.example.game.physics.AngleMath
import com.example.game.rotation.RotationBehavior
import com.example.game.rotation.RotationController
import com.example.game.rotation.RotationDirection
import com.example.game.rotation.RotationProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationAndLevelTest {

  @Test
  fun `clockwise and counterclockwise rotation move in opposite directions`() {
    val cw = RotationController().apply {
      configure(RotationProfile(90f, 90f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT), 0f)
      step(0.5f)
    }
    val ccw = RotationController().apply {
      configure(RotationProfile(90f, 90f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.CONSTANT), 0f)
      step(0.5f)
    }

    assertEquals(45f, cw.currentAngleDeg, 0.05f)
    assertEquals(315f, ccw.currentAngleDeg, 0.05f)
  }

  @Test
  fun `fast and slow rotation scale angular displacement accurately`() {
    val slow = RotationController().apply {
      configure(RotationProfile(50f, 50f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT), 0f)
      step(1.0f)
    }
    val fast = RotationController().apply {
      configure(RotationProfile(180f, 180f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT), 0f)
      step(1.0f)
    }
    assertTrue(fast.currentAngleDeg > slow.currentAngleDeg)
    assertEquals(50f, slow.currentAngleDeg, 0.1f)
    assertEquals(180f, fast.currentAngleDeg, 0.1f)
  }

  @Test
  fun `pause freezes rotation and resume continues seamlessly`() {
    val rot = RotationController().apply {
      configure(RotationProfile(100f, 100f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT), 10f)
      step(0.25f)
    }
    val angleAtPause = rot.currentAngleDeg
    rot.pause()
    rot.step(2.0f)
    assertEquals(angleAtPause, rot.currentAngleDeg, 0.0001f)

    rot.resume()
    rot.step(0.25f)
    assertEquals(AngleMath.normalizeAngle(angleAtPause + 25f), rot.currentAngleDeg, 0.05f)
  }

  @Test
  fun `direction reversal changes angular velocity sign smoothly`() {
    val rot = RotationController().apply {
      configure(RotationProfile(120f, 120f, RotationDirection.CLOCKWISE, RotationBehavior.DIRECTION_REVERSAL, 4.0f), 0f)
    }
    val v0 = rot.computeAngularVelocityAt(0f)
    val vHalf = rot.computeAngularVelocityAt(2.0f)
    assertTrue("Expected positive initial velocity, got $v0", v0 > 0f)
    assertTrue("Expected reversed negative velocity at half period, got $vHalf", vHalf < 0f)
  }

  @Test
  fun `all levels 1 to 150 are deterministic, feasible, and progressively scaled`() {
    for (level in 1..150) {
      val cfgA = LevelGenerator.generateLevel(level)
      val cfgB = LevelGenerator.generateLevel(level)
      assertEquals("Level $level must be deterministic", cfgA, cfgB)
      assertTrue("Level $level failed feasibility check", LevelGenerator.isLevelFeasible(cfgA))
    }

    assertEquals(DifficultyTier.TUTORIAL, LevelGenerator.generateLevel(1).difficultyTier)
    assertEquals(DifficultyTier.TUTORIAL, LevelGenerator.generateLevel(5).difficultyTier)
    assertEquals(DifficultyTier.EASY, LevelGenerator.generateLevel(8).difficultyTier)
    assertEquals(DifficultyTier.MEDIUM, LevelGenerator.generateLevel(15).difficultyTier)
    assertEquals(DifficultyTier.HARD, LevelGenerator.generateLevel(50).difficultyTier)
    assertEquals(DifficultyTier.EXPERT, LevelGenerator.generateLevel(80).difficultyTier)
    assertEquals(DifficultyTier.MASTER, LevelGenerator.generateLevel(110).difficultyTier)
  }
}
