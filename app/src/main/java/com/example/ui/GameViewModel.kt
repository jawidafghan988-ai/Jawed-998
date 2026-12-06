package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.game.audio.AudioManager
import com.example.game.audio.SoundCue
import com.example.game.audio.SoundPlayer
import com.example.game.engine.ActiveProjectile
import com.example.game.engine.AttachedPin
import com.example.game.engine.GameState
import com.example.game.engine.GameplayController
import com.example.game.engine.GameplayEvent
import com.example.game.haptics.HapticFeedbackPlayer
import com.example.game.haptics.HapticsManager
import com.example.game.level.DifficultyTier
import com.example.game.persistence.GameSettings
import com.example.game.persistence.SaveData
import com.example.game.persistence.SaveManager
import com.example.game.rotation.RotationBehavior
import com.example.game.rotation.RotationDirection
import com.example.game.settings.SettingsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
  val gameState: GameState = GameState.INITIALIZING,
  val isFirstLaunchIntro: Boolean = true,
  val hasSeenIntro: Boolean = false,
  val currentLevel: Int = 1,
  val highestUnlockedLevel: Int = 1,
  val completedLevels: Set<Int> = emptySet(),
  val bestScoreByLevel: Map<Int, Int> = emptyMap(),
  val overallBestScore: Int = 0,
  val currentLevelBestScore: Int = 0,
  val currentAttemptScore: Int = 0,
  val currentAttemptNumber: Int = 1,
  val remainingPins: Int = 4,
  val totalRequiredPins: Int = 4,
  val difficultyTier: DifficultyTier = DifficultyTier.TUTORIAL,
  val rotationDirection: RotationDirection = RotationDirection.CLOCKWISE,
  val rotationBehavior: RotationBehavior = RotationBehavior.CONSTANT,
  val totalSuccessfulAttachments: Int = 0,
  val totalFailedAttempts: Int = 0,
  val totalCompletedLevels: Int = 0,
  val settings: GameSettings = GameSettings(),
  val showResetConfirmation: Boolean = false,
)

data class ArenaSnapshot(
  val circleAngleDeg: Float = 0f,
  val angularVelocityDegPerSec: Float = 60f,
  val attachedPins: List<AttachedPin> = emptyList(),
  val activeProjectile: ActiveProjectile? = null,
  val remainingPins: Int = 0,
  val totalRequiredPins: Int = 4,
  val corePulse: Float = 0f,
  val levelNumber: Int = 1,
  val gameState: GameState = GameState.INITIALIZING,
)

class GameViewModel(
  application: Application,
  private val saveManager: SaveManager = SaveManager(application),
  private val soundPlayer: SoundPlayer = AudioManager(application),
  private val hapticsPlayer: HapticFeedbackPlayer = HapticsManager(application),
) : AndroidViewModel(application) {

  private val settingsManager = SettingsManager()
  private var saveData = SaveData()
  private var isTransitioningLevel = false
  private var isFirstLaunchIntroSession = true

  val controller: GameplayController = GameplayController(
    onEvent = ::handleGameplayEvent,
  )

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  var frameVersion by mutableLongStateOf(0L)
    private set

  init {
    viewModelScope.launch {
      val loaded = saveManager.load()
      saveData = loaded
      isFirstLaunchIntroSession = !loaded.hasSeenIntro
      settingsManager.update(loaded.settings)
      controller.scoreManager.loadPersistedStats(
        overallBest = loaded.overallBestScore,
        bestByLevel = loaded.bestScoreByLevel,
        attachments = loaded.totalSuccessfulAttachments,
        failedAttempts = loaded.totalFailedAttempts,
        completedLevels = loaded.totalCompletedLevels,
      )
      controller.vfxManager.reducedVfx = loaded.settings.reducedVfx
      applyAudioAndHapticSettings(loaded.settings)
      controller.stateManager.transitionToIntro()
      syncUiState()
    }
  }

  fun currentSnapshot(): ArenaSnapshot {
    @Suppress("UNUSED_VARIABLE")
    val tick = frameVersion
    return ArenaSnapshot(
      circleAngleDeg = controller.rotationController.currentAngleDeg,
      angularVelocityDegPerSec = controller.rotationController.currentAngularVelocityDegPerSec,
      attachedPins = controller.pinController.attachedPins.toList(),
      activeProjectile = controller.projectileController.activeProjectile,
      remainingPins = controller.pinController.remainingPinsToLaunch,
      totalRequiredPins = controller.pinController.totalRequiredPins,
      corePulse = controller.corePulse,
      levelNumber = controller.activeLevelConfig.levelNumber,
      gameState = controller.stateManager.currentState,
    )
  }

  fun onIntroRevealCue() {
    soundPlayer.play(SoundCue.LEVEL_TRANSITION)
  }

  fun skipIntro() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    completeIntro()
  }

  fun completeIntro() {
    if (controller.stateManager.currentState != GameState.INTRO &&
      controller.stateManager.currentState != GameState.INITIALIZING
    ) {
      return
    }
    if (!saveData.hasSeenIntro) {
      saveData = saveData.copy(hasSeenIntro = true)
      persistSaveData()
    }
    controller.stateManager.finishIntro()
    syncUiState()
  }

  fun onFrameTick(deltaSec: Float) {
    if (!controller.stateManager.isSimulationActive()) return
    val prevState = controller.stateManager.currentState
    controller.stepFrame(deltaSec)
    frameVersion++
    if (controller.stateManager.currentState != prevState) {
      syncUiState()
    }
  }

  fun playCurrentLevel() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    startLevel(saveData.currentLevel.coerceAtLeast(1), isRetry = false)
  }

  fun selectAndStartLevel(levelNumber: Int) {
    if (levelNumber < 1 || levelNumber > saveData.highestUnlockedLevel) return
    soundPlayer.play(SoundCue.LEVEL_TRANSITION)
    saveData = saveData.copy(currentLevel = levelNumber)
    persistSaveData()
    startLevel(levelNumber, isRetry = false)
  }

  fun restartLevel() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    val lvl = controller.activeLevelConfig.levelNumber
    startLevel(lvl, isRetry = true)
  }

  fun replayCompletedLevel() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    val lvl = controller.activeLevelConfig.levelNumber
    startLevel(lvl, isRetry = false)
  }

  fun advanceToNextLevel() {
    if (isTransitioningLevel) return
    if (controller.stateManager.currentState != GameState.LEVEL_COMPLETED) return
    isTransitioningLevel = true
    soundPlayer.play(SoundCue.LEVEL_TRANSITION)
    val nextLevel = controller.activeLevelConfig.levelNumber + 1
    saveData = saveData.copy(currentLevel = nextLevel)
    persistSaveData()
    startLevel(nextLevel, isRetry = false)
    isTransitioningLevel = false
  }

  fun onTapShoot(nowMs: Long = System.currentTimeMillis()) {
    val launched = controller.onShootTapped(nowMs)
    if (launched) {
      frameVersion++
      syncUiState()
    }
  }

  fun pauseGame() {
    if (controller.pauseGameplay()) {
      soundPlayer.play(SoundCue.PAUSE)
      soundPlayer.setAmbientActive(false)
      syncUiState()
    }
  }

  fun resumeGame() {
    if (controller.resumeGameplay()) {
      soundPlayer.play(SoundCue.RESUME)
      soundPlayer.setAmbientActive(true)
      syncUiState()
    }
  }

  fun openLevelSelect() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    if (controller.stateManager.transitionToLevelSelect()) {
      soundPlayer.setAmbientActive(false)
      syncUiState()
    }
  }

  fun openSettings() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    if (controller.stateManager.transitionToSettings()) {
      soundPlayer.setAmbientActive(false)
      syncUiState()
    }
  }

  fun openAbout() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    if (controller.stateManager.transitionToAbout()) {
      soundPlayer.setAmbientActive(false)
      syncUiState()
    }
  }

  fun returnToMainMenu() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    controller.projectileController.clear()
    controller.vfxManager.clear()
    controller.stateManager.transitionToMainMenu()
    soundPlayer.setAmbientActive(false)
    syncUiState()
  }

  fun navigateBack() {
    when (controller.stateManager.currentState) {
      GameState.INTRO -> skipIntro()
      GameState.ABOUT -> {
        soundPlayer.play(SoundCue.BUTTON_CLICK)
        controller.stateManager.exitAbout()
        syncUiState()
      }
      GameState.SETTINGS -> {
        soundPlayer.play(SoundCue.BUTTON_CLICK)
        val restored = controller.stateManager.exitSettings()
        soundPlayer.setAmbientActive(restored == GameState.PLAYING)
        syncUiState()
      }
      GameState.LEVEL_SELECT -> returnToMainMenu()
      GameState.LEVEL_START,
      GameState.PLAYING,
      GameState.PROJECTILE_IN_FLIGHT -> pauseGame()
      GameState.PAUSED -> resumeGame()
      GameState.GAME_OVER,
      GameState.LEVEL_COMPLETED -> returnToMainMenu()
      else -> Unit
    }
  }

  fun toggleSoundQuick() {
    val updated = settingsManager.toggleSoundEffects()
    applyUpdatedSettings(updated)
    if (updated.soundEffectsEnabled) {
      soundPlayer.play(SoundCue.BUTTON_CLICK)
    }
  }

  fun setSoundEffectsEnabled(enabled: Boolean) {
    val updated = settingsManager.currentSettings.copy(soundEffectsEnabled = enabled)
    settingsManager.update(updated)
    applyUpdatedSettings(updated)
    if (enabled) soundPlayer.play(SoundCue.BUTTON_CLICK)
  }

  fun setSoundVolume(volume: Float) {
    val updated = settingsManager.setSoundVolume(volume)
    applyUpdatedSettings(updated)
  }

  fun setAmbientAudioEnabled(enabled: Boolean) {
    val updated = settingsManager.currentSettings.copy(ambientAudioEnabled = enabled)
    settingsManager.update(updated)
    applyUpdatedSettings(updated)
    soundPlayer.play(SoundCue.BUTTON_CLICK)
  }

  fun setAmbientVolume(volume: Float) {
    val updated = settingsManager.setAmbientVolume(volume)
    applyUpdatedSettings(updated)
  }

  fun setHapticsEnabled(enabled: Boolean) {
    val updated = settingsManager.currentSettings.copy(hapticsEnabled = enabled)
    settingsManager.update(updated)
    applyUpdatedSettings(updated)
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    if (enabled) hapticsPlayer.onAttach()
  }

  fun setReducedVfx(enabled: Boolean) {
    val updated = settingsManager.currentSettings.copy(reducedVfx = enabled)
    settingsManager.update(updated)
    controller.vfxManager.reducedVfx = enabled
    applyUpdatedSettings(updated)
    soundPlayer.play(SoundCue.BUTTON_CLICK)
  }

  fun requestResetConfirmation() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    _uiState.update { it.copy(showResetConfirmation = true) }
  }

  fun dismissResetConfirmation() {
    _uiState.update { it.copy(showResetConfirmation = false) }
  }

  fun confirmResetProgression() {
    soundPlayer.play(SoundCue.BUTTON_CLICK)
    viewModelScope.launch {
      val preservedSettings = settingsManager.currentSettings
      val fresh = saveManager.resetProgressionPreservingSettings(
        currentSettings = preservedSettings,
        hasSeenIntro = saveData.hasSeenIntro,
      )
      saveData = fresh
      controller.scoreManager.resetAllStats()
      _uiState.update { it.copy(showResetConfirmation = false) }
      syncUiState()
    }
  }

  fun onAppPaused() {
    val state = controller.stateManager.currentState
    if (state == GameState.PLAYING || state == GameState.PROJECTILE_IN_FLIGHT || state == GameState.LEVEL_START) {
      controller.pauseGameplay()
      syncUiState()
    }
    soundPlayer.onAppBackground()
  }

  fun onAppResumed() {
    val state = controller.stateManager.currentState
    val shouldPlayAmbient = state == GameState.PLAYING ||
      state == GameState.PROJECTILE_IN_FLIGHT ||
      state == GameState.LEVEL_START
    soundPlayer.setAmbientActive(shouldPlayAmbient)
  }

  override fun onCleared() {
    super.onCleared()
    soundPlayer.release()
  }

  private fun startLevel(levelNumber: Int, isRetry: Boolean) {
    isTransitioningLevel = false
    controller.loadAndStartLevel(levelNumber, isRetry = isRetry)
    soundPlayer.setAmbientActive(true)
    frameVersion++
    syncUiState()
  }

  private fun handleGameplayEvent(event: GameplayEvent) {
    when (event) {
      is GameplayEvent.LevelStarted -> Unit
      is GameplayEvent.PinLaunched -> soundPlayer.play(SoundCue.PIN_LAUNCH)
      is GameplayEvent.PinAttached -> {
        soundPlayer.play(SoundCue.PIN_ATTACH)
        hapticsPlayer.onAttach()
        syncUiState()
      }
      is GameplayEvent.CollisionOccurred -> {
        soundPlayer.play(SoundCue.COLLISION)
        soundPlayer.setAmbientActive(false)
        hapticsPlayer.onCollision()
        saveData = saveData.copy(
          bestScoreByLevel = controller.scoreManager.getAllBestScores(),
          overallBestScore = controller.scoreManager.overallBestScore,
          totalSuccessfulAttachments = controller.scoreManager.totalSuccessfulAttachments,
          totalFailedAttempts = controller.scoreManager.totalFailedAttempts,
        )
        persistSaveData()
        syncUiState()
      }
      is GameplayEvent.LevelCompleted -> {
        soundPlayer.play(SoundCue.LEVEL_COMPLETE)
        soundPlayer.setAmbientActive(false)
        hapticsPlayer.onLevelComplete()
        val completed = saveData.completedLevels + event.levelNumber
        val nextUnlocked = maxOf(saveData.highestUnlockedLevel, event.levelNumber + 1)
        saveData = saveData.copy(
          currentLevel = event.levelNumber,
          highestUnlockedLevel = nextUnlocked,
          completedLevels = completed,
          bestScoreByLevel = controller.scoreManager.getAllBestScores(),
          overallBestScore = controller.scoreManager.overallBestScore,
          totalSuccessfulAttachments = controller.scoreManager.totalSuccessfulAttachments,
          totalCompletedLevels = controller.scoreManager.totalCompletedLevels,
        )
        persistSaveData()
        syncUiState()
      }
    }
  }

  private fun applyUpdatedSettings(settings: GameSettings) {
    saveData = saveData.copy(settings = settings)
    applyAudioAndHapticSettings(settings)
    persistSaveData()
    syncUiState()
  }

  private fun applyAudioAndHapticSettings(settings: GameSettings) {
    soundPlayer.updateSettings(
      soundEnabled = settings.soundEffectsEnabled,
      soundVolume = settings.soundVolume,
      ambientEnabled = settings.ambientAudioEnabled,
      ambientVolume = settings.ambientVolume,
    )
    hapticsPlayer.setEnabled(settings.hapticsEnabled)
  }

  private fun persistSaveData() {
    val snapshot = saveData
    viewModelScope.launch {
      saveManager.save(snapshot)
    }
  }

  private fun syncUiState() {
    val levelCfg = controller.activeLevelConfig
    _uiState.update { prev ->
      prev.copy(
        gameState = controller.stateManager.currentState,
        isFirstLaunchIntro = isFirstLaunchIntroSession,
        hasSeenIntro = saveData.hasSeenIntro,
        currentLevel = if (controller.stateManager.currentState == GameState.MAIN_MENU) {
          saveData.currentLevel
        } else {
          levelCfg.levelNumber
        },
        highestUnlockedLevel = saveData.highestUnlockedLevel,
        completedLevels = saveData.completedLevels,
        bestScoreByLevel = saveData.bestScoreByLevel,
        overallBestScore = controller.scoreManager.overallBestScore,
        currentLevelBestScore = controller.scoreManager.getBestScoreForLevel(levelCfg.levelNumber),
        currentAttemptScore = controller.scoreManager.currentAttemptScore,
        currentAttemptNumber = controller.scoreManager.currentAttemptNumber,
        remainingPins = controller.pinController.remainingPinsToLaunch,
        totalRequiredPins = controller.pinController.totalRequiredPins,
        difficultyTier = levelCfg.difficultyTier,
        rotationDirection = levelCfg.initialDirection,
        rotationBehavior = levelCfg.rotationBehavior,
        totalSuccessfulAttachments = controller.scoreManager.totalSuccessfulAttachments,
        totalFailedAttempts = controller.scoreManager.totalFailedAttempts,
        totalCompletedLevels = controller.scoreManager.totalCompletedLevels,
        settings = settingsManager.currentSettings,
      )
    }
  }

  companion object {
    fun factory(application: Application): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return GameViewModel(application) as T
        }
      }
  }
}
