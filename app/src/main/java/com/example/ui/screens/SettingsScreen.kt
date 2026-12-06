package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.GameUiState
import com.example.ui.components.CyberHudIconButton
import com.example.ui.components.CyberSecondaryButton
import com.example.ui.theme.CyberColors

@Composable
fun SettingsScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onSoundEffectsChanged: (Boolean) -> Unit,
  onSoundVolumeChanged: (Float) -> Unit,
  onAmbientAudioChanged: (Boolean) -> Unit,
  onAmbientVolumeChanged: (Float) -> Unit,
  onHapticsChanged: (Boolean) -> Unit,
  onReducedVfxChanged: (Boolean) -> Unit,
  onRequestReset: () -> Unit,
  onDismissReset: () -> Unit,
  onConfirmReset: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val settings = uiState.settings
  val totalShotsLanded = uiState.totalSuccessfulAttachments
  val totalAttempts = (totalShotsLanded + uiState.totalFailedAttempts).coerceAtLeast(1)
  val precisionPct = ((totalShotsLanded.toFloat() / totalAttempts) * 100f).toInt().coerceIn(0, 100)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CyberColors.Background)
      .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp)
        .padding(horizontal = 20.dp),
    ) {
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CyberHudIconButton(
          onClick = onBack,
          testTag = "settings_back_button",
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back_button),
            tint = CyberColors.PrimaryWhite,
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
          text = stringResource(R.string.title_settings),
          style = MaterialTheme.typography.headlineMedium,
          color = CyberColors.PrimaryWhite,
        )
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .testTag("settings_scroll_list")
          .verticalScroll(rememberScrollState())
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Sound Effects + Volume
        SettingsCard {
          SettingsToggleRow(
            title = stringResource(R.string.setting_sound_effects),
            subtitle = stringResource(R.string.setting_sound_effects_desc),
            checked = settings.soundEffectsEnabled,
            onCheckedChange = onSoundEffectsChanged,
            testTag = "settings_sound_toggle",
          )
          if (settings.soundEffectsEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            SettingsSliderRow(
              label = stringResource(R.string.setting_sound_volume),
              value = settings.soundVolume,
              onValueChange = onSoundVolumeChanged,
              testTag = "settings_sound_volume",
            )
          }
        }

        // Ambient Audio + Volume
        SettingsCard {
          SettingsToggleRow(
            title = stringResource(R.string.setting_ambient_audio),
            subtitle = stringResource(R.string.setting_ambient_audio_desc),
            checked = settings.ambientAudioEnabled,
            onCheckedChange = onAmbientAudioChanged,
            testTag = "settings_ambient_toggle",
          )
          if (settings.ambientAudioEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            SettingsSliderRow(
              label = stringResource(R.string.setting_ambient_volume),
              value = settings.ambientVolume,
              onValueChange = onAmbientVolumeChanged,
              testTag = "settings_ambient_volume",
            )
          }
        }

        // Haptics + Reduced VFX
        SettingsCard {
          SettingsToggleRow(
            title = stringResource(R.string.setting_haptics),
            subtitle = stringResource(R.string.setting_haptics_desc),
            checked = settings.hapticsEnabled,
            onCheckedChange = onHapticsChanged,
            testTag = "settings_haptics_toggle",
          )
          Spacer(modifier = Modifier.height(10.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(CyberColors.HairlineBorder),
          )
          Spacer(modifier = Modifier.height(10.dp))
          SettingsToggleRow(
            title = stringResource(R.string.setting_reduced_vfx),
            subtitle = stringResource(R.string.setting_reduced_vfx_desc),
            checked = settings.reducedVfx,
            onCheckedChange = onReducedVfxChanged,
            testTag = "settings_reduced_vfx_toggle",
          )
        }

        // Lifetime Stats
        SettingsCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            StatColumn(
              label = stringResource(R.string.label_stats_completed),
              value = uiState.completedLevels.size.toString(),
            )
            StatColumn(
              label = stringResource(R.string.label_stats_attachments),
              value = uiState.totalSuccessfulAttachments.toString(),
            )
            StatColumn(
              label = stringResource(R.string.label_stats_accuracy),
              value = "$precisionPct%",
            )
          }
        }

        // Reset Progression with confirmation
        SettingsCard(borderColor = CyberColors.FailureRed.copy(alpha = 0.45f)) {
          Text(
            text = stringResource(R.string.setting_reset_progress),
            style = MaterialTheme.typography.titleMedium,
            color = CyberColors.FailureRed,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.setting_reset_progress_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = CyberColors.MutedGray,
          )
          Spacer(modifier = Modifier.height(12.dp))
          CyberSecondaryButton(
            text = stringResource(R.string.setting_reset_progress).uppercase(),
            onClick = onRequestReset,
            testTag = "reset_progress_button",
            borderColor = CyberColors.FailureRed.copy(alpha = 0.65f),
            textColor = CyberColors.FailureRed,
          )
        }
      }
    }
  }

  if (uiState.showResetConfirmation) {
    AlertDialog(
      onDismissRequest = onDismissReset,
      containerColor = CyberColors.SecondaryBackground,
      titleContentColor = CyberColors.PrimaryWhite,
      textContentColor = CyberColors.SecondaryWhite,
      title = {
        Text(
          text = stringResource(R.string.dialog_reset_title),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.dialog_reset_message),
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(
          onClick = onConfirmReset,
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text(
            text = stringResource(R.string.dialog_confirm_reset),
            color = CyberColors.FailureRed,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDismissReset,
          modifier = Modifier.testTag("cancel_reset_button"),
        ) {
          Text(
            text = stringResource(R.string.dialog_cancel),
            color = CyberColors.SecondaryWhite,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      },
    )
  }
}

@Composable
private fun SettingsCard(
  borderColor: androidx.compose.ui.graphics.Color = CyberColors.HairlineBorder,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = CyberColors.SecondaryBackground,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      content()
    }
  }
}

@Composable
private fun SettingsToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = CyberColors.PrimaryWhite,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = CyberColors.MutedGray,
      )
    }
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

@Composable
private fun SettingsSliderRow(
  label: String,
  value: Float,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = CyberColors.MutedGray,
      )
      Text(
        text = "${(value * 100).toInt()}%",
        style = MaterialTheme.typography.labelSmall,
        color = CyberColors.AccentCyan,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      modifier = Modifier.testTag(testTag),
      colors = SliderDefaults.colors(
        thumbColor = CyberColors.AccentCyan,
        activeTrackColor = CyberColors.AccentCyan,
        inactiveTrackColor = CyberColors.ElevatedSurface,
      ),
    )
  }
}

@Composable
private fun StatColumn(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = CyberColors.MutedGray,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
      color = CyberColors.PrimaryWhite,
    )
  }
}
