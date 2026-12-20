package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.model.PlaygroundUiState
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FloatingPlaygroundCanvas(
    state: PlaygroundUiState,
    onTapCanvas: (xFraction: Float, yFraction: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = state.activePalette
    val centerColor by animateColorAsState(palette.center, tween(650), label = "bg_center")
    val midColor by animateColorAsState(palette.mid, tween(650), label = "bg_mid")
    val edgeColor by animateColorAsState(palette.edge, tween(650), label = "bg_edge")

    var frameTimeMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                frameTimeMs = SystemClock.uptimeMillis()
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(centerColor, midColor, edgeColor),
                    radius = 1200f,
                )
            )
            .pointerInput(state.showParentControls) {
                detectTapGestures { offset ->
                    if (!state.showParentControls && size.width > 0 && size.height > 0) {
                        onTapCanvas(
                            offset.x / size.width.toFloat(),
                            offset.y / size.height.toFloat(),
                        )
                    }
                }
            },
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val baseToyDp = min(maxWidth, maxHeight) * 0.28f

        // Ambient soft clouds / stars drifting slowly in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tSec = frameTimeMs / 1000f
            val dotColor = if (palette.isDark) Color(0xFFFFF59D) else Color.White
            for (i in 0 until 14) {
                val baseX = ((i * 197) % 100) / 100f
                val baseY = ((i * 131 + 23) % 100) / 100f
                val driftX = sin(tSec * (0.25f + (i % 3) * 0.1f) + i) * 18f
                val driftY = cos(tSec * (0.20f + (i % 4) * 0.08f) + i) * 12f
                val alpha = if (palette.isDark) {
                    0.28f + 0.35f * ((sin(tSec * 2.0f + i * 1.4f) + 1f) / 2f)
                } else {
                    0.24f + 0.16f * ((sin(tSec * 1.4f + i) + 1f) / 2f)
                }
                val r = if (palette.isDark) (3f + (i % 4) * 2.2f) else (16f + (i % 4) * 14f)
                drawCircle(
                    color = dotColor.copy(alpha = alpha),
                    radius = r,
                    center = Offset(baseX * size.width + driftX, baseY * size.height + driftY),
                )
            }

            // Expanding sound ripples
            state.ripples.forEach { ripple ->
                val age = ((frameTimeMs - ripple.createdAtMs).coerceAtLeast(0L)) / 1050f
                if (age in 0f..1f) {
                    val ease = 1f - (1f - age) * (1f - age)
                    val radius = ease * size.minDimension * 0.44f
                    drawCircle(
                        color = ripple.color.copy(alpha = (1f - age) * 0.55f),
                        radius = radius,
                        center = Offset(ripple.xFraction * size.width, ripple.yFraction * size.height),
                        style = Stroke(width = (1f - age) * 16f + 4f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - age) * 0.45f),
                        radius = radius * 0.72f,
                        center = Offset(ripple.xFraction * size.width, ripple.yFraction * size.height),
                        style = Stroke(width = (1f - age) * 6f + 2f),
                    )
                }
            }

            // Confetti sparkles burst particles
            state.particles.forEach { p ->
                val age = ((frameTimeMs - p.createdAtMs).coerceAtLeast(0L)) / 950f
                if (age in 0f..1f) {
                    val ease = 1f - (1f - age) * (1f - age)
                    val dist = ease * p.distanceFraction * size.minDimension
                    val cx = p.xFraction * size.width + cos(p.angleRad) * dist
                    val cy = p.yFraction * size.height + sin(p.angleRad) * dist + age * age * 44f
                    val radius = p.radiusDp.dp.toPx() * (1f - age * 0.45f)
                    drawCircle(
                        color = p.color.copy(alpha = (1f - age)),
                        radius = radius,
                        center = Offset(cx, cy),
                    )
                    if (p.isStar) {
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - age) * 0.85f),
                            radius = radius * 0.45f,
                            center = Offset(cx, cy),
                        )
                    }
                }
            }
        }

        // Bouncing baby toys
        state.toys.forEach { toy ->
            val ageMs = (frameTimeMs - toy.createdAtMs).coerceAtLeast(0L)
            val lifeFrac = (ageMs.toFloat() / toy.lifetimeMs.toFloat()).coerceIn(0f, 1f)
            // Snappy spring-like pop-in
            val popScale = when {
                lifeFrac < 0.14f -> {
                    val p = lifeFrac / 0.14f
                    val overshoot = 1f + sin(p * PI.toFloat()) * 0.24f
                    p * overshoot
                }
                lifeFrac > 0.80f -> (1f - (lifeFrac - 0.80f) / 0.20f).coerceAtLeast(0f)
                else -> 1f + sin((ageMs / 280.0)).toFloat() * 0.04f
            }
            val wobble = sin((ageMs / 360.0) + toy.id).toFloat() * 8f
            val alpha = when {
                lifeFrac > 0.80f -> (1f - (lifeFrac - 0.80f) / 0.20f).coerceIn(0f, 1f)
                lifeFrac < 0.05f -> (lifeFrac / 0.05f).coerceIn(0f, 1f)
                else -> 1f
            }
            val toySize = baseToyDp * toy.scale
            val toySizePx = with(density) { toySize.toPx() }
            val centerX = toy.xFraction * widthPx
            val centerY = (toy.yFraction + toy.driftY * lifeFrac) * heightPx

            BabyToyVisual(
                kind = toy.kind,
                tint = toy.tint,
                badgeText = toy.badgeText,
                toySize = toySize,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (centerX - toySizePx / 2f).roundToInt(),
                            (centerY - toySizePx / 2f).roundToInt(),
                        )
                    }
                    .graphicsLayer {
                        this.alpha = alpha
                        this.scaleX = popScale
                        this.scaleY = popScale
                        this.rotationZ = toy.rotationDeg + wobble
                    },
            )
        }

        // Welcome prompt before first press
        AnimatedVisibility(
            visible = state.showWelcomeHint && !state.showParentControls,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(300)) + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = if (palette.isDark) Color(0xCC1E293B) else Color(0xE8FFFFFF),
                shadowElevation = 10.dp,
                border = BorderStroke(3.dp, palette.accent.copy(alpha = 0.55f)),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = if (palette.isDark) Color(0xFFFFF59D) else Color(0xFF0E6BC9),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(R.string.tv_welcome_hint),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = if (palette.isDark) Color(0xFFE2E8F0) else Color(0xFF334155),
                        )
                    }
                }
            }
        }

        // Floating reaction pill showing the playful word or silent power block
        AnimatedVisibility(
            visible = state.lastBadge != null && !state.showParentControls,
            enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 74.dp),
        ) {
            state.lastBadge?.let { badge ->
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = if (badge.isSilentPower) Color(0xEB152642) else Color(0xEBFFFFFF),
                    shadowElevation = 8.dp,
                    border = BorderStroke(3.dp, badge.color),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = if (badge.isSilentPower) Icons.Rounded.VolumeOff else Icons.Rounded.MusicNote,
                            contentDescription = stringResource(
                                if (badge.isSilentPower) R.string.cd_silent_power else R.string.cd_sound_wave
                            ),
                            tint = badge.color,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = badge.label,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = if (badge.isSilentPower) Color.White else Color(0xFF1E293B),
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = badge.color.copy(alpha = 0.22f),
                        ) {
                            Text(
                                text = badge.keyHint,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = if (badge.isSilentPower) Color(0xFF80DEEA) else Color(0xFF1E293B),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
