package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BamikWordmark
import com.example.ui.components.GameTitle
import com.example.ui.theme.CyberColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated 5-scene cinematic introduction for AA — THE ROTATION.
 *
 * Full first-launch duration: 4.8 seconds (Scenes 01–05).
 * Subsequent-launch condensed transition: 1.5 seconds.
 * Automatically respects reduced visual effects, audio preferences, and lifecycle cancellation.
 */
@Composable
fun CinematicIntroScreen(
  isFirstLaunch: Boolean,
  reducedVfx: Boolean,
  onRevealCue: () -> Unit,
  onSkip: () -> Unit,
  onComplete: () -> Unit,
) {
  val totalDurationSec = if (reducedVfx) 1.4f else if (isFirstLaunch) 4.8f else 1.5f
  var elapsedSec by remember(isFirstLaunch, reducedVfx) { mutableFloatStateOf(0f) }
  var playedRevealCue by remember(isFirstLaunch, reducedVfx) { mutableStateOf(false) }
  var finished by remember(isFirstLaunch, reducedVfx) { mutableStateOf(false) }

  LaunchedEffect(totalDurationSec) {
    var lastNanos = 0L
    while (!finished) {
      withFrameNanos { now ->
        if (lastNanos != 0L) {
          val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
          elapsedSec += dt
          val revealTriggerTime = if (totalDurationSec > 2.5f) 2.0f else 0.35f
          if (!playedRevealCue && elapsedSec >= revealTriggerTime) {
            playedRevealCue = true
            onRevealCue()
          }
          if (elapsedSec >= totalDurationSec && !finished) {
            finished = true
            onComplete()
          }
        }
        lastNanos = now
      }
    }
  }

  // Normalized progress in full timeline space [0.0 .. 4.8s] so condensed mode maps cleanly
  val timelineSec = if (totalDurationSec >= 4.0f) {
    elapsedSec
  } else {
    // Map condensed [0 .. totalDurationSec] across Scenes 03–05 [1.9 .. 4.8]
    1.9f + (elapsedSec / totalDurationSec).coerceIn(0f, 1f) * 2.9f
  }

  // Scene 01 (0.0 - 0.8): Void ring outline fade + scale
  val scene1Alpha = ((timelineSec - 0.05f) / 0.75f).coerceIn(0f, 1f)
  val scene1Scale = 0.65f + 0.35f * easeOutCubic(((timelineSec - 0.05f) / 0.75f).coerceIn(0f, 1f))

  // Scene 02 (0.8 - 2.0): Solid core + rotating pins + cyan center illumination
  val coreAlpha = ((timelineSec - 0.80f) / 0.45f).coerceIn(0f, 1f)
  val pinProgress = ((timelineSec - 0.95f) / 0.95f).coerceIn(0f, 1f)
  val rotationAngleDeg = if (reducedVfx) 24f else ((timelineSec - 0.80f).coerceAtLeast(0f) * 72f) % 360f

  // Scene 03 (2.0 - 3.0): AA — THE ROTATION title reveal
  val titleAlpha = ((timelineSec - 2.0f) / 0.55f).coerceIn(0f, 1f)
  val titleScale = if (reducedVfx) 1f else 0.92f + 0.08f * easeOutCubic(titleAlpha)

  // Scene 04 (3.0 - 4.4): CREATED BY JAWED / A BAMIK GAME signature
  val signatureAlpha = ((timelineSec - 3.0f) / 0.65f).coerceIn(0f, 1f)

  // Scene 05 (4.4 - 4.8): Smooth exit fade to Main Menu
  val exitAlpha = 1f - ((timelineSec - 4.4f) / 0.4f).coerceIn(0f, 1f)
  val masterAlpha = exitAlpha.coerceIn(0f, 1f)

  val canSkip = elapsedSec >= 0.30f

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CyberColors.Background)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .testTag("intro_screen"),
  ) {
    // Animated Canvas backdrop (Scenes 01 & 02)
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer { alpha = masterAlpha },
    ) {
      val cx = size.width / 2f
      val cy = size.height * 0.42f
      val maxRadius = size.minDimension * 0.24f

      // Subtle radial atmospheric glow in Scene 01+
      if (!reducedVfx && scene1Alpha > 0.01f) {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              CyberColors.AccentCyan.copy(alpha = 0.14f * scene1Alpha),
              Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = maxRadius * 2.1f,
          ),
          radius = maxRadius * 2.1f,
          center = Offset(cx, cy),
        )
      }

      // Scene 01 geometric ring outline
      val ringRadius = maxRadius * 1.15f * scene1Scale
      val ringAlpha = scene1Alpha * (1f - 0.55f * titleAlpha)
      drawCircle(
        color = CyberColors.SecondaryWhite.copy(alpha = ringAlpha * 0.55f),
        radius = ringRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 1.4.dp.toPx()),
      )

      // Scene 02 rotating circle + emerging radial pins + cyan rim accent
      if (coreAlpha > 0.01f) {
        val coreRadius = maxRadius * 0.46f
        val fullPinLen = maxRadius * 0.56f
        val visualFadeForTitle = 1f - 0.62f * titleAlpha

        val pinCount = 6
        for (i in 0 until pinCount) {
          val localProgress = ((pinProgress * pinCount) - i).coerceIn(0f, 1f)
          if (localProgress <= 0f) continue
          val angleDeg = rotationAngleDeg + (i * (360f / pinCount))
          val rad = angleDeg * (PI.toFloat() / 180f)
          val ux = cos(rad)
          val uy = sin(rad)
          val currentLen = fullPinLen * easeOutCubic(localProgress)
          val start = Offset(cx + coreRadius * ux, cy + coreRadius * uy)
          val end = Offset(cx + (coreRadius + currentLen) * ux, cy + (coreRadius + currentLen) * uy)
          val isCyan = i == 0

          drawLine(
            color = (if (isCyan) CyberColors.AccentCyan else CyberColors.PrimaryWhite)
              .copy(alpha = coreAlpha * visualFadeForTitle),
            start = start,
            end = end,
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawCircle(
            color = (if (isCyan) CyberColors.AccentCyan else CyberColors.PrimaryWhite)
              .copy(alpha = coreAlpha * visualFadeForTitle),
            radius = 4.8.dp.toPx() * localProgress,
            center = end,
          )
        }

        // Cyan orbital rim accent
        drawArc(
          color = CyberColors.AccentCyan.copy(alpha = 0.85f * coreAlpha * visualFadeForTitle),
          startAngle = rotationAngleDeg - 45f,
          sweepAngle = 110f,
          useCenter = false,
          topLeft = Offset(cx - coreRadius * 1.28f, cy - coreRadius * 1.28f),
          size = Size(coreRadius * 2.56f, coreRadius * 2.56f),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )

        // Central white geometric core
        drawCircle(
          color = CyberColors.PrimaryWhite.copy(alpha = coreAlpha * (1f - 0.72f * titleAlpha)),
          radius = coreRadius,
          center = Offset(cx, cy),
        )
        drawCircle(
          color = CyberColors.AccentCyan.copy(alpha = 0.5f * coreAlpha * (1f - 0.5f * titleAlpha)),
          radius = coreRadius * 0.42f,
          center = Offset(cx, cy),
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }
    }

    // Center Scene 03 & Scene 04 typography overlay
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 28.dp, vertical = 24.dp)
        .graphicsLayer { alpha = masterAlpha },
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Spacer(modifier = Modifier.height(64.dp))

      // Scene 03: AA — THE ROTATION
      Box(
        modifier = Modifier.graphicsLayer {
          alpha = titleAlpha
          scaleX = titleScale
          scaleY = titleScale
        },
      ) {
        GameTitle(aaFontSize = 64.sp)
      }

      Spacer(modifier = Modifier.height(42.dp))

      // Scene 04: CREATED BY JAWED / A BAMIK GAME
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer { alpha = signatureAlpha }
          .testTag("intro_creator_signature"),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.brand_created_by),
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
          color = CyberColors.MutedGray,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.brand_jawed),
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp,
          ),
          color = CyberColors.MetallicAccent,
        )
        Spacer(modifier = Modifier.height(14.dp))
        BamikWordmark(logoSize = 22.dp, showSubline = true)
      }
    }

    // Skip control (available after opening animation begins)
    if (canSkip) {
      val skipCd = stringResource(R.string.cd_skip_intro)
      Surface(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(16.dp)
          .minimumInteractiveComponentSize()
          .clickable(role = Role.Button, onClick = onSkip)
          .testTag("skip_intro_button")
          .semantics { contentDescription = skipCd },
        shape = RoundedCornerShape(8.dp),
        color = CyberColors.SecondaryBackground.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, CyberColors.HairlineBorder),
      ) {
        Text(
          text = stringResource(R.string.action_skip_intro),
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
          color = CyberColors.SecondaryWhite,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
      }
    }
  }
}

private fun easeOutCubic(t: Float): Float {
  val inv = 1f - t.coerceIn(0f, 1f)
  return 1f - inv * inv * inv
}
