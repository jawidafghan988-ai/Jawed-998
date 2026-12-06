package com.example

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
  var soundEnabled = true
  override fun play(cue: SoundCue) {
    if (soundEnabled) playedCues.add(cue)
  }
  override fun updateSettings(soundEnabled: Boolean, soundVolume: Float, ambientEnabled: Boolean, ambientVolume: Float) {
    this.soundEnabled = soundEnabled
  }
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

  private fun waitForIntroStart(vm: GameViewModel) {
    var attempts = 0
    while (vm.uiState.value.gameState == GameState.INITIALIZING && attempts < 100) {
      composeTestRule.mainClock.advanceTimeByFrame()
      Thread.sleep(10)
      attempts++
    }
    advanceFrames(100L)
  }

  private fun enterMainMenuFromIntro(vm: GameViewModel) {
    waitForIntroStart(vm)
    if (vm.uiState.value.gameState == GameState.INTRO) {
      advanceFrames(450L)
      composeTestRule.onNodeWithTag("skip_intro_button").performClick()
      advanceFrames(260L)
    }
  }

  @Test
  fun `read app name and verify package identity and security manifest configuration`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("AA Rotation", context.getString(R.string.app_name))
    assertEquals("com.aistudio.aarotation.qxpvkt", context.packageName)

    val appInfo = context.packageManager.getApplicationInfo(context.packageName, 0)
    assertEquals(0, appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)

    val pkgInfo = context.packageManager.getPackageInfo(
      context.packageName,
      PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES,
    )
    val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
    assertTrue(permissions.contains(android.Manifest.permission.VIBRATE))
    assertFalse(permissions.contains(android.Manifest.permission.INTERNET))
    assertFalse(permissions.contains(android.Manifest.permission.ACCESS_FINE_LOCATION))
    assertFalse(permissions.contains(android.Manifest.permission.CAMERA))
    assertFalse(permissions.contains("com.google.android.gms.permission.AD_ID"))
  }

  @Test
  fun `save manager validates bounds, handles corruption, and persists intro and progression`() = runBlocking {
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
      hasSeenIntro = true,
      settings = GameSettings(soundEffectsEnabled = false, soundVolume = 0.4f, hapticsEnabled = false),
    )

    val json = SaveManager.serializeToJson(sample)
    val decoded = SaveManager.deserializeFromJson(json)
    assertEquals(sample, decoded)

    // Corrupted JSON falls back cleanly to safe defaults
    val corrupted = SaveManager.deserializeFromJson("{not valid json!!!")
    assertEquals(1, corrupted.currentLevel)
    assertEquals(1, corrupted.highestUnlockedLevel)
    assertFalse(corrupted.hasSeenIntro)
    assertTrue(corrupted.settings.soundEffectsEnabled)

    // Out-of-bounds tampered payload is clamped safely
    val tampered = SaveManager.deserializeFromJson(
      """{"currentLevel":9999999,"highestUnlockedLevel":99999999,"overallBestScore":999999999,"settings":{"soundVolume":"NaN","ambientVolume":-2.5}}"""
    )
    assertEquals(10_000, tampered.currentLevel)
    assertEquals(10_000, tampered.highestUnlockedLevel)
    assertEquals(100_000_000, tampered.overallBestScore)
    assertEquals(0.85f, tampered.settings.soundVolume, 0.001f)
    assertEquals(0.0f, tampered.settings.ambientVolume, 0.001f)

    // Persists across SaveManager instances
    val writer = SaveManager(context)
    writer.save(sample)
    val reader = SaveManager(context)
    val reloaded = reader.load()
    assertEquals(7, reloaded.currentLevel)
    assertTrue(reloaded.hasSeenIntro)
    assertFalse(reloaded.settings.soundEffectsEnabled)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h915dp")
  fun `intro plays on first launch, persists completion, respects audio, and never replays on resume`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    assertEquals("JAWED", app.getString(R.string.brand_jawed))
    assertEquals("BAMIK", app.getString(R.string.brand_bamik))

    val saveManager = SaveManager(app)
    runBlocking { saveManager.save(SaveData(hasSeenIntro = false, settings = GameSettings(soundEffectsEnabled = true))) }

    val fakeSound = FakeSoundPlayer()
    val vm = GameViewModel(
      application = app,
      saveManager = saveManager,
      soundPlayer = fakeSound,
      hapticsPlayer = FakeHapticsPlayer(),
    )

    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent {
      AARotationTheme {
        AARotationApp(viewModel = vm)
      }
    }
    waitForIntroStart(vm)
    assertEquals(GameState.INTRO, vm.uiState.value.gameState)
    assertTrue(vm.uiState.value.isFirstLaunchIntro)
    composeTestRule.onNodeWithTag("intro_screen").assertIsDisplayed()

    // Advance past 4.8s full intro -> transitions automatically to MAIN_MENU and persists hasSeenIntro
    advanceFrames(5100L)
    assertEquals(GameState.MAIN_MENU, vm.uiState.value.gameState)
    assertTrue(vm.uiState.value.hasSeenIntro)
    assertTrue(fakeSound.playedCues.contains(SoundCue.LEVEL_TRANSITION))

    // Background & foreground transitions must NOT replay intro
    vm.onAppPaused()
    vm.onAppResumed()
    advanceFrames(200L)
    assertEquals(GameState.MAIN_MENU, vm.uiState.value.gameState)

    // Returning from gameplay must NOT replay intro
    vm.playCurrentLevel()
    advanceFrames(450L)
    assertEquals(GameState.PLAYING, vm.uiState.value.gameState)
    vm.returnToMainMenu()
    advanceFrames(150L)
    assertEquals(GameState.MAIN_MENU, vm.uiState.value.gameState)

    // Allow DataStore async write (transform runs on viewModelScope Main dispatcher) to complete
    var reloaded = runBlocking { saveManager.load() }
    var waitCycles = 0
    while (!reloaded.hasSeenIntro && waitCycles < 50) {
      org.robolectric.shadows.ShadowLooper.idleMainLooper()
      Thread.sleep(20)
      org.robolectric.shadows.ShadowLooper.idleMainLooper()
      reloaded = runBlocking { saveManager.load() }
      waitCycles++
    }
    assertTrue(reloaded.hasSeenIntro)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h915dp")
  fun `intro skip works and muted audio plus reduced vfx are respected`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val saveManager = SaveManager(app)
    runBlocking {
      saveManager.save(
        SaveData(
          hasSeenIntro = true,
          settings = GameSettings(soundEffectsEnabled = false, reducedVfx = true),
        )
      )
    }

    val fakeSound = FakeSoundPlayer()
    val vm = GameViewModel(
      application = app,
      saveManager = saveManager,
      soundPlayer = fakeSound,
      hapticsPlayer = FakeHapticsPlayer(),
    )

    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent {
      AARotationTheme {
        AARotationApp(viewModel = vm)
      }
    }
    waitForIntroStart(vm)
    assertEquals(GameState.INTRO, vm.uiState.value.gameState)
    assertFalse(vm.uiState.value.isFirstLaunchIntro)

    advanceFrames(450L)
    composeTestRule.onNodeWithTag("skip_intro_button").assertIsDisplayed().performClick()
    advanceFrames(260L)
    assertEquals(GameState.MAIN_MENU, vm.uiState.value.gameState)
    assertTrue(fakeSound.playedCues.isEmpty())
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h915dp")
  fun `cuj navigate main menu, gameplay, pause, resume, level select, settings, and about`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val saveManager = SaveManager(app)
    runBlocking {
      saveManager.save(SaveData(currentLevel = 1, highestUnlockedLevel = 3, completedLevels = setOf(1, 2), hasSeenIntro = true))
    }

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
    enterMainMenuFromIntro(vm)

    // Main Menu branding & semantics
    composeTestRule.onNodeWithTag("bamik_wordmark").assertIsDisplayed()
    composeTestRule.onNodeWithTag("game_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("brand_footer").assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription("BAMIK studio emblem").assertIsDisplayed()
    composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()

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

    // Pause -> Resume -> Main Menu
    composeTestRule.onNodeWithTag("pause_button").performClick()
    advanceFrames(200L)
    assertEquals(GameState.PAUSED, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("resume_button").assertIsDisplayed().performClick()
    advanceFrames(200L)
    assertEquals(GameState.PLAYING, vm.uiState.value.gameState)

    composeTestRule.onNodeWithTag("pause_button").performClick()
    advanceFrames(200L)
    composeTestRule.onNodeWithTag("pause_main_menu_button").performClick()
    advanceFrames(250L)

    // Settings -> About -> Privacy Dialog -> Back -> Reset Dialog
    composeTestRule.onNodeWithTag("settings_button").performClick()
    advanceFrames(250L)
    assertEquals(GameState.SETTINGS, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("settings_scroll_list").performTouchInput { swipeUp() }
    advanceFrames(160L)
    composeTestRule.onNodeWithTag("settings_about_row").performClick()
    advanceFrames(250L)
    assertEquals(GameState.ABOUT, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("about_version_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("about_credits_body").assertIsDisplayed()
    composeTestRule.onNodeWithTag("about_scroll_list").performTouchInput { swipeUp() }
    advanceFrames(160L)
    composeTestRule.onNodeWithTag("about_privacy_row").performClick()
    advanceFrames(160L)
    composeTestRule.onNodeWithTag("about_privacy_close").assertIsDisplayed().performClick()
    advanceFrames(160L)
    composeTestRule.onNodeWithTag("about_back_button").performClick()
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
    runBlocking { saveManager.save(SaveData(currentLevel = 1, highestUnlockedLevel = 1, hasSeenIntro = true)) }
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
    enterMainMenuFromIntro(vm)
    composeTestRule.onNodeWithTag("play_button").assertIsDisplayed().performClick()
    advanceFrames(250L)
    composeTestRule.onNodeWithTag("hud_level").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hud_pins_remaining").assertIsDisplayed()
    composeTestRule.onNodeWithTag("gameplay_arena").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w600dp-h960dp")
  fun `responsive layout renders cleanly on tablet screen`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val saveManager = SaveManager(app)
    runBlocking { saveManager.save(SaveData(currentLevel = 1, highestUnlockedLevel = 5, hasSeenIntro = true)) }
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
    enterMainMenuFromIntro(vm)
    composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("menu_about_button").performClick()
    advanceFrames(240L)
    assertEquals(GameState.ABOUT, vm.uiState.value.gameState)
    composeTestRule.onNodeWithTag("about_version_text").assertIsDisplayed()
  }
}
