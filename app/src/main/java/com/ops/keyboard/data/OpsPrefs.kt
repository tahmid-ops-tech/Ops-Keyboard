package com.ops.keyboard.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color

class OpsPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ops_keyboard_prefs", Context.MODE_PRIVATE)

    var themeMode: String
        get() = prefs.getString("theme_mode", "ops_dark") ?: "ops_dark"
        set(value) = prefs.edit().putString("theme_mode", value).apply()

    var activeLanguageId: String
        get() = prefs.getString("active_language", "en") ?: "en"
        set(value) = prefs.edit().putString("active_language", value).apply()

    var enabledLanguages: Set<String>
        get() {
            val saved = prefs.getStringSet("enabled_languages", null)
            return if (saved.isNullOrEmpty()) {
                linkedSetOf("en", "bn_phonetic", "bn_probhat", "hi", "ar", "es", "fr")
            } else {
                saved
            }
        }
        set(value) = prefs.edit().putStringSet("enabled_languages", value).apply()

    var showNumberRow: Boolean
        get() = prefs.getBoolean("show_number_row", true)
        set(value) = prefs.edit().putBoolean("show_number_row", value).apply()

    var localizedDigits: Boolean
        get() = prefs.getBoolean("localized_digits", true)
        set(value) = prefs.edit().putBoolean("localized_digits", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var vibrationDurationMs: Int
        get() = prefs.getInt("vibration_duration_ms", 20)
        set(value) = prefs.edit().putInt("vibration_duration_ms", value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var soundVolumePercent: Int
        get() = prefs.getInt("sound_volume_pct", 60)
        set(value) = prefs.edit().putInt("sound_volume_pct", value).apply()

    var keyPopupEnabled: Boolean
        get() = prefs.getBoolean("key_popup_enabled", true)
        set(value) = prefs.edit().putBoolean("key_popup_enabled", value).apply()

    var suggestionsEnabled: Boolean
        get() = prefs.getBoolean("suggestions_enabled", true)
        set(value) = prefs.edit().putBoolean("suggestions_enabled", value).apply()

    var clipboardHistoryEnabled: Boolean
        get() = prefs.getBoolean("clipboard_history_enabled", true)
        set(value) = prefs.edit().putBoolean("clipboard_history_enabled", value).apply()

    var autoCapitalize: Boolean
        get() = prefs.getBoolean("auto_capitalize", true)
        set(value) = prefs.edit().putBoolean("auto_capitalize", value).apply()

    var doubleSpacePeriod: Boolean
        get() = prefs.getBoolean("double_space_period", true)
        set(value) = prefs.edit().putBoolean("double_space_period", value).apply()

    var keyboardHeightPercent: Int
        get() = prefs.getInt("keyboard_height_pct", 100)
        set(value) = prefs.edit().putInt("keyboard_height_pct", value).apply()

    var keyFontSizeSp: Float
        get() = prefs.getFloat("key_font_size_sp", 19f)
        set(value) = prefs.edit().putFloat("key_font_size_sp", value).apply()

    var recentEmojis: List<String>
        get() {
            val raw = prefs.getString("recent_emojis", "") ?: ""
            return if (raw.isEmpty()) emptyList() else raw.split("||").filter { it.isNotEmpty() }
        }
        set(value) = prefs.edit().putString("recent_emojis", value.take(36).joinToString("||")).apply()

    fun pushRecentEmoji(emoji: String) {
        val list = recentEmojis.toMutableList()
        list.remove(emoji)
        list.add(0, emoji)
        recentEmojis = list.take(36)
    }

    // Custom Theme fields
    fun loadCustomTheme(): KeyboardTheme {
        val bg = prefs.getInt("custom_bg", Color.parseColor("#0F172A"))
        val key = prefs.getInt("custom_key", Color.parseColor("#1E293B"))
        val special = prefs.getInt("custom_special", Color.parseColor("#162033"))
        val text = prefs.getInt("custom_text", Color.parseColor("#FFFFFF"))
        val accent = prefs.getInt("custom_accent", Color.parseColor("#38BDF8"))
        val border = prefs.getInt("custom_border", accent)
        val radius = prefs.getFloat("custom_radius", 10f)
        val showBorders = prefs.getBoolean("custom_show_borders", true)
        val bgPath = prefs.getString("custom_bg_image", null)
        val bgAlpha = prefs.getInt("custom_bg_alpha", 130)
        val isDark = Color.luminance(bg) < 0.5
        return KeyboardTheme(
            id = "custom",
            name = "Custom Theme",
            isDark = isDark,
            backgroundColor = bg,
            toolbarColor = blendColor(bg, Color.BLACK, 0.2f),
            keyColor = key,
            keyPressedColor = blendColor(key, accent, 0.35f),
            specialKeyColor = special,
            keyTextColor = text,
            hintTextColor = adjustAlpha(text, 0.65f),
            accentColor = accent,
            borderColor = border,
            cornerRadiusDp = radius,
            showBorders = showBorders,
            bgImagePath = bgPath,
            bgOverlayAlpha = bgAlpha
        )
    }

    fun saveCustomTheme(
        bgColor: Int,
        keyColor: Int,
        specialKeyColor: Int,
        textColor: Int,
        accentColor: Int,
        cornerRadiusDp: Float,
        showBorders: Boolean,
        bgImagePath: String?,
        bgOverlayAlpha: Int
    ) {
        prefs.edit()
            .putInt("custom_bg", bgColor)
            .putInt("custom_key", keyColor)
            .putInt("custom_special", specialKeyColor)
            .putInt("custom_text", textColor)
            .putInt("custom_accent", accentColor)
            .putInt("custom_border", accentColor)
            .putFloat("custom_radius", cornerRadiusDp)
            .putBoolean("custom_show_borders", showBorders)
            .putString("custom_bg_image", bgImagePath)
            .putInt("custom_bg_alpha", bgOverlayAlpha)
            .putString("theme_mode", "custom")
            .apply()
    }

    fun getCustomBgImagePath(): String? = prefs.getString("custom_bg_image", null)

    companion object {
        fun blendColor(c1: Int, c2: Int, ratio: Float): Int {
            val inv = 1f - ratio
            val r = (Color.red(c1) * inv + Color.red(c2) * ratio).toInt().coerceIn(0, 255)
            val g = (Color.green(c1) * inv + Color.green(c2) * ratio).toInt().coerceIn(0, 255)
            val b = (Color.blue(c1) * inv + Color.blue(c2) * ratio).toInt().coerceIn(0, 255)
            return Color.rgb(r, g, b)
        }

        fun adjustAlpha(color: Int, factor: Float): Int {
            val a = (Color.alpha(color) * factor).toInt().coerceIn(0, 255)
            return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        }
    }
}
