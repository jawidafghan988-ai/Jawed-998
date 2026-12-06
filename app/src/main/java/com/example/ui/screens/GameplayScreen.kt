package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.config.GameConfig
import com.example.game.engine.GameState
import com.example.game.physics.AngleMath
import com.example.game.vfx.ParticleTone
import com.example.game.vfx.VFXManager
import com.example.ui.ArenaSnapshot
import com.example.ui.GameUiState
import com.example.ui.components.LevelIndicator
import com.example.ui.components.MinimalIconButton
import com.example.ui.components.PinCounter
import com.example.ui.components.ProgressIndicator
import com.example.ui.components.ScoreIndicator
import com.example.ui.theme.CyberColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun GameplayScreen(
  uiState: GameUiState,
  snapshotProvider: () -> ArenaSnapshot,
  vfxManager: VFXManager,
  onFrameTick: (Float) -> Unit,
  onShootTap: () -> Unit,
  onPauseClick: () -> Unit,
  onResumeClick: () -> Unit,
  onRestartClick: () -> Unit,
  onReplayClick: () -> Unit,
  onNextLevelClick: () -> Unit,
  onMainMenuClick: () -> Unit,
  onToggleSound: () -> Unit,
  onSetSoundEnabled: (Boolean) -> Unit,
  onSetHapticsEnabled: (Boolean) -> Unit,
  onBackPressed: () -> Unit,
) {
  BackHandler(enabled = true) {
    onBackPressed()
  }

  val simulationActive = uiState.gameState == GameState.LEVEL_START ||
    uiState.gameState == GameState.PLAYING ||
    uiState.gameState == GameState.PROJECTILE_IN_FLIGHT ||
    uiState.gameState == GameState.GAME_OVER ||
    uiState.gameState == GameState.LEVEL_COMPLETED

  LaunchedEffect(simulationActive) {
    if (!simulationActive) return@LaunchedEffect
    var lastFrameNanos = 0L
    while (true) {
      withFrameNanos { frameNanos ->
        if (lastFrameNanos != 0L) {
          val deltaSec = (frameNanos - lastFrameNanos) / 1_000_000_000f
          onFrameTick(deltaSec)
        }
        lastFrameNanos = frameNanos
      }
    }
  }

  val context = LocalContext.current
  val numberTypeface = remember(context) {
    runCatching { ResourcesCompat.getFont(context, R.font.jetbrains_mono) }.getOrNull()
      ?: Typeface.MONOSPACE
  }
  val titleTypeface = remember(context) {
    runCatching { ResourcesCompat.getFont(context, R.font.space_grotesk) }.getOrNull()
      ?: Typeface.DEFAULT_BOLD
  }

  val coreNumberPaint = remember(titleTypeface) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(titleTypeface, Typeface.BOLD)
    }
  }
  val pinNumberPaint = remember(numberTypeface) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(numberTypeface, Typeface.BOLD)
    }
  }

  val canTapArena = uiState.gameState == GameState.PLAYING ||
    uiState.gameState == GameState.LEVEL_START ||
    uiState.gameState == GameState.PROJECTILE_IN_FLIGHT

  val attachedCount = (uiState.totalRequiredPins - uiState.remainingPins).coerceAtLeast(0)
  val levelProgress = (attachedCount.toFloat() / uiState.totalRequiredPins.coerceAtLeast(1)).coerceIn(0f, 1f)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CyberColors.Background)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      GameplayTopHud(
        uiState = uiState,
        levelProgress = levelProgress,
        onToggleSound = onToggleSound,
        onPauseClick = onPauseClick,
      )

      // CENTER + BOTTOM PLAYFIELD ARENA
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("gameplay_arena")
          .pointerInput(canTapArena) {
            if (!canTapArena) return@pointerInput
            awaitPointerEventScope {
              while (true) {
                val event = awaitPointerEvent()
                if (event.type == PointerEventType.Press) {
                  val anyNewlyPressed = event.changes.any { it.pressed && !it.previousPressed }
                  if (anyNewlyPressed) {
                    onShootTap()
                  }
                }
              }
            }
          },
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val snapshot = snapshotProvider()
          drawGameplayArena(
            snapshot = snapshot,
            vfxManager = vfxManager,
            reducedVfx = uiState.settings.reducedVfx,
            coreNumberPaint = coreNumberPaint,
            pinNumberPaint = pinNumberPaint,
          )
        }

        if (
          uiState.gameState == GameState.PLAYING &&
          uiState.remainingPins == uiState.totalRequiredPins &&
          uiState.currentLevel <= 3
        ) {
          Text(
            text = stringResource(R.string.hint_tap_to_launch),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
            color = CyberColors.MutedGray,
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 14.dp),
          )
        }
      }
    }

    when (uiState.gameState) {
      GameState.PAUSED -> PauseOverlay(
        uiState = uiState,
        onResume = onResumeClick,
        onRestart = onRestartClick,
        onMainMenu = onMainMenuClick,
        onToggleSound = onSetSoundEnabled,
        onToggleHaptics = onSetHapticsEnabled,
      )

      GameState.GAME_OVER -> GameOverOverlay(
        uiState = uiState,
        onRestart = onRestartClick,
        onMainMenu = onMainMenuClick,
      )

      GameState.LEVEL_COMPLETED -> LevelCompleteOverlay(
        uiState = uiState,
        onNextLevel = onNextLevelClick,
        onReplay = onReplayClick,
        onMainMenu = onMainMenuClick,
      )

      else -> Unit
    }
  }
}

@Composable
private fun GameplayTopHud(
  uiState: GameUiState,
  levelProgress: Float,
  onToggleSound: () -> Unit,
  onPauseClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      LevelIndicator(
        levelNumber = uiState.currentLevel,
        difficultyTier = uiState.difficultyTier,
        attemptNumber = uiState.currentAttemptNumber,
      )

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberColors.SecondaryBackground,
        border = BorderStroke(1.dp, CyberColors.HairlineBorder),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ScoreIndicator(
            label = stringResource(R.string.label_score),
            score = uiState.currentAttemptScore,
            valueTag = "hud_score",
          )
          Box(
            modifier = Modifier
              .width(1.dp)
              .height(24.dp)
              .background(CyberColors.HairlineBorder),
          )
          PinCounter(remainingPins = uiState.remainingPins)
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MinimalIconButton(
          onClick = onToggleSound,
          testTag = "hud_sound_button",
        ) {
          Icon(
            imageVector = if (uiState.settings.soundEffectsEnabled) {
              Icons.AutoMirrored.Filled.VolumeUp
            } else {
              Icons.AutoMirrored.Filled.VolumeOff
            },
            contentDescription = stringResource(R.string.cd_sound_toggle),
            tint = if (uiState.settings.soundEffectsEnabled) CyberColors.SecondaryWhite else CyberColors.MutedGray,
          )
        }
        MinimalIconButton(
          onClick = onPauseClick,
          testTag = "pause_button",
        ) {
          Icon(
            imageVector = Icons.Default.Pause,
            contentDescription = stringResource(R.string.cd_pause_button),
            tint = CyberColors.PrimaryWhite,
          )
        }
      }
    }

    ProgressIndicator(
      progress = levelProgress,
      modifier = Modifier.padding(top = 10.dp),
    )
  }
}

private fun DrawScope.drawGameplayArena(
  snapshot: ArenaSnapshot,
  vfxManager: VFXManager,
  reducedVfx: Boolean,
  coreNumberPaint: Paint,
  pinNumberPaint: Paint,
) {
  val unitPx = min(size.width * 0.145f, size.height * 0.102f)
  val centerX = size.width * 0.5f
  val centerY = size.height * 0.38f

  fun toScreen(worldX: Float, worldY: Float): Offset =
    Offset(centerX + worldX * unitPx, centerY + worldY * unitPx)

  val coreRadiusPx = GameConfig.CORE_RADIUS * unitPx
  val pinHeadCenterRadius = GameConfig.CORE_RADIUS + GameConfig.PIN_LENGTH
  val outerTrackRadiusPx = pinHeadCenterRadius * unitPx
  val headRadiusPx = GameConfig.PIN_HEAD_RADIUS * unitPx
  val shaftStrokePx = (GameConfig.PIN_SHAFT_HALF_WIDTH * 2f * unitPx).coerceAtLeast(1.8.dp.toPx())

  drawCircle(
    color = CyberColors.HairlineBorder.copy(alpha = 0.7f),
    radius = outerTrackRadiusPx,
    center = Offset(centerX, centerY),
    style = Stroke(width = 1.dp.toPx()),
  )
  drawLine(
    color = CyberColors.HairlineBorder.copy(alpha = 0.45f),
    start = Offset(centerX, centerY + coreRadiusPx),
    end = Offset(centerX, centerY + GameConfig.LAUNCHER_TIP_Y * unitPx),
    strokeWidth = 1.dp.toPx(),
  )

  if (!reducedVfx) {
    val dirArcRadius = coreRadiusPx * 1.24f
    val isCw = snapshot.angularVelocityDegPerSec >= 0f
    val arcStart = snapshot.circleAngleDeg + if (isCw) 0f else -52f
    drawArc(
      color = CyberColors.AccentCyan.copy(alpha = 0.38f),
      startAngle = arcStart,
      sweepAngle = 52f,
      useCenter = false,
      topLeft = Offset(centerX - dirArcRadius, centerY - dirArcRadius),
      size = Size(dirArcRadius * 2f, dirArcRadius * 2f),
      style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
    )
  }

  for (pin in snapshot.attachedPins) {
    val worldAngleDeg = AngleMath.normalizeAngle(snapshot.circleAngleDeg + pin.localAngleDeg)
    val rad = worldAngleDeg * (PI.toFloat() / 180f)
    val ux = cos(rad)
    val uy = sin(rad)

    val start = Offset(centerX + coreRadiusPx * ux, centerY + coreRadiusPx * uy)
    val headCenter = Offset(centerX + outerTrackRadiusPx * ux, centerY + outerTrackRadiusPx * uy)

    val pinColor = when {
      pin.isCollidingPin -> CyberColors.FailureRed
      pin.attachPulse > 0.05f -> lerpColor(CyberColors.PrimaryWhite, CyberColors.AccentCyan, pin.attachPulse)
      pin.isPreAttached -> CyberColors.SecondaryWhite.copy(alpha = 0.82f)
      else -> CyberColors.PrimaryWhite
    }

    drawLine(
      color = pinColor,
      start = start,
      end = headCenter,
      strokeWidth = shaftStrokePx,
      cap = StrokeCap.Round,
    )

    if (!reducedVfx && pin.attachPulse > 0.05f) {
      drawCircle(
        color = CyberColors.AccentCyan.copy(alpha = pin.attachPulse * 0.35f),
        radius = headRadiusPx * (1.35f + pin.attachPulse * 0.45f),
        center = headCenter,
      )
    }

    drawCircle(
      color = pinColor,
      radius = headRadiusPx,
      center = headCenter,
    )

    if (pin.displayNumber > 0) {
      drawCenteredNumber(
        text = pin.displayNumber.toString(),
        center = headCenter,
        textSizePx = headRadiusPx * 0.92f,
        color = CyberColors.Background,
        paint = pinNumberPaint,
      )
    } else {
      drawCircle(
        color = CyberColors.Background,
        radius = headRadiusPx * 0.35f,
        center = headCenter,
      )
    }
  }

  snapshot.activeProjectile?.let { proj ->
    val tipOffset = toScreen(0f, proj.tipY)
    val headOffset = toScreen(0f, proj.tipY + GameConfig.PIN_LENGTH)
    val isFailed = snapshot.gameState == GameState.GAME_OVER
    val projColor = if (isFailed) CyberColors.FailureRed else CyberColors.AccentCyan

    drawLine(
      color = projColor,
      start = tipOffset,
      end = headOffset,
      strokeWidth = shaftStrokePx,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = projColor,
      radius = headRadiusPx,
      center = headOffset,
    )
    drawCenteredNumber(
      text = proj.displayNumber.toString(),
      center = headOffset,
      textSizePx = headRadiusPx * 0.92f,
      color = CyberColors.Background,
      paint = pinNumberPaint,
    )
  }

  val isGameOver = snapshot.gameState == GameState.GAME_OVER
  val isComplete = snapshot.gameState == GameState.LEVEL_COMPLETED
  val pulseScale = 1f + snapshot.corePulse * 0.045f
  val effectiveCoreRadius = coreRadiusPx * pulseScale

  if (!reducedVfx && (snapshot.corePulse > 0.01f || isComplete || isGameOver)) {
    val glowColor = when {
      isGameOver -> CyberColors.FailureRed.copy(alpha = 0.25f)
      isComplete -> CyberColors.AccentCyan.copy(alpha = 0.28f)
      else -> CyberColors.AccentCyan.copy(alpha = snapshot.corePulse * 0.25f)
    }
    drawCircle(
      color = glowColor,
      radius = effectiveCoreRadius * 1.22f,
      center = Offset(centerX, centerY),
    )
  }

  drawCircle(
    color = if (isGameOver) CyberColors.FailureRed else CyberColors.PrimaryWhite,
    radius = effectiveCoreRadius,
    center = Offset(centerX, centerY),
  )

  val attachedPlayerCount = (snapshot.totalRequiredPins - snapshot.remainingPins).coerceAtLeast(0)
  val completionRatio = (attachedPlayerCount.toFloat() / snapshot.totalRequiredPins.coerceAtLeast(1)).coerceIn(0f, 1f)
  val progressRadius = effectiveCoreRadius * 0.82f
  drawCircle(
    color = CyberColors.Background.copy(alpha = 0.22f),
    radius = progressRadius,
    center = Offset(centerX, centerY),
    style = Stroke(width = 2.5.dp.toPx()),
  )
  if (completionRatio > 0f) {
    drawArc(
      color = if (isGameOver) CyberColors.Background else CyberColors.AccentCyan,
      startAngle = -90f,
      sweepAngle = 360f * completionRatio,
      useCenter = false,
      topLeft = Offset(centerX - progressRadius, centerY - progressRadius),
      size = Size(progressRadius * 2f, progressRadius * 2f),
      style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
    )
  }

  drawCenteredNumber(
    text = "%02d".format(snapshot.levelNumber),
    center = Offset(centerX, centerY),
    textSizePx = effectiveCoreRadius * 0.62f,
    color = CyberColors.Background,
    paint = coreNumberPaint,
  )

  for (ring in vfxManager.rings) {
    if (!ring.active) continue
    val progress = (ring.ageSec / ring.lifetimeSec).coerceIn(0f, 1f)
    val radius = (ring.startRadius + (ring.endRadius - ring.startRadius) * progress) * unitPx
    val alpha = (1f - progress) * 0.75f
    val color = when (ring.tone) {
      ParticleTone.CYAN -> CyberColors.AccentCyan
      ParticleTone.RED -> CyberColors.FailureRed
      ParticleTone.WHITE -> CyberColors.PrimaryWhite
    }
    drawCircle(
      color = color.copy(alpha = alpha),
      radius = radius,
      center = toScreen(ring.x, ring.y),
      style = Stroke(width = (2.4f * (1f - progress * 0.5f)).dp.toPx()),
    )
  }

  for (p in vfxManager.particles) {
    if (!p.active) continue
    val progress = (p.ageSec / p.lifetimeSec).coerceIn(0f, 1f)
    val alpha = 1f - progress
    val color = when (p.tone) {
      ParticleTone.CYAN -> CyberColors.AccentCyan
      ParticleTone.RED -> CyberColors.FailureRed
      ParticleTone.WHITE -> CyberColors.PrimaryWhite
    }
    drawCircle(
      color = color.copy(alpha = alpha),
      radius = p.radiusUnits * unitPx * (1f - progress * 0.4f),
      center = toScreen(p.x, p.y),
    )
  }

  if (snapshot.remainingPins > 0 && snapshot.gameState != GameState.GAME_OVER) {
    val launcherStartY = centerY + GameConfig.LAUNCHER_TIP_Y * unitPx
    val poisedHeadCenter = Offset(centerX, launcherStartY + headRadiusPx * 1.1f)
    val queueSpacingPx = headRadiusPx * 2.55f

    drawCircle(
      color = CyberColors.AccentCyan.copy(alpha = 0.28f),
      radius = headRadiusPx * 1.45f,
      center = poisedHeadCenter,
      style = Stroke(width = 1.dp.toPx()),
    )

    val visibleQueueCount = min(snapshot.remainingPins, 5)
    for (i in 0 until visibleQueueCount) {
      val number = snapshot.remainingPins - i
      val qY = poisedHeadCenter.y + i * queueSpacingPx
      if (qY + headRadiusPx > size.height - 8.dp.toPx()) break
      val isNext = i == 0
      val alpha = if (isNext) 1f else (0.72f - i * 0.13f).coerceAtLeast(0.25f)
      val headColor = if (isNext) CyberColors.PrimaryWhite else CyberColors.SecondaryWhite.copy(alpha = alpha)

      if (isNext) {
        drawLine(
          color = CyberColors.PrimaryWhite.copy(alpha = 0.7f),
          start = Offset(centerX, poisedHeadCenter.y - headRadiusPx * 1.85f),
          end = poisedHeadCenter,
          strokeWidth = shaftStrokePx * 0.85f,
          cap = StrokeCap.Round,
        )
      }

      drawCircle(
        color = headColor,
        radius = headRadiusPx * (if (isNext) 1f else 0.84f),
        center = Offset(centerX, qY),
      )
      drawCenteredNumber(
        text = number.toString(),
        center = Offset(centerX, qY),
        textSizePx = headRadiusPx * (if (isNext) 0.90f else 0.74f),
        color = CyberColors.Background,
        paint = pinNumberPaint,
      )
    }
  }
}

private fun DrawScope.drawCenteredNumber(
  text: String,
  center: Offset,
  textSizePx: Float,
  color: Color,
  paint: Paint,
) {
  paint.textSize = textSizePx
  paint.color = color.toArgb()
  val baselineOffset = (paint.descent() + paint.ascent()) * 0.5f
  drawContext.canvas.nativeCanvas.drawText(
    text,
    center.x,
    center.y - baselineOffset,
    paint,
  )
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
  val t = fraction.coerceIn(0f, 1f)
  return Color(
    red = start.red + (end.red - start.red) * t,
    green = start.green + (end.green - start.green) * t,
    blue = start.blue + (end.blue - start.blue) * t,
    alpha = start.alpha + (end.alpha - start.alpha) * t,
  )
}
