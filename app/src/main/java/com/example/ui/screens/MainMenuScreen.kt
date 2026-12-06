package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.GameUiState
import com.example.ui.components.CyberHudIconButton
import com.example.ui.components.CyberPrimaryButton
import com.example.ui.components.CyberSecondaryButton
import com.example.ui.components.MainMenuOrbitalEmblem
import com.example.ui.theme.CyberColors

@Composable
fun MainMenuScreen(
  uiState: GameUiState,
  onPlayClick: () -> Unit,
  onLevelsClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onToggleSound: () -> Unit,
) {
  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(CyberColors.Background)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .padding(horizontal = 24.dp, vertical = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    val compactHeight = maxHeight < 580.dp
    val emblemSize: Dp = if (compactHeight) 116.dp else 196.dp
    val titleSize = if (compactHeight) 46.sp else 60.sp

    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 520.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top bar: sound status pill + quick toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = CyberColors.SecondaryBackground,
          border = BorderStroke(1.dp, CyberColors.HairlineBorder),
          modifier = Modifier.testTag("sound_status_badge"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .background(
                  color = if (uiState.settings.soundEffectsEnabled) CyberColors.AccentCyan else CyberColors.MutedGray,
                  shape = RoundedCornerShape(50),
                ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (uiState.settings.soundEffectsEnabled) {
                stringResource(R.string.label_sound_on)
              } else {
                stringResource(R.string.label_sound_off)
              },
              style = MaterialTheme.typography.labelSmall,
              color = if (uiState.settings.soundEffectsEnabled) CyberColors.SecondaryWhite else CyberColors.MutedGray,
            )
          }
        }

        CyberHudIconButton(
          onClick = onToggleSound,
          testTag = "menu_sound_toggle",
        ) {
          Icon(
            imageVector = if (uiState.settings.soundEffectsEnabled) {
              Icons.AutoMirrored.Filled.VolumeUp
            } else {
              Icons.AutoMirrored.Filled.VolumeOff
            },
            contentDescription = stringResource(R.string.cd_sound_toggle),
            tint = if (uiState.settings.soundEffectsEnabled) CyberColors.AccentCyan else CyberColors.MutedGray,
          )
        }
      }

      // Hero section: rotating emblem + geometric title
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = if (compactHeight) 8.dp else 16.dp),
      ) {
        MainMenuOrbitalEmblem(
          emblemSize = emblemSize,
          reducedVfx = uiState.settings.reducedVfx,
        )
        Spacer(modifier = Modifier.height(if (compactHeight) 6.dp else 12.dp))
        Text(
          text = stringResource(R.string.title_aa),
          style = MaterialTheme.typography.displayLarge.copy(
            fontSize = titleSize,
            lineHeight = titleSize,
            letterSpacing = 6.sp,
          ),
          color = CyberColors.PrimaryWhite,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.title_subtitle),
          style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
          color = CyberColors.AccentCyan,
        )
      }

      // Progression summary & navigation actions
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = CyberColors.SecondaryBackground,
          border = BorderStroke(1.dp, CyberColors.HairlineBorder),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = if (compactHeight) 10.dp else 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.testTag("menu_current_level")) {
              Text(
                text = stringResource(R.string.label_current_level),
                style = MaterialTheme.typography.labelSmall,
                color = CyberColors.MutedGray,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "%02d".format(uiState.currentLevel),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberColors.PrimaryWhite,
              )
            }

            Box(
              modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(CyberColors.HairlineBorder),
            )

            Column(
              horizontalAlignment = Alignment.End,
              modifier = Modifier.testTag("menu_best_score"),
            ) {
              Text(
                text = stringResource(R.string.label_best_score),
                style = MaterialTheme.typography.labelSmall,
                color = CyberColors.MutedGray,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = uiState.overallBestScore.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberColors.AccentCyan,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        CyberPrimaryButton(
          text = stringResource(R.string.action_play),
          onClick = onPlayClick,
          testTag = "play_button",
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CyberSecondaryButton(
            text = stringResource(R.string.action_levels),
            onClick = onLevelsClick,
            testTag = "levels_button",
            modifier = Modifier.weight(1f),
          )
          CyberSecondaryButton(
            text = stringResource(R.string.action_settings),
            onClick = onSettingsClick,
            testTag = "settings_button",
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
      }
    }
  }
}
