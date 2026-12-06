package com.example.game

import com.example.game.config.GameConfig
import com.example.game.engine.GameState
import com.example.game.engine.GameplayController
import com.example.game.physics.AngleMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameplayControllerTest {

  private fun advanceTime(controller: GameplayController, totalSec: Float) {
    val step = GameConfig.FIXED_TIMESTEP_SEC
    val count = (totalSec / step).toInt()
    repeat(count) {
      controller.stepFixed(step)
    }
  }

  @Test
  fun `test 1 and 3 complete level 1 and verify attached pins rotate with circle`() {
    val controller = GameplayController()
    controller.loadAndStartLevel(1)
    controller.skipIntroToPlaying()

    val required = controller.activeLevelConfig.requiredPinCount
    assertEquals(4, required)

    var nowMs = 1000L
    for (shot in 0 until required) {
      val accepted = controller.onShootTapped(nowMs)
      assertTrue("Shot $shot should be accepted", accepted)
      assertEquals(GameState.PROJECTILE_IN_FLIGHT, controller.stateManager.currentState)

      // Advance enough time for projectile to hit core (~0.13s) and spread next shot cleanly
      advanceTime(controller, 0.55f)
      nowMs += 550L
    }

    assertEquals(GameState.LEVEL_COMPLETED, controller.stateManager.currentState)
    assertEquals(0, controller.pinController.remainingPinsToLaunch)
    assertEquals(4, controller.pinController.attachedPins.size)
    assertTrue(controller.scoreManager.currentAttemptScore > 0)

    // Verify attached pins maintain relative angular spacing as circle rotates
    val pins = controller.pinController.attachedPins
    val relativeSpacing = AngleMath.shortestAngularDifference(pins[0].localAngleDeg, pins[1].localAngleDeg)
    val angleBefore = controller.rotationController.currentAngleDeg
    advanceTime(controller, 0.5f)
    assertTrue(controller.rotationController.currentAngleDeg != angleBefore)
    assertEquals(
      relativeSpacing,
      AngleMath.shortestAngularDifference(pins[0].localAngleDeg, pins[1].localAngleDeg),
      0.0001f,
    )
  }

  @Test
  fun `test 2 launching pin into existing pin triggers game over and blocks further shots`() {
    val controller = GameplayController()
    // Level 2 has a pre-attached pin at localAngle 270 deg
    controller.loadAndStartLevel(2)
    controller.skipIntroToPlaying()

    // Rotate circle to ~172 deg so pre-attached pin (270 + 172 = 82 deg) arrives near 90 deg right at contact (~0.125s later)
    // Level 2 speed is 64 deg/s; 0.125s * 64 = 8 deg -> arrives right at 90 deg!
    val targetCircleAngle = 172f
    while (AngleMath.shortestAngularDifference(controller.rotationController.currentAngleDeg, targetCircleAngle) > 1.5f) {
      controller.stepFixed(GameConfig.FIXED_TIMESTEP_SEC)
    }

    assertTrue(controller.onShootTapped(1000L))
    advanceTime(controller, 0.25f)

    assertEquals(GameState.GAME_OVER, controller.stateManager.currentState)
    assertFalse("No shooting allowed in GAME_OVER", controller.onShootTapped(2000L))
    assertTrue(controller.rotationController.isPaused)
  }

  @Test
  fun `test 7 and 8 pause while projectile in flight freezes simulation and resume finishes flight`() {
    val controller = GameplayController()
    controller.loadAndStartLevel(1)
    controller.skipIntroToPlaying()

    assertTrue(controller.onShootTapped(1000L))
    assertEquals(GameState.PROJECTILE_IN_FLIGHT, controller.stateManager.currentState)
    advanceTime(controller, 0.04f)
    val midFlightTipY = controller.projectileController.activeProjectile!!.tipY
    val midFlightAngle = controller.rotationController.currentAngleDeg

    assertTrue(controller.pauseGameplay())
    assertEquals(GameState.PAUSED, controller.stateManager.currentState)

    // Advance frame while paused: nothing should move
    controller.stepFrame(0.05f)
    controller.stepFrame(0.05f)
    assertEquals(midFlightTipY, controller.projectileController.activeProjectile!!.tipY, 0.0001f)
    assertEquals(midFlightAngle, controller.rotationController.currentAngleDeg, 0.0001f)
    assertFalse("Cannot shoot while paused", controller.onShootTapped(1500L))

    // Resume: restores PROJECTILE_IN_FLIGHT and completes attachment
    assertTrue(controller.resumeGameplay())
    assertEquals(GameState.PROJECTILE_IN_FLIGHT, controller.stateManager.currentState)
    advanceTime(controller, 0.2f)
    assertNull(controller.projectileController.activeProjectile)
    assertEquals(1, controller.pinController.attachedPins.size)
    assertEquals(GameState.PLAYING, controller.stateManager.currentState)
  }

  @Test
  fun `test 10 restart failed level cleanly resets state and increments attempt`() {
    val controller = GameplayController()
    controller.loadAndStartLevel(2)
    controller.skipIntroToPlaying()

    while (AngleMath.shortestAngularDifference(controller.rotationController.currentAngleDeg, 172f) > 1.5f) {
      controller.stepFixed(GameConfig.FIXED_TIMESTEP_SEC)
    }
    controller.onShootTapped(1000L)
    advanceTime(controller, 0.25f)
    assertEquals(GameState.GAME_OVER, controller.stateManager.currentState)

    controller.loadAndStartLevel(2, isRetry = true)
    controller.skipIntroToPlaying()
    assertEquals(GameState.PLAYING, controller.stateManager.currentState)
    assertEquals(2, controller.scoreManager.currentAttemptNumber)
    assertEquals(0, controller.scoreManager.currentAttemptScore)
    assertEquals(5, controller.pinController.remainingPinsToLaunch)
    assertEquals(1, controller.pinController.attachedPins.size) // only the 1 pre-attached pin
    assertNotNull(controller.activeLevelConfig)
  }

  @Test
  fun `test 13 and 15 reject rapid duplicate taps and shots from inactive states`() {
    val controller = GameplayController()
    // Inactive state MAIN_MENU
    controller.stateManager.transitionToMainMenu()
    assertFalse(controller.onShootTapped(100L))

    // Inactive state LEVEL_SELECT / SETTINGS
    controller.stateManager.transitionToLevelSelect()
    assertFalse(controller.onShootTapped(200L))
    controller.stateManager.transitionToMainMenu()
    controller.stateManager.transitionToSettings()
    assertFalse(controller.onShootTapped(300L))

    // Active state: rapid double tap must only spawn 1 projectile
    controller.loadAndStartLevel(1)
    controller.skipIntroToPlaying()
    assertTrue(controller.onShootTapped(1000L))
    assertFalse(controller.onShootTapped(1010L))
    assertFalse(controller.onShootTapped(1050L))
    assertEquals(3, controller.pinController.remainingPinsToLaunch)
  }

  @Test
  fun `test 9 and 14 consecutive level transitions remain clean and playable`() {
    val controller = GameplayController()
    for (lvl in 1..3) {
      controller.loadAndStartLevel(lvl)
      controller.skipIntroToPlaying()
      val required = controller.activeLevelConfig.requiredPinCount
      assertTrue(required >= 4)
      assertEquals(lvl, controller.activeLevelConfig.levelNumber)
      assertEquals(GameState.PLAYING, controller.stateManager.currentState)
    }
  }
}
