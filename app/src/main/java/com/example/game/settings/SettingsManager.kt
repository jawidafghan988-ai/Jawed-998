package com.example.game.settings

import com.example.game.persistence.GameSettings

/**
 * Holds active user preferences and coordinates immediate runtime updates.
 */
class SettingsManager(
  initialSettings: GameSettings = GameSettings(),
) {
  var currentSettings: GameSettings = initialSettings
    private set

  fun update(newSettings: GameSettings) {
    currentSettings = newSettings.copy(
      soundVolume = newSettings.soundVolume.coerceIn(0f, 1f),
      ambientVolume = newSettings.ambientVolume.coerceIn(0f, 1f),
    )
  }

  fun toggleSoundEffects(): GameSettings {
    val updated = currentSettings.copy(soundEffectsEnabled = !currentSettings.soundEffectsEnabled)
    currentSettings = updated
    return updated
  }

  fun setSoundVolume(volume: Float): GameSettings {
    val updated = currentSettings.copy(soundVolume = volume.coerceIn(0f, 1f))
    currentSettings = updated
    return updated
  }

  fun toggleAmbientAudio(): GameSettings {
    val updated = currentSettings.copy(ambientAudioEnabled = !currentSettings.ambientAudioEnabled)
    currentSettings = updated
    return updated
  }

  fun setAmbientVolume(volume: Float): GameSettings {
    val updated = currentSettings.copy(ambientVolume = volume.coerceIn(0f, 1f))
    currentSettings = updated
    return updated
  }

  fun toggleHaptics(): GameSettings {
    val updated = currentSettings.copy(hapticsEnabled = !currentSettings.hapticsEnabled)
    currentSettings = updated
    return updated
  }

  fun toggleReducedVfx(): GameSettings {
    val updated = currentSettings.copy(reducedVfx = !currentSettings.reducedVfx)
    currentSettings = updated
    return updated
  }
}
