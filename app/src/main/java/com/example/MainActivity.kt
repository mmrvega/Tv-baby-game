package com.example

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.RemoteToyMapper
import com.example.ui.PlaygroundViewModel
import com.example.ui.components.FloatingPlaygroundCanvas
import com.example.ui.components.ParentControlsOverlay
import com.example.ui.components.TopSafeStatusBar
import com.example.ui.components.ToyRemotePad
import com.example.ui.theme.BabyPopTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PlaygroundViewModel by viewModels()

    private val powerSilenceReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            if (action == Intent.ACTION_SCREEN_OFF || action == Intent.ACTION_SHUTDOWN) {
                if (viewModel.currentSettings.disablePowerOffSound) {
                    viewModel.silenceAudioImmediately()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Disable Android's built-in D-Pad/click/power-off UI navigation ticks inside the app.
        window.decorView.isSoundEffectsEnabled = false
        window.decorView.rootView.isSoundEffectsEnabled = false

        registerPowerReceiver()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Keep TV awake while baby is playing to avoid idle sleep/power-off chimes
            LaunchedEffect(state.settings.keepScreenAwake) {
                if (state.settings.keepScreenAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            // Re-apply navigation sound suppression whenever settings change
            LaunchedEffect(state.settings.disablePowerOffSound) {
                window.decorView.isSoundEffectsEnabled = !state.settings.disablePowerOffSound
            }

            BabyPopTheme(cozyNight = state.settings.cozyNightMode) {
                BackHandler(enabled = state.showParentControls || state.settings.lockRemoteKeys) {
                    if (state.showParentControls) {
                        viewModel.closeParentControls()
                    } else {
                        viewModel.onRemoteKeyPressed(KeyEvent.KEYCODE_BACK)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    FloatingPlaygroundCanvas(
                        state = state,
                        onTapCanvas = viewModel::onCanvasTapped,
                    )

                    TopSafeStatusBar(
                        isDark = state.activePalette.isDark,
                        powerSoundDisabled = state.settings.disablePowerOffSound,
                        soundEnabled = state.settings.soundEnabled,
                        onUnlockParentControls = viewModel::openParentControls,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 12.dp, end = 14.dp),
                    )

                    AnimatedVisibility(
                        visible = state.settings.showOnScreenPad && !state.showParentControls,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                    ) {
                        ToyRemotePad(
                            isDark = state.activePalette.isDark,
                            onRemoteKey = viewModel::onRemoteKeyPressed,
                            onSilentPowerDemo = viewModel::onSilentPowerDemoPressed,
                        )
                    }

                    AnimatedVisibility(
                        visible = state.showParentControls,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        ParentControlsOverlay(
                            settings = state.settings,
                            totalPressCount = state.totalPressCount,
                            silencedPowerCount = state.silencedPowerCount,
                            onUpdateSettings = viewModel::updateSettings,
                            onTestSound = viewModel::testSoundChime,
                            onClose = viewModel::closeParentControls,
                            onExitApp = { finish() },
                        )
                    }
                }
            }
        }
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode
        val settings = viewModel.currentSettings

        // If Parent Controls overlay is open, let standard navigation work normally except silent power.
        if (viewModel.uiState.value.showParentControls) {
            if (RemoteToyMapper.isPowerOrSleepKey(keyCode) && settings.disablePowerOffSound) {
                if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                    viewModel.onRemoteKeyPressed(keyCode)
                }
                return true
            }
            return super.dispatchKeyEvent(event)
        }

        // Handle Power / Sleep / Mute keys silently inside the app when protection is active
        if (RemoteToyMapper.isPowerOrSleepKey(keyCode) && settings.disablePowerOffSound) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                viewModel.onRemoteKeyPressed(keyCode)
            } else {
                viewModel.silenceAudioImmediately()
            }
            return true
        }

        // Long-press MENU or INFO for ~1.5s lets parents with a TV remote open Parent Controls
        if (
            (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_INFO) &&
            event.action == KeyEvent.ACTION_DOWN &&
            event.isLongPress
        ) {
            viewModel.openParentControls()
            return true
        }

        // Play joyful baby visuals & sounds on every key press!
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (event.repeatCount == 0 || event.repeatCount % 4 == 0) {
                viewModel.onRemoteKeyPressed(keyCode)
            }
            // Swallow key events when baby remote lock is on (or for all play keys)
            return if (RemoteToyMapper.isLockableNavigationKey(keyCode) && !settings.lockRemoteKeys) {
                super.dispatchKeyEvent(event)
            } else {
                true
            }
        }

        // Swallow corresponding ACTION_UP so Android TV never emits default navigation click sounds
        if (event.action == KeyEvent.ACTION_UP) {
            return if (RemoteToyMapper.isLockableNavigationKey(keyCode) && !settings.lockRemoteKeys) {
                super.dispatchKeyEvent(event)
            } else {
                true
            }
        }

        return super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.currentSettings.disablePowerOffSound) {
            viewModel.silenceAudioImmediately()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(powerSilenceReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }

    private fun registerPowerReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SHUTDOWN)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(
                this,
                powerSilenceReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        } else {
            registerReceiver(powerSilenceReceiver, filter)
        }
    }
}
