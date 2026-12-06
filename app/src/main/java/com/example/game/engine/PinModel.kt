package com.example.game.engine

/**
 * Represents a pin anchored to the rotating central circle.
 *
 * @property id Unique identifier within the active level attempt.
 * @property localAngleDeg Attachment angle relative to the circle's local 0-deg reference, in [0, 360).
 * @property displayNumber Label shown inside the circular pin head (0 if pre-attached obstacle pin).
 * @property isPreAttached True if the pin started on the circle at level load.
 * @property attachPulse Remaining normalized [0, 1] highlight animation after attachment.
 * @property isCollidingPin True if this pin was involved in the failure collision.
 */
data class AttachedPin(
  val id: Int,
  val localAngleDeg: Float,
  val displayNumber: Int,
  val isPreAttached: Boolean,
  val attachPulse: Float = 0f,
  val isCollidingPin: Boolean = false,
)

/**
 * Represents the currently flying pin launched from the bottom launcher.
 */
data class ActiveProjectile(
  val id: Int,
  val displayNumber: Int,
  val tipY: Float,
  val speedUnitsPerSec: Float,
  val launchElapsedSec: Float = 0f,
)
