package com.ops.keyboard.data

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

data class KeyboardTheme(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val backgroundColor: Int,
    val toolbarColor: Int,
    val keyColor: Int,
    val keyPressedColor: Int,
    val specialKeyColor: Int,
    val keyTextColor: Int,
    val hintTextColor: Int,
    val accentColor: Int,
    val borderColor: Int,
    val cornerRadiusDp: Float = 8f,
    val showBorders: Boolean = false,
    val bgImagePath: String? = null,
    val bgOverlayAlpha: Int = 140
)

object ThemePresets {
    val OPS_DARK = KeyboardTheme(
        id = "ops_dark",
        name = "Ops Dark",
        isDark = true,
        backgroundColor = Color.parseColor("#0B1120"),
        toolbarColor = Color.parseColor("#0F172A"),
        keyColor = Color.parseColor("#1E293B"),
        keyPressedColor = Color.parseColor("#334155"),
        specialKeyColor = Color.parseColor("#162033"),
        keyTextColor = Color.parseColor("#F8FAFC"),
        hintTextColor = Color.parseColor("#94A3B8"),
        accentColor = Color.parseColor("#38BDF8"),
        borderColor = Color.parseColor("#334155"),
        cornerRadiusDp = 8f,
        showBorders = true
    )

    val OPS_LIGHT = KeyboardTheme(
        id = "ops_light",
        name = "Ops Light",
        isDark = false,
        backgroundColor = Color.parseColor("#E2E8F0"),
        toolbarColor = Color.parseColor("#F1F5F9"),
        keyColor = Color.parseColor("#FFFFFF"),
        keyPressedColor = Color.parseColor("#CBD5E1"),
        specialKeyColor = Color.parseColor("#CBD5E1"),
        keyTextColor = Color.parseColor("#0F172A"),
        hintTextColor = Color.parseColor("#475569"),
        accentColor = Color.parseColor("#0284C7"),
        borderColor = Color.parseColor("#94A3B8"),
        cornerRadiusDp = 8f,
        showBorders = false
    )

    val AMOLED_BLACK = KeyboardTheme(
        id = "amoled_black",
        name = "AMOLED Black",
        isDark = true,
        backgroundColor = Color.parseColor("#000000"),
        toolbarColor = Color.parseColor("#09090B"),
        keyColor = Color.parseColor("#18181B"),
        keyPressedColor = Color.parseColor("#27272A"),
        specialKeyColor = Color.parseColor("#121215"),
        keyTextColor = Color.parseColor("#FAFAFA"),
        hintTextColor = Color.parseColor("#71717A"),
        accentColor = Color.parseColor("#10B981"),
        borderColor = Color.parseColor("#27272A"),
        cornerRadiusDp = 10f,
        showBorders = true
    )

    val CYBER_NEON = KeyboardTheme(
        id = "cyber_neon",
        name = "Cyber Neon",
        isDark = true,
        backgroundColor = Color.parseColor("#090418"),
        toolbarColor = Color.parseColor("#12092E"),
        keyColor = Color.parseColor("#1E1145"),
        keyPressedColor = Color.parseColor("#3B1F7D"),
        specialKeyColor = Color.parseColor("#150C33"),
        keyTextColor = Color.parseColor("#E0F2FE"),
        hintTextColor = Color.parseColor("#C084FC"),
        accentColor = Color.parseColor("#F43F5E"),
        borderColor = Color.parseColor("#7C3AED"),
        cornerRadiusDp = 10f,
        showBorders = true
    )

    val OCEAN_BLUE = KeyboardTheme(
        id = "ocean_blue",
        name = "Ocean Blue",
        isDark = true,
        backgroundColor = Color.parseColor("#082032"),
        toolbarColor = Color.parseColor("#0C2D48"),
        keyColor = Color.parseColor("#143D59"),
        keyPressedColor = Color.parseColor("#1E5F8A"),
        specialKeyColor = Color.parseColor("#0E2F47"),
        keyTextColor = Color.parseColor("#F0F9FF"),
        hintTextColor = Color.parseColor("#7DD3FC"),
        accentColor = Color.parseColor("#00D4FF"),
        borderColor = Color.parseColor("#1E5F8A"),
        cornerRadiusDp = 9f,
        showBorders = false
    )

    val SUNSET_GLOW = KeyboardTheme(
        id = "sunset_glow",
        name = "Sunset Glow",
        isDark = true,
        backgroundColor = Color.parseColor("#2B1225"),
        toolbarColor = Color.parseColor("#3B1932"),
        keyColor = Color.parseColor("#4E223F"),
        keyPressedColor = Color.parseColor("#732E56"),
        specialKeyColor = Color.parseColor("#391830"),
        keyTextColor = Color.parseColor("#FFF7ED"),
        hintTextColor = Color.parseColor("#FDBA74"),
        accentColor = Color.parseColor("#FB7185"),
        borderColor = Color.parseColor("#9F1239"),
        cornerRadiusDp = 12f,
        showBorders = false
    )

    val FOREST_MINT = KeyboardTheme(
        id = "forest_mint",
        name = "Forest Mint",
        isDark = true,
        backgroundColor = Color.parseColor("#0A1F18"),
        toolbarColor = Color.parseColor("#102E24"),
        keyColor = Color.parseColor("#184234"),
        keyPressedColor = Color.parseColor("#24634D"),
        specialKeyColor = Color.parseColor("#123328"),
        keyTextColor = Color.parseColor("#ECFDF5"),
        hintTextColor = Color.parseColor("#6EE7B7"),
        accentColor = Color.parseColor("#34D399"),
        borderColor = Color.parseColor("#059669"),
        cornerRadiusDp = 8f,
        showBorders = false
    )

    val ROSE_GOLD = KeyboardTheme(
        id = "rose_gold",
        name = "Rose Gold",
        isDark = false,
        backgroundColor = Color.parseColor("#FCE7F3"),
        toolbarColor = Color.parseColor("#FBCFE8"),
        keyColor = Color.parseColor("#FFF5F9"),
        keyPressedColor = Color.parseColor("#F9A8D4"),
        specialKeyColor = Color.parseColor("#F5D0E6"),
        keyTextColor = Color.parseColor("#500724"),
        hintTextColor = Color.parseColor("#9D174D"),
        accentColor = Color.parseColor("#DB2777"),
        borderColor = Color.parseColor("#F472B6"),
        cornerRadiusDp = 12f,
        showBorders = false
    )

    val ROYAL_PURPLE = KeyboardTheme(
        id = "royal_purple",
        name = "Royal Purple",
        isDark = true,
        backgroundColor = Color.parseColor("#1B102E"),
        toolbarColor = Color.parseColor("#251640"),
        keyColor = Color.parseColor("#321F57"),
        keyPressedColor = Color.parseColor("#4C2F82"),
        specialKeyColor = Color.parseColor("#24153D"),
        keyTextColor = Color.parseColor("#FAF5FF"),
        hintTextColor = Color.parseColor("#C4B5FD"),
        accentColor = Color.parseColor("#A78BFA"),
        borderColor = Color.parseColor("#6D28D9"),
        cornerRadiusDp = 10f,
        showBorders = true
    )

    val BANGLADESH_GREEN = KeyboardTheme(
        id = "bangladesh_green",
        name = "BD Emerald",
        isDark = true,
        backgroundColor = Color.parseColor("#003329"),
        toolbarColor = Color.parseColor("#00473A"),
        keyColor = Color.parseColor("#006A4E"),
        keyPressedColor = Color.parseColor("#008C67"),
        specialKeyColor = Color.parseColor("#004D3B"),
        keyTextColor = Color.parseColor("#FFFFFF"),
        hintTextColor = Color.parseColor("#A7F3D0"),
        accentColor = Color.parseColor("#F42A41"),
        borderColor = Color.parseColor("#10B981"),
        cornerRadiusDp = 9f,
        showBorders = false
    )

    val ALL_PRESETS: List<KeyboardTheme> = listOf(
        OPS_DARK,
        OPS_LIGHT,
        AMOLED_BLACK,
        CYBER_NEON,
        OCEAN_BLUE,
        SUNSET_GLOW,
        FOREST_MINT,
        ROSE_GOLD,
        ROYAL_PURPLE,
        BANGLADESH_GREEN
    )

    fun resolve(context: Context, prefs: OpsPrefs): KeyboardTheme {
        return when (prefs.themeMode) {
            "light" -> OPS_LIGHT
            "dark" -> OPS_DARK
            "system" -> {
                val night = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
                if (night) OPS_DARK else OPS_LIGHT
            }
            "custom" -> prefs.loadCustomTheme()
            else -> ALL_PRESETS.firstOrNull { it.id == prefs.themeMode } ?: OPS_DARK
        }
    }
}
