package com.example.game.persistence

data class GameSettings(
  val soundEffectsEnabled: Boolean = true,
  val soundVolume: Float = 0.85f,
  val ambientAudioEnabled: Boolean = true,
  val ambientVolume: Float = 0.35f,
  val hapticsEnabled: Boolean = true,
  val reducedVfx: Boolean = false,
)

data class SaveData(
  val currentLevel: Int = 1,
  val highestUnlockedLevel: Int = 1,
  val completedLevels: Set<Int> = emptySet(),
  val bestScoreByLevel: Map<Int, Int> = emptyMap(),
  val overallBestScore: Int = 0,
  val totalSuccessfulAttachments: Int = 0,
  val totalFailedAttempts: Int = 0,
  val totalCompletedLevels: Int = 0,
  val hasSeenIntro: Boolean = false,
  val settings: GameSettings = GameSettings(),
)
