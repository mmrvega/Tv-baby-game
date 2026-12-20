package com.example.ui.components

import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FredokaFontFamily

@Composable
fun ToyRemotePad(
    isDark: Boolean,
    onRemoteKey: (Int) -> Unit,
    onSilentPowerDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = if (isDark) Color(0xCC182240) else Color(0xE0FFFFFF),
        shadowElevation = 10.dp,
        border = BorderStroke(2.dp, Color.White.copy(alpha = if (isDark) 0.22f else 0.90f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            RemoteIconButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                color = Color(0xFFFF8A65),
                label = "Left",
                tag = "pad_left",
                onClick = { onRemoteKey(KeyEvent.KEYCODE_DPAD_LEFT) },
            )
            RemoteIconButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                color = Color(0xFF29B6F6),
                label = "Up",
                tag = "pad_up",
                onClick = { onRemoteKey(KeyEvent.KEYCODE_DPAD_UP) },
            )
            RemoteIconButton(
                icon = Icons.Rounded.Star,
                color = Color(0xFFFFCA28),
                iconTint = Color(0xFF4E342E),
                label = "OK",
                tag = "pad_ok",
                onClick = { onRemoteKey(KeyEvent.KEYCODE_DPAD_CENTER) },
            )
            RemoteIconButton(
                icon = Icons.Rounded.KeyboardArrowDown,
                color = Color(0xFF2ED8A3),
                label = "Down",
                tag = "pad_down",
                onClick = { onRemoteKey(KeyEvent.KEYCODE_DPAD_DOWN) },
            )
            RemoteIconButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                color = Color(0xFFB388FF),
                label = "Right",
                tag = "pad_right",
                onClick = { onRemoteKey(KeyEvent.KEYCODE_DPAD_RIGHT) },
            )
            RemoteNumberButton("1", Color(0xFFFF6F91), "pad_1") { onRemoteKey(KeyEvent.KEYCODE_1) }
            RemoteNumberButton("2", Color(0xFF42A5F5), "pad_2") { onRemoteKey(KeyEvent.KEYCODE_2) }
            RemoteNumberButton("3", Color(0xFFFFB74D), "pad_3") { onRemoteKey(KeyEvent.KEYCODE_3) }
            RemoteIconButton(
                icon = Icons.Rounded.MusicNote,
                color = Color(0xFFEC407A),
                label = "Music",
                tag = "pad_music",
                onClick = { onRemoteKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
            )
            RemoteIconButton(
                icon = Icons.Rounded.PowerOff,
                color = Color(0xFF1F3659),
                iconTint = Color(0xFF80DEEA),
                label = "Silent Power",
                tag = "pad_silent_power",
                borderColor = Color(0xFF4DD0E1),
                onClick = onSilentPowerDemo,
            )
        }
    }
}

@Composable
private fun RemoteIconButton(
    icon: ImageVector,
    color: Color,
    label: String,
    tag: String,
    iconTint: Color = Color.White,
    borderColor: Color = Color.White,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = color,
        shadowElevation = 4.dp,
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.cd_remote_button, label),
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun RemoteNumberButton(
    digit: String,
    color: Color,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = color,
        shadowElevation = 4.dp,
        border = BorderStroke(2.dp, Color.White),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = digit,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
            )
        }
    }
}
