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
 * Local offline persistence using Jetpack DataStore Preferences with atomic JSON encoding,
 * strict numerical bounds validation, and automatic safe-default recovery on malformed data.
 */
class SaveManager(
  private val context: Context,
) {
  companion object {
    private const val SCHEMA_VERSION = 2
    private const val MAX_SUPPORTED_LEVEL = 10_000
    private const val MAX_VALID_SCORE = 100_000_000
    private const val MAX_VALID_STAT = 10_000_000
    private val SAVE_PAYLOAD_KEY = stringPreferencesKey("save_payload_json")

    fun serializeToJson(data: SaveData): String {
      val root = JSONObject()
      root.put("version", SCHEMA_VERSION)
      root.put("currentLevel", data.currentLevel.coerceIn(1, MAX_SUPPORTED_LEVEL))
      root.put(
        "highestUnlockedLevel",
        data.highestUnlockedLevel.coerceIn(1, MAX_SUPPORTED_LEVEL),
      )
      root.put("overallBestScore", data.overallBestScore.coerceIn(0, MAX_VALID_SCORE))
      root.put(
        "totalSuccessfulAttachments",
        data.totalSuccessfulAttachments.coerceIn(0, MAX_VALID_STAT),
      )
      root.put("totalFailedAttempts", data.totalFailedAttempts.coerceIn(0, MAX_VALID_STAT))
      root.put("totalCompletedLevels", data.totalCompletedLevels.coerceIn(0, MAX_VALID_STAT))
      root.put("hasSeenIntro", data.hasSeenIntro)

      val completedArr = JSONArray()
      data.completedLevels
        .filter { it in 1..MAX_SUPPORTED_LEVEL }
        .sorted()
        .forEach { completedArr.put(it) }
      root.put("completedLevels", completedArr)

      val scoresObj = JSONObject()
      data.bestScoreByLevel.forEach { (lvl, score) ->
        if (lvl in 1..MAX_SUPPORTED_LEVEL) {
          scoresObj.put(lvl.toString(), score.coerceIn(0, MAX_VALID_SCORE))
        }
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
        val currentLevel = root.optInt("currentLevel", 1).coerceIn(1, MAX_SUPPORTED_LEVEL)
        val highestUnlocked = root.optInt("highestUnlockedLevel", 1)
          .coerceIn(currentLevel, MAX_SUPPORTED_LEVEL)
        val overallBest = root.optInt("overallBestScore", 0).coerceIn(0, MAX_VALID_SCORE)
        val attachments = root.optInt("totalSuccessfulAttachments", 0).coerceIn(0, MAX_VALID_STAT)
        val failed = root.optInt("totalFailedAttempts", 0).coerceIn(0, MAX_VALID_STAT)
        val completedCount = root.optInt("totalCompletedLevels", 0).coerceIn(0, MAX_VALID_STAT)
        val hasSeenIntro = root.optBoolean("hasSeenIntro", false)

        val completedSet = mutableSetOf<Int>()
        val completedArr = root.optJSONArray("completedLevels")
        if (completedArr != null) {
          val maxLen = completedArr.length().coerceAtMost(MAX_SUPPORTED_LEVEL)
          for (i in 0 until maxLen) {
            val lvl = completedArr.optInt(i, -1)
            if (lvl in 1..MAX_SUPPORTED_LEVEL) completedSet.add(lvl)
          }
        }

        val scoreMap = mutableMapOf<Int, Int>()
        val scoresObj = root.optJSONObject("bestScoreByLevel")
        if (scoresObj != null) {
          val keys = scoresObj.keys()
          var entries = 0
          while (keys.hasNext() && entries < MAX_SUPPORTED_LEVEL) {
            val key = keys.next()
            val lvl = key.toIntOrNull()
            val score = scoresObj.optInt(key, -1)
            if (lvl != null && lvl in 1..MAX_SUPPORTED_LEVEL && score >= 0) {
              scoreMap[lvl] = score.coerceAtMost(MAX_VALID_SCORE)
              entries++
            }
          }
        }

        val settingsObj = root.optJSONObject("settings")
        val settings = if (settingsObj != null) {
          val rawSoundVol = settingsObj.optDouble("soundVolume", 0.85)
          val rawAmbientVol = settingsObj.optDouble("ambientVolume", 0.35)
          GameSettings(
            soundEffectsEnabled = settingsObj.optBoolean("soundEffectsEnabled", true),
            soundVolume = if (rawSoundVol.isNaN()) 0.85f else rawSoundVol.toFloat().coerceIn(0f, 1f),
            ambientAudioEnabled = settingsObj.optBoolean("ambientAudioEnabled", true),
            ambientVolume = if (rawAmbientVol.isNaN()) 0.35f else rawAmbientVol.toFloat().coerceIn(0f, 1f),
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
          hasSeenIntro = hasSeenIntro,
          settings = settings,
        )
      } catch (_: Exception) {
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

  suspend fun resetProgressionPreservingSettings(
    currentSettings: GameSettings,
    hasSeenIntro: Boolean = true,
  ): SaveData {
    val fresh = SaveData(
      hasSeenIntro = hasSeenIntro,
      settings = currentSettings,
    )
    save(fresh)
    return fresh
  }
}
