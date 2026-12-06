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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.GameUiState
import com.example.ui.components.BamikWordmark
import com.example.ui.components.MinimalIconButton
import com.example.ui.components.PremiumDialog
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsActionRow
import com.example.ui.components.SettingsRow
import com.example.ui.theme.CyberColors

@Composable
fun SettingsScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onOpenAbout: () -> Unit,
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
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MinimalIconButton(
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
        SectionHeader(title = stringResource(R.string.section_audio))

        SettingsCard {
          SettingsRow(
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
          Spacer(modifier = Modifier.height(10.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(CyberColors.HairlineBorder),
          )
          Spacer(modifier = Modifier.height(10.dp))
          SettingsRow(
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

        SectionHeader(title = stringResource(R.string.section_feedback))

        SettingsCard {
          SettingsRow(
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
          SettingsRow(
            title = stringResource(R.string.setting_reduced_vfx),
            subtitle = stringResource(R.string.setting_reduced_vfx_desc),
            checked = settings.reducedVfx,
            onCheckedChange = onReducedVfxChanged,
            testTag = "settings_reduced_vfx_toggle",
          )
        }

        SectionHeader(title = stringResource(R.string.section_statistics))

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

        SectionHeader(title = stringResource(R.string.section_about_studio))

        SettingsCard {
          SettingsActionRow(
            title = stringResource(R.string.setting_about_game),
            subtitle = stringResource(R.string.setting_about_game_desc),
            onClick = onOpenAbout,
            testTag = "settings_about_row",
            trailing = {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = CyberColors.MutedGray,
              )
            },
          )
          Spacer(modifier = Modifier.height(10.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(CyberColors.HairlineBorder),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "${stringResource(R.string.title_aa)} — ${stringResource(R.string.title_subtitle)}",
                style = MaterialTheme.typography.labelMedium,
                color = CyberColors.PrimaryWhite,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${stringResource(R.string.brand_created_by_jawed)} · ${stringResource(R.string.brand_a_bamik_game)}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberColors.MetallicAccent,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(
                  R.string.about_version_format,
                  BuildConfig.VERSION_NAME,
                  BuildConfig.VERSION_CODE,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = CyberColors.MutedGray,
              )
            }
            BamikWordmark(logoSize = 20.dp, showSubline = false)
          }
        }

        SectionHeader(title = stringResource(R.string.section_data))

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
          SecondaryActionButton(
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
    PremiumDialog(
      title = stringResource(R.string.dialog_reset_title),
      onDismissRequest = onDismissReset,
      borderColor = CyberColors.FailureRed.copy(alpha = 0.6f),
    ) {
      Text(
        text = stringResource(R.string.dialog_reset_message),
        style = MaterialTheme.typography.bodyMedium,
        color = CyberColors.SecondaryWhite,
      )
      Spacer(modifier = Modifier.height(18.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SecondaryActionButton(
          text = stringResource(R.string.dialog_cancel),
          onClick = onDismissReset,
          testTag = "cancel_reset_button",
          modifier = Modifier.weight(1f),
        )
        SecondaryActionButton(
          text = stringResource(R.string.dialog_confirm_reset),
          onClick = onConfirmReset,
          testTag = "confirm_reset_button",
          borderColor = CyberColors.FailureRed,
          textColor = CyberColors.FailureRed,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun SettingsCard(
  borderColor: Color = CyberColors.HairlineBorder,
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
