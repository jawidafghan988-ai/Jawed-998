package com.example.game.engine

import com.example.game.level.DifficultyTier

/**
 * Deterministic scoring and progression statistics tracker.
 */
class ScoreManager {
  var currentAttemptScore: Int = 0
    private set

  var currentAttemptNumber: Int = 1
    private set

  var totalSuccessfulAttachments: Int = 0
    private set

  var totalFailedAttempts: Int = 0
    private set

  var totalCompletedLevels: Int = 0
    private set

  var overallBestScore: Int = 0
    private set

  private val bestScoreByLevel = mutableMapOf<Int, Int>()

  fun loadPersistedStats(
    overallBest: Int,
    bestByLevel: Map<Int, Int>,
    attachments: Int,
    failedAttempts: Int,
    completedLevels: Int,
  ) {
    overallBestScore = overallBest.coerceAtLeast(0)
    bestScoreByLevel.clear()
    bestScoreByLevel.putAll(bestByLevel)
    totalSuccessfulAttachments = attachments.coerceAtLeast(0)
    totalFailedAttempts = failedAttempts.coerceAtLeast(0)
    totalCompletedLevels = completedLevels.coerceAtLeast(0)
  }

  fun resetForNewLevelAttempt(isRetry: Boolean) {
    currentAttemptScore = 0
    if (isRetry) {
      currentAttemptNumber += 1
    } else {
      currentAttemptNumber = 1
    }
  }

  fun recordPinAttachment(levelNumber: Int, tier: DifficultyTier): Int {
    val multiplier = when (tier) {
      DifficultyTier.TUTORIAL -> 1.0f
      DifficultyTier.EASY -> 1.2f
      DifficultyTier.MEDIUM -> 1.4f
      DifficultyTier.HARD -> 1.7f
      DifficultyTier.EXPERT -> 2.0f
      DifficultyTier.MASTER -> 2.3f
    }
    val points = (100 * multiplier + (levelNumber.coerceAtMost(100) * 2)).toInt()
    currentAttemptScore += points
    totalSuccessfulAttachments += 1
    return points
  }

  fun recordCollisionFailure(levelNumber: Int): Int {
    totalFailedAttempts += 1
    val bestForLevel = bestScoreByLevel[levelNumber] ?: 0
    if (currentAttemptScore > bestForLevel) {
      bestScoreByLevel[levelNumber] = currentAttemptScore
    }
    if (currentAttemptScore > overallBestScore) {
      overallBestScore = currentAttemptScore
    }
    return currentAttemptScore
  }

  fun recordLevelCompletion(levelNumber: Int, requiredPins: Int): Int {
    val attemptEfficiencyBonus = (300 - ((currentAttemptNumber - 1) * 75)).coerceAtLeast(50)
    val completionBonus = 250 + requiredPins * 35 + levelNumber * 15 + attemptEfficiencyBonus
    currentAttemptScore += completionBonus
    totalCompletedLevels += 1

    val prevBest = bestScoreByLevel[levelNumber] ?: 0
    if (currentAttemptScore > prevBest) {
      bestScoreByLevel[levelNumber] = currentAttemptScore
    }
    if (currentAttemptScore > overallBestScore) {
      overallBestScore = currentAttemptScore
    }
    return currentAttemptScore
  }

  fun getBestScoreForLevel(levelNumber: Int): Int = bestScoreByLevel[levelNumber] ?: 0

  fun getAllBestScores(): Map<Int, Int> = bestScoreByLevel.toMap()

  fun resetAllStats() {
    currentAttemptScore = 0
    currentAttemptNumber = 1
    totalSuccessfulAttachments = 0
    totalFailedAttempts = 0
    totalCompletedLevels = 0
    overallBestScore = 0
    bestScoreByLevel.clear()
  }
}
