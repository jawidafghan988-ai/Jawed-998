package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.config.GameConfig
import com.example.ui.GameUiState
import com.example.ui.components.CyberHudIconButton
import com.example.ui.theme.CyberColors

@Composable
fun LevelSelectScreen(
  uiState: GameUiState,
  onSelectLevel: (Int) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val totalShownLevels = remember(uiState.highestUnlockedLevel) {
    maxOf(GameConfig.TOTAL_DESIGNED_LEVELS, uiState.highestUnlockedLevel + 10)
  }
  val levels = remember(totalShownLevels) { (1..totalShownLevels).toList() }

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
        .widthIn(max = 600.dp)
        .padding(horizontal = 20.dp),
    ) {
      // Top navigation bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          CyberHudIconButton(
            onClick = onBack,
            testTag = "level_select_back_button",
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back_button),
              tint = CyberColors.PrimaryWhite,
            )
          }
          Spacer(modifier = Modifier.width(14.dp))
          Text(
            text = stringResource(R.string.title_level_select),
            style = MaterialTheme.typography.headlineMedium,
            color = CyberColors.PrimaryWhite,
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = CyberColors.SecondaryBackground,
          border = BorderStroke(1.dp, CyberColors.HairlineBorder),
        ) {
          Text(
            text = "${uiState.completedLevels.size}/$totalShownLevels",
            style = MaterialTheme.typography.labelMedium,
            color = CyberColors.AccentCyan,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 68.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(levels, key = { it }) { levelNumber ->
          val isUnlocked = levelNumber <= uiState.highestUnlockedLevel
          val isCompleted = levelNumber in uiState.completedLevels
          val isCurrent = levelNumber == uiState.currentLevel

          LevelTile(
            levelNumber = levelNumber,
            isUnlocked = isUnlocked,
            isCompleted = isCompleted,
            isCurrent = isCurrent,
            onClick = { if (isUnlocked) onSelectLevel(levelNumber) },
          )
        }
      }
    }
  }
}

@Composable
private fun LevelTile(
  levelNumber: Int,
  isUnlocked: Boolean,
  isCompleted: Boolean,
  isCurrent: Boolean,
  onClick: () -> Unit,
) {
  val bgColor = when {
    isCurrent -> CyberColors.AccentCyanDim
    isUnlocked -> CyberColors.SecondaryBackground
    else -> CyberColors.Background
  }
  val borderColor = when {
    isCurrent -> CyberColors.AccentCyan
    isCompleted -> CyberColors.AccentCyan.copy(alpha = 0.5f)
    isUnlocked -> CyberColors.HairlineBorder
    else -> CyberColors.HairlineBorder.copy(alpha = 0.5f)
  }
  val textColor = when {
    isCurrent -> CyberColors.AccentCyan
    isUnlocked -> CyberColors.PrimaryWhite
    else -> CyberColors.MutedGray.copy(alpha = 0.55f)
  }
  val accessibilityLabel = when {
    !isUnlocked -> stringResource(R.string.cd_level_locked, levelNumber)
    isCompleted -> stringResource(R.string.cd_level_completed, levelNumber)
    else -> stringResource(R.string.cd_level_unlocked, levelNumber)
  }

  Surface(
    modifier = Modifier
      .aspectRatio(1f)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(10.dp))
      .clickable(enabled = isUnlocked, onClick = onClick)
      .testTag("level_tile_$levelNumber")
      .semantics { contentDescription = accessibilityLabel },
    shape = RoundedCornerShape(10.dp),
    color = bgColor,
    border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, borderColor),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(6.dp),
    ) {
      Text(
        text = "%02d".format(levelNumber),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = textColor,
        modifier = Modifier.align(Alignment.Center),
      )

      when {
        !isUnlocked -> Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = null,
          tint = CyberColors.MutedGray.copy(alpha = 0.5f),
          modifier = Modifier
            .size(12.dp)
            .align(Alignment.BottomEnd),
        )
        isCompleted -> Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
          tint = CyberColors.AccentCyan,
          modifier = Modifier
            .size(13.dp)
            .align(Alignment.TopEnd),
        )
        isCurrent -> Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = null,
          tint = CyberColors.AccentCyan,
          modifier = Modifier
            .size(13.dp)
            .align(Alignment.TopEnd),
        )
      }
    }
  }
}
