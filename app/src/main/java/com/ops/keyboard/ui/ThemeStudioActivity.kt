package com.ops.keyboard.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.ops.keyboard.data.KeyboardTheme
import com.ops.keyboard.data.OpsPrefs
import com.ops.keyboard.data.ThemePresets
import java.io.File
import java.io.FileOutputStream

class ThemeStudioActivity : AppCompatActivity() {

    private lateinit var prefs: OpsPrefs
    private lateinit var previewContainer: FrameLayout

    private var customBg = Color.parseColor("#0F172A")
    private var customKey = Color.parseColor("#1E293B")
    private var customSpecial = Color.parseColor("#162033")
    private var customText = Color.parseColor("#FFFFFF")
    private var customAccent = Color.parseColor("#38BDF8")
    private var customRadius = 10f
    private var customShowBorders = true
    private var customBgImagePath: String? = null
    private var customBgAlpha = 130

    private val palette = listOf(
        "#000000", "#0B1120", "#0F172A", "#1E293B", "#334155", "#FFFFFF", "#F1F5F9", "#E2E8F0",
        "#EF4444", "#F43F5E", "#EC4899", "#D946EF", "#A855F7", "#6366F1", "#3B82F6", "#0284C7",
        "#38BDF8", "#06B6D4", "#14B8A6", "#10B981", "#006A4E", "#22C55E", "#EAB308", "#F97316"
    ).map { Color.parseColor(it) }

    private val pickBgLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val saved = saveBgPhoto(uri)
            if (saved != null) {
                customBgImagePath = saved
                renderPreview(buildCustomThemeObject())
                Toast.makeText(this, "Background photo selected! Tap Save Custom Theme.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = OpsPrefs(this)
        val existing = prefs.loadCustomTheme()
        customBg = existing.backgroundColor
        customKey = existing.keyColor
        customSpecial = existing.specialKeyColor
        customText = existing.keyTextColor
        customAccent = existing.accentColor
        customRadius = existing.cornerRadiusDp
        customShowBorders = existing.showBorders
        customBgImagePath = existing.bgImagePath
        customBgAlpha = existing.bgOverlayAlpha

        setContentView(buildUi())
    }

    private fun dp(v: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics).toInt()

    private fun roundBg(color: Int, radius: Float = 14f, stroke: Int = Color.TRANSPARENT, strokeDp: Float = 0f): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeDp > 0f) setStroke(dp(strokeDp), stroke)
        }

    private fun buildCustomThemeObject(): KeyboardTheme = KeyboardTheme(
        id = "custom",
        name = "Custom Theme",
        isDark = Color.luminance(customBg) < 0.5,
        backgroundColor = customBg,
        toolbarColor = OpsPrefs.blendColor(customBg, Color.BLACK, 0.2f),
        keyColor = customKey,
        keyPressedColor = OpsPrefs.blendColor(customKey, customAccent, 0.35f),
        specialKeyColor = customSpecial,
        keyTextColor = customText,
        hintTextColor = OpsPrefs.adjustAlpha(customText, 0.65f),
        accentColor = customAccent,
        borderColor = customAccent,
        cornerRadiusDp = customRadius,
        showBorders = customShowBorders,
        bgImagePath = customBgImagePath,
        bgOverlayAlpha = customBgAlpha
    )

    private fun buildUi(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B1120"))
        }

        // Top Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(dp(12f), dp(14f), dp(16f), dp(14f))
        }
        topBar.addView(TextView(this).apply {
            text = "←"
            setTextColor(Color.WHITE)
            textSize = 22f
            setPadding(dp(6f), 0, dp(14f), 0)
            setOnClickListener { finish() }
        })
        topBar.addView(TextView(this).apply {
            text = "Theme Studio"
            setTextColor(Color.WHITE)
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
        })
        outer.addView(topBar)

        // Live Keyboard Preview
        previewContainer = FrameLayout(this).apply {
            setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
            setBackgroundColor(Color.parseColor("#070B14"))
        }
        outer.addView(previewContainer)
        renderPreview(ThemePresets.resolve(this, prefs))

        // Scrollable controls
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(12f), dp(16f), dp(28f))
        }
        scroll.addView(body)
        outer.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        // System / Dark / Light mode row
        body.addView(sectionTitle("Theme Mode"))
        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(12f))
        }
        listOf("system" to "System", "dark" to "Dark", "light" to "Light").forEach { (id, label) ->
            val btn = Button(this).apply {
                text = label
                isAllCaps = false
                setTextColor(Color.WHITE)
                background = roundBg(
                    if (prefs.themeMode == id) Color.parseColor("#0284C7") else Color.parseColor("#1E293B"),
                    12f
                )
                setOnClickListener {
                    prefs.themeMode = id
                    renderPreview(ThemePresets.resolve(this@ThemeStudioActivity, prefs))
                    Toast.makeText(this@ThemeStudioActivity, "$label theme applied", Toast.LENGTH_SHORT).show()
                }
            }
            modeRow.addView(btn, LinearLayout.LayoutParams(0, dp(40f), 1f).apply {
                marginEnd = dp(6f)
            })
        }
        body.addView(modeRow)

        // Preset themes grid
        body.addView(sectionTitle("Preset Themes"))
        val presetGrid = GridLayout(this).apply { columnCount = 2 }
        val cellW = (resources.displayMetrics.widthPixels - dp(48f)) / 2
        for (preset in ThemePresets.ALL_PRESETS) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundBg(preset.backgroundColor, 12f, preset.accentColor, 1.5f)
                setPadding(dp(12f), dp(12f), dp(12f), dp(12f))
                setOnClickListener {
                    prefs.themeMode = preset.id
                    // Also load into custom editor as a starting point
                    customBg = preset.backgroundColor
                    customKey = preset.keyColor
                    customSpecial = preset.specialKeyColor
                    customText = preset.keyTextColor
                    customAccent = preset.accentColor
                    customRadius = preset.cornerRadiusDp
                    customShowBorders = preset.showBorders
                    renderPreview(preset)
                    Toast.makeText(this@ThemeStudioActivity, "${preset.name} applied!", Toast.LENGTH_SHORT).show()
                }
            }
            val dot = View(this).apply { background = roundBg(preset.accentColor, 10f) }
            card.addView(dot, LinearLayout.LayoutParams(dp(18f), dp(18f)))
            card.addView(TextView(this).apply {
                text = preset.name
                setTextColor(preset.keyTextColor)
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(10f), 0, 0, 0)
            })
            val lp = GridLayout.LayoutParams().apply {
                width = cellW
                setMargins(dp(4f), dp(4f), dp(4f), dp(4f))
            }
            presetGrid.addView(card, lp)
        }
        body.addView(presetGrid)

        // Custom Theme Builder
        body.addView(sectionTitle("Custom Theme Editor"))
        val editorCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(Color.parseColor("#131C31"), 16f, Color.parseColor("#24324D"), 1f)
            setPadding(dp(14f), dp(14f), dp(14f), dp(14f))
        }

        editorCard.addView(colorPickerRow("Background Color", customBg) {
            customBg = it
            renderPreview(buildCustomThemeObject())
        })
        editorCard.addView(colorPickerRow("Key Color", customKey) {
            customKey = it
            renderPreview(buildCustomThemeObject())
        })
        editorCard.addView(colorPickerRow("Special Key Color", customSpecial) {
            customSpecial = it
            renderPreview(buildCustomThemeObject())
        })
        editorCard.addView(colorPickerRow("Text Color", customText) {
            customText = it
            renderPreview(buildCustomThemeObject())
        })
        editorCard.addView(colorPickerRow("Accent / Enter Color", customAccent) {
            customAccent = it
            renderPreview(buildCustomThemeObject())
        })

        // Corner radius slider
        editorCard.addView(TextView(this).apply {
            text = "Key Corner Radius (${customRadius.toInt()} dp)"
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(0, dp(10f), 0, dp(2f))
        })
        val radiusLabel = editorCard.getChildAt(editorCard.childCount - 1) as TextView
        editorCard.addView(SeekBar(this).apply {
            max = 20
            progress = customRadius.toInt().coerceIn(0, 20)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    customRadius = p.toFloat()
                    radiusLabel.text = "Key Corner Radius ($p dp)"
                    renderPreview(buildCustomThemeObject())
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        // Show key borders toggle
        val borderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8f), 0, dp(8f))
            addView(TextView(this@ThemeStudioActivity).apply {
                text = "Show Key Borders"
                setTextColor(Color.WHITE)
                textSize = 13.5f
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(Switch(this@ThemeStudioActivity).apply {
                isChecked = customShowBorders
                setOnCheckedChangeListener { _, checked ->
                    customShowBorders = checked
                    renderPreview(buildCustomThemeObject())
                }
            })
        }
        editorCard.addView(borderRow)

        // Photo Background controls
        val photoRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val pickPhotoBtn = Button(this).apply {
            text = "📷 Pick Photo BG"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundBg(Color.parseColor("#1E293B"), 12f)
            setOnClickListener { pickBgLauncher.launch("image/*") }
        }
        val clearPhotoBtn = Button(this).apply {
            text = "Remove Photo"
            isAllCaps = false
            setTextColor(Color.parseColor("#FCA5A5"))
            background = roundBg(Color.parseColor("#3B1219"), 12f)
            setOnClickListener {
                customBgImagePath = null
                renderPreview(buildCustomThemeObject())
            }
        }
        photoRow.addView(pickPhotoBtn, LinearLayout.LayoutParams(0, dp(42f), 1.4f).apply { marginEnd = dp(8f) })
        photoRow.addView(clearPhotoBtn, LinearLayout.LayoutParams(0, dp(42f), 1f))
        editorCard.addView(photoRow)

        editorCard.addView(TextView(this).apply {
            text = "Photo Dim Overlay"
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(0, dp(10f), 0, dp(2f))
        })
        editorCard.addView(SeekBar(this).apply {
            max = 220
            progress = customBgAlpha.coerceIn(0, 220)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    customBgAlpha = p
                    renderPreview(buildCustomThemeObject())
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        // Save button
        val saveBtn = Button(this).apply {
            text = "✓ Save & Apply Custom Theme"
            isAllCaps = false
            setTextColor(Color.WHITE)
            textSize = 14.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundBg(Color.parseColor("#0284C7"), 14f)
            setOnClickListener {
                prefs.saveCustomTheme(
                    bgColor = customBg,
                    keyColor = customKey,
                    specialKeyColor = customSpecial,
                    textColor = customText,
                    accentColor = customAccent,
                    cornerRadiusDp = customRadius,
                    showBorders = customShowBorders,
                    bgImagePath = customBgImagePath,
                    bgOverlayAlpha = customBgAlpha
                )
                Toast.makeText(this@ThemeStudioActivity, "Custom Theme saved & active!", Toast.LENGTH_SHORT).show()
            }
        }
        editorCard.addView(saveBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48f)).apply {
            topMargin = dp(14f)
        })

        body.addView(editorCard)
        return outer
    }

    private fun sectionTitle(text: String): TextView = TextView(this).apply {
        this.text = text
        setTextColor(Color.parseColor("#94A3B8"))
        textSize = 12.5f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(2f), dp(14f), 0, dp(8f))
    }

    private fun colorPickerRow(label: String, initial: Int, onPick: (Int) -> Unit): LinearLayout {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(6f), 0, dp(6f))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val dot = View(this).apply {
            background = roundBg(initial, 10f, Color.WHITE, 1f)
        }
        header.addView(TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 13f
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(dot, LinearLayout.LayoutParams(dp(20f), dp(20f)))
        wrap.addView(header)

        val hs = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(6f), 0, 0)
        }
        for (c in palette) {
            val swatch = View(this).apply {
                background = roundBg(c, 12f, Color.argb(90, 255, 255, 255), 1f)
                setOnClickListener {
                    dot.background = roundBg(c, 10f, Color.WHITE, 1f)
                    onPick(c)
                }
            }
            row.addView(swatch, LinearLayout.LayoutParams(dp(28f), dp(28f)).apply { marginEnd = dp(8f) })
        }
        hs.addView(row)
        wrap.addView(hs)
        return wrap
    }

    private fun renderPreview(theme: KeyboardTheme) {
        previewContainer.removeAllViews()
        val box = FrameLayout(this).apply {
            background = roundBg(theme.backgroundColor, 14f, theme.borderColor, 1f)
            clipToOutline = true
        }
        val path = theme.bgImagePath
        if (path != null && File(path).exists()) {
            val bmp = BitmapFactory.decodeFile(path)
            if (bmp != null) {
                box.addView(ImageView(this).apply {
                    setImageBitmap(bmp)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(154f)))
                box.addView(View(this).apply {
                    setBackgroundColor(Color.argb(theme.bgOverlayAlpha, 0, 0, 0))
                }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(154f)))
            }
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6f), dp(8f), dp(6f), dp(8f))
        }
        val rows = listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
            listOf("?123", "🌐", "Ops-Keyboard", ".", "↵")
        )
        rows.forEachIndexed { rIdx, keys ->
            val r = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(33f))
            }
            keys.forEach { k ->
                val isAccent = k == "↵"
                val isSpecial = k in listOf("⇧", "⌫", "?123", "🌐", ".")
                val w = when (k) {
                    "Ops-Keyboard" -> 3.6f
                    "⇧", "⌫", "?123", "↵" -> 1.4f
                    else -> 1f
                }
                val bgCol = when {
                    isAccent -> theme.accentColor
                    isSpecial -> theme.specialKeyColor
                    else -> theme.keyColor
                }
                val tv = TextView(this).apply {
                    text = k
                    setTextColor(if (isAccent && Color.luminance(theme.accentColor) > 0.5) Color.BLACK else theme.keyTextColor)
                    textSize = if (k == "Ops-Keyboard") 10.5f else 12.5f
                    gravity = Gravity.CENTER
                    background = roundBg(
                        if (theme.bgImagePath != null) OpsPrefs.adjustAlpha(bgCol, 0.8f) else bgCol,
                        theme.cornerRadiusDp,
                        if (theme.showBorders) theme.borderColor else Color.TRANSPARENT,
                        if (theme.showBorders) 1f else 0f
                    )
                }
                r.addView(tv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, w).apply {
                    setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
                })
            }
            if (rIdx == 1) r.setPadding(dp(12f), 0, dp(12f), 0)
            col.addView(r)
        }
        box.addView(col)
        previewContainer.addView(box, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun saveBgPhoto(uri: Uri): String? {
        return try {
            val dir = File(filesDir, "theme_bg").apply { mkdirs() }
            val input = contentResolver.openInputStream(uri) ?: return null
            val bmp = input.use { BitmapFactory.decodeStream(it) } ?: return null
            val out = File(dir, "custom_bg_${System.currentTimeMillis()}.jpg")
            FileOutputStream(out).use { fos ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            bmp.recycle()
            out.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
