package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.level.DifficultyTier
import com.example.ui.theme.CyberColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrimaryActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  accentColor: Color = CyberColors.AccentCyan,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.97f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "primary_btn_scale",
  )

  Button(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 54.dp)
      .minimumInteractiveComponentSize()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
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
fun SecondaryActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  borderColor: Color = CyberColors.HairlineBorder,
  textColor: Color = CyberColors.PrimaryWhite,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.975f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "secondary_btn_scale",
  )

  OutlinedButton(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .minimumInteractiveComponentSize()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .let { if (testTag != null) it.testTag(testTag) else it },
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, borderColor),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = CyberColors.SecondaryBackground,
      contentColor = textColor,
    ),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun MinimalIconButton(
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  borderColor: Color = CyberColors.HairlineBorder,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "icon_btn_scale",
  )

  Surface(
    modifier = modifier
      .size(48.dp)
      .minimumInteractiveComponentSize()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      },
    shape = RoundedCornerShape(10.dp),
    color = CyberColors.SecondaryBackground,
    border = BorderStroke(1.dp, borderColor),
  ) {
    IconButton(
      onClick = onClick,
      interactionSource = interactionSource,
      modifier = Modifier.testTag(testTag),
    ) {
      content()
    }
  }
}

@Composable
fun LevelIndicator(
  levelNumber: Int,
  difficultyTier: DifficultyTier,
  attemptNumber: Int,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(R.string.label_level_prefix, levelNumber),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = CyberColors.PrimaryWhite,
        modifier = Modifier.testTag("hud_level"),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Surface(
        shape = RoundedCornerShape(4.dp),
        color = CyberColors.ElevatedSurface,
        border = BorderStroke(1.dp, CyberColors.HairlineBorder),
      ) {
        Text(
          text = difficultyTier.label,
          style = MaterialTheme.typography.labelSmall,
          color = CyberColors.AccentCyan,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = stringResource(R.string.label_attempt, attemptNumber),
      style = MaterialTheme.typography.labelSmall,
      color = CyberColors.MutedGray,
    )
  }
}

@Composable
fun ScoreIndicator(
  label: String,
  score: Int,
  modifier: Modifier = Modifier,
  valueTag: String? = null,
  valueColor: Color = CyberColors.PrimaryWhite,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = CyberColors.MutedGray,
    )
    Text(
      text = score.toString(),
      style = MaterialTheme.typography.labelLarge,
      color = valueColor,
      modifier = if (valueTag != null) Modifier.testTag(valueTag) else Modifier,
    )
  }
}

@Composable
fun PinCounter(
  remainingPins: Int,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.label_pins_left),
      style = MaterialTheme.typography.labelSmall,
      color = CyberColors.MutedGray,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .background(CyberColors.AccentCyan, RoundedCornerShape(50)),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = remainingPins.toString(),
        style = MaterialTheme.typography.labelLarge,
        color = CyberColors.AccentCyan,
        modifier = Modifier.testTag("hud_pins_remaining"),
      )
    }
  }
}

@Composable
fun ProgressIndicator(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val clamped = progress.coerceIn(0f, 1f)
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(2.5.dp)
      .background(CyberColors.HairlineBorder.copy(alpha = 0.6f), RoundedCornerShape(2.dp)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(clamped)
        .height(2.5.dp)
        .background(CyberColors.AccentCyan, RoundedCornerShape(2.dp)),
    )
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp),
    color = CyberColors.AccentCyan,
    modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
  )
}

@Composable
fun SettingsRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .semantics(mergeDescendants = true) {},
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
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag(testTag),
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
fun SettingsActionRow(
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
  trailing: @Composable () -> Unit = {},
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .clickable(role = Role.Button, onClick = onClick)
      .testTag(testTag)
      .padding(vertical = 4.dp),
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
    trailing()
  }
}

@Composable
fun PremiumDialog(
  title: String,
  onDismissRequest: () -> Unit,
  borderColor: Color = CyberColors.HairlineBorder,
  content: @Composable () -> Unit,
) {
  Dialog(onDismissRequest = onDismissRequest) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp),
      shape = RoundedCornerShape(16.dp),
      color = CyberColors.SecondaryBackground,
      border = BorderStroke(1.dp, borderColor),
    ) {
      Column(modifier = Modifier.padding(22.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = CyberColors.PrimaryWhite,
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
      }
    }
  }
}

/**
 * Backward-compatible aliases so existing callers remain clean while migrating to the full design system.
 */
@Composable
fun CyberPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  accentColor: Color = CyberColors.AccentCyan,
) = PrimaryActionButton(text, onClick, modifier, testTag, accentColor)

@Composable
fun CyberSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  borderColor: Color = CyberColors.HairlineBorder,
  textColor: Color = CyberColors.PrimaryWhite,
) = SecondaryActionButton(text, onClick, modifier, testTag, borderColor, textColor)

@Composable
fun CyberHudIconButton(
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) = MinimalIconButton(onClick, testTag, modifier, content = content)

/**
 * Subtle animated rotating geometric emblem displayed on the Main Menu.
 */
@Composable
fun MainMenuOrbitalEmblem(
  modifier: Modifier = Modifier,
  emblemSize: Dp = 188.dp,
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

      drawCircle(
        color = CyberColors.HairlineBorder,
        radius = outerRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2.dp.toPx()),
      )

      drawArc(
        color = CyberColors.AccentCyan.copy(alpha = 0.72f),
        startAngle = angleDeg,
        sweepAngle = 82f,
        useCenter = false,
        topLeft = Offset(cx - coreRadius * 1.42f, cy - coreRadius * 1.42f),
        size = Size(coreRadius * 2.84f, coreRadius * 2.84f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
      )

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
          radius = 5.dp.toPx(),
          center = end,
        )
      }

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
