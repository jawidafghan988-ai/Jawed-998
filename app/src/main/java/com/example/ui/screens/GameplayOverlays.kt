package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.GameUiState
import com.example.ui.components.CyberPrimaryButton
import com.example.ui.components.CyberSecondaryButton
import com.example.ui.theme.CyberColors

@Composable
fun PauseOverlay(
  uiState: GameUiState,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onMainMenu: () -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onToggleHaptics: (Boolean) -> Unit,
) {
  OverlayScrim {
    OverlayCard(borderColor = CyberColors.HairlineBorder) {
      Icon(
        imageVector = Icons.Default.Pause,
        contentDescription = null,
        tint = CyberColors.AccentCyan,
        modifier = Modifier.size(32.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.title_paused),
        style = MaterialTheme.typography.headlineLarge,
        color = CyberColors.PrimaryWhite,
      )
      Text(
        text = stringResource(R.string.label_level_prefix, uiState.currentLevel),
        style = MaterialTheme.typography.labelMedium,
        color = CyberColors.MutedGray,
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Inline quick sound & haptics controls inside pause menu
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberColors.Background,
        border = BorderStroke(1.dp, CyberColors.HairlineBorder),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
          QuickToggleRow(
            label = stringResource(R.string.setting_sound_effects),
            checked = uiState.settings.soundEffectsEnabled,
            onCheckedChange = onToggleSound,
            testTag = "pause_sound_switch",
          )
          QuickToggleRow(
            label = stringResource(R.string.setting_haptics),
            checked = uiState.settings.hapticsEnabled,
            onCheckedChange = onToggleHaptics,
            testTag = "pause_haptics_switch",
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      CyberPrimaryButton(
        text = stringResource(R.string.action_resume),
        onClick = onResume,
        testTag = "resume_button",
      )
      Spacer(modifier = Modifier.height(10.dp))
      CyberSecondaryButton(
        text = stringResource(R.string.action_restart),
        onClick = onRestart,
        testTag = "pause_restart_button",
      )
      Spacer(modifier = Modifier.height(10.dp))
      CyberSecondaryButton(
        text = stringResource(R.string.action_main_menu),
        onClick = onMainMenu,
        testTag = "pause_main_menu_button",
      )
    }
  }
}

@Composable
fun GameOverOverlay(
  uiState: GameUiState,
  onRestart: () -> Unit,
  onMainMenu: () -> Unit,
) {
  OverlayScrim {
    OverlayCard(borderColor = CyberColors.FailureRed.copy(alpha = 0.65f)) {
      Icon(
        imageVector = Icons.Default.ErrorOutline,
        contentDescription = null,
        tint = CyberColors.FailureRed,
        modifier = Modifier.size(34.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.title_level_failed),
        style = MaterialTheme.typography.headlineLarge,
        color = CyberColors.FailureRed,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "${stringResource(R.string.label_level_prefix, uiState.currentLevel)}  ·  ${
          stringResource(R.string.label_attempt, uiState.currentAttemptNumber)
        }",
        style = MaterialTheme.typography.labelMedium,
        color = CyberColors.SecondaryWhite,
      )

      Spacer(modifier = Modifier.height(18.dp))

      ResultMetricsBox(
        leftLabel = stringResource(R.string.label_score),
        leftValue = uiState.currentAttemptScore.toString(),
        rightLabel = stringResource(R.string.label_best_result),
        rightValue = maxOf(uiState.currentLevelBestScore, uiState.overallBestScore).toString(),
        rightValueColor = CyberColors.PrimaryWhite,
      )

      Spacer(modifier = Modifier.height(20.dp))

      CyberPrimaryButton(
        text = stringResource(R.string.action_restart),
        onClick = onRestart,
        testTag = "gameover_restart_button",
        accentColor = CyberColors.FailureRed,
      )
      Spacer(modifier = Modifier.height(10.dp))
      CyberSecondaryButton(
        text = stringResource(R.string.action_main_menu),
        onClick = onMainMenu,
        testTag = "gameover_main_menu_button",
      )
    }
  }
}

@Composable
fun LevelCompleteOverlay(
  uiState: GameUiState,
  onNextLevel: () -> Unit,
  onReplay: () -> Unit,
  onMainMenu: () -> Unit,
) {
  OverlayScrim {
    OverlayCard(borderColor = CyberColors.AccentCyan.copy(alpha = 0.75f)) {
      Icon(
        imageVector = Icons.Default.CheckCircle,
        contentDescription = null,
        tint = CyberColors.AccentCyan,
        modifier = Modifier.size(34.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.title_level_completed),
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = CyberColors.AccentCyan,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.label_level_prefix, uiState.currentLevel),
        style = MaterialTheme.typography.labelMedium,
        color = CyberColors.SecondaryWhite,
      )

      Spacer(modifier = Modifier.height(18.dp))

      ResultMetricsBox(
        leftLabel = stringResource(R.string.label_level_score),
        leftValue = uiState.currentAttemptScore.toString(),
        rightLabel = stringResource(R.string.label_total_score),
        rightValue = uiState.overallBestScore.toString(),
        rightValueColor = CyberColors.AccentCyan,
      )

      Spacer(modifier = Modifier.height(20.dp))

      CyberPrimaryButton(
        text = stringResource(R.string.action_next_level),
        onClick = onNextLevel,
        testTag = "next_level_button",
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CyberSecondaryButton(
          text = stringResource(R.string.action_replay),
          onClick = onReplay,
          testTag = "replay_button",
          modifier = Modifier.weight(1f),
        )
        CyberSecondaryButton(
          text = stringResource(R.string.action_main_menu),
          onClick = onMainMenu,
          testTag = "complete_main_menu_button",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun OverlayScrim(content: @Composable () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CyberColors.Background.copy(alpha = 0.84f))
      // Consume pointer events so background gameplay never receives stray touches under overlays
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            awaitPointerEvent()
          }
        }
      }
      .padding(horizontal = 24.dp),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
private fun OverlayCard(
  borderColor: Color,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .widthIn(max = 420.dp),
    shape = RoundedCornerShape(16.dp),
    color = CyberColors.SecondaryBackground,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      content()
    }
  }
}

@Composable
private fun ResultMetricsBox(
  leftLabel: String,
  leftValue: String,
  rightLabel: String,
  rightValue: String,
  rightValueColor: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(10.dp),
    color = CyberColors.Background,
    border = BorderStroke(1.dp, CyberColors.HairlineBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = leftLabel,
          style = MaterialTheme.typography.labelSmall,
          color = CyberColors.MutedGray,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = leftValue,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
          color = CyberColors.PrimaryWhite,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = rightLabel,
          style = MaterialTheme.typography.labelSmall,
          color = CyberColors.MutedGray,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = rightValue,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
          color = rightValueColor,
        )
      }
    }
  }
}

@Composable
private fun QuickToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = CyberColors.SecondaryWhite,
    )
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
      colors = SwitchDefaults.colors(
        checkedThumbColor = CyberColors.Background,
        checkedTrackColor = CyberColors.AccentCyan,
        uncheckedThumbColor = CyberColors.MutedGray,
        uncheckedTrackColor = CyberColors.ElevatedSurface,
      ),
    )
  }
}
