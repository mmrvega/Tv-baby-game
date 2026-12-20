package com.example.audio

import android.view.KeyEvent
import com.example.ui.model.ToyKind
import kotlin.math.abs

data class RemoteAction(
    val sound: BabySoundType,
    val toy: ToyKind,
    val label: String,
    val badgeText: String? = null,
    val isPowerOrMuteKey: Boolean = false,
)

object RemoteToyMapper {

    /**
     * Keys that could trigger TV power-off, sleep, or system mute sounds.
     * When "Disable power-off sound" is active, these are consumed silently
     * inside BabyPop TV with immediate app audio cutoff.
     */
    fun isPowerOrSleepKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_POWER,
        KeyEvent.KEYCODE_TV_POWER,
        KeyEvent.KEYCODE_STB_POWER,
        KeyEvent.KEYCODE_AVR_POWER,
        KeyEvent.KEYCODE_SLEEP,
        KeyEvent.KEYCODE_SOFT_SLEEP,
        KeyEvent.KEYCODE_WAKEUP,
        KeyEvent.KEYCODE_MUTE,
        KeyEvent.KEYCODE_VOLUME_MUTE,
        -> true
        else -> false
    }

    /**
     * Keys locked inside the playground when baby remote lock is active.
     */
    fun isLockableNavigationKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_BACK,
        KeyEvent.KEYCODE_MENU,
        KeyEvent.KEYCODE_SETTINGS,
        KeyEvent.KEYCODE_TV,
        KeyEvent.KEYCODE_GUIDE,
        KeyEvent.KEYCODE_INFO,
        KeyEvent.KEYCODE_SEARCH,
        KeyEvent.KEYCODE_TV_INPUT,
        KeyEvent.KEYCODE_BOOKMARK,
        -> true
        else -> isPowerOrSleepKey(keyCode)
    }

    fun mapKey(keyCode: Int): RemoteAction {
        if (isPowerOrSleepKey(keyCode)) {
            return RemoteAction(
                sound = BabySoundType.MUSIC_BOX,
                toy = ToyKind.SILENT_MOON,
                label = "Silent Power",
                badgeText = "ZZZ",
                isPowerOrMuteKey = true,
            )
        }

        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> RemoteAction(BabySoundType.XYLOPHONE_SOL, ToyKind.BALLOON, "UP!")
            KeyEvent.KEYCODE_DPAD_DOWN -> RemoteAction(BabySoundType.XYLOPHONE_DO, ToyKind.PHOTO_DUCK, "DOWN!")
            KeyEvent.KEYCODE_DPAD_LEFT -> RemoteAction(BabySoundType.XYLOPHONE_MI, ToyKind.PHOTO_BEAR, "LEFT!")
            KeyEvent.KEYCODE_DPAD_RIGHT -> RemoteAction(BabySoundType.XYLOPHONE_LA, ToyKind.PHOTO_CLOUD, "RIGHT!")
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_SPACE,
            -> RemoteAction(BabySoundType.XYLOPHONE_HIGH_DO, ToyKind.RAINBOW, "YAY!")

            KeyEvent.KEYCODE_0 -> RemoteAction(BabySoundType.BUBBLE_POP, ToyKind.BUBBLE, "ZERO", "0")
            KeyEvent.KEYCODE_1 -> RemoteAction(BabySoundType.XYLOPHONE_DO, ToyKind.STAR, "ONE", "1")
            KeyEvent.KEYCODE_2 -> RemoteAction(BabySoundType.XYLOPHONE_RE, ToyKind.HEART, "TWO", "2")
            KeyEvent.KEYCODE_3 -> RemoteAction(BabySoundType.XYLOPHONE_MI, ToyKind.PHOTO_DUCK, "THREE", "3")
            KeyEvent.KEYCODE_4 -> RemoteAction(BabySoundType.XYLOPHONE_FA, ToyKind.FLOWER, "FOUR", "4")
            KeyEvent.KEYCODE_5 -> RemoteAction(BabySoundType.XYLOPHONE_SOL, ToyKind.SUN, "FIVE", "5")
            KeyEvent.KEYCODE_6 -> RemoteAction(BabySoundType.XYLOPHONE_LA, ToyKind.PHOTO_BEAR, "SIX", "6")
            KeyEvent.KEYCODE_7 -> RemoteAction(BabySoundType.XYLOPHONE_TI, ToyKind.RAINBOW, "SEVEN", "7")
            KeyEvent.KEYCODE_8 -> RemoteAction(BabySoundType.XYLOPHONE_HIGH_DO, ToyKind.BALLOON, "EIGHT", "8")
            KeyEvent.KEYCODE_9 -> RemoteAction(BabySoundType.TWINKLE_BELL, ToyKind.BUTTERFLY, "NINE", "9")

            KeyEvent.KEYCODE_CHANNEL_UP,
            KeyEvent.KEYCODE_PAGE_UP,
            -> RemoteAction(BabySoundType.RAINBOW_SWEEP, ToyKind.RAINBOW, "WHOOSH!")

            KeyEvent.KEYCODE_CHANNEL_DOWN,
            KeyEvent.KEYCODE_PAGE_DOWN,
            -> RemoteAction(BabySoundType.HAPPY_BOING, ToyKind.BOAT, "BOING!")

            KeyEvent.KEYCODE_VOLUME_UP -> RemoteAction(BabySoundType.TWINKLE_BELL, ToyKind.MUSIC_NOTE, "CHIME!")
            KeyEvent.KEYCODE_VOLUME_DOWN -> RemoteAction(BabySoundType.BUBBLE_POP, ToyKind.BUBBLE, "POP!")

            KeyEvent.KEYCODE_MEDIA_PLAY,
            KeyEvent.KEYCODE_MEDIA_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            -> RemoteAction(BabySoundType.MUSIC_BOX, ToyKind.MUSIC_NOTE, "MUSIC!")

            KeyEvent.KEYCODE_MEDIA_NEXT,
            KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
            -> RemoteAction(BabySoundType.HARP_SPARKLE, ToyKind.STAR, "SPARKLE!")

            KeyEvent.KEYCODE_MEDIA_PREVIOUS,
            KeyEvent.KEYCODE_MEDIA_REWIND,
            -> RemoteAction(BabySoundType.RATTLE_SHAKE, ToyKind.FLOWER, "SHAKE!")

            KeyEvent.KEYCODE_PROG_RED -> RemoteAction(BabySoundType.GIGGLE_CHIME, ToyKind.HEART, "HEART!")
            KeyEvent.KEYCODE_PROG_GREEN -> RemoteAction(BabySoundType.RUBBER_DUCK, ToyKind.PHOTO_DUCK, "QUACK!")
            KeyEvent.KEYCODE_PROG_YELLOW -> RemoteAction(BabySoundType.TWINKLE_BELL, ToyKind.SUN, "SUNNY!")
            KeyEvent.KEYCODE_PROG_BLUE -> RemoteAction(BabySoundType.RAINBOW_SWEEP, ToyKind.PHOTO_CLOUD, "CLOUD!")

            KeyEvent.KEYCODE_BACK -> RemoteAction(BabySoundType.RUBBER_DUCK, ToyKind.PHOTO_DUCK, "QUACK!")
            KeyEvent.KEYCODE_MENU,
            KeyEvent.KEYCODE_SETTINGS,
            KeyEvent.KEYCODE_INFO,
            -> RemoteAction(BabySoundType.GIGGLE_CHIME, ToyKind.PHOTO_BEAR, "PEEKABOO!")

            KeyEvent.KEYCODE_HOME -> RemoteAction(BabySoundType.SOFT_DRUM, ToyKind.HEART, "HELLO!")
            else -> {
                val sounds = BabySoundType.entries
                val toys = ToyKind.entries.filter { it != ToyKind.SILENT_MOON }
                val idx = abs(keyCode)
                val sound = sounds[idx % sounds.size]
                val toy = toys[(idx * 3 + 1) % toys.size]
                val letterBadge = keyCodeToLetter(keyCode)
                RemoteAction(
                    sound = sound,
                    toy = toy,
                    label = letterBadge ?: sound.displayLabel,
                    badgeText = letterBadge,
                )
            }
        }
    }

    private fun keyCodeToLetter(keyCode: Int): String? =
        if (keyCode in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z) {
            ('A' + (keyCode - KeyEvent.KEYCODE_A)).toString()
        } else {
            null
        }
}
