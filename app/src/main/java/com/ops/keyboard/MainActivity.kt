package com.ops.keyboard

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ops.keyboard.data.OpsPrefs
import com.ops.keyboard.data.ThemePresets
import com.ops.keyboard.engine.LanguageRegistry
import com.ops.keyboard.ui.LanguagePickerActivity
import com.ops.keyboard.ui.StickerPickerActivity
import com.ops.keyboard.ui.ThemeStudioActivity

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: OpsPrefs
    private lateinit var statusContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = OpsPrefs(this)
        setContentView(buildUi())
    }

    override fun onResume() {
        super.onResume()
        setContentView(buildUi())
    }

    private fun dp(v: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics).toInt()

    private fun cardBg(color: Int = Color.parseColor("#131C31"), stroke: Int = Color.parseColor("#24324D")): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(16f).toFloat()
            setStroke(dp(1f), stroke)
        }

    private fun isKeyboardEnabled(): Boolean {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.enabledInputMethodList.any { it.packageName == packageName }
    }

    private fun isKeyboardSelected(): Boolean {
        val defaultIme = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        return defaultIme.startsWith("$packageName/")
    }

    private fun buildUi(): View {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B1120"))
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(22f), dp(16f), dp(32f))
        }
        scroll.addView(root)

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4f), dp(4f), dp(4f), dp(16f))
        }
        header.addView(TextView(this).apply {
            text = "⌨️ Ops-Keyboard"
            setTextColor(Color.WHITE)
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
        })
        val currentTheme = ThemePresets.resolve(this, prefs)
        val currentLang = LanguageRegistry.byId(prefs.activeLanguageId)
        header.addView(TextView(this).apply {
            text = "25 Languages • Stickers • Clipboard • Custom Themes\nActive: ${currentLang.nativeName}  |  Theme: ${currentTheme.name}"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            setPadding(0, dp(4f), 0, 0)
        })
        root.addView(header)

        // Setup Card
        statusContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg()
            setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
        }
        val enabled = isKeyboardEnabled()
        val selected = isKeyboardSelected()

        statusContainer.addView(TextView(this).apply {
            text = "Quick Setup"
            setTextColor(Color.WHITE)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        })
        statusContainer.addView(TextView(this).apply {
            text = when {
                enabled && selected -> "✅ Ops-Keyboard is enabled and active!"
                enabled -> "Step 2: Select Ops-Keyboard as your default keyboard."
                else -> "Step 1: Enable Ops-Keyboard in Android Settings."
            }
            setTextColor(if (enabled && selected) Color.parseColor("#34D399") else Color.parseColor("#38BDF8"))
            textSize = 13f
            setPadding(0, dp(6f), 0, dp(12f))
        })

        val btnRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val enableBtn = makeButton(
            if (enabled) "✓ Enabled" else "1. Enable",
            if (enabled) "#065F46" else "#0284C7"
        ) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        val selectBtn = makeButton(
            if (selected) "✓ Selected" else "2. Select",
            if (selected) "#065F46" else "#2563EB"
        ) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        btnRow.addView(enableBtn, LinearLayout.LayoutParams(0, dp(44f), 1f).apply { marginEnd = dp(8f) })
        btnRow.addView(selectBtn, LinearLayout.LayoutParams(0, dp(44f), 1f))
        statusContainer.addView(btnRow)

        val testBox = EditText(this).apply {
            hint = "Tap here to test Ops-Keyboard..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 14f
            background = cardBg(Color.parseColor("#0F172A"), Color.parseColor("#334155"))
            setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
        }
        statusContainer.addView(testBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(12f)
        })
        root.addView(statusContainer, marginBottom(14f))

        // Feature Cards
        root.addView(makeNavCard("🎨", "Theme Studio & Custom Theme", "Dark, Light, 10 Presets, Custom Colors & Photo BG") {
            startActivity(Intent(this, ThemeStudioActivity::class.java))
        }, marginBottom(10f))

        root.addView(makeNavCard("🌍", "Languages (25 Built-in)", "Bangla Phonetic & Probhat, English, Hindi, Arabic, Urdu + more") {
            startActivity(Intent(this, LanguagePickerActivity::class.java))
        }, marginBottom(10f))

        root.addView(makeNavCard("⭐", "Custom Stickers", "Add photos from gallery as stickers & manage packs") {
            startActivity(Intent(this, StickerPickerActivity::class.java))
        }, marginBottom(16f))

        // Preferences Section
        root.addView(TextView(this).apply {
            text = "Keyboard Preferences"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4f), 0, 0, dp(8f))
        })

        val prefCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg()
            setPadding(dp(16f), dp(10f), dp(16f), dp(14f))
        }

        prefCard.addView(makeSwitch("Number Row", "Show 1–0 row above letters", prefs.showNumberRow) {
            prefs.showNumberRow = it
        })
        prefCard.addView(makeSwitch("Localized Digits", "Use বাংলা/العربية/हिन्दी digits when active", prefs.localizedDigits) {
            prefs.localizedDigits = it
        })
        prefCard.addView(makeSwitch("Word Suggestions", "Smart suggestions & Bangla phonetic preview", prefs.suggestionsEnabled) {
            prefs.suggestionsEnabled = it
        })
        prefCard.addView(makeSwitch("Clipboard History", "Save copied texts automatically (up to 40)", prefs.clipboardHistoryEnabled) {
            prefs.clipboardHistoryEnabled = it
        })
        prefCard.addView(makeSwitch("Auto-Capitalize", "Capitalize first letter after . ! ?", prefs.autoCapitalize) {
            prefs.autoCapitalize = it
        })
        prefCard.addView(makeSwitch("Double-Space Period", "Tap space twice for quick period", prefs.doubleSpacePeriod) {
            prefs.doubleSpacePeriod = it
        })
        prefCard.addView(makeSwitch("Key Popup Preview", "Show floating letter bubble on press", prefs.keyPopupEnabled) {
            prefs.keyPopupEnabled = it
        })
        prefCard.addView(makeSwitch("Keypress Vibration", "Haptic feedback on tap", prefs.vibrationEnabled) {
            prefs.vibrationEnabled = it
        })
        prefCard.addView(makeSlider("Vibration Strength", prefs.vibrationDurationMs, 5, 60, "ms") {
            prefs.vibrationDurationMs = it
        })
        prefCard.addView(makeSwitch("Keypress Sound", "Play click sound on tap", prefs.soundEnabled) {
            prefs.soundEnabled = it
        })
        prefCard.addView(makeSlider("Sound Volume", prefs.soundVolumePercent, 0, 100, "%") {
            prefs.soundVolumePercent = it
        })
        prefCard.addView(makeSlider("Keyboard Height", prefs.keyboardHeightPercent, 85, 130, "%") {
            prefs.keyboardHeightPercent = it
        })
        prefCard.addView(makeSlider("Key Font Size", prefs.keyFontSizeSp.toInt(), 15, 24, "sp") {
            prefs.keyFontSizeSp = it.toFloat()
        })

        root.addView(prefCard, marginBottom(16f))

        // Footer
        root.addView(TextView(this).apply {
            text = "Ops-Keyboard v1.0.0  •  Built on GitHub Actions"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 12f
            gravity = Gravity.CENTER
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Ops-Keyboard — ready to type!", Toast.LENGTH_SHORT).show()
            }
        })

        return scroll
    }

    private fun marginBottom(dpVal: Float): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(dpVal)
        }

    private fun makeButton(label: String, colorHex: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor(colorHex))
                cornerRadius = dp(12f).toFloat()
            }
            setOnClickListener { onClick() }
        }

    private fun makeNavCard(emoji: String, title: String, subtitle: String, onClick: () -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = cardBg()
            setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
            setOnClickListener { onClick() }

            addView(TextView(this@MainActivity).apply {
                text = emoji
                textSize = 24f
                setPadding(0, 0, dp(14f), 0)
            })
            val col = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(this@MainActivity).apply {
                    text = title
                    setTextColor(Color.WHITE)
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                })
                addView(TextView(this@MainActivity).apply {
                    text = subtitle
                    setTextColor(Color.parseColor("#94A3B8"))
                    textSize = 12f
                    setPadding(0, dp(2f), 0, 0)
                })
            }
            addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(TextView(this@MainActivity).apply {
                text = "›"
                setTextColor(Color.parseColor("#38BDF8"))
                textSize = 24f
            })
        }
    }

    private fun makeSwitch(title: String, sub: String, initial: Boolean, onChange: (Boolean) -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(9f), 0, dp(9f))
            val col = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(this@MainActivity).apply {
                    text = title
                    setTextColor(Color.WHITE)
                    textSize = 14f
                })
                addView(TextView(this@MainActivity).apply {
                    text = sub
                    setTextColor(Color.parseColor("#64748B"))
                    textSize = 11.5f
                })
            }
            addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            val sw = Switch(this@MainActivity).apply {
                isChecked = initial
                setOnCheckedChangeListener { _, checked -> onChange(checked) }
            }
            addView(sw)
        }
    }

    private fun makeSlider(
        title: String,
        initial: Int,
        min: Int,
        max: Int,
        unit: String,
        onChange: (Int) -> Unit
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8f), 0, dp(6f))
            val labelRow = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val valueTv = TextView(this@MainActivity).apply {
                text = "$initial $unit"
                setTextColor(Color.parseColor("#38BDF8"))
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
            }
            labelRow.addView(TextView(this@MainActivity).apply {
                text = title
                setTextColor(Color.WHITE)
                textSize = 13.5f
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            labelRow.addView(valueTv)
            addView(labelRow)

            val seek = SeekBar(this@MainActivity).apply {
                this.max = (max - min).coerceAtLeast(1)
                progress = (initial - min).coerceIn(0, this.max)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                        val v = min + p
                        valueTv.text = "$v $unit"
                        if (fromUser) onChange(v)
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }
            addView(seek)
        }
    }
}
