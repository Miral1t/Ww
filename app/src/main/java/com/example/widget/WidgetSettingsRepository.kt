package com.example.widget

import android.content.Context
import android.content.SharedPreferences

data class WidgetSettings(
    val targetPreset: TargetPreset = TargetPreset.PARTY_2026,
    val trackTheme: TrackThemePreset = TrackThemePreset.JAGER_CLASSIC,
)

class WidgetSettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): WidgetSettings {
        val targetId = prefs.getString(KEY_TARGET_PRESET, TargetPreset.PARTY_2026.id)
        val themeId = prefs.getString(KEY_TRACK_THEME, TrackThemePreset.JAGER_CLASSIC.id)
        return WidgetSettings(
            targetPreset = TargetPreset.fromId(targetId),
            trackTheme = TrackThemePreset.fromId(themeId),
        )
    }

    fun saveTargetPreset(preset: TargetPreset) {
        prefs.edit().putString(KEY_TARGET_PRESET, preset.id).apply()
    }

    fun saveTrackTheme(theme: TrackThemePreset) {
        prefs.edit().putString(KEY_TRACK_THEME, theme.id).apply()
    }

    private companion object {
        const val PREFS_NAME = "jager_widget_prefs"
        const val KEY_TARGET_PRESET = "target_preset"
        const val KEY_TRACK_THEME = "track_theme"
    }
}
