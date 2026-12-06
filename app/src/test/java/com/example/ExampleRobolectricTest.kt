package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.game.audio.SoundCue
import com.example.game.audio.SoundPlayer
import com.example.game.engine.GameState
import com.example.game.haptics.HapticFeedbackPlayer
import com.example.game.persistence.GameSettings
import com.example.game.persistence.SaveData
import com.example.game.persistence.SaveManager
import com.example.ui.GameViewModel
import com.example.ui.theme.AARotationTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeSoundPlayer : SoundPlayer {
  val playedCues = mutableListOf<SoundCue>()
  override fun play(cue: SoundCue) { playedCues.add(cue) }
  override fun updateSettings(soundEnabled: Boolean, soundVolume: Float, ambientEnabled: Boolean, ambientVolume: Float) {}
  override fun setAmbientActive(active: Boolean) {}
  override fun onAppBackground() {}
  override fun release() {}
}

private class FakeHapticsPlayer : HapticFeedbackPlayer {
  override fun onAttach() {}
  override fun onCollision() {}
  override fun onLevelComplete() {}
  override fun setEnabled(enabled: Boolean) {}
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun advanceFrames(totalMs: Long = 240L) {
    val steps = (totalMs / 16L).toInt().coerceAtLeast(1)
    repeat(steps) {
      composeTestRule.mainClock.advanceTimeByFrame()
      Thread.sleep(2)
    }
  }

  private fun waitUntilMainMenu(vm: GameViewModel) {
    var attempts = 0
    while (vm.uiState.value.gameState == GameState.INITIALIZING && attempts < 100) {
      composeTestRule.mainClock.advanceTimeByFrame()
      Thread.sleep(10)
      attempts++
    }
    advanceFrames(240L)
  }

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AA Rotation", appName)
  }

  @Test
  fun `save manager handles serialization, corruption fallback, and persistence across instances`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sample = SaveData(
      currentLevel = 7,
      highestUnlockedLevel = 9,
      completedLevels = setOf(1, 2, 3, 4, 5, 6),
      bestScoreByLevel = mapOf(1 to 720, 6 to 1350),
      overallBestScore = 1350,
      totalSuccessfulAttachments = 42,
      totalFailedAttempts = 5,
      totalCompletedLevels = 6,
      settings = GameSettings(soundEffectsEnabled = false, soundVolume = 0.4f, hapticsEnabled = false),
    )

    val json = SaveManager.serializeToJson(sample)
    val decoded = SaveManager.deserializeFromJson(json)
    assertEquals(sample, decoded)

    // Corrupted JSON falls back cleanly to safe defaults
    val corrupted = SaveManager.deserializeFromJson("{not valid json!!!")
    assertEquals(1, corrupted.currentLevel)
    assertEquals(1, corrupted.highestUnlockedLevel)
    assertTrue(corrupted.settings.soundEffectsEnabled)

    // Persists across SaveManager instances (simulating app close & reopen)
    val writer = SaveManager(context)
    writer.save(sample)
    val reader = SaveManager(context)
    val reloaded = reader.load()
    assertEquals(7, reloaded.currentLevel)
    assertEquals(9, reloaded.highestUnlockedLevel)
    assertEquals(1350, reloaded.overallBestScore)
    assertFalse(reloaded.settings.soundEffectsEnabled)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h915dp")
  fun `cuj navigate main menu, play, launch pin, pause, resume, level select, and settings`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val saveManager = SaveManager(app)
    runBlocking { saveManager.save(SaveData(currentLevel = 1, highestUnlockedLevel = 3, completedLevels = setOf(1, 2))) }

    val vm = GameViewModel(
      application = app,
      saveManager = saveManager,
      soundPlayer = FakeSoundPlayer(),
      hapticsPlayer = FakeHapticsPlayer(),
    )

    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent {
      AARotationTheme {
        AARotationApp(viewModel = vm)
      }
    }
    waitUntilMainMenu(vm)

    // Main Menu visible
    composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("levels_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_button").assertIsDisplayed()

    // Open Level Select and pick Level 2
    composeTestRule.onNodeWithTag("levels_button").performClick()
    advanceFrames(250L)
    assertEquals(GameState.LEVEL_SELECT, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("level_tile_2").performClick()
    advanceFrames(450L)

    // In Gameplay: tap arena to launch 1 pin cleanly
    assertEquals(2, vm.uiState.value.currentLevel)
    composeTestRule.onNodeWithTag("hud_pins_remaining").assertTextEquals("5")
    composeTestRule.onNodeWithTag("gameplay_arena").performTouchInput { click() }
    advanceFrames(240L)
    assertEquals(4, vm.uiState.value.remainingPins)
    composeTestRule.onNodeWithTag("hud_pins_remaining").assertTextEquals("4")

    // Pause -> Resume
    composeTestRule.onNodeWithTag("pause_button").performClick()
    advanceFrames(200L)
    assertEquals(GameState.PAUSED, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("resume_button").assertIsDisplayed().performClick()
    advanceFrames(200L)
    assertEquals(GameState.PLAYING, vm.uiState.value.gameState)

    // Pause -> Main Menu -> Settings -> Reset Dialog
    composeTestRule.onNodeWithTag("pause_button").performClick()
    advanceFrames(200L)
    composeTestRule.onNodeWithTag("pause_main_menu_button").performClick()
    advanceFrames(250L)
    composeTestRule.onNodeWithTag("settings_button").performClick()
    advanceFrames(250L)
    assertEquals(GameState.SETTINGS, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("settings_scroll_list").performTouchInput { swipeUp() }
    advanceFrames(160L)
    composeTestRule.onNodeWithTag("reset_progress_button").performClick()
    advanceFrames(160L)
    assertTrue(vm.uiState.value.showResetConfirmation)
    composeTestRule.onNodeWithTag("cancel_reset_button").assertIsDisplayed().performClick()
    advanceFrames(160L)
    assertFalse(vm.uiState.value.showResetConfirmation)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w320dp-h568dp")
  fun `test 12 responsive layout renders cleanly on compact narrow screen`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val saveManager = SaveManager(app)
    runBlocking { saveManager.save(SaveData(currentLevel = 1, highestUnlockedLevel = 1)) }
    val vm = GameViewModel(
      application = app,
      saveManager = saveManager,
      soundPlayer = FakeSoundPlayer(),
      hapticsPlayer = FakeHapticsPlayer(),
    )

    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent {
      AARotationTheme {
        AARotationApp(viewModel = vm)
      }
    }
    waitUntilMainMenu(vm)
    composeTestRule.onNodeWithTag("play_button").assertIsDisplayed().performClick()
    advanceFrames(250L)
    composeTestRule.onNodeWithTag("hud_level").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hud_pins_remaining").assertIsDisplayed()
    composeTestRule.onNodeWithTag("gameplay_arena").assertIsDisplayed()
  }
}
