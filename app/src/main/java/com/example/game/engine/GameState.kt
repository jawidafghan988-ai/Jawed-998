package com.example.game.engine

/**
 * Exhaustive set of top-level game states in AA — THE ROTATION.
 */
enum class GameState {
  INITIALIZING,
  INTRO,
  MAIN_MENU,
  LEVEL_START,
  PLAYING,
  PROJECTILE_IN_FLIGHT,
  PAUSED,
  LEVEL_COMPLETED,
  GAME_OVER,
  SETTINGS,
  LEVEL_SELECT,
  ABOUT,
}
