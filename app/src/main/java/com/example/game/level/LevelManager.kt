package com.example.game.level

/**
 * Provides access to level configurations and caches generated levels deterministically.
 */
class LevelManager {
  private val cache = mutableMapOf<Int, LevelConfig>()

  fun getLevel(levelNumber: Int): LevelConfig {
    val safeLevel = levelNumber.coerceAtLeast(1)
    return cache.getOrPut(safeLevel) {
      LevelGenerator.generateLevel(safeLevel)
    }
  }

  fun getLevelBatch(fromLevel: Int, toLevel: Int): List<LevelConfig> {
    val start = fromLevel.coerceAtLeast(1)
    val end = toLevel.coerceAtLeast(start)
    return (start..end).map { getLevel(it) }
  }
}
