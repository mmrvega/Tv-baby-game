package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun TopSafeStatusBar(
    isDark: Boolean,
    powerSoundDisabled: Boolean,
    soundEnabled: Boolean,
    onUnlockParentControls: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var holding by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (holding) 1f else 0f,
        animationSpec = tween(durationMillis = if (holding) HOLD_DURATION_MS else 180),
        label = "parent_hold_progress",
    )

    LaunchedEffect(holding) {
        if (holding) {
            delay(HOLD_DURATION_MS.toLong())
            holding = false
            onUnlockParentControls()
        }
    }

    val pillColor = if (isDark) Color(0xAA16203C) else Color(0xCCFFFFFF)
    val contentColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    val lockDesc = stringResource(R.string.cd_parent_lock)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier,
    ) {
        // Subtle status indicator for power-off sound suppression
        if (powerSoundDisabled || !soundEnabled) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = pillColor,
                border = BorderStroke(1.5.dp, Color(0xFF26C6DA).copy(alpha = 0.65f)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = if (!soundEnabled) Icons.Rounded.VolumeOff else Icons.Rounded.PowerOff,
                        contentDescription = null,
                        tint = Color(0xFF0097A7),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (!soundEnabled) "Muted" else stringResource(R.string.power_silenced_badge),
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = contentColor,
                    )
                }
            }
        }

        // Hold-to-unlock Parent Controls pill (48dp min touch height)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = pillColor,
            shadowElevation = 4.dp,
            border = BorderStroke(1.5.dp, if (holding) Color(0xFF29B6F6) else contentColor.copy(alpha = 0.16f)),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("parent_lock_pill")
                .semantics { contentDescription = lockDesc }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            holding = true
                            tryAwaitRelease()
                            holding = false
                        }
                    )
                },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(26.dp)) {
                        drawCircle(
                            color = contentColor.copy(alpha = 0.18f),
                            style = Stroke(width = 3.dp.toPx()),
                        )
                        if (progress > 0.01f) {
                            drawArc(
                                color = Color(0xFF0288D1),
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (holding) Color(0xFF0288D1) else contentColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.parent_hold_label),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = contentColor,
                )
            }
        }
    }
}

private const val HOLD_DURATION_MS = 1400
