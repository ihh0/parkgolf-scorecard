package com.parkgolf.score.ui.settings

import android.content.Context

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("parkgolf_settings", Context.MODE_PRIVATE)

    var themeKey: ThemeKey
        get() = ThemeKey.fromStored(prefs.getString(KEY_THEME, null))
        set(value) { prefs.edit().putString(KEY_THEME, value.stored).apply() }

    var defaultPlayerName: String
        get() = prefs.getString(KEY_NAME, DEFAULT_NAME) ?: DEFAULT_NAME
        set(value) { prefs.edit().putString(KEY_NAME, value).apply() }

    var fontScaleKey: FontScaleKey
        get() = FontScaleKey.fromStored(prefs.getString(KEY_FONT_SCALE, null))
        set(value) { prefs.edit().putString(KEY_FONT_SCALE, value.stored).apply() }

    var pinchZoomEnabled: Boolean
        get() = prefs.getBoolean(KEY_PINCH_ZOOM, true)      // 기본 켜짐
        set(value) { prefs.edit().putBoolean(KEY_PINCH_ZOOM, value).apply() }

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND, true)            // 기본 켜짐
        set(value) { prefs.edit().putBoolean(KEY_SOUND, value).apply() }

    companion object {
        const val DEFAULT_NAME = "나"
        private const val KEY_THEME = "theme"
        private const val KEY_NAME = "default_player_name"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_PINCH_ZOOM = "pinch_zoom"
        private const val KEY_SOUND = "sound_enabled"
    }
}
