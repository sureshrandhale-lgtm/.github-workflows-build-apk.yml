package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.GraphicsQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mindHunterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mind_hunter_settings"
)

data class AppSettings(
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.7f,
    val reducedMotion: Boolean = false,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val tutorialCompleted: Boolean = false,
    val hapticsEnabled: Boolean = true,
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val settingsFlow: Flow<AppSettings> = context.mindHunterDataStore.data.map { prefs ->
        val qualityName = prefs[Keys.GRAPHICS_QUALITY] ?: GraphicsQuality.HIGH.name
        val quality = GraphicsQuality.entries.firstOrNull { it.name == qualityName } ?: GraphicsQuality.HIGH
        AppSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.7f,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            graphicsQuality = quality,
            tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.mindHunterDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.mindHunterDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.mindHunterDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setGraphicsQuality(quality: GraphicsQuality) {
        context.mindHunterDataStore.edit { it[Keys.GRAPHICS_QUALITY] = quality.name }
    }

    suspend fun setTutorialCompleted(completed: Boolean) {
        context.mindHunterDataStore.edit { it[Keys.TUTORIAL_COMPLETED] = completed }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.mindHunterDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }
}
