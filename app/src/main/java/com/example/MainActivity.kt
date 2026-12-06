package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.engine.GameState
import com.example.ui.GameViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CinematicIntroScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AARotationTheme
import com.example.ui.theme.CyberColors

class MainActivity : ComponentActivity() {
  private val viewModel: GameViewModel by viewModels {
    GameViewModel.factory(application)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(CyberColors.Background.toArgb()),
      navigationBarStyle = SystemBarStyle.dark(CyberColors.Background.toArgb()),
    )
    setContent {
      AARotationTheme {
        AARotationApp(viewModel = viewModel)
      }
    }
  }
}

private enum class ActiveScreen {
  INITIALIZING,
  INTRO,
  MAIN_MENU,
  LEVEL_SELECT,
  SETTINGS,
  ABOUT,
  GAMEPLAY,
}

@Composable
fun AARotationApp(viewModel: GameViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
        Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val screen = when (uiState.gameState) {
    GameState.INITIALIZING -> ActiveScreen.INITIALIZING
    GameState.INTRO -> ActiveScreen.INTRO
    GameState.MAIN_MENU -> ActiveScreen.MAIN_MENU
    GameState.LEVEL_SELECT -> ActiveScreen.LEVEL_SELECT
    GameState.SETTINGS -> ActiveScreen.SETTINGS
    GameState.ABOUT -> ActiveScreen.ABOUT
    GameState.LEVEL_START,
    GameState.PLAYING,
    GameState.PROJECTILE_IN_FLIGHT,
    GameState.PAUSED,
    GameState.LEVEL_COMPLETED,
    GameState.GAME_OVER -> ActiveScreen.GAMEPLAY
  }

  Crossfade(
    targetState = screen,
    animationSpec = tween(durationMillis = 200),
    label = "screen_transition",
  ) { active ->
    when (active) {
      ActiveScreen.INITIALIZING -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(CyberColors.Background),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = CyberColors.AccentCyan)
        }
      }

      ActiveScreen.INTRO -> {
        CinematicIntroScreen(
          isFirstLaunch = uiState.isFirstLaunchIntro,
          reducedVfx = uiState.settings.reducedVfx,
          onRevealCue = viewModel::onIntroRevealCue,
          onSkip = viewModel::skipIntro,
          onComplete = viewModel::completeIntro,
        )
      }

      ActiveScreen.MAIN_MENU -> {
        MainMenuScreen(
          uiState = uiState,
          onPlayClick = viewModel::playCurrentLevel,
          onLevelsClick = viewModel::openLevelSelect,
          onSettingsClick = viewModel::openSettings,
          onAboutClick = viewModel::openAbout,
          onToggleSound = viewModel::toggleSoundQuick,
        )
      }

      ActiveScreen.LEVEL_SELECT -> {
        LevelSelectScreen(
          uiState = uiState,
          onSelectLevel = viewModel::selectAndStartLevel,
          onBack = viewModel::navigateBack,
        )
      }

      ActiveScreen.SETTINGS -> {
        SettingsScreen(
          uiState = uiState,
          onBack = viewModel::navigateBack,
          onOpenAbout = viewModel::openAbout,
          onSoundEffectsChanged = viewModel::setSoundEffectsEnabled,
          onSoundVolumeChanged = viewModel::setSoundVolume,
          onAmbientAudioChanged = viewModel::setAmbientAudioEnabled,
          onAmbientVolumeChanged = viewModel::setAmbientVolume,
          onHapticsChanged = viewModel::setHapticsEnabled,
          onReducedVfxChanged = viewModel::setReducedVfx,
          onRequestReset = viewModel::requestResetConfirmation,
          onDismissReset = viewModel::dismissResetConfirmation,
          onConfirmReset = viewModel::confirmResetProgression,
        )
      }

      ActiveScreen.ABOUT -> {
        AboutScreen(
          onBack = viewModel::navigateBack,
        )
      }

      ActiveScreen.GAMEPLAY -> {
        GameplayScreen(
          uiState = uiState,
          snapshotProvider = viewModel::currentSnapshot,
          vfxManager = viewModel.controller.vfxManager,
          onFrameTick = viewModel::onFrameTick,
          onShootTap = { viewModel.onTapShoot() },
          onPauseClick = viewModel::pauseGame,
          onResumeClick = viewModel::resumeGame,
          onRestartClick = viewModel::restartLevel,
          onReplayClick = viewModel::replayCompletedLevel,
          onNextLevelClick = viewModel::advanceToNextLevel,
          onMainMenuClick = viewModel::returnToMainMenu,
          onToggleSound = viewModel::toggleSoundQuick,
          onSetSoundEnabled = viewModel::setSoundEffectsEnabled,
          onSetHapticsEnabled = viewModel::setHapticsEnabled,
          onBackPressed = viewModel::navigateBack,
        )
      }
    }
  }
}
