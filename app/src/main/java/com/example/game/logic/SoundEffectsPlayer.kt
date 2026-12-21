package com.example.game.logic

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Lightweight zero-asset sound FX synthesizer using Android ToneGenerator.
 * Fails silently on headless JVMs/emulators without audio hardware.
 */
class SoundEffectsPlayer {
    private var enabled: Boolean = true
    private var volume: Float = 0.65f
    private var toneGenerator: ToneGenerator? = null

    fun configure(enabled: Boolean, volume: Float) {
        this.enabled = enabled
        this.volume = volume.coerceIn(0f, 1f)
    }

    private fun getTone(volumePercent: Int): ToneGenerator? {
        return try {
            toneGenerator?.release()
            ToneGenerator(AudioManager.STREAM_SYSTEM, volumePercent).also {
                toneGenerator = it
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun playClueFound() = playTone(ToneGenerator.TONE_PROP_ACK, 90)
    fun playContradiction() = playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
    fun playLinkCreated() = playTone(ToneGenerator.TONE_PROP_BEEP, 70)
    fun playVerdictSuccess() = playTone(ToneGenerator.TONE_PROP_ACK, 210)
    fun playTap() = playTone(ToneGenerator.TONE_PROP_BEEP, 45)

    private fun playTone(tone: Int, durationMs: Int) {
        if (!enabled || volume <= 0.01f) return
        try {
            val pct = (volume * 80).toInt().coerceIn(5, 85)
            getTone(pct)?.startTone(tone, durationMs)
        } catch (_: Throwable) {
            // Safe no-op when audio subsystem is unavailable
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
            // Ignore cleanup errors
        }
        toneGenerator = null
    }
}
