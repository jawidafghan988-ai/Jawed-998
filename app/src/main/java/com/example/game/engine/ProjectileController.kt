package com.example.game.engine

import com.example.game.config.GameConfig

/**
 * Controls launching, movement, and clearing of the active pin projectile.
 */
class ProjectileController(
  private val launcherTipY: Float = GameConfig.LAUNCHER_TIP_Y,
  private val speedUnitsPerSec: Float = GameConfig.PROJECTILE_SPEED_UNITS_PER_SEC,
) {
  var activeProjectile: ActiveProjectile? = null
    private set

  fun spawnProjectile(id: Int, displayNumber: Int): ActiveProjectile? {
    if (activeProjectile != null) return null
    val projectile = ActiveProjectile(
      id = id,
      displayNumber = displayNumber,
      tipY = launcherTipY,
      speedUnitsPerSec = speedUnitsPerSec,
      launchElapsedSec = 0f,
    )
    activeProjectile = projectile
    return projectile
  }

  fun computeNextTipY(projectile: ActiveProjectile, dtSec: Float): Float {
    return projectile.tipY - projectile.speedUnitsPerSec * dtSec
  }

  fun updatePosition(newTipY: Float, dtSec: Float) {
    val current = activeProjectile ?: return
    activeProjectile = current.copy(
      tipY = newTipY,
      launchElapsedSec = current.launchElapsedSec + dtSec,
    )
  }

  fun stopAt(tipY: Float) {
    val current = activeProjectile ?: return
    activeProjectile = current.copy(tipY = tipY)
  }

  fun clear() {
    activeProjectile = null
  }
}
