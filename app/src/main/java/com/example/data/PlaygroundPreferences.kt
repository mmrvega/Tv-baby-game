package com.example.data

import android.content.Context
import android.content.SharedPreferences

data class PlaygroundSettings(
    val disablePowerOffSound: Boolean = true,
    val soundEnabled: Boolean = true,
    val volumeCap: Float = 0.72f,
    val cozyNightMode: Boolean = false,
    val keepScreenAwake: Boolean = true,
    val lockRemoteKeys: Boolean = true,
    val showOnScreenPad: Boolean = true,
)

class PlaygroundPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PlaygroundSettings = PlaygroundSettings(
        disablePowerOffSound = prefs.getBoolean(KEY_DISABLE_POWER_SOUND, true),
        soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
        volumeCap = prefs.getFloat(KEY_VOLUME_CAP, 0.72f).coerceIn(0.1f, 1.0f),
        cozyNightMode = prefs.getBoolean(KEY_COZY_NIGHT, false),
        keepScreenAwake = prefs.getBoolean(KEY_KEEP_AWAKE, true),
        lockRemoteKeys = prefs.getBoolean(KEY_LOCK_KEYS, true),
        showOnScreenPad = prefs.getBoolean(KEY_SHOW_PAD, true),
    )

    fun save(settings: PlaygroundSettings) {
        prefs.edit()
            .putBoolean(KEY_DISABLE_POWER_SOUND, settings.disablePowerOffSound)
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putFloat(KEY_VOLUME_CAP, settings.volumeCap.coerceIn(0.1f, 1.0f))
            .putBoolean(KEY_COZY_NIGHT, settings.cozyNightMode)
            .putBoolean(KEY_KEEP_AWAKE, settings.keepScreenAwake)
            .putBoolean(KEY_LOCK_KEYS, settings.lockRemoteKeys)
            .putBoolean(KEY_SHOW_PAD, settings.showOnScreenPad)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "babypop_tv_prefs"
        const val KEY_DISABLE_POWER_SOUND = "disable_power_off_sound"
        const val KEY_SOUND_ENABLED = "sound_enabled"
        const val KEY_VOLUME_CAP = "volume_cap"
        const val KEY_COZY_NIGHT = "cozy_night_mode"
        const val KEY_KEEP_AWAKE = "keep_screen_awake"
        const val KEY_LOCK_KEYS = "lock_remote_keys"
        const val KEY_SHOW_PAD = "show_on_screen_pad"
    }
}
