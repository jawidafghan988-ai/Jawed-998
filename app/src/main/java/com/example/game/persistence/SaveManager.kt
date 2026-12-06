package com.example.game.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.aaRotationDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "aa_rotation_save_v1"
)

/**
 * Local offline persistence using Jetpack DataStore Preferences with atomic JSON encoding
 * and automatic safe-default recovery if stored data is missing or corrupted.
 */
class SaveManager(
  private val context: Context,
) {
  companion object {
    private const val SCHEMA_VERSION = 1
    private val SAVE_PAYLOAD_KEY = stringPreferencesKey("save_payload_json")

    fun serializeToJson(data: SaveData): String {
      val root = JSONObject()
      root.put("version", SCHEMA_VERSION)
      root.put("currentLevel", data.currentLevel.coerceAtLeast(1))
      root.put("highestUnlockedLevel", data.highestUnlockedLevel.coerceAtLeast(1))
      root.put("overallBestScore", data.overallBestScore.coerceAtLeast(0))
      root.put("totalSuccessfulAttachments", data.totalSuccessfulAttachments.coerceAtLeast(0))
      root.put("totalFailedAttempts", data.totalFailedAttempts.coerceAtLeast(0))
      root.put("totalCompletedLevels", data.totalCompletedLevels.coerceAtLeast(0))

      val completedArr = JSONArray()
      data.completedLevels.sorted().forEach { completedArr.put(it) }
      root.put("completedLevels", completedArr)

      val scoresObj = JSONObject()
      data.bestScoreByLevel.forEach { (lvl, score) ->
        scoresObj.put(lvl.toString(), score.coerceAtLeast(0))
      }
      root.put("bestScoreByLevel", scoresObj)

      val settingsObj = JSONObject()
      settingsObj.put("soundEffectsEnabled", data.settings.soundEffectsEnabled)
      settingsObj.put("soundVolume", data.settings.soundVolume.coerceIn(0f, 1f).toDouble())
      settingsObj.put("ambientAudioEnabled", data.settings.ambientAudioEnabled)
      settingsObj.put("ambientVolume", data.settings.ambientVolume.coerceIn(0f, 1f).toDouble())
      settingsObj.put("hapticsEnabled", data.settings.hapticsEnabled)
      settingsObj.put("reducedVfx", data.settings.reducedVfx)
      root.put("settings", settingsObj)

      return root.toString()
    }

    fun deserializeFromJson(raw: String?): SaveData {
      if (raw.isNullOrBlank()) return SaveData()
      return try {
        val root = JSONObject(raw)
        val currentLevel = root.optInt("currentLevel", 1).coerceAtLeast(1)
        val highestUnlocked = root.optInt("highestUnlockedLevel", 1).coerceAtLeast(currentLevel)
        val overallBest = root.optInt("overallBestScore", 0).coerceAtLeast(0)
        val attachments = root.optInt("totalSuccessfulAttachments", 0).coerceAtLeast(0)
        val failed = root.optInt("totalFailedAttempts", 0).coerceAtLeast(0)
        val completedCount = root.optInt("totalCompletedLevels", 0).coerceAtLeast(0)

        val completedSet = mutableSetOf<Int>()
        val completedArr = root.optJSONArray("completedLevels")
        if (completedArr != null) {
          for (i in 0 until completedArr.length()) {
            val lvl = completedArr.optInt(i, -1)
            if (lvl >= 1) completedSet.add(lvl)
          }
        }

        val scoreMap = mutableMapOf<Int, Int>()
        val scoresObj = root.optJSONObject("bestScoreByLevel")
        if (scoresObj != null) {
          val keys = scoresObj.keys()
          while (keys.hasNext()) {
            val key = keys.next()
            val lvl = key.toIntOrNull()
            val score = scoresObj.optInt(key, -1)
            if (lvl != null && lvl >= 1 && score >= 0) {
              scoreMap[lvl] = score
            }
          }
        }

        val settingsObj = root.optJSONObject("settings")
        val settings = if (settingsObj != null) {
          GameSettings(
            soundEffectsEnabled = settingsObj.optBoolean("soundEffectsEnabled", true),
            soundVolume = settingsObj.optDouble("soundVolume", 0.85).toFloat().coerceIn(0f, 1f),
            ambientAudioEnabled = settingsObj.optBoolean("ambientAudioEnabled", true),
            ambientVolume = settingsObj.optDouble("ambientVolume", 0.35).toFloat().coerceIn(0f, 1f),
            hapticsEnabled = settingsObj.optBoolean("hapticsEnabled", true),
            reducedVfx = settingsObj.optBoolean("reducedVfx", false),
          )
        } else {
          GameSettings()
        }

        SaveData(
          currentLevel = currentLevel,
          highestUnlockedLevel = highestUnlocked,
          completedLevels = completedSet,
          bestScoreByLevel = scoreMap,
          overallBestScore = overallBest,
          totalSuccessfulAttachments = attachments,
          totalFailedAttempts = failed,
          totalCompletedLevels = completedCount,
          settings = settings,
        )
      } catch (_: Exception) {
        // Corrupted payload: safely fall back to clean defaults without crashing
        SaveData()
      }
    }
  }

  suspend fun load(): SaveData {
    val prefs = context.aaRotationDataStore.data
      .catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
      }
      .first()
    val raw = prefs[SAVE_PAYLOAD_KEY]
    return deserializeFromJson(raw)
  }

  suspend fun save(data: SaveData) {
    val serialized = serializeToJson(data)
    context.aaRotationDataStore.edit { prefs ->
      prefs[SAVE_PAYLOAD_KEY] = serialized
    }
  }

  suspend fun resetProgressionPreservingSettings(currentSettings: GameSettings): SaveData {
    val fresh = SaveData(settings = currentSettings)
    save(fresh)
    return fresh
  }
}
