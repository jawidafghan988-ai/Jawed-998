package com.example.game.level

import com.example.game.rotation.RotationBehavior
import com.example.game.rotation.RotationDirection
import com.example.game.rotation.RotationProfile

enum class DifficultyTier(val label: String) {
  TUTORIAL("TUTORIAL"),
  EASY("EASY"),
  MEDIUM("MEDIUM"),
  HARD("HARD"),
  EXPERT("EXPERT"),
  MASTER("MASTER"),
}

data class LevelConfig(
  val levelNumber: Int,
  val requiredPinCount: Int,
  val preAttachedPinAnglesDeg: List<Float>,
  val rotationProfile: RotationProfile,
  val initialAngleDeg: Float,
  val difficultyTier: DifficultyTier,
  val seed: Long,
) {
  val totalFinalPins: Int get() = preAttachedPinAnglesDeg.size + requiredPinCount
  val initialSpeedDegPerSec: Float get() = rotationProfile.baseSpeedDegPerSec
  val initialDirection: RotationDirection get() = rotationProfile.direction
  val rotationBehavior: RotationBehavior get() = rotationProfile.behavior
}
