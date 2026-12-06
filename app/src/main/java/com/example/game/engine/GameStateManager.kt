package com.example.game.engine

/**
 * Finite state machine governing all legal transitions and input permissions.
 */
class GameStateManager(
  initialState: GameState = GameState.INITIALIZING,
) {
  var currentState: GameState = initialState
    private set

  var stateBeforePause: GameState? = null
    private set

  var stateBeforeSettings: GameState = GameState.MAIN_MENU
    private set

  var stateBeforeAbout: GameState = GameState.SETTINGS
    private set

  fun canShoot(): Boolean = currentState == GameState.PLAYING

  fun isSimulationActive(): Boolean =
    currentState == GameState.LEVEL_START ||
      currentState == GameState.PLAYING ||
      currentState == GameState.PROJECTILE_IN_FLIGHT ||
      currentState == GameState.LEVEL_COMPLETED ||
      currentState == GameState.GAME_OVER

  fun isGameplayLoopRunning(): Boolean =
    currentState == GameState.PLAYING ||
      currentState == GameState.PROJECTILE_IN_FLIGHT ||
      currentState == GameState.LEVEL_START

  fun transitionToIntro(): Boolean {
    if (currentState != GameState.INITIALIZING) return false
    currentState = GameState.INTRO
    return true
  }

  fun finishIntro(): Boolean {
    if (currentState != GameState.INTRO && currentState != GameState.INITIALIZING) return false
    currentState = GameState.MAIN_MENU
    return true
  }

  fun transitionToMainMenu(): Boolean {
    if (currentState == GameState.MAIN_MENU) return false
    stateBeforePause = null
    currentState = GameState.MAIN_MENU
    return true
  }

  fun transitionToLevelSelect(): Boolean {
    if (currentState != GameState.MAIN_MENU &&
      currentState != GameState.LEVEL_COMPLETED &&
      currentState != GameState.GAME_OVER &&
      currentState != GameState.PAUSED
    ) {
      return false
    }
    stateBeforePause = null
    currentState = GameState.LEVEL_SELECT
    return true
  }

  fun transitionToSettings(): Boolean {
    if (currentState != GameState.MAIN_MENU && currentState != GameState.PAUSED) {
      return false
    }
    stateBeforeSettings = currentState
    currentState = GameState.SETTINGS
    return true
  }

  fun exitSettings(): GameState {
    if (currentState != GameState.SETTINGS) return currentState
    currentState = stateBeforeSettings
    return currentState
  }

  fun transitionToAbout(): Boolean {
    if (currentState != GameState.MAIN_MENU && currentState != GameState.SETTINGS) {
      return false
    }
    stateBeforeAbout = currentState
    currentState = GameState.ABOUT
    return true
  }

  fun exitAbout(): GameState {
    if (currentState != GameState.ABOUT) return currentState
    currentState = stateBeforeAbout
    return currentState
  }

  fun startLevel(): Boolean {
    stateBeforePause = null
    currentState = GameState.LEVEL_START
    return true
  }

  fun beginPlaying(): Boolean {
    if (currentState != GameState.LEVEL_START && currentState != GameState.PROJECTILE_IN_FLIGHT) {
      return false
    }
    currentState = GameState.PLAYING
    return true
  }

  fun enterProjectileInFlight(): Boolean {
    if (currentState != GameState.PLAYING) return false
    currentState = GameState.PROJECTILE_IN_FLIGHT
    return true
  }

  fun resolveProjectileSafe(): Boolean {
    if (currentState != GameState.PROJECTILE_IN_FLIGHT) return false
    currentState = GameState.PLAYING
    return true
  }

  fun pause(): Boolean {
    if (currentState != GameState.PLAYING &&
      currentState != GameState.PROJECTILE_IN_FLIGHT &&
      currentState != GameState.LEVEL_START
    ) {
      return false
    }
    stateBeforePause = currentState
    currentState = GameState.PAUSED
    return true
  }

  fun resume(): Boolean {
    if (currentState != GameState.PAUSED) return false
    val restored = stateBeforePause ?: GameState.PLAYING
    stateBeforePause = null
    currentState = restored
    return true
  }

  fun completeLevel(): Boolean {
    if (currentState != GameState.PROJECTILE_IN_FLIGHT && currentState != GameState.PLAYING) {
      return false
    }
    stateBeforePause = null
    currentState = GameState.LEVEL_COMPLETED
    return true
  }

  fun triggerGameOver(): Boolean {
    if (currentState != GameState.PROJECTILE_IN_FLIGHT && currentState != GameState.PLAYING) {
      return false
    }
    stateBeforePause = null
    currentState = GameState.GAME_OVER
    return true
  }
}
