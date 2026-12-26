package com.ops.keyboard.service

import android.annotation.SuppressLint
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import com.ops.keyboard.MainActivity
import com.ops.keyboard.R
import com.ops.keyboard.data.ClipboardStore
import com.ops.keyboard.data.KeyboardTheme
import com.ops.keyboard.data.OpsPrefs
import com.ops.keyboard.data.StickerRepository
import com.ops.keyboard.data.StickerSpec
import com.ops.keyboard.data.ThemePresets
import com.ops.keyboard.engine.BanglaPhoneticEngine
import com.ops.keyboard.engine.HangulComposer
import com.ops.keyboard.engine.LanguageRegistry
import com.ops.keyboard.engine.LanguageSpec
import com.ops.keyboard.engine.SuggestionEngine
import com.ops.keyboard.ui.LanguagePickerActivity
import com.ops.keyboard.ui.StickerPickerActivity
import com.ops.keyboard.ui.ThemeStudioActivity
import java.io.File
import kotlin.math.abs

class OpsKeyboardService : InputMethodService() {

    private enum class PanelMode {
        KEYBOARD, EMOJI, STICKERS, CLIPBOARD, THEMES, LANGUAGES
    }

    private enum class KeyboardLayer {
        ALPHA, SYMBOLS_1, SYMBOLS_2
    }

    private lateinit var prefs: OpsPrefs
    private lateinit var clipboardStore: ClipboardStore
    private lateinit var suggestionEngine: SuggestionEngine
    private lateinit var clipboardManager: ClipboardManager
    private lateinit var audioManager: AudioManager

    private var rootFrame: FrameLayout? = null
    private var panelMode: PanelMode = PanelMode.KEYBOARD
    private var layer: KeyboardLayer = KeyboardLayer.ALPHA
    private var isShifted: Boolean = false
    private var isCapsLock: Boolean = false
    private var lastShiftClickMs: Long = 0L
    private var lastSpaceClickMs: Long = 0L

    private var currentWord = StringBuilder()
    private var suggestionBar: LinearLayout? = null
    private var toolbarView: LinearLayout? = null
    private var previewPopup: PopupWindow? = null
    private var accentPopup: PopupWindow? = null

    private val handler = Handler(Looper.getMainLooper())
    private var repeatDeleteRunnable: Runnable? = null

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (::prefs.isInitialized && prefs.clipboardHistoryEnabled) {
            captureClipboard()
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = OpsPrefs(this)
        clipboardStore = ClipboardStore(this)
        suggestionEngine = SuggestionEngine(this)
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        try {
            clipboardManager.addPrimaryClipChangedListener(clipListener)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRepeatDelete()
        dismissPopups()
        try {
            clipboardManager.removePrimaryClipChangedListener(clipListener)
        } catch (_: Exception) {
        }
    }

    override fun onCreateInputView(): View {
        val frame = FrameLayout(this)
        rootFrame = frame
        renderCurrentPanel()
        return frame
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        currentWord.clear()
        layer = KeyboardLayer.ALPHA
        panelMode = PanelMode.KEYBOARD
        updateAutoCapState(info)
        renderCurrentPanel()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        dismissPopups()
        stopRepeatDelete()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    private fun currentLanguage(): LanguageSpec = LanguageRegistry.byId(prefs.activeLanguageId)

    private fun currentTheme(): KeyboardTheme = ThemePresets.resolve(this, prefs)

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

    private fun estimatedKeyboardHeightPx(): Int {
        val scale = prefs.keyboardHeightPercent / 100f
        val rowHeightDp = 46f * scale
        val numRow = if (prefs.showNumberRow) 36f * scale else 0f
        val toolbarDp = 42f
        val rows = rowHeightDp * 4f + 28f
        return dp(toolbarDp + numRow + rows)
    }

    private fun renderCurrentPanel() {
        val container = rootFrame ?: return
        dismissPopups()
        container.removeAllViews()

        val theme = currentTheme()
        val lang = currentLanguage()

        val panelView: View = when (panelMode) {
            PanelMode.KEYBOARD -> buildKeyboardView(theme, lang)
            PanelMode.EMOJI -> OpsPanels.buildEmojiPanel(
                context = this,
                theme = theme,
                prefs = prefs,
                panelHeightPx = estimatedKeyboardHeightPx(),
                onEmojiClick = { emoji ->
                    performFeedback(isSpecial = false)
                    flushComposingWord()
                    currentInputConnection?.commitText(emoji, 1)
                },
                onBackspace = {
                    performFeedback(isSpecial = true)
                    handleBackspace()
                },
                onBack = {
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                }
            )
            PanelMode.STICKERS -> OpsPanels.buildStickersPanel(
                context = this,
                theme = theme,
                panelHeightPx = estimatedKeyboardHeightPx(),
                onStickerClick = { spec -> sendSticker(spec) },
                onKaomojiClick = { kaomoji ->
                    performFeedback(isSpecial = false)
                    flushComposingWord()
                    currentInputConnection?.commitText(kaomoji, 1)
                },
                onOpenCustomPicker = { launchActivity(StickerPickerActivity::class.java) },
                onBack = {
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                }
            )
            PanelMode.CLIPBOARD -> OpsPanels.buildClipboardPanel(
                context = this,
                theme = theme,
                store = clipboardStore,
                panelHeightPx = estimatedKeyboardHeightPx(),
                onPaste = { text ->
                    performFeedback(isSpecial = false)
                    flushComposingWord()
                    currentInputConnection?.commitText(text, 1)
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                },
                onCaptureNow = { captureClipboard() },
                onBack = {
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                }
            )
            PanelMode.THEMES -> OpsPanels.buildThemesPanel(
                context = this,
                theme = theme,
                prefs = prefs,
                panelHeightPx = estimatedKeyboardHeightPx(),
                onSelectTheme = { id ->
                    performFeedback(isSpecial = false)
                    prefs.themeMode = id
                    renderCurrentPanel()
                },
                onOpenThemeStudio = { launchActivity(ThemeStudioActivity::class.java) },
                onBack = {
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                }
            )
            PanelMode.LANGUAGES -> OpsPanels.buildLanguagesPanel(
                context = this,
                theme = theme,
                prefs = prefs,
                panelHeightPx = estimatedKeyboardHeightPx(),
                onSelectLanguage = { selected ->
                    performFeedback(isSpecial = false)
                    flushComposingWord()
                    prefs.activeLanguageId = selected.id
                    val enabled = prefs.enabledLanguages.toMutableSet()
                    enabled.add(selected.id)
                    prefs.enabledLanguages = enabled
                    layer = KeyboardLayer.ALPHA
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                },
                onOpenLanguageSettings = { launchActivity(LanguagePickerActivity::class.java) },
                onBack = {
                    panelMode = PanelMode.KEYBOARD
                    renderCurrentPanel()
                }
            )
        }

        container.addView(panelView)
    }

    private fun buildKeyboardView(theme: KeyboardTheme, lang: LanguageSpec): View {
        val wrapper = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(theme.backgroundColor)
        }

        // Custom background image support
        val bgPath = theme.bgImagePath
        if (bgPath != null) {
            val file = File(bgPath)
            if (file.exists()) {
                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                if (bmp != null) {
                    val img = ImageView(this).apply {
                        setImageBitmap(bmp)
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                    wrapper.addView(img, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                    val dim = View(this).apply {
                        setBackgroundColor(Color.argb(theme.bgOverlayAlpha, 0, 0, 0))
                    }
                    wrapper.addView(dim, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                }
            }
        }

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2f), dp(2f), dp(2f), dp(6f))
        }

        // Top strip (toolbar + suggestions)
        val topStrip = FrameLayout(this).apply {
            setBackgroundColor(
                if (theme.bgImagePath != null) OpsPrefs.adjustAlpha(theme.toolbarColor, 0.72f)
                else theme.toolbarColor
            )
        }
        val tb = buildToolbar(theme, lang)
        val sb = buildSuggestionBar(theme)
        toolbarView = tb
        suggestionBar = sb
        topStrip.addView(tb)
        topStrip.addView(sb)
        col.addView(topStrip, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42f)))

        updateSuggestionStrip()

        val scale = prefs.keyboardHeightPercent / 100f
        val rowHeight = dp(47f * scale)
        val numHeight = dp(36f * scale)

        // Optional Number Row
        if (prefs.showNumberRow && layer == KeyboardLayer.ALPHA) {
            val digits = if (prefs.localizedDigits) lang.digits else LanguageRegistry.byId("en").digits
            col.addView(buildCharRow(digits, theme, lang, numHeight, isNumberRow = true))
        }

        val activeRows = when (layer) {
            KeyboardLayer.ALPHA -> if (isShifted || isCapsLock) lang.rowsShifted else lang.rowsNormal
            KeyboardLayer.SYMBOLS_1 -> LanguageRegistry.symbolsPage1(lang.currencySymbol)
            KeyboardLayer.SYMBOLS_2 -> LanguageRegistry.SYMBOLS_PAGE_2
        }

        // Row 1 & Row 2
        if (activeRows.isNotEmpty()) {
            col.addView(buildCharRow(activeRows[0], theme, lang, rowHeight, isNumberRow = false))
        }
        if (activeRows.size > 1) {
            val row2 = buildCharRow(activeRows[1], theme, lang, rowHeight, isNumberRow = false)
            if (activeRows[1].size == 9) {
                row2.setPadding(dp(16f), 0, dp(16f), 0)
            }
            col.addView(row2)
        }

        // Row 3 with Shift / Symbols Toggle + Backspace
        if (activeRows.size > 2) {
            val row3 = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rowHeight)
                setPadding(dp(2f), dp(2f), dp(2f), dp(2f))
            }

            if (layer == KeyboardLayer.ALPHA) {
                val shiftView = makeIconKey(
                    iconRes = if (isCapsLock) R.drawable.ic_shift_caps else R.drawable.ic_shift,
                    theme = theme,
                    isAccent = isShifted || isCapsLock,
                    weight = 1.45f
                ) {
                    performFeedback(isSpecial = true)
                    handleShiftClick()
                }
                row3.addView(shiftView)
            } else {
                val toggleLabel = if (layer == KeyboardLayer.SYMBOLS_1) "=\\<" else "?123"
                val toggleView = makeTextSpecialKey(toggleLabel, theme, weight = 1.45f) {
                    performFeedback(isSpecial = true)
                    layer = if (layer == KeyboardLayer.SYMBOLS_1) KeyboardLayer.SYMBOLS_2 else KeyboardLayer.SYMBOLS_1
                    renderCurrentPanel()
                }
                row3.addView(toggleView)
            }

            for (ch in activeRows[2]) {
                row3.addView(makeCharKey(ch, theme, lang, weight = 1f, isNumberRow = false))
            }

            val bsView = makeBackspaceKey(theme, weight = 1.45f)
            row3.addView(bsView)
            col.addView(row3)
        }

        // Bottom Action Row
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rowHeight)
            setPadding(dp(2f), dp(2f), dp(2f), dp(2f))
        }

        val modeLabel = if (layer == KeyboardLayer.ALPHA) "?123" else "ABC"
        bottomRow.addView(makeTextSpecialKey(modeLabel, theme, weight = 1.4f) {
            performFeedback(isSpecial = true)
            flushComposingWord()
            layer = if (layer == KeyboardLayer.ALPHA) KeyboardLayer.SYMBOLS_1 else KeyboardLayer.ALPHA
            renderCurrentPanel()
        })

        // Comma key
        bottomRow.addView(makeCharKey(lang.commaChar, theme, lang, weight = 0.9f, isNumberRow = false, isSpecialTint = true))

        // Globe / Language Switcher key
        val globeView = makeIconKey(
            iconRes = R.drawable.ic_globe,
            theme = theme,
            isAccent = false,
            weight = 0.95f
        ) {
            performFeedback(isSpecial = true)
            cycleLanguage()
        }
        globeView.setOnLongClickListener {
            performFeedback(isSpecial = true)
            panelMode = PanelMode.LANGUAGES
            renderCurrentPanel()
            true
        }
        bottomRow.addView(globeView)

        // Spacebar with drag-cursor support
        bottomRow.addView(makeSpacebarKey(theme, lang, weight = 3.8f))

        // Period key
        bottomRow.addView(makeCharKey(lang.periodChar, theme, lang, weight = 0.9f, isNumberRow = false, isSpecialTint = true))

        // Enter key (IME action aware)
        bottomRow.addView(makeEnterKey(theme, weight = 1.55f))

        col.addView(bottomRow)
        wrapper.addView(col)
        return wrapper
    }

    private fun buildToolbar(theme: KeyboardTheme, lang: LanguageSpec): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(dp(4f), 0, dp(4f), 0)
        }

        fun iconBtn(resId: Int, tint: Int = theme.hintTextColor, onClick: () -> Unit): ImageButton =
            ImageButton(this).apply {
                setImageResource(resId)
                imageTintList = ColorStateList.valueOf(tint)
                background = null
                setPadding(dp(6f), dp(6f), dp(6f), dp(6f))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                setOnClickListener {
                    performFeedback(isSpecial = true)
                    onClick()
                }
            }

        bar.addView(iconBtn(R.drawable.ic_emoji, theme.hintTextColor) {
            panelMode = PanelMode.EMOJI
            renderCurrentPanel()
        })
        bar.addView(iconBtn(R.drawable.ic_sticker, theme.hintTextColor) {
            panelMode = PanelMode.STICKERS
            renderCurrentPanel()
        })
        bar.addView(iconBtn(R.drawable.ic_clipboard, theme.hintTextColor) {
            panelMode = PanelMode.CLIPBOARD
            renderCurrentPanel()
        })
        bar.addView(iconBtn(R.drawable.ic_palette, theme.accentColor) {
            panelMode = PanelMode.THEMES
            renderCurrentPanel()
        })

        // Active Language Pill
        val langPill = TextView(this).apply {
            text = lang.shortName
            setTextColor(theme.keyTextColor)
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(OpsPrefs.adjustAlpha(theme.accentColor, 0.2f))
                cornerRadius = dp(12f).toFloat()
            }
            setPadding(dp(8f), dp(4f), dp(8f), dp(4f))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(26f)).apply {
                marginStart = dp(2f)
                marginEnd = dp(2f)
            }
            setOnClickListener {
                performFeedback(isSpecial = true)
                panelMode = PanelMode.LANGUAGES
                renderCurrentPanel()
            }
        }
        bar.addView(langPill)

        bar.addView(iconBtn(R.drawable.ic_mic, theme.hintTextColor) {
            switchToVoiceInput()
        })
        bar.addView(iconBtn(R.drawable.ic_settings, theme.hintTextColor) {
            launchActivity(MainActivity::class.java)
        })
        return bar
    }

    private fun buildSuggestionBar(theme: KeyboardTheme): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(dp(4f), dp(3f), dp(4f), dp(3f))
            tag = theme
        }
    }

    private fun updateSuggestionStrip() {
        val sb = suggestionBar ?: return
        val tb = toolbarView ?: return
        val word = currentWord.toString()
        val theme = currentTheme()
        val lang = currentLanguage()

        if (!prefs.suggestionsEnabled || word.isEmpty()) {
            sb.visibility = View.GONE
            tb.visibility = View.VISIBLE
            return
        }

        val suggestions = suggestionEngine.suggest(word, lang.id)
        if (suggestions.isEmpty()) {
            sb.visibility = View.GONE
            tb.visibility = View.VISIBLE
            return
        }

        tb.visibility = View.GONE
        sb.visibility = View.VISIBLE
        sb.removeAllViews()

        suggestions.forEachIndexed { idx, candidate ->
            val tv = TextView(this).apply {
                text = candidate
                setTextColor(if (idx == 0) theme.accentColor else theme.keyTextColor)
                textSize = 14f
                typeface = if (idx == 0) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(dp(6f), dp(4f), dp(6f), dp(4f))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                setOnClickListener {
                    performFeedback(isSpecial = false)
                    applySuggestion(candidate)
                }
            }
            sb.addView(tv)
            if (idx < suggestions.lastIndex) {
                val divider = View(this).apply {
                    setBackgroundColor(OpsPrefs.adjustAlpha(theme.hintTextColor, 0.28f))
                    layoutParams = LinearLayout.LayoutParams(dp(1f), dp(20f))
                }
                sb.addView(divider)
            }
        }
    }

    private fun buildCharRow(
        chars: List<String>,
        theme: KeyboardTheme,
        lang: LanguageSpec,
        heightPx: Int,
        isNumberRow: Boolean
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightPx)
            setPadding(dp(2f), dp(1.5f), dp(2f), dp(1.5f))
        }
        for (ch in chars) {
            row.addView(makeCharKey(ch, theme, lang, weight = 1f, isNumberRow = isNumberRow))
        }
        return row
    }

    private fun makeKeyDrawable(baseColor: Int, pressedColor: Int, theme: KeyboardTheme): StateListDrawable {
        val radius = dp(theme.cornerRadiusDp).toFloat()
        val strokePx = if (theme.showBorders) dp(1f) else 0
        val effectiveBase = if (theme.bgImagePath != null) OpsPrefs.adjustAlpha(baseColor, 0.78f) else baseColor
        val normal = GradientDrawable().apply {
            setColor(effectiveBase)
            cornerRadius = radius
            if (strokePx > 0) setStroke(strokePx, theme.borderColor)
        }
        val pressed = GradientDrawable().apply {
            setColor(pressedColor)
            cornerRadius = radius
            if (strokePx > 0) setStroke(strokePx, theme.accentColor)
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeCharKey(
        label: String,
        theme: KeyboardTheme,
        lang: LanguageSpec,
        weight: Float,
        isNumberRow: Boolean,
        isSpecialTint: Boolean = false
    ): View {
        val popups = lang.extraPopups[label] ?: LanguageRegistry.COMMON_POPUPS[label.lowercase()] ?: emptyList()

        val keyView = TextView(this).apply {
            text = label
            setTextColor(theme.keyTextColor)
            textSize = if (isNumberRow) (prefs.keyFontSizeSp - 3f).coerceAtLeast(13f)
            else prefs.keyFontSizeSp
            gravity = Gravity.CENTER
            includeFontPadding = false
            background = makeKeyDrawable(
                if (isSpecialTint) theme.specialKeyColor else theme.keyColor,
                theme.keyPressedColor,
                theme
            )
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
            }
        }

        val longPressRunnable = Runnable {
            if (popups.isNotEmpty()) {
                dismissKeyPreview()
                performFeedback(isSpecial = true)
                showAccentPopup(keyView, popups, theme)
            }
        }

        keyView.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    if (!isNumberRow && prefs.keyPopupEnabled) {
                        showKeyPreview(v, label, theme)
                    }
                    if (popups.isNotEmpty()) {
                        handler.postDelayed(longPressRunnable, 380L)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.isPressed = false
                    handler.removeCallbacks(longPressRunnable)
                    dismissKeyPreview()
                    if (accentPopup?.isShowing != true) {
                        performFeedback(isSpecial = false)
                        commitCharacter(label, lang)
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    handler.removeCallbacks(longPressRunnable)
                    dismissKeyPreview()
                    true
                }
                else -> false
            }
        }

        return keyView
    }

    private fun makeIconKey(
        iconRes: Int,
        theme: KeyboardTheme,
        isAccent: Boolean,
        weight: Float,
        onClick: () -> Unit
    ): ImageButton {
        val bgBase = if (isAccent) theme.accentColor else theme.specialKeyColor
        val iconTint = if (isAccent && Color.luminance(theme.accentColor) > 0.5) Color.BLACK
        else if (isAccent) Color.WHITE
        else theme.keyTextColor

        return ImageButton(this).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(iconTint)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            background = makeKeyDrawable(bgBase, theme.keyPressedColor, theme)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun makeTextSpecialKey(
        label: String,
        theme: KeyboardTheme,
        weight: Float,
        onClick: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(theme.keyTextColor)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = makeKeyDrawable(theme.specialKeyColor, theme.keyPressedColor, theme)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
            }
            setOnClickListener { onClick() }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeBackspaceKey(theme: KeyboardTheme, weight: Float): ImageButton {
        val btn = ImageButton(this).apply {
            setImageResource(R.drawable.ic_backspace)
            imageTintList = ColorStateList.valueOf(theme.keyTextColor)
            background = makeKeyDrawable(theme.specialKeyColor, theme.keyPressedColor, theme)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
            }
        }
        btn.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    performFeedback(isSpecial = true)
                    handleBackspace()
                    startRepeatDelete()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    stopRepeatDelete()
                    true
                }
                else -> false
            }
        }
        return btn
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeSpacebarKey(theme: KeyboardTheme, lang: LanguageSpec, weight: Float): TextView {
        val tv = TextView(this).apply {
            text = lang.nativeName
            setTextColor(theme.hintTextColor)
            textSize = 12f
            gravity = Gravity.CENTER
            background = makeKeyDrawable(theme.keyColor, theme.keyPressedColor, theme)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
            }
        }

        var downX = 0f
        var movedCursor = false
        val stepPx = dp(14f).toFloat()

        tv.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    downX = event.rawX
                    movedCursor = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    if (abs(dx) >= stepPx) {
                        movedCursor = true
                        val steps = (dx / stepPx).toInt()
                        val keyCode = if (steps > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
                        repeat(abs(steps)) {
                            sendDownUpKeyEvents(keyCode)
                        }
                        downX += steps * stepPx
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.isPressed = false
                    if (!movedCursor) {
                        performFeedback(isSpecial = true)
                        handleSpace()
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    true
                }
                else -> false
            }
        }
        return tv
    }

    private fun makeEnterKey(theme: KeyboardTheme, weight: Float): ImageButton {
        val accentTint = if (Color.luminance(theme.accentColor) > 0.5) Color.BLACK else Color.WHITE
        return ImageButton(this).apply {
            setImageResource(R.drawable.ic_enter)
            imageTintList = ColorStateList.valueOf(accentTint)
            background = makeKeyDrawable(theme.accentColor, OpsPrefs.blendColor(theme.accentColor, Color.BLACK, 0.25f), theme)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
            }
            setOnClickListener {
                performFeedback(isSpecial = true)
                handleEnter()
            }
        }
    }

    // ------------------- INPUT HANDLING -------------------
    private fun commitCharacter(rawText: String, lang: LanguageSpec) {
        val ic: InputConnection = currentInputConnection ?: return

        if (lang.isPhoneticBangla && rawText.length == 1 && rawText[0].isLetter()) {
            currentWord.append(rawText)
            val preview = BanglaPhoneticEngine.transliterate(currentWord.toString())
            ic.setComposingText(preview, 1)
            updateSuggestionStrip()
            if (isShifted && !isCapsLock) {
                isShifted = false
                renderCurrentPanel()
            }
            return
        }

        if (lang.isHangul && rawText.length == 1 && HangulComposer.isJamo(rawText[0])) {
            val prev = ic.getTextBeforeCursor(1, 0)?.firstOrNull()
            val merged = HangulComposer.combine(prev, rawText[0])
            if (merged != null) {
                ic.deleteSurroundingText(merged.first, 0)
                ic.commitText(merged.second, 1)
            } else {
                ic.commitText(rawText, 1)
            }
            return
        }

        val isWordChar = rawText.all { it.isLetterOrDigit() || it == '\'' }
        if (isWordChar && layer == KeyboardLayer.ALPHA && !lang.isPhoneticBangla) {
            currentWord.append(rawText)
            ic.commitText(rawText, 1)
            updateSuggestionStrip()
        } else {
            flushComposingWord()
            ic.commitText(rawText, 1)
            if (rawText in listOf(".", "!", "?", "।")) {
                updateAutoCapState(currentInputEditorInfo)
            }
        }

        if (isShifted && !isCapsLock && layer == KeyboardLayer.ALPHA) {
            isShifted = false
            renderCurrentPanel()
        }
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return
        val now = System.currentTimeMillis()
        val lang = currentLanguage()

        if (currentWord.isNotEmpty()) {
            if (lang.isPhoneticBangla) {
                val bangla = BanglaPhoneticEngine.transliterate(currentWord.toString())
                ic.commitText(bangla, 1)
                suggestionEngine.learnWord(bangla)
            } else {
                suggestionEngine.learnWord(currentWord.toString())
            }
            currentWord.clear()
            updateSuggestionStrip()
            ic.commitText(" ", 1)
            lastSpaceClickMs = now
            return
        }

        // Double-space period shortcut
        if (prefs.doubleSpacePeriod && (now - lastSpaceClickMs) < 350L) {
            val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            if (before.endsWith(" ") && !before.endsWith(". ") && !before.endsWith("। ")) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText("${lang.periodChar} ", 1)
                lastSpaceClickMs = 0L
                updateAutoCapState(currentInputEditorInfo)
                return
            }
        }

        ic.commitText(" ", 1)
        lastSpaceClickMs = now
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val lang = currentLanguage()

        if (lang.isPhoneticBangla && currentWord.isNotEmpty()) {
            currentWord.deleteCharAt(currentWord.lastIndex)
            if (currentWord.isEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.setComposingText(BanglaPhoneticEngine.transliterate(currentWord.toString()), 1)
            }
            updateSuggestionStrip()
            return
        }

        if (currentWord.isNotEmpty()) {
            currentWord.deleteCharAt(currentWord.lastIndex)
            updateSuggestionStrip()
        }

        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        flushComposingWord()
        val info = currentInputEditorInfo
        val actionId = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (actionId != EditorInfo.IME_ACTION_NONE &&
            actionId != EditorInfo.IME_ACTION_UNSPECIFIED &&
            (info?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION == 0
        ) {
            ic.performEditorAction(actionId)
        } else {
            ic.commitText("\n", 1)
        }
        updateAutoCapState(info)
    }

    private fun handleShiftClick() {
        val now = System.currentTimeMillis()
        if (now - lastShiftClickMs < 350L && isShifted) {
            isCapsLock = !isCapsLock
            isShifted = isCapsLock
        } else if (isCapsLock) {
            isCapsLock = false
            isShifted = false
        } else {
            isShifted = !isShifted
        }
        lastShiftClickMs = now
        renderCurrentPanel()
    }

    private fun applySuggestion(candidate: String) {
        val ic = currentInputConnection ?: return
        val lang = currentLanguage()
        if (lang.isPhoneticBangla) {
            ic.commitText("$candidate ", 1)
        } else {
            ic.deleteSurroundingText(currentWord.length, 0)
            ic.commitText("$candidate ", 1)
        }
        suggestionEngine.learnWord(candidate)
        currentWord.clear()
        updateSuggestionStrip()
    }

    private fun flushComposingWord() {
        if (currentWord.isEmpty()) return
        val ic = currentInputConnection
        if (currentLanguage().isPhoneticBangla) {
            val bangla = BanglaPhoneticEngine.transliterate(currentWord.toString())
            ic?.commitText(bangla, 1)
        } else {
            ic?.finishComposingText()
        }
        currentWord.clear()
        updateSuggestionStrip()
    }

    private fun updateAutoCapState(info: EditorInfo?) {
        if (!prefs.autoCapitalize || isCapsLock) return
        val lang = currentLanguage()
        if (lang.isPhoneticBangla || lang.isRtl || lang.isHangul) {
            isShifted = false
            return
        }
        val ic = currentInputConnection
        val before = ic?.getTextBeforeCursor(3, 0)?.toString().orEmpty()
        isShifted = before.isEmpty() || before.endsWith("\n") ||
            before.trimEnd().endsWith(".") ||
            before.trimEnd().endsWith("!") ||
            before.trimEnd().endsWith("?")
        if (info?.inputType == EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_PASSWORD) {
            isShifted = false
        }
    }

    private fun cycleLanguage() {
        flushComposingWord()
        val enabledList = prefs.enabledLanguages.toList().filter { id ->
            LanguageRegistry.ALL_LANGUAGES.any { it.id == id }
        }
        if (enabledList.size <= 1) {
            panelMode = PanelMode.LANGUAGES
            renderCurrentPanel()
            return
        }
        val idx = enabledList.indexOf(prefs.activeLanguageId)
        val nextId = enabledList[(idx + 1) % enabledList.size]
        prefs.activeLanguageId = nextId
        layer = KeyboardLayer.ALPHA
        updateAutoCapState(currentInputEditorInfo)
        renderCurrentPanel()
    }

    private fun sendSticker(spec: StickerSpec) {
        performFeedback(isSpecial = false)
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val mimeTypes = if (info != null) EditorInfoCompat.getContentMimeTypes(info) else emptyArray()
        val supportsPng = mimeTypes.any { ClipDescription.compareMimeTypes(it, "image/png") || ClipDescription.compareMimeTypes(it, "image/*") }

        if (supportsPng) {
            val uri = StickerRepository.getOrCreateStickerUri(this, spec)
            if (uri != null && info != null) {
                val contentInfo = InputContentInfoCompat(
                    uri,
                    ClipDescription(spec.label, arrayOf("image/png")),
                    null
                )
                val ok = InputConnectionCompat.commitContent(
                    ic,
                    info,
                    contentInfo,
                    InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                    null
                )
                if (ok) return
            }
        }

        // Fallback for text-only fields
        if (spec.customFilePath == null) {
            ic.commitText("${spec.emoji} ${spec.label}", 1)
            Toast.makeText(this, "App supports text only — sent reaction text", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "This field does not support image stickers", Toast.LENGTH_SHORT).show()
        }
    }

    private fun captureClipboard() {
        try {
            val clip = clipboardManager.primaryClip ?: return
            if (clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(this)?.toString().orEmpty()
                if (text.isNotBlank()) {
                    clipboardStore.add(text)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun switchToVoiceInput() {
        try {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val token = window?.window?.attributes?.token
            if (token != null) {
                val switched = imm.switchToNextInputMethod(token, false)
                if (!switched) {
                    imm.showInputMethodPicker()
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun launchActivity(clazz: Class<*>) {
        val intent = Intent(this, clazz).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    // ------------------- FEEDBACK -------------------
    private fun performFeedback(isSpecial: Boolean) {
        if (prefs.vibrationEnabled) {
            val ms = prefs.vibrationDurationMs.coerceIn(5, 80).toLong()
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            } catch (_: Exception) {
            }
        }
        if (prefs.soundEnabled) {
            try {
                val vol = (prefs.soundVolumePercent / 100f).coerceIn(0f, 1f)
                val fx = if (isSpecial) AudioManager.FX_KEYPRESS_SPACEBAR else AudioManager.FX_KEYPRESS_STANDARD
                audioManager.playSoundEffect(fx, vol)
            } catch (_: Exception) {
            }
        }
    }

    private fun startRepeatDelete() {
        stopRepeatDelete()
        val runnable = object : Runnable {
            override fun run() {
                handleBackspace()
                handler.postDelayed(this, 65L)
            }
        }
        repeatDeleteRunnable = runnable
        handler.postDelayed(runnable, 420L)
    }

    private fun stopRepeatDelete() {
        repeatDeleteRunnable?.let { handler.removeCallbacks(it) }
        repeatDeleteRunnable = null
    }

    // ------------------- POPUPS -------------------
    private fun showKeyPreview(anchor: View, text: String, theme: KeyboardTheme) {
        dismissKeyPreview()
        val tv = TextView(this).apply {
            this.text = text
            setTextColor(theme.keyTextColor)
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(theme.keyPressedColor)
                cornerRadius = dp(10f).toFloat()
                setStroke(dp(1.5f), theme.accentColor)
            }
        }
        val size = dp(52f)
        val popup = PopupWindow(tv, size, size, false).apply {
            isTouchable = false
            elevation = dp(6f).toFloat()
        }
        val loc = IntArray(2)
        anchor.getLocationInWindow(loc)
        try {
            popup.showAtLocation(
                anchor,
                Gravity.NO_GRAVITY,
                loc[0] + (anchor.width - size) / 2,
                loc[1] - size - dp(8f)
            )
            previewPopup = popup
        } catch (_: Exception) {
        }
    }

    private fun showAccentPopup(anchor: View, popups: List<String>, theme: KeyboardTheme) {
        dismissAccentPopup()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(theme.toolbarColor)
                cornerRadius = dp(12f).toFloat()
                setStroke(dp(1.5f), theme.accentColor)
            }
            setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
        }
        val itemSize = dp(40f)
        val popup = PopupWindow(row, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true).apply {
            elevation = dp(8f).toFloat()
        }
        for (ch in popups.take(8)) {
            val tv = TextView(this).apply {
                text = ch
                setTextColor(theme.keyTextColor)
                textSize = 18f
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(itemSize, itemSize)
                setOnClickListener {
                    performFeedback(isSpecial = false)
                    commitCharacter(ch, currentLanguage())
                    popup.dismiss()
                }
            }
            row.addView(tv)
        }
        row.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val loc = IntArray(2)
        anchor.getLocationInWindow(loc)
        val x = (loc[0] + anchor.width / 2 - row.measuredWidth / 2).coerceIn(dp(8f), resources.displayMetrics.widthPixels - row.measuredWidth - dp(8f))
        try {
            popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, loc[1] - row.measuredHeight - dp(6f))
            accentPopup = popup
        } catch (_: Exception) {
        }
    }

    private fun dismissKeyPreview() {
        try {
            previewPopup?.dismiss()
        } catch (_: Exception) {
        }
        previewPopup = null
    }

    private fun dismissAccentPopup() {
        try {
            accentPopup?.dismiss()
        } catch (_: Exception) {
        }
        accentPopup = null
    }

    private fun dismissPopups() {
        dismissKeyPreview()
        dismissAccentPopup()
    }
}
