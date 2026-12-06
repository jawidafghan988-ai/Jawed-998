package com.example.game.engine

import com.example.game.config.GameConfig
import com.example.game.input.InputManager
import com.example.game.level.LevelConfig
import com.example.game.level.LevelManager
import com.example.game.physics.CollisionResult
import com.example.game.physics.CollisionSystem
import com.example.game.rotation.RotationController
import com.example.game.vfx.VFXManager

sealed interface GameplayEvent {
  data class LevelStarted(val levelNumber: Int) : GameplayEvent
  data object PinLaunched : GameplayEvent
  data class PinAttached(val levelNumber: Int, val remainingPins: Int, val score: Int) : GameplayEvent
  data class CollisionOccurred(val levelNumber: Int, val score: Int) : GameplayEvent
  data class LevelCompleted(val levelNumber: Int, val finalScore: Int) : GameplayEvent
}

/**
 * Central gameplay orchestrator coordinating fixed-timestep simulation, rotation,
 * projectile flight, geometric collision resolution, scoring, and VFX.
 */
class GameplayController(
  val stateManager: GameStateManager = GameStateManager(),
  val rotationController: RotationController = RotationController(),
  val pinController: PinController = PinController(),
  val projectileController: ProjectileController = ProjectileController(),
  val collisionSystem: CollisionSystem = CollisionSystem(),
  val scoreManager: ScoreManager = ScoreManager(),
  val vfxManager: VFXManager = VFXManager(),
  val levelManager: LevelManager = LevelManager(),
  val inputManager: InputManager = InputManager(),
  private val onEvent: (GameplayEvent) -> Unit = {},
) {
  var activeLevelConfig: LevelConfig = levelManager.getLevel(1)
    private set

  var corePulse: Float = 0f
    private set

  var collisionHoldElapsedSec: Float = 0f
    private set

  var levelCompleteAnimSec: Float = 0f
    private set

  private var introElapsedSec: Float = 0f
  private var fixedAccumulatorSec: Float = 0f

  fun loadAndStartLevel(levelNumber: Int, isRetry: Boolean = false) {
    val config = levelManager.getLevel(levelNumber)
    activeLevelConfig = config
    stateManager.startLevel()
    rotationController.configure(
      profile = config.rotationProfile,
      initialAngleDeg = config.initialAngleDeg,
    )
    pinController.reset(
      requiredPinCount = config.requiredPinCount,
      preAttachedAnglesDeg = config.preAttachedPinAnglesDeg,
    )
    projectileController.clear()
    vfxManager.clear()
    inputManager.reset()
    scoreManager.resetForNewLevelAttempt(isRetry = isRetry)

    introElapsedSec = 0f
    collisionHoldElapsedSec = 0f
    levelCompleteAnimSec = 0f
    corePulse = 0f
    fixedAccumulatorSec = 0f

    onEvent(GameplayEvent.LevelStarted(config.levelNumber))
  }

  /**
   * Immediately transitions from LEVEL_START intro into PLAYING when needed (e.g., deterministic tests).
   */
  fun skipIntroToPlaying() {
    if (stateManager.currentState == GameState.LEVEL_START) {
      stateManager.beginPlaying()
    }
  }

  /**
   * Attempts to launch a single pin projectile from player touch input.
   */
  fun onShootTapped(nowMs: Long): Boolean {
    // Allow immediate shot even during brief intro fade-in by advancing into PLAYING cleanly
    if (stateManager.currentState == GameState.LEVEL_START) {
      stateManager.beginPlaying()
    }

    val accepted = inputManager.tryAcceptShot(
      nowMs = nowMs,
      canShootInCurrentState = stateManager.canShoot(),
      hasActiveProjectile = projectileController.activeProjectile != null,
      hasRemainingPins = pinController.remainingPinsToLaunch > 0,
    )
    if (!accepted) return false

    val displayNumber = pinController.consumeNextLaunchPin() ?: return false
    val pinId = pinController.allocatePinId()
    val spawned = projectileController.spawnProjectile(id = pinId, displayNumber = displayNumber)
    if (spawned == null) return false

    stateManager.enterProjectileInFlight()
    onEvent(GameplayEvent.PinLaunched)
    return true
  }

  fun pauseGameplay(): Boolean {
    val paused = stateManager.pause()
    if (paused) {
      rotationController.pause()
    }
    return paused
  }

  fun resumeGameplay(): Boolean {
    val resumed = stateManager.resume()
    if (resumed) {
      rotationController.resume()
    }
    return resumed
  }

  /**
   * Advances simulation using a fixed-timestep accumulator so behavior is identical
   * across 60Hz, 90Hz, and 120Hz displays.
   */
  fun stepFrame(rawDeltaSec: Float) {
    if (!stateManager.isSimulationActive()) return
    val clampedDelta = rawDeltaSec.coerceIn(0f, GameConfig.MAX_FRAME_DELTA_SEC)
    fixedAccumulatorSec += clampedDelta

    val dt = GameConfig.FIXED_TIMESTEP_SEC
    while (fixedAccumulatorSec >= dt) {
      stepFixed(dt)
      fixedAccumulatorSec -= dt
    }
  }

  /**
   * Executes one deterministic fixed physics step of [dtSec] seconds.
   */
  fun stepFixed(dtSec: Float) {
    if (dtSec <= 0f) return

    vfxManager.step(dtSec)
    pinController.updateVisualPulses(dtSec)
    if (corePulse > 0f) {
      corePulse = (corePulse - dtSec * 3.5f).coerceAtLeast(0f)
    }

    when (stateManager.currentState) {
      GameState.LEVEL_START -> {
        rotationController.step(dtSec)
        introElapsedSec += dtSec
        if (introElapsedSec >= GameConfig.LEVEL_START_INTRO_SEC) {
          stateManager.beginPlaying()
        }
      }

      GameState.PLAYING -> {
        rotationController.step(dtSec)
      }

      GameState.PROJECTILE_IN_FLIGHT -> {
        stepProjectileAndRotation(dtSec)
      }

      GameState.GAME_OVER -> {
        collisionHoldElapsedSec += dtSec
      }

      GameState.LEVEL_COMPLETED -> {
        rotationController.step(dtSec * 0.45f)
        levelCompleteAnimSec += dtSec
      }

      else -> Unit
    }
  }

  private fun stepProjectileAndRotation(dtSec: Float) {
    val projectile = projectileController.activeProjectile
    if (projectile == null) {
      stateManager.resolveProjectileSafe()
      rotationController.step(dtSec)
      return
    }

    val prevTipY = projectile.tipY
    val nextTipY = projectileController.computeNextTipY(projectile, dtSec)

    val result = collisionSystem.evaluateStep(
      prevTipY = prevTipY,
      nextTipY = nextTipY,
      attachedPins = pinController.attachedPins,
      circleAngleAtFraction = { fraction ->
        rotationController.previewAngleAfter(dtSec * fraction)
      },
    )

    when (result) {
      is CollisionResult.StillTraveling -> {
        rotationController.step(dtSec)
        projectileController.updatePosition(nextTipY, dtSec)
      }

      is CollisionResult.Attached -> {
        // Advance rotation to exact contact moment and attach pin
        val travelSpan = (prevTipY - nextTipY).coerceAtLeast(1e-6f)
        val contactFraction = ((prevTipY - GameConfig.CORE_RADIUS) / travelSpan).coerceIn(0f, 1f)
        rotationController.step(dtSec * contactFraction)

        pinController.attachPin(
          id = projectile.id,
          displayNumber = projectile.displayNumber,
          localAngleDeg = result.localAngleDeg,
        )
        projectileController.clear()
        corePulse = 1f
        vfxManager.spawnAttachBurst(0f, GameConfig.CORE_RADIUS)
        val newScore = scoreManager.recordPinAttachment(
          levelNumber = activeLevelConfig.levelNumber,
          tier = activeLevelConfig.difficultyTier,
        )

        if (pinController.isAllPinsAttached()) {
          val finalScore = scoreManager.recordLevelCompletion(
            levelNumber = activeLevelConfig.levelNumber,
            requiredPins = activeLevelConfig.requiredPinCount,
          )
          stateManager.completeLevel()
          vfxManager.spawnLevelCompleteBurst()
          onEvent(GameplayEvent.PinAttached(activeLevelConfig.levelNumber, 0, finalScore))
          onEvent(GameplayEvent.LevelCompleted(activeLevelConfig.levelNumber, finalScore))
        } else {
          // Finish remaining sub-step rotation smoothly after attachment
          rotationController.step(dtSec * (1f - contactFraction))
          stateManager.resolveProjectileSafe()
          onEvent(
            GameplayEvent.PinAttached(
              levelNumber = activeLevelConfig.levelNumber,
              remainingPins = pinController.remainingPinsToLaunch,
              score = newScore,
            )
          )
        }
      }

      is CollisionResult.Collided -> {
        // Freeze projectile at exact impact point, halt circle rotation, and enter GAME_OVER
        projectileController.stopAt(result.impactTipY)
        pinController.markCollidingPin(result.collidedPinId)
        rotationController.pause()
        vfxManager.spawnCollisionBurst(result.impactX, result.impactY)
        val finalScore = scoreManager.recordCollisionFailure(activeLevelConfig.levelNumber)
        stateManager.triggerGameOver()
        onEvent(GameplayEvent.CollisionOccurred(activeLevelConfig.levelNumber, finalScore))
      }
    }
  }
}
