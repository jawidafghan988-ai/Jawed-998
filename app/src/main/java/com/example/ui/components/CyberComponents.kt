package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  accentColor: Color = CyberColors.AccentCyan,
) {
  Button(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 54.dp)
      .minimumInteractiveComponentSize()
      .let { if (testTag != null) it.testTag(testTag) else it },
    shape = RoundedCornerShape(10.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = accentColor,
      contentColor = CyberColors.Background,
    ),
    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
    )
  }
}

@Composable
fun CyberSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  borderColor: Color = CyberColors.HairlineBorder,
  textColor: Color = CyberColors.PrimaryWhite,
) {
  OutlinedButton(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .minimumInteractiveComponentSize()
      .let { if (testTag != null) it.testTag(testTag) else it },
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, borderColor),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = CyberColors.SecondaryBackground,
      contentColor = textColor,
    ),
    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun CyberHudIconButton(
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier
      .size(48.dp)
      .minimumInteractiveComponentSize(),
    shape = RoundedCornerShape(10.dp),
    color = CyberColors.SecondaryBackground,
    border = BorderStroke(1.dp, CyberColors.HairlineBorder),
  ) {
    IconButton(
      onClick = onClick,
      modifier = Modifier.testTag(testTag),
    ) {
      content()
    }
  }
}

/**
 * Subtle animated rotating geometric emblem displayed behind/above the Main Menu title.
 */
@Composable
fun MainMenuOrbitalEmblem(
  modifier: Modifier = Modifier,
  emblemSize: androidx.compose.ui.unit.Dp = 200.dp,
  reducedVfx: Boolean = false,
) {
  var angleDeg by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(reducedVfx) {
    if (reducedVfx) return@LaunchedEffect
    var lastNanos = 0L
    while (true) {
      withFrameNanos { now ->
        if (lastNanos != 0L) {
          val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
          angleDeg = (angleDeg + 34f * dt) % 360f
        }
        lastNanos = now
      }
    }
  }

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(emblemSize)) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val coreRadius = size.minDimension * 0.21f
      val pinLen = size.minDimension * 0.21f
      val outerRadius = coreRadius + pinLen

      // Faint orbital guide ring
      drawCircle(
        color = CyberColors.HairlineBorder,
        radius = outerRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2.dp.toPx()),
      )

      // Cyan scanning arc
      drawArc(
        color = CyberColors.AccentCyan.copy(alpha = 0.72f),
        startAngle = angleDeg,
        sweepAngle = 82f,
        useCenter = false,
        topLeft = Offset(cx - coreRadius * 1.42f, cy - coreRadius * 1.42f),
        size = Size(coreRadius * 2.84f, coreRadius * 2.84f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
      )

      // Symmetrical rotating pins
      val pinAngles = listOf(0f, 60f, 120f, 180f, 240f, 300f)
      pinAngles.forEachIndexed { idx, baseDeg ->
        val rad = (angleDeg + baseDeg) * (PI.toFloat() / 180f)
        val ux = cos(rad)
        val uy = sin(rad)
        val start = Offset(cx + coreRadius * ux, cy + coreRadius * uy)
        val end = Offset(cx + outerRadius * ux, cy + outerRadius * uy)
        val isAccent = idx == 0
        drawLine(
          color = if (isAccent) CyberColors.AccentCyan else CyberColors.SecondaryWhite.copy(alpha = 0.65f),
          start = start,
          end = end,
          strokeWidth = 1.6.dp.toPx(),
        )
        drawCircle(
          color = if (isAccent) CyberColors.AccentCyan else CyberColors.PrimaryWhite,
          radius = 5.5.dp.toPx(),
          center = end,
        )
      }

      // Solid white center core
      drawCircle(
        color = CyberColors.PrimaryWhite,
        radius = coreRadius,
        center = Offset(cx, cy),
      )
      drawCircle(
        color = CyberColors.Background,
        radius = coreRadius * 0.84f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.5.dp.toPx()),
      )
    }
  }
}
