package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberColors

/**
 * Original abstract geometric 'B' studio emblem for BAMIK.
 * Constructed from a precision vertical spine, dual orbital half-rings, and a cyan focus node.
 */
@Composable
fun BamikLogo(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
  primaryColor: Color = CyberColors.PrimaryWhite,
  accentColor: Color = CyberColors.AccentCyan,
) {
  val cd = stringResource(R.string.cd_bamik_logo)
  Canvas(
    modifier = modifier
      .size(size)
      .semantics { contentDescription = cd },
  ) {
    val w = this.size.width
    val h = this.size.height
    val stroke = (w * 0.11f).coerceAtLeast(1.8.dp.toPx())
    val spineX = w * 0.24f
    val topY = h * 0.14f
    val midY = h * 0.50f
    val botY = h * 0.86f

    // Precision vertical spine
    drawLine(
      color = primaryColor,
      start = Offset(spineX, topY),
      end = Offset(spineX, botY),
      strokeWidth = stroke,
      cap = StrokeCap.Square,
    )

    // Upper orbital lobe of 'B'
    val upperRadius = (midY - topY) * 0.5f
    drawLine(
      color = primaryColor,
      start = Offset(spineX, topY),
      end = Offset(w * 0.52f, topY),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawArc(
      color = primaryColor,
      startAngle = -90f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = Offset(w * 0.52f - upperRadius, topY),
      size = Size(upperRadius * 2f, upperRadius * 2f),
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )

    // Center precision divider
    drawLine(
      color = accentColor,
      start = Offset(spineX + stroke * 0.6f, midY),
      end = Offset(w * 0.54f, midY),
      strokeWidth = stroke * 0.85f,
      cap = StrokeCap.Round,
    )

    // Lower orbital lobe of 'B' (slightly wider for architectural balance)
    val lowerRadius = (botY - midY) * 0.5f
    drawArc(
      color = primaryColor,
      startAngle = -90f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = Offset(w * 0.56f - lowerRadius, midY),
      size = Size(lowerRadius * 2f, lowerRadius * 2f),
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    drawLine(
      color = primaryColor,
      start = Offset(spineX, botY),
      end = Offset(w * 0.56f, botY),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )

    // Cyan orbital anchor dot
    drawCircle(
      color = accentColor,
      radius = stroke * 0.55f,
      center = Offset(spineX, topY),
    )
  }
}

@Composable
fun BamikWordmark(
  modifier: Modifier = Modifier,
  logoSize: Dp = 24.dp,
  showSubline: Boolean = false,
) {
  Row(
    modifier = modifier.testTag("bamik_wordmark"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    BamikLogo(size = logoSize)
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(
        text = stringResource(R.string.brand_bamik),
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 3.5.sp,
        ),
        color = CyberColors.PrimaryWhite,
      )
      if (showSubline) {
        Text(
          text = stringResource(R.string.brand_a_bamik_game),
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
          color = CyberColors.MutedGray,
        )
      }
    }
  }
}

@Composable
fun GameTitle(
  modifier: Modifier = Modifier,
  aaFontSize: TextUnit = 56.sp,
) {
  Column(
    modifier = modifier.testTag("game_title"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.title_aa),
      style = MaterialTheme.typography.displayLarge.copy(
        fontSize = aaFontSize,
        lineHeight = aaFontSize,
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
}

@Composable
fun BrandFooter(
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.testTag("brand_footer"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.brand_created_by_jawed),
      style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.4.sp),
      color = CyberColors.MetallicAccent.copy(alpha = 0.9f),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = stringResource(R.string.brand_a_bamik_game),
      style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.0.sp),
      color = CyberColors.MutedGray,
    )
  }
}
