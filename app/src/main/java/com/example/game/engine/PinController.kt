package com.example.game.engine

import com.example.game.physics.AngleMath

/**
 * Manages pre-attached and player-attached pins on the central circle and remaining pin queue.
 */
class PinController {
  private val _attachedPins = mutableListOf<AttachedPin>()
  val attachedPins: List<AttachedPin> get() = _attachedPins

  var remainingPinsToLaunch: Int = 0
    private set

  var totalRequiredPins: Int = 0
    private set

  private var nextPinId: Int = 1

  fun reset(
    requiredPinCount: Int,
    preAttachedAnglesDeg: List<Float>,
  ) {
    _attachedPins.clear()
    nextPinId = 1
    totalRequiredPins = requiredPinCount.coerceAtLeast(1)
    remainingPinsToLaunch = totalRequiredPins

    for (angle in preAttachedAnglesDeg) {
      _attachedPins.add(
        AttachedPin(
          id = nextPinId++,
          localAngleDeg = AngleMath.normalizeAngle(angle),
          displayNumber = 0,
          isPreAttached = true,
          attachPulse = 0f,
        )
      )
    }
  }

  /**
   * Consumes one pin from the launcher queue and returns its display number (counting down).
   * Returns null if no pins remain.
   */
  fun consumeNextLaunchPin(): Int? {
    if (remainingPinsToLaunch <= 0) return null
    val number = remainingPinsToLaunch
    remainingPinsToLaunch -= 1
    return number
  }

  fun attachPin(
    id: Int,
    displayNumber: Int,
    localAngleDeg: Float,
  ): AttachedPin {
    val pin = AttachedPin(
      id = id,
      localAngleDeg = AngleMath.normalizeAngle(localAngleDeg),
      displayNumber = displayNumber,
      isPreAttached = false,
      attachPulse = 1f,
    )
    _attachedPins.add(pin)
    return pin
  }

  fun markCollidingPin(pinId: Int) {
    for (i in _attachedPins.indices) {
      val pin = _attachedPins[i]
      if (pin.id == pinId) {
        _attachedPins[i] = pin.copy(isCollidingPin = true)
      }
    }
  }

  fun allocatePinId(): Int = nextPinId++

  fun updateVisualPulses(dtSec: Float) {
    if (dtSec <= 0f) return
    val decay = dtSec * 3.2f
    for (i in _attachedPins.indices) {
      val pin = _attachedPins[i]
      if (pin.attachPulse > 0f) {
        _attachedPins[i] = pin.copy(attachPulse = (pin.attachPulse - decay).coerceAtLeast(0f))
      }
    }
  }

  fun isAllPinsAttached(): Boolean = remainingPinsToLaunch == 0
}
