package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CallWallpaper
import com.example.data.model.DarkModeOption
import com.example.data.model.LiquidThemePalette
import com.example.data.model.UserThemeSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "liquid_call_prefs")

class ThemePreferences(private val context: Context) {

    private object Keys {
        val PALETTE = stringPreferencesKey("theme_palette")
        val DARK_MODE = stringPreferencesKey("dark_mode_option")
        val FROST_DEPTH = floatPreferencesKey("frost_depth")
        val KEYPAD_TONES = booleanPreferencesKey("keypad_tones")
        val AUTO_BLOCK_SPAM = booleanPreferencesKey("auto_block_spam")
        val CALL_WALLPAPER = stringPreferencesKey("call_wallpaper")
        val FULL_SCREEN_INCOMING_CALL = booleanPreferencesKey("full_screen_incoming_call")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_v2")
    }

    val themeSettings: Flow<UserThemeSettings> = context.dataStore.data.map { prefs ->
        val palette = prefs[Keys.PALETTE]
            ?.let { runCatching { LiquidThemePalette.valueOf(it) }.getOrNull() }
            ?: LiquidThemePalette.GLACIER_AQUA
        val darkMode = prefs[Keys.DARK_MODE]
            ?.let { runCatching { DarkModeOption.valueOf(it) }.getOrNull() }
            ?: DarkModeOption.LIGHT
        val frost = (prefs[Keys.FROST_DEPTH] ?: 0.76f).coerceIn(0.30f, 1.0f)
        val tones = prefs[Keys.KEYPAD_TONES] ?: true
        val autoBlockSpam = prefs[Keys.AUTO_BLOCK_SPAM] ?: true
        val callWallpaper = prefs[Keys.CALL_WALLPAPER]
            ?.let { runCatching { CallWallpaper.valueOf(it) }.getOrNull() }
            ?: CallWallpaper.PURE_WHITE
        val fullScreenIncoming = prefs[Keys.FULL_SCREEN_INCOMING_CALL] ?: true
        UserThemeSettings(
            palette = palette,
            darkMode = darkMode,
            frostDepth = frost,
            keypadTonesEnabled = tones,
            autoBlockSpam = autoBlockSpam,
            callWallpaper = callWallpaper,
            fullScreenIncomingCall = fullScreenIncoming
        )
    }

    suspend fun setPalette(palette: LiquidThemePalette) {
        context.dataStore.edit { it[Keys.PALETTE] = palette.name }
    }

    suspend fun setDarkMode(option: DarkModeOption) {
        context.dataStore.edit { it[Keys.DARK_MODE] = option.name }
    }

    suspend fun setFrostDepth(depth: Float) {
        context.dataStore.edit { it[Keys.FROST_DEPTH] = depth.coerceIn(0.30f, 1.0f) }
    }

    suspend fun setKeypadTones(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEYPAD_TONES] = enabled }
    }

    suspend fun setAutoBlockSpam(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_BLOCK_SPAM] = enabled }
    }

    suspend fun setCallWallpaper(wallpaper: CallWallpaper) {
        context.dataStore.edit { it[Keys.CALL_WALLPAPER] = wallpaper.name }
    }

    suspend fun setFullScreenIncomingCall(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FULL_SCREEN_INCOMING_CALL] = enabled }
    }

    suspend fun hasSeeded(): Boolean {
        return context.dataStore.data.first()[Keys.HAS_SEEDED] ?: false
    }

    suspend fun markSeeded() {
        context.dataStore.edit { it[Keys.HAS_SEEDED] = true }
    }
}
