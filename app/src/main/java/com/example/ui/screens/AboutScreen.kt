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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.BamikLogo
import com.example.ui.components.BamikWordmark
import com.example.ui.components.GameTitle
import com.example.ui.components.MinimalIconButton
import com.example.ui.components.PremiumDialog
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsActionRow
import com.example.ui.theme.CyberColors

@Composable
fun AboutScreen(
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var showPrivacyDialog by remember { mutableStateOf(false) }
  var showOssDialog by remember { mutableStateOf(false) }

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
          testTag = "about_back_button",
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back_button),
            tint = CyberColors.PrimaryWhite,
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
          text = stringResource(R.string.title_about),
          style = MaterialTheme.typography.headlineMedium,
          color = CyberColors.PrimaryWhite,
        )
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .testTag("about_scroll_list")
          .verticalScroll(rememberScrollState())
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Brand & Creator Signature Hero Card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = CyberColors.SecondaryBackground,
          border = BorderStroke(1.dp, CyberColors.HairlineBorder),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            BamikLogo(size = 44.dp)
            Spacer(modifier = Modifier.height(12.dp))
            GameTitle(aaFontSize = 42.sp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.brand_created_by_jawed),
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.6.sp,
              ),
              color = CyberColors.MetallicAccent,
            )
            Spacer(modifier = Modifier.height(4.dp))
            BamikWordmark(logoSize = 18.dp, showSubline = true)
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = CyberColors.ElevatedSurface,
              border = BorderStroke(1.dp, CyberColors.HairlineBorder),
            ) {
              Text(
                text = stringResource(
                  R.string.about_version_format,
                  BuildConfig.VERSION_NAME,
                  BuildConfig.VERSION_CODE,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = CyberColors.AccentCyan,
                modifier = Modifier
                  .padding(horizontal = 10.dp, vertical = 5.dp)
                  .testTag("about_version_text"),
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.about_description),
              style = MaterialTheme.typography.bodyMedium,
              color = CyberColors.SecondaryWhite,
              textAlign = TextAlign.Center,
            )
          }
        }

        SectionHeader(title = stringResource(R.string.about_credits_title))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = CyberColors.SecondaryBackground,
          border = BorderStroke(1.dp, CyberColors.HairlineBorder),
        ) {
          Text(
            text = stringResource(R.string.about_credits_body),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = CyberColors.SecondaryWhite,
            modifier = Modifier
              .padding(16.dp)
              .testTag("about_credits_body"),
          )
        }

        SectionHeader(title = stringResource(R.string.about_privacy_title))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = CyberColors.SecondaryBackground,
          border = BorderStroke(1.dp, CyberColors.HairlineBorder),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            SettingsActionRow(
              title = stringResource(R.string.about_privacy_title),
              subtitle = stringResource(R.string.about_privacy_summary),
              onClick = { showPrivacyDialog = true },
              testTag = "about_privacy_row",
              trailing = {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = null,
                  tint = CyberColors.MutedGray,
                )
              },
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CyberColors.HairlineBorder),
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsActionRow(
              title = stringResource(R.string.about_oss_title),
              subtitle = stringResource(R.string.about_oss_body),
              onClick = { showOssDialog = true },
              testTag = "about_oss_row",
              trailing = {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = null,
                  tint = CyberColors.MutedGray,
                )
              },
            )
          }
        }
      }
    }
  }

  if (showPrivacyDialog) {
    PremiumDialog(
      title = stringResource(R.string.about_privacy_title),
      onDismissRequest = { showPrivacyDialog = false },
    ) {
      Text(
        text = stringResource(R.string.about_privacy_body),
        style = MaterialTheme.typography.bodyMedium,
        color = CyberColors.SecondaryWhite,
      )
      Spacer(modifier = Modifier.height(16.dp))
      PrimaryActionButton(
        text = stringResource(R.string.action_close),
        onClick = { showPrivacyDialog = false },
        testTag = "about_privacy_close",
      )
    }
  }

  if (showOssDialog) {
    PremiumDialog(
      title = stringResource(R.string.about_oss_title),
      onDismissRequest = { showOssDialog = false },
    ) {
      Text(
        text = stringResource(R.string.about_oss_body),
        style = MaterialTheme.typography.bodyMedium,
        color = CyberColors.SecondaryWhite,
      )
      Spacer(modifier = Modifier.height(16.dp))
      PrimaryActionButton(
        text = stringResource(R.string.action_close),
        onClick = { showOssDialog = false },
        testTag = "about_oss_close",
      )
    }
  }
}
