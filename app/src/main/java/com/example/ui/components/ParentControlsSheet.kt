package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.PlaygroundSettings
import com.example.ui.theme.FredokaFontFamily
import kotlin.math.roundToInt

@Composable
fun ParentControlsOverlay(
    settings: PlaygroundSettings,
    totalPressCount: Int,
    silencedPowerCount: Int,
    onUpdateSettings: ((PlaygroundSettings) -> PlaygroundSettings) -> Unit,
    onTestSound: () -> Unit,
    onClose: () -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x880F172A))
            .clickable(onClick = onClose)
            .safeDrawingPadding()
            .padding(16.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .clickable(enabled = false, onClick = {}),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.parent_title),
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.parent_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_parent_controls_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                // Quick Stats Strip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatChip(
                        label = "Button pops",
                        value = totalPressCount.toString(),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StatChip(
                        label = "Power silenced",
                        value = silencedPowerCount.toString(),
                        accent = Color(0xFF0097A7),
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                // Prominent Power-Off Sound Suppression Toggle
                SettingSwitchRow(
                    icon = Icons.Rounded.PowerOff,
                    iconTint = Color(0xFF0097A7),
                    title = stringResource(R.string.setting_power_mute_title),
                    description = stringResource(R.string.setting_power_mute_desc),
                    checked = settings.disablePowerOffSound,
                    testTag = "switch_disable_power_sound",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(disablePowerOffSound = enabled) }
                    },
                )

                SettingSwitchRow(
                    icon = Icons.Rounded.MusicNote,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = stringResource(R.string.setting_sound_title),
                    description = stringResource(R.string.setting_sound_desc),
                    checked = settings.soundEnabled,
                    testTag = "switch_baby_sounds",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(soundEnabled = enabled) }
                    },
                )

                // Soft Volume Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.setting_volume_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "${(settings.volumeCap * 100).roundToInt()}%",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = settings.volumeCap,
                        onValueChange = { cap ->
                            onUpdateSettings { it.copy(volumeCap = cap) }
                        },
                        valueRange = 0.1f..1.0f,
                        enabled = settings.soundEnabled,
                        modifier = Modifier.testTag("volume_cap_slider"),
                    )
                }

                // Playground Mood selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.setting_theme_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = !settings.cozyNightMode,
                            onClick = { onUpdateSettings { it.copy(cozyNightMode = false) } },
                            label = { Text(stringResource(R.string.setting_theme_sunny)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.WbSunny, null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.testTag("chip_sunny_day"),
                        )
                        FilterChip(
                            selected = settings.cozyNightMode,
                            onClick = { onUpdateSettings { it.copy(cozyNightMode = true) } },
                            label = { Text(stringResource(R.string.setting_theme_cozy)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Bedtime, null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.testTag("chip_cozy_night"),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                SettingSwitchRow(
                    icon = Icons.Rounded.ScreenLockPortrait,
                    iconTint = Color(0xFFFF9800),
                    title = stringResource(R.string.setting_keep_awake_title),
                    description = stringResource(R.string.setting_keep_awake_desc),
                    checked = settings.keepScreenAwake,
                    testTag = "switch_keep_awake",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(keepScreenAwake = enabled) }
                    },
                )

                SettingSwitchRow(
                    icon = Icons.Rounded.Lock,
                    iconTint = Color(0xFF7E57C2),
                    title = stringResource(R.string.setting_lock_keys_title),
                    description = stringResource(R.string.setting_lock_keys_desc),
                    checked = settings.lockRemoteKeys,
                    testTag = "switch_lock_keys",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(lockRemoteKeys = enabled) }
                    },
                )

                SettingSwitchRow(
                    icon = Icons.Rounded.Gamepad,
                    iconTint = Color(0xFF00BFA5),
                    title = stringResource(R.string.setting_show_pad_title),
                    description = stringResource(R.string.setting_show_pad_desc),
                    checked = settings.showOnScreenPad,
                    testTag = "switch_show_pad",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(showOnScreenPad = enabled) }
                    },
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Action Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onTestSound,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_sound_button"),
                    ) {
                        Icon(Icons.Rounded.MusicNote, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.action_test_sound))
                    }
                    OutlinedButton(
                        onClick = onExitApp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("exit_app_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.action_exit_app))
                    }
                }

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("back_to_play_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_back_to_play),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = value,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = iconTint.copy(alpha = 0.14f),
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
