package com.novatv.launcher.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import com.novatv.launcher.R
import java.util.concurrent.ConcurrentHashMap

/**
 * Small, local-only sound feedback for remote navigation.
 * The first focus event is intentionally silent so opening Nova TV does not make a sound by itself.
 */
class UiSoundEffects(context: Context) {
    private val loadedSamples = ConcurrentHashMap.newKeySet<Int>()
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private var navigationSoundId = 0
    private var activationSoundId = 0
    private var hasSeenFirstFocus = false
    private var lastNavigationSoundAt = 0L
    @Volatile private var released = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0 && !released) loadedSamples.add(sampleId)
        }
        navigationSoundId = soundPool.load(context, R.raw.nav_tick, 1)
        activationSoundId = soundPool.load(context, R.raw.activate_chime, 1)
    }

    @Synchronized
    fun onFocusEntered(enabled: Boolean) {
        if (!hasSeenFirstFocus) {
            hasSeenFirstFocus = true
            return
        }
        if (!enabled || released) return

        // Prevent rapid D-pad repeat from turning the subtle tick into a continuous buzz.
        val now = SystemClock.uptimeMillis()
        if (now - lastNavigationSoundAt < NAVIGATION_DEBOUNCE_MS) return
        lastNavigationSoundAt = now
        playSample(navigationSoundId, NAVIGATION_VOLUME)
    }

    fun playActivation(enabled: Boolean) {
        if (enabled && !released) playSample(activationSoundId, ACTIVATION_VOLUME)
    }

    private fun playSample(sampleId: Int, volume: Float) {
        if (released || sampleId == 0 || !loadedSamples.contains(sampleId)) return
        runCatching {
            soundPool.play(sampleId, volume, volume, 1, 0, 1.0f)
        }
    }

    @Synchronized
    fun release() {
        if (released) return
        released = true
        loadedSamples.clear()
        runCatching { soundPool.release() }
    }

    private companion object {
        const val NAVIGATION_VOLUME = 0.24f
        const val ACTIVATION_VOLUME = 0.29f
        const val NAVIGATION_DEBOUNCE_MS = 78L
    }
}
