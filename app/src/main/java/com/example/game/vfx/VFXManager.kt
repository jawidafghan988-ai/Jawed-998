package com.example.game.vfx

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class ParticleTone {
  CYAN,
  RED,
  WHITE,
}

data class VfxParticle(
  var active: Boolean = false,
  var x: Float = 0f,
  var y: Float = 0f,
  var vx: Float = 0f,
  var vy: Float = 0f,
  var ageSec: Float = 0f,
  var lifetimeSec: Float = 0.35f,
  var radiusUnits: Float = 0.03f,
  var tone: ParticleTone = ParticleTone.CYAN,
)

data class VfxRingPulse(
  var active: Boolean = false,
  var x: Float = 0f,
  var y: Float = 0f,
  var startRadius: Float = 0.1f,
  var endRadius: Float = 0.9f,
  var ageSec: Float = 0f,
  var lifetimeSec: Float = 0.35f,
  var tone: ParticleTone = ParticleTone.CYAN,
)

/**
 * Zero-allocation object-pooled VFX manager for lightweight 60/120fps particle bursts and ring pulses.
 */
class VFXManager(
  maxParticles: Int = 64,
  maxRings: Int = 8,
) {
  val particles: Array<VfxParticle> = Array(maxParticles) { VfxParticle() }
  val rings: Array<VfxRingPulse> = Array(maxRings) { VfxRingPulse() }

  private val rng = Random(2026)
  var reducedVfx: Boolean = false

  fun clear() {
    for (p in particles) p.active = false
    for (r in rings) r.active = false
  }

  fun spawnAttachBurst(worldX: Float, worldY: Float) {
    spawnRing(
      x = worldX,
      y = worldY,
      startRadius = 0.10f,
      endRadius = if (reducedVfx) 0.38f else 0.62f,
      lifetime = if (reducedVfx) 0.22f else 0.30f,
      tone = ParticleTone.CYAN,
    )
    if (reducedVfx) return
    spawnRadialParticles(
      x = worldX,
      y = worldY,
      count = 8,
      minSpeed = 0.8f,
      maxSpeed = 2.1f,
      lifetime = 0.28f,
      tone = ParticleTone.CYAN,
      baseAngleDeg = 90f,
      spreadDeg = 140f,
    )
  }

  fun spawnCollisionBurst(worldX: Float, worldY: Float) {
    spawnRing(
      x = worldX,
      y = worldY,
      startRadius = 0.14f,
      endRadius = if (reducedVfx) 0.65f else 1.25f,
      lifetime = 0.38f,
      tone = ParticleTone.RED,
    )
    if (reducedVfx) return
    spawnRadialParticles(
      x = worldX,
      y = worldY,
      count = 16,
      minSpeed = 1.2f,
      maxSpeed = 3.6f,
      lifetime = 0.36f,
      tone = ParticleTone.RED,
      baseAngleDeg = 0f,
      spreadDeg = 360f,
    )
  }

  fun spawnLevelCompleteBurst() {
    spawnRing(
      x = 0f,
      y = 0f,
      startRadius = 0.95f,
      endRadius = if (reducedVfx) 2.2f else 3.4f,
      lifetime = 0.52f,
      tone = ParticleTone.CYAN,
    )
    if (reducedVfx) return
    spawnRadialParticles(
      x = 0f,
      y = 0f,
      count = 20,
      minSpeed = 1.6f,
      maxSpeed = 3.8f,
      lifetime = 0.48f,
      tone = ParticleTone.WHITE,
      baseAngleDeg = 0f,
      spreadDeg = 360f,
    )
  }

  fun step(dtSec: Float) {
    if (dtSec <= 0f) return
    for (p in particles) {
      if (!p.active) continue
      p.ageSec += dtSec
      if (p.ageSec >= p.lifetimeSec) {
        p.active = false
      } else {
        p.x += p.vx * dtSec
        p.y += p.vy * dtSec
        p.vx *= (1f - 3.2f * dtSec).coerceAtLeast(0.5f)
        p.vy *= (1f - 3.2f * dtSec).coerceAtLeast(0.5f)
      }
    }
    for (r in rings) {
      if (!r.active) continue
      r.ageSec += dtSec
      if (r.ageSec >= r.lifetimeSec) {
        r.active = false
      }
    }
  }

  private fun spawnRing(
    x: Float,
    y: Float,
    startRadius: Float,
    endRadius: Float,
    lifetime: Float,
    tone: ParticleTone,
  ) {
    val slot = rings.firstOrNull { !it.active } ?: rings[0]
    slot.active = true
    slot.x = x
    slot.y = y
    slot.startRadius = startRadius
    slot.endRadius = endRadius
    slot.ageSec = 0f
    slot.lifetimeSec = lifetime
    slot.tone = tone
  }

  private fun spawnRadialParticles(
    x: Float,
    y: Float,
    count: Int,
    minSpeed: Float,
    maxSpeed: Float,
    lifetime: Float,
    tone: ParticleTone,
    baseAngleDeg: Float,
    spreadDeg: Float,
  ) {
    var spawned = 0
    for (p in particles) {
      if (p.active) continue
      val angleDeg = baseAngleDeg + (rng.nextFloat() - 0.5f) * spreadDeg
      val rad = angleDeg * (PI.toFloat() / 180f)
      val speed = minSpeed + rng.nextFloat() * (maxSpeed - minSpeed)
      p.active = true
      p.x = x
      p.y = y
      p.vx = cos(rad) * speed
      p.vy = sin(rad) * speed
      p.ageSec = 0f
      p.lifetimeSec = lifetime * (0.8f + rng.nextFloat() * 0.4f)
      p.radiusUnits = 0.024f + rng.nextFloat() * 0.028f
      p.tone = tone
      spawned++
      if (spawned >= count) break
    }
  }
}
