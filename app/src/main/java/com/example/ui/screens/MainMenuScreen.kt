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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.outlined.Info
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
import com.example.ui.components.BamikWordmark
import com.example.ui.components.BrandFooter
import com.example.ui.components.GameTitle
import com.example.ui.components.MainMenuOrbitalEmblem
import com.example.ui.components.MinimalIconButton
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.CyberColors

@Composable
fun MainMenuScreen(
  uiState: GameUiState,
  onPlayClick: () -> Unit,
  onLevelsClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onAboutClick: () -> Unit,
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
    val compactHeight = maxHeight < 600.dp
    val emblemSize: Dp = if (compactHeight) 114.dp else 172.dp
    val titleSize = if (compactHeight) 46.sp else 58.sp

    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 520.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // TOP: BAMIK studio identity + About & Sound controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BamikWordmark(logoSize = 24.dp, showSubline = false)

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          MinimalIconButton(
            onClick = onAboutClick,
            testTag = "menu_about_button",
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = stringResource(R.string.cd_about_button),
              tint = CyberColors.SecondaryWhite,
            )
          }

          MinimalIconButton(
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
      }

      // CENTER: AA — THE ROTATION + Animated Orbital Emblem below
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = if (compactHeight) 8.dp else 14.dp),
      ) {
        GameTitle(aaFontSize = titleSize)
        Spacer(modifier = Modifier.height(if (compactHeight) 10.dp else 18.dp))
        MainMenuOrbitalEmblem(
          emblemSize = emblemSize,
          reducedVfx = uiState.settings.reducedVfx,
        )
      }

      // ACTIONS & PROGRESSION SUMMARY + BOTTOM SIGNATURE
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

        PrimaryActionButton(
          text = stringResource(R.string.action_play),
          onClick = onPlayClick,
          testTag = "play_button",
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SecondaryActionButton(
            text = stringResource(R.string.action_levels),
            onClick = onLevelsClick,
            testTag = "levels_button",
            modifier = Modifier.weight(1f),
          )
          SecondaryActionButton(
            text = stringResource(R.string.action_settings),
            onClick = onSettingsClick,
            testTag = "settings_button",
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(if (compactHeight) 10.dp else 14.dp))
        BrandFooter()
      }
    }
  }
}
