package com.example.ui

import android.app.Application
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BabySoundEngine
import com.example.audio.BabySoundType
import com.example.audio.RemoteAction
import com.example.audio.RemoteToyMapper
import com.example.data.PlaygroundPreferences
import com.example.data.PlaygroundSettings
import com.example.ui.model.ActiveToyItem
import com.example.ui.model.CozyNightPalettes
import com.example.ui.model.LastButtonBadge
import com.example.ui.model.ParticleDot
import com.example.ui.model.PlaygroundUiState
import com.example.ui.model.RippleEffect
import com.example.ui.model.SunnyPalettes
import com.example.ui.model.ToyKind
import kotlin.math.PI
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlaygroundViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = PlaygroundPreferences(application)
    private val soundEngine = BabySoundEngine()
    private val rng = Random(SystemClock.uptimeMillis())
    private var nextId = 1L

    private val initialSettings = preferences.load()
    private val _uiState = MutableStateFlow(
        PlaygroundUiState(
            settings = initialSettings,
            activePalette = if (initialSettings.cozyNightMode) {
                CozyNightPalettes.first()
            } else {
                SunnyPalettes.first()
            },
        )
    )
    val uiState: StateFlow<PlaygroundUiState> = _uiState.asStateFlow()

    init {
        soundEngine.warmUp()
        startCleanupLoop()
        seedGentleWelcomeToys()
    }

    val currentSettings: PlaygroundSettings
        get() = _uiState.value.settings

    fun onRemoteKeyPressed(keyCode: Int) {
        val action = RemoteToyMapper.mapKey(keyCode)
        val settings = _uiState.value.settings

        if (action.isPowerOrMuteKey && settings.disablePowerOffSound) {
            triggerSilentPowerFeedback(action)
            return
        }

        val x = 0.16f + rng.nextFloat() * 0.68f
        val y = 0.22f + rng.nextFloat() * 0.50f
        triggerPlayBurst(action = action, xFraction = x, yFraction = y, keyHint = friendlyKeyName(keyCode))
    }

    fun onCanvasTapped(xFraction: Float, yFraction: Float) {
        if (_uiState.value.showParentControls) return
        val sounds = BabySoundType.entries
        val toys = ToyKind.entries.filter { it != ToyKind.SILENT_MOON }
        val chosenSound = sounds[rng.nextInt(sounds.size)]
        val chosenToy = toys[rng.nextInt(toys.size)]
        val action = RemoteAction(
            sound = chosenSound,
            toy = chosenToy,
            label = chosenSound.displayLabel,
        )
        triggerPlayBurst(
            action = action,
            xFraction = xFraction.coerceIn(0.08f, 0.92f),
            yFraction = yFraction.coerceIn(0.14f, 0.84f),
            keyHint = "TAP",
        )
    }

    fun onSilentPowerDemoPressed() {
        val action = RemoteToyMapper.mapKey(KeyEvent.KEYCODE_POWER)
        triggerSilentPowerFeedback(action)
    }

    fun silenceAudioImmediately() {
        soundEngine.silenceImmediately()
    }

    fun testSoundChime() {
        val settings = _uiState.value.settings
        soundEngine.play(BabySoundType.HARP_SPARKLE, if (settings.soundEnabled) settings.volumeCap else 0.65f)
    }

    fun openParentControls() {
        _uiState.update { it.copy(showParentControls = true) }
    }

    fun closeParentControls() {
        _uiState.update { it.copy(showParentControls = false) }
    }

    fun updateSettings(transform: (PlaygroundSettings) -> PlaygroundSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            preferences.save(updated)
            val paletteList = if (updated.cozyNightMode) CozyNightPalettes else SunnyPalettes
            val palette = if (updated.cozyNightMode != state.settings.cozyNightMode) {
                paletteList.first()
            } else {
                state.activePalette
            }
            if (!updated.soundEnabled) {
                soundEngine.silenceImmediately()
            }
            state.copy(
                settings = updated,
                activePalette = palette,
            )
        }
    }

    private fun triggerSilentPowerFeedback(action: RemoteAction) {
        // Immediately stop any active sound so power-off feels completely silent.
        soundEngine.silenceImmediately()
        val now = SystemClock.uptimeMillis()
        val quietColor = Color(0xFF26C6DA)

        val silentToy = ActiveToyItem(
            id = nextId++,
            kind = ToyKind.SILENT_MOON,
            xFraction = 0.5f,
            yFraction = 0.42f,
            scale = 1.15f,
            rotationDeg = -6f,
            tint = quietColor,
            badgeText = action.badgeText,
            createdAtMs = now,
            lifetimeMs = 2600L,
            driftY = -0.06f,
        )

        val ripple = RippleEffect(
            id = nextId++,
            xFraction = 0.5f,
            yFraction = 0.42f,
            color = quietColor.copy(alpha = 0.65f),
            createdAtMs = now,
        )

        _uiState.update { state ->
            state.copy(
                toys = (state.toys + silentToy).takeLast(MAX_ACTIVE_TOYS),
                ripples = (state.ripples + ripple).takeLast(MAX_RIPPLES),
                lastBadge = LastButtonBadge(
                    id = nextId++,
                    label = action.label,
                    keyHint = "AUDIO OFF",
                    color = quietColor,
                    isSilentPower = true,
                    createdAtMs = now,
                ),
                silencedPowerCount = state.silencedPowerCount + 1,
                showWelcomeHint = false,
            )
        }
    }

    private fun triggerPlayBurst(
        action: RemoteAction,
        xFraction: Float,
        yFraction: Float,
        keyHint: String,
    ) {
        val now = SystemClock.uptimeMillis()
        val settings = _uiState.value.settings
        val palettePool = if (settings.cozyNightMode) CozyNightPalettes else SunnyPalettes
        val nextPalette = pickNextPalette(palettePool, _uiState.value.activePalette.id)

        if (settings.soundEnabled) {
            soundEngine.play(action.sound, settings.volumeCap)
        }

        val toyTintPool = listOf(
            Color(0xFFFFCA28),
            Color(0xFFFF6F91),
            Color(0xFF29B6F6),
            Color(0xFF2ED8A3),
            Color(0xFFB388FF),
            Color(0xFFFF9A62),
        )
        val mainToy = ActiveToyItem(
            id = nextId++,
            kind = action.toy,
            xFraction = xFraction,
            yFraction = yFraction,
            scale = 0.96f + rng.nextFloat() * 0.28f,
            rotationDeg = (rng.nextFloat() - 0.5f) * 26f,
            tint = toyTintPool[rng.nextInt(toyTintPool.size)],
            badgeText = action.badgeText,
            createdAtMs = now,
            lifetimeMs = 3400L,
            driftY = -0.11f - rng.nextFloat() * 0.08f,
        )

        // Add one smaller companion buddy for extra baby delight
        val buddyPool = listOf(ToyKind.STAR, ToyKind.BUBBLE, ToyKind.HEART, ToyKind.MUSIC_NOTE)
        val companion = ActiveToyItem(
            id = nextId++,
            kind = buddyPool[rng.nextInt(buddyPool.size)],
            xFraction = (xFraction + (if (rng.nextBoolean()) 0.14f else -0.14f)).coerceIn(0.08f, 0.92f),
            yFraction = (yFraction + 0.08f).coerceIn(0.14f, 0.84f),
            scale = 0.50f + rng.nextFloat() * 0.22f,
            rotationDeg = (rng.nextFloat() - 0.5f) * 34f,
            tint = toyTintPool[rng.nextInt(toyTintPool.size)],
            badgeText = null,
            createdAtMs = now + 45L,
            lifetimeMs = 2600L,
            driftY = -0.18f - rng.nextFloat() * 0.06f,
        )

        val ripple = RippleEffect(
            id = nextId++,
            xFraction = xFraction,
            yFraction = yFraction,
            color = nextPalette.accent,
            createdAtMs = now,
        )

        val newParticles = List(PARTICLES_PER_BURST) { idx ->
            val angle = (2.0 * PI * idx / PARTICLES_PER_BURST + (rng.nextFloat() - 0.5f) * 0.35).toFloat()
            ParticleDot(
                id = nextId++,
                xFraction = xFraction,
                yFraction = yFraction,
                angleRad = angle,
                distanceFraction = 0.10f + rng.nextFloat() * 0.16f,
                radiusDp = 6f + rng.nextFloat() * 7f,
                color = toyTintPool[(idx + rng.nextInt(toyTintPool.size)) % toyTintPool.size],
                createdAtMs = now,
                isStar = idx % 2 == 0,
            )
        }

        _uiState.update { state ->
            state.copy(
                activePalette = nextPalette,
                toys = (state.toys + mainToy + companion).takeLast(MAX_ACTIVE_TOYS),
                ripples = (state.ripples + ripple).takeLast(MAX_RIPPLES),
                particles = (state.particles + newParticles).takeLast(MAX_PARTICLES),
                lastBadge = LastButtonBadge(
                    id = nextId++,
                    label = action.label,
                    keyHint = keyHint,
                    color = nextPalette.accent,
                    isSilentPower = false,
                    createdAtMs = now,
                ),
                totalPressCount = state.totalPressCount + 1,
                showWelcomeHint = false,
            )
        }
    }

    private fun seedGentleWelcomeToys() {
        val now = SystemClock.uptimeMillis()
        val starters = listOf(
            ActiveToyItem(
                id = nextId++,
                kind = ToyKind.PHOTO_DUCK,
                xFraction = 0.24f,
                yFraction = 0.42f,
                scale = 0.92f,
                rotationDeg = -6f,
                tint = Color(0xFFFFCA28),
                createdAtMs = now,
                lifetimeMs = 9500L,
                driftY = -0.04f,
            ),
            ActiveToyItem(
                id = nextId++,
                kind = ToyKind.PHOTO_CLOUD,
                xFraction = 0.52f,
                yFraction = 0.30f,
                scale = 0.88f,
                rotationDeg = 3f,
                tint = Color(0xFF4FC3F7),
                createdAtMs = now,
                lifetimeMs = 9500L,
                driftY = -0.03f,
            ),
            ActiveToyItem(
                id = nextId++,
                kind = ToyKind.PHOTO_BEAR,
                xFraction = 0.78f,
                yFraction = 0.46f,
                scale = 0.90f,
                rotationDeg = 6f,
                tint = Color(0xFFFF9A62),
                createdAtMs = now,
                lifetimeMs = 9500L,
                driftY = -0.04f,
            ),
        )
        _uiState.update { it.copy(toys = starters) }
    }

    private fun startCleanupLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(320L)
                val now = SystemClock.uptimeMillis()
                _uiState.update { state ->
                    val freshToys = state.toys.filter { now - it.createdAtMs < it.lifetimeMs }
                    val freshRipples = state.ripples.filter { now - it.createdAtMs < RIPPLE_LIFETIME_MS }
                    val freshParticles = state.particles.filter { now - it.createdAtMs < PARTICLE_LIFETIME_MS }
                    val freshBadge = state.lastBadge?.takeIf { now - it.createdAtMs < BADGE_LIFETIME_MS }
                    if (
                        freshToys.size == state.toys.size &&
                        freshRipples.size == state.ripples.size &&
                        freshParticles.size == state.particles.size &&
                        freshBadge == state.lastBadge
                    ) {
                        state
                    } else {
                        state.copy(
                            toys = freshToys,
                            ripples = freshRipples,
                            particles = freshParticles,
                            lastBadge = freshBadge,
                        )
                    }
                }
            }
        }
    }

    private fun pickNextPalette(
        pool: List<com.example.ui.model.PlaygroundPalette>,
        currentId: String,
    ): com.example.ui.model.PlaygroundPalette {
        val candidates = pool.filter { it.id != currentId }
        return if (candidates.isEmpty()) pool.first() else candidates[rng.nextInt(candidates.size)]
    }

    private fun friendlyKeyName(keyCode: Int): String = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_UP -> "UP"
        KeyEvent.KEYCODE_DPAD_DOWN -> "DOWN"
        KeyEvent.KEYCODE_DPAD_LEFT -> "LEFT"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "RIGHT"
        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> "OK"
        KeyEvent.KEYCODE_BACK -> "BACK"
        KeyEvent.KEYCODE_MENU -> "MENU"
        KeyEvent.KEYCODE_VOLUME_UP -> "VOL+"
        KeyEvent.KEYCODE_VOLUME_DOWN -> "VOL-"
        KeyEvent.KEYCODE_CHANNEL_UP -> "CH+"
        KeyEvent.KEYCODE_CHANNEL_DOWN -> "CH-"
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> (keyCode - KeyEvent.KEYCODE_0).toString()
        in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z -> ('A' + (keyCode - KeyEvent.KEYCODE_A)).toString()
        KeyEvent.KEYCODE_PROG_RED -> "RED"
        KeyEvent.KEYCODE_PROG_GREEN -> "GREEN"
        KeyEvent.KEYCODE_PROG_YELLOW -> "YELLOW"
        KeyEvent.KEYCODE_PROG_BLUE -> "BLUE"
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY -> "PLAY"
        else -> "KEY"
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    private companion object {
        const val MAX_ACTIVE_TOYS = 14
        const val MAX_RIPPLES = 6
        const val MAX_PARTICLES = 48
        const val PARTICLES_PER_BURST = 10
        const val RIPPLE_LIFETIME_MS = 1100L
        const val PARTICLE_LIFETIME_MS = 1000L
        const val BADGE_LIFETIME_MS = 1800L
    }
}
