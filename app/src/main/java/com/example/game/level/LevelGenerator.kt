package com.example.game.level

import com.example.game.config.GameConfig
import com.example.game.physics.AngleMath
import com.example.game.rotation.RotationBehavior
import com.example.game.rotation.RotationDirection
import com.example.game.rotation.RotationProfile
import kotlin.random.Random

/**
 * Deterministic level designer and generator for Levels 1..100 and scalable 101+ levels.
 * Every generated configuration is mathematically validated for solvability and fair clearance.
 */
object LevelGenerator {

  private const val SEED_SALT = 0x5A17AA2026L

  fun generateLevel(levelNumber: Int): LevelConfig {
    val safeLevel = levelNumber.coerceAtLeast(1)
    val raw = when {
      safeLevel <= 20 -> buildHandcraftedEarlyLevel(safeLevel)
      else -> buildDeterministicLevel(safeLevel)
    }
    return ensureFeasible(raw)
  }

  fun isLevelFeasible(config: LevelConfig): Boolean {
    val totalPins = config.totalFinalPins
    val maxAllowedPins = ((360f * GameConfig.MAX_OCCUPANCY_RATIO) / GameConfig.MIN_SAFE_ANGLE_DEG).toInt()
    if (config.requiredPinCount <= 0 || totalPins > maxAllowedPins) return false

    val minPreSpacing = GameConfig.MIN_SAFE_ANGLE_DEG * 1.4f
    val angles = config.preAttachedPinAnglesDeg
    for (i in angles.indices) {
      for (j in i + 1 until angles.size) {
        if (AngleMath.shortestAngularDifference(angles[i], angles[j]) < minPreSpacing) {
          return false
        }
      }
    }

    val speed = config.rotationProfile.baseSpeedDegPerSec
    if (speed < 35f || speed > 215f) return false
    return true
  }

  private fun ensureFeasible(config: LevelConfig): LevelConfig {
    if (isLevelFeasible(config)) return config

    val maxAllowedTotal = ((360f * GameConfig.MAX_OCCUPANCY_RATIO) / GameConfig.MIN_SAFE_ANGLE_DEG).toInt()
    val filteredPre = filterSafeAngles(config.preAttachedPinAnglesDeg, GameConfig.MIN_SAFE_ANGLE_DEG * 1.45f)
    val maxRequired = (maxAllowedTotal - filteredPre.size).coerceAtLeast(1)
    return config.copy(
      requiredPinCount = config.requiredPinCount.coerceIn(1, maxRequired),
      preAttachedPinAnglesDeg = filteredPre,
      rotationProfile = config.rotationProfile.copy(
        baseSpeedDegPerSec = config.rotationProfile.baseSpeedDegPerSec.coerceIn(45f, 205f),
        secondarySpeedDegPerSec = config.rotationProfile.secondarySpeedDegPerSec.coerceIn(40f, 205f),
      ),
    )
  }

  private fun buildHandcraftedEarlyLevel(level: Int): LevelConfig {
    val seed = level.toLong() * 7919L + SEED_SALT
    return when (level) {
      1 -> LevelConfig(
        levelNumber = 1,
        requiredPinCount = 4,
        preAttachedPinAnglesDeg = emptyList(),
        rotationProfile = RotationProfile(58f, 58f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.TUTORIAL,
        seed = seed,
      )
      2 -> LevelConfig(
        levelNumber = 2,
        requiredPinCount = 5,
        preAttachedPinAnglesDeg = listOf(270f),
        rotationProfile = RotationProfile(64f, 64f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.TUTORIAL,
        seed = seed,
      )
      3 -> LevelConfig(
        levelNumber = 3,
        requiredPinCount = 6,
        preAttachedPinAnglesDeg = listOf(0f, 180f),
        rotationProfile = RotationProfile(70f, 70f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 15f,
        difficultyTier = DifficultyTier.TUTORIAL,
        seed = seed,
      )
      4 -> LevelConfig(
        levelNumber = 4,
        requiredPinCount = 7,
        preAttachedPinAnglesDeg = listOf(45f, 225f),
        rotationProfile = RotationProfile(76f, 76f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.TUTORIAL,
        seed = seed,
      )
      5 -> LevelConfig(
        levelNumber = 5,
        requiredPinCount = 8,
        preAttachedPinAnglesDeg = listOf(30f, 150f, 270f),
        rotationProfile = RotationProfile(82f, 82f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.TUTORIAL,
        seed = seed,
      )
      6 -> LevelConfig(
        levelNumber = 6,
        requiredPinCount = 8,
        preAttachedPinAnglesDeg = listOf(0f, 120f, 240f),
        rotationProfile = RotationProfile(88f, 88f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 20f,
        difficultyTier = DifficultyTier.EASY,
        seed = seed,
      )
      7 -> LevelConfig(
        levelNumber = 7,
        requiredPinCount = 9,
        preAttachedPinAnglesDeg = listOf(0f, 90f, 180f, 270f),
        rotationProfile = RotationProfile(78f, 108f, RotationDirection.CLOCKWISE, RotationBehavior.GRADUAL_ACCELERATION, 5.5f),
        initialAngleDeg = 45f,
        difficultyTier = DifficultyTier.EASY,
        seed = seed,
      )
      8 -> LevelConfig(
        levelNumber = 8,
        requiredPinCount = 9,
        preAttachedPinAnglesDeg = listOf(20f, 110f, 200f, 290f),
        rotationProfile = RotationProfile(96f, 96f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.EASY,
        seed = seed,
      )
      9 -> LevelConfig(
        levelNumber = 9,
        requiredPinCount = 10,
        preAttachedPinAnglesDeg = listOf(0f, 140f, 220f),
        rotationProfile = RotationProfile(76f, 114f, RotationDirection.CLOCKWISE, RotationBehavior.VARIABLE_SPEED, 4.2f),
        initialAngleDeg = 10f,
        difficultyTier = DifficultyTier.EASY,
        seed = seed,
      )
      10 -> LevelConfig(
        levelNumber = 10,
        requiredPinCount = 11,
        preAttachedPinAnglesDeg = listOf(0f, 72f, 144f, 216f),
        rotationProfile = RotationProfile(104f, 104f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 25f,
        difficultyTier = DifficultyTier.EASY,
        seed = seed,
      )
      11 -> LevelConfig(
        levelNumber = 11,
        requiredPinCount = 9,
        preAttachedPinAnglesDeg = listOf(180f, 0f),
        rotationProfile = RotationProfile(96f, 96f, RotationDirection.CLOCKWISE, RotationBehavior.DIRECTION_REVERSAL, 4.6f),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      12 -> LevelConfig(
        levelNumber = 12,
        requiredPinCount = 11,
        preAttachedPinAnglesDeg = listOf(15f, 35f, 195f, 215f),
        rotationProfile = RotationProfile(108f, 108f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      13 -> LevelConfig(
        levelNumber = 13,
        requiredPinCount = 11,
        preAttachedPinAnglesDeg = listOf(0f, 120f, 240f, 300f),
        rotationProfile = RotationProfile(118f, 76f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.GRADUAL_DECELERATION, 4.0f),
        initialAngleDeg = 30f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      14 -> LevelConfig(
        levelNumber = 14,
        requiredPinCount = 12,
        preAttachedPinAnglesDeg = listOf(0f, 90f, 180f, 270f, 45f),
        rotationProfile = RotationProfile(114f, 114f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      15 -> LevelConfig(
        levelNumber = 15,
        requiredPinCount = 11,
        preAttachedPinAnglesDeg = listOf(0f, 60f, 180f, 240f),
        rotationProfile = RotationProfile(110f, 110f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.DIRECTION_REVERSAL, 4.2f),
        initialAngleDeg = 18f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      16 -> LevelConfig(
        levelNumber = 16,
        requiredPinCount = 12,
        preAttachedPinAnglesDeg = listOf(10f, 30f, 50f, 190f, 210f),
        rotationProfile = RotationProfile(116f, 116f, RotationDirection.CLOCKWISE, RotationBehavior.PULSE_WAVE, 3.6f),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      17 -> LevelConfig(
        levelNumber = 17,
        requiredPinCount = 13,
        preAttachedPinAnglesDeg = listOf(0f, 72f, 144f, 216f, 288f),
        rotationProfile = RotationProfile(92f, 134f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.VARIABLE_SPEED, 3.8f),
        initialAngleDeg = 12f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      18 -> LevelConfig(
        levelNumber = 18,
        requiredPinCount = 13,
        preAttachedPinAnglesDeg = listOf(0f, 22f, 120f, 142f, 240f),
        rotationProfile = RotationProfile(124f, 124f, RotationDirection.CLOCKWISE, RotationBehavior.CONSTANT),
        initialAngleDeg = 0f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      19 -> LevelConfig(
        levelNumber = 19,
        requiredPinCount = 12,
        preAttachedPinAnglesDeg = listOf(0f, 90f, 180f, 270f),
        rotationProfile = RotationProfile(122f, 122f, RotationDirection.CLOCKWISE, RotationBehavior.DIRECTION_REVERSAL, 3.9f),
        initialAngleDeg = 40f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
      else -> LevelConfig(
        levelNumber = 20,
        requiredPinCount = 14,
        preAttachedPinAnglesDeg = listOf(0f, 60f, 120f, 180f, 240f, 300f),
        rotationProfile = RotationProfile(98f, 138f, RotationDirection.COUNTERCLOCKWISE, RotationBehavior.GRADUAL_ACCELERATION, 5.0f),
        initialAngleDeg = 15f,
        difficultyTier = DifficultyTier.MEDIUM,
        seed = seed,
      )
    }
  }

  private fun buildDeterministicLevel(level: Int): LevelConfig {
    val seed = level.toLong() * 31337L + SEED_SALT
    val rng = Random(seed)

    val tier = when {
      level <= 40 -> DifficultyTier.MEDIUM
      level <= 60 -> DifficultyTier.HARD
      level <= 100 -> DifficultyTier.EXPERT
      else -> DifficultyTier.MASTER
    }

    // Smoothly scaled difficulty bands without sudden spikes
    val (minPins, maxPins, minPre, maxPre, minSpeed, maxSpeed) = when {
      level <= 40 -> BandSpec(11, 15, 3, 6, 108f, 144f)
      level <= 60 -> BandSpec(13, 18, 4, 7, 122f, 166f)
      level <= 100 -> BandSpec(14, 21, 5, 8, 134f, 190f)
      else -> {
        val extra = ((level - 100).coerceAtMost(60)) / 15
        BandSpec(16, (21 + extra).coerceAtMost(24), 5, 8, 146f, 202f)
      }
    }

    val bandProgress = when {
      level <= 40 -> (level - 21) / 19f
      level <= 60 -> (level - 41) / 19f
      level <= 100 -> (level - 61) / 39f
      else -> ((level - 101) % 25) / 24f
    }.coerceIn(0f, 1f)

    // Wave modulation so levels alternate pacing cleanly rather than monotonically grinding
    val pacingWave = if (level % 4 == 0) 0.85f else if (level % 3 == 0) 1.0f else 0.92f
    val requiredPins = (minPins + ((maxPins - minPins) * bandProgress).toInt() + rng.nextInt(0, 2))
      .coerceIn(minPins, maxPins)
    val preCount = (minPre + ((maxPre - minPre) * bandProgress).toInt() + rng.nextInt(0, 2))
      .coerceIn(minPre, maxPre)

    val preAngles = generatePreAttachedPattern(
      count = preCount,
      patternSelector = (level + rng.nextInt(5)) % 5,
      rng = rng,
    )

    val baseSpeed = (minSpeed + (maxSpeed - minSpeed) * bandProgress) * pacingWave
    val direction = if (level % 2 == 0) RotationDirection.CLOCKWISE else RotationDirection.COUNTERCLOCKWISE

    val behavior = when ((level + rng.nextInt(2)) % 6) {
      0 -> RotationBehavior.CONSTANT
      1 -> RotationBehavior.VARIABLE_SPEED
      2 -> RotationBehavior.DIRECTION_REVERSAL
      3 -> RotationBehavior.GRADUAL_ACCELERATION
      4 -> RotationBehavior.GRADUAL_DECELERATION
      else -> RotationBehavior.PULSE_WAVE
    }

    val secondarySpeed = when (behavior) {
      RotationBehavior.CONSTANT -> baseSpeed
      RotationBehavior.GRADUAL_ACCELERATION -> (baseSpeed * 1.24f).coerceAtMost(205f)
      RotationBehavior.GRADUAL_DECELERATION -> (baseSpeed * 0.62f).coerceAtLeast(52f)
      RotationBehavior.VARIABLE_SPEED -> (baseSpeed * 0.68f).coerceAtLeast(55f)
      RotationBehavior.DIRECTION_REVERSAL -> baseSpeed * 0.92f
      RotationBehavior.PULSE_WAVE -> baseSpeed
    }

    val period = (3.0f + rng.nextFloat() * 1.8f)

    return LevelConfig(
      levelNumber = level,
      requiredPinCount = requiredPins,
      preAttachedPinAnglesDeg = preAngles,
      rotationProfile = RotationProfile(
        baseSpeedDegPerSec = if (behavior == RotationBehavior.DIRECTION_REVERSAL) baseSpeed * 0.92f else baseSpeed,
        secondarySpeedDegPerSec = secondarySpeed,
        direction = direction,
        behavior = behavior,
        cyclePeriodSec = period,
      ),
      initialAngleDeg = (rng.nextInt(0, 360)).toFloat(),
      difficultyTier = tier,
      seed = seed,
    )
  }

  private fun generatePreAttachedPattern(
    count: Int,
    patternSelector: Int,
    rng: Random,
  ): List<Float> {
    if (count <= 0) return emptyList()
    val raw = mutableListOf<Float>()
    val offset = rng.nextInt(0, 360).toFloat()

    when (patternSelector) {
      // 0: Evenly spaced spokes
      0 -> {
        val step = 360f / count
        for (i in 0 until count) {
          raw.add(AngleMath.normalizeAngle(offset + i * step))
        }
      }
      // 1: Dual opposing clusters
      1 -> {
        val half = count / 2
        val gap = 22f
        for (i in 0 until half) {
          raw.add(AngleMath.normalizeAngle(offset + i * gap))
        }
        for (i in 0 until (count - half)) {
          raw.add(AngleMath.normalizeAngle(offset + 180f + i * gap))
        }
      }
      // 2: Paired gates around circle
      2 -> {
        val pairs = (count + 1) / 2
        val pairStep = 360f / pairs
        for (i in 0 until pairs) {
          val base = offset + i * pairStep
          raw.add(AngleMath.normalizeAngle(base))
          if (raw.size < count) {
            raw.add(AngleMath.normalizeAngle(base + 24f))
          }
        }
      }
      // 3: Single arc cluster leaving wide open window
      3 -> {
        val spacing = (210f / count.coerceAtLeast(1)).coerceAtLeast(18f)
        for (i in 0 until count) {
          raw.add(AngleMath.normalizeAngle(offset + i * spacing))
        }
      }
      // 4: Jittered symmetric ring
      else -> {
        val step = 360f / count
        for (i in 0 until count) {
          val jitter = (rng.nextFloat() - 0.5f) * (step * 0.35f)
          raw.add(AngleMath.normalizeAngle(offset + i * step + jitter))
        }
      }
    }

    return filterSafeAngles(raw, GameConfig.MIN_SAFE_ANGLE_DEG * 1.5f)
  }

  private fun filterSafeAngles(angles: List<Float>, minSpacing: Float): List<Float> {
    val result = mutableListOf<Float>()
    for (angle in angles) {
      val norm = AngleMath.normalizeAngle(angle)
      val tooClose = result.any { AngleMath.shortestAngularDifference(it, norm) < minSpacing }
      if (!tooClose) {
        result.add(norm)
      }
    }
    return result
  }

  private data class BandSpec(
    val minPins: Int,
    val maxPins: Int,
    val minPre: Int,
    val maxPre: Int,
    val minSpeed: Float,
    val maxSpeed: Float,
  )
}
