package com.example.game.engine

/**
 * Exhaustive set of top-level game states required by the AA — THE ROTATION state machine.
 */
enum class GameState {
  INITIALIZING,
  MAIN_MENU,
  LEVEL_START,
  PLAYING,
  PROJECTILE_IN_FLIGHT,
  PAUSED,
  LEVEL_COMPLETED,
  GAME_OVER,
  SETTINGS,
  LEVEL_SELECT,
}
