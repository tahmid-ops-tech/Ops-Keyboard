package com.ops.keyboard.service

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.ops.keyboard.R
import com.ops.keyboard.data.ClipItem
import com.ops.keyboard.data.ClipboardStore
import com.ops.keyboard.data.EmojiData
import com.ops.keyboard.data.KeyboardTheme
import com.ops.keyboard.data.OpsPrefs
import com.ops.keyboard.data.StickerPack
import com.ops.keyboard.data.StickerRepository
import com.ops.keyboard.data.StickerSpec
import com.ops.keyboard.data.ThemePresets
import com.ops.keyboard.engine.LanguageRegistry
import com.ops.keyboard.engine.LanguageSpec
import java.util.concurrent.Executors

object OpsPanels {

    private val stickerCache = mutableMapOf<String, Bitmap>()
    private val stickerExecutor = Executors.newSingleThreadExecutor()

    private fun dp(context: Context, value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics).toInt()

    private fun roundBg(color: Int, radiusPx: Float, strokeColor: Int = Color.TRANSPARENT, strokePx: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusPx
            if (strokePx > 0) setStroke(strokePx, strokeColor)
        }

    private fun makeHeaderBar(
        context: Context,
        theme: KeyboardTheme,
        title: String,
        onBack: () -> Unit,
        rightView: View? = null
    ): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(theme.toolbarColor)
            setPadding(dp(context, 6f), dp(context, 4f), dp(context, 8f), dp(context, 4f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 42f)
            )
            val backBtn = ImageButton(context).apply {
                setImageResource(R.drawable.ic_back)
                imageTintList = ColorStateList.valueOf(theme.keyTextColor)
                background = null
                setPadding(dp(context, 8f), dp(context, 8f), dp(context, 8f), dp(context, 8f))
                setOnClickListener { onBack() }
            }
            addView(backBtn, LinearLayout.LayoutParams(dp(context, 38f), dp(context, 38f)))

            val titleTv = TextView(context).apply {
                text = title
                setTextColor(theme.keyTextColor)
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(context, 6f), 0, 0, 0)
            }
            addView(titleTv, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            if (rightView != null) {
                addView(rightView)
            }
        }
    }

    // ------------------- EMOJI PANEL -------------------
    fun buildEmojiPanel(
        context: Context,
        theme: KeyboardTheme,
        prefs: OpsPrefs,
        panelHeightPx: Int,
        onEmojiClick: (String) -> Unit,
        onBackspace: () -> Unit,
        onBack: () -> Unit
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, panelHeightPx)
            setBackgroundColor(theme.backgroundColor)
        }

        val bsBtn = ImageButton(context).apply {
            setImageResource(R.drawable.ic_backspace)
            imageTintList = ColorStateList.valueOf(theme.accentColor)
            background = null
            setOnClickListener { onBackspace() }
        }
        root.addView(makeHeaderBar(context, theme, "Emoji", onBack, bsBtn))

        // Search box
        val searchRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 10f), dp(context, 4f), dp(context, 10f), dp(context, 4f))
        }
        val searchInput = EditText(context).apply {
            hint = "Search emoji (love, fire, bd, smile...)"
            setHintTextColor(theme.hintTextColor)
            setTextColor(theme.keyTextColor)
            textSize = 13f
            isSingleLine = true
            background = roundBg(theme.keyColor, dp(context, 16f).toFloat(), theme.borderColor, dp(context, 1f))
            setPadding(dp(context, 14f), dp(context, 6f), dp(context, 14f), dp(context, 6f))
        }
        searchRow.addView(searchInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 34f)))
        root.addView(searchRow)

        val gridContainer = GridLayout(context).apply {
            columnCount = 8
            setPadding(dp(context, 6f), dp(context, 4f), dp(context, 6f), dp(context, 8f))
        }
        val scrollView = ScrollView(context).apply {
            isFillViewport = false
            addView(gridContainer)
        }

        fun renderEmojis(list: List<String>) {
            gridContainer.removeAllViews()
            if (list.isEmpty()) {
                val empty = TextView(context).apply {
                    text = "No emojis found"
                    setTextColor(theme.hintTextColor)
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setPadding(dp(context, 16f), dp(context, 24f), dp(context, 16f), dp(context, 24f))
                }
                val lp = GridLayout.LayoutParams().apply {
                    columnSpec = GridLayout.spec(0, 8)
                    width = ViewGroup.LayoutParams.MATCH_PARENT
                }
                gridContainer.addView(empty, lp)
                return
            }
            val cellWidth = (context.resources.displayMetrics.widthPixels - dp(context, 12f)) / 8
            for (emoji in list) {
                val tv = TextView(context).apply {
                    text = emoji
                    textSize = 23f
                    gravity = Gravity.CENTER
                    setPadding(0, dp(context, 6f), 0, dp(context, 6f))
                    background = roundBg(Color.TRANSPARENT, dp(context, 8f).toFloat())
                    setOnClickListener {
                        prefs.pushRecentEmoji(emoji)
                        onEmojiClick(emoji)
                    }
                }
                val lp = GridLayout.LayoutParams().apply {
                    width = cellWidth
                    height = dp(context, 42f)
                }
                gridContainer.addView(tv, lp)
            }
            scrollView.scrollTo(0, 0)
        }

        val tabsBar = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(theme.toolbarColor)
        }
        val tabsLinear = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 4f), dp(context, 4f), dp(context, 4f), dp(context, 4f))
        }
        tabsBar.addView(tabsLinear)

        var selectedTabId = if (prefs.recentEmojis.isNotEmpty()) "recent" else "smileys"
        val tabViews = mutableMapOf<String, TextView>()

        fun updateTabHighlight() {
            tabViews.forEach { (id, tv) ->
                val isSelected = id == selectedTabId
                tv.background = if (isSelected) {
                    roundBg(OpsPrefs.adjustAlpha(theme.accentColor, 0.28f), dp(context, 12f).toFloat())
                } else {
                    null
                }
            }
        }

        val recentTab = TextView(context).apply {
            text = "🕒"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(dp(context, 12f), dp(context, 4f), dp(context, 12f), dp(context, 4f))
            setOnClickListener {
                selectedTabId = "recent"
                updateTabHighlight()
                searchInput.setText("")
                renderEmojis(prefs.recentEmojis)
            }
        }
        tabViews["recent"] = recentTab
        tabsLinear.addView(recentTab)

        for (cat in EmojiData.CATEGORIES) {
            val tv = TextView(context).apply {
                text = cat.icon
                textSize = 18f
                gravity = Gravity.CENTER
                setPadding(dp(context, 12f), dp(context, 4f), dp(context, 12f), dp(context, 4f))
                setOnClickListener {
                    selectedTabId = cat.id
                    updateTabHighlight()
                    searchInput.setText("")
                    renderEmojis(cat.emojis)
                }
            }
            tabViews[cat.id] = tv
            tabsLinear.addView(tv)
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString().orEmpty()
                if (q.isNotBlank()) {
                    renderEmojis(EmojiData.search(q))
                } else {
                    val list = if (selectedTabId == "recent") prefs.recentEmojis
                    else EmojiData.CATEGORIES.firstOrNull { it.id == selectedTabId }?.emojis ?: emptyList()
                    renderEmojis(list)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        root.addView(tabsBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 38f)))
        root.addView(scrollView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        updateTabHighlight()
        val initial = if (selectedTabId == "recent") prefs.recentEmojis else EmojiData.CATEGORIES.first().emojis
        renderEmojis(initial)
        return root
    }

    // ------------------- STICKERS PANEL -------------------
    fun buildStickersPanel(
        context: Context,
        theme: KeyboardTheme,
        panelHeightPx: Int,
        onStickerClick: (StickerSpec) -> Unit,
        onKaomojiClick: (String) -> Unit,
        onOpenCustomPicker: () -> Unit,
        onBack: () -> Unit
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, panelHeightPx)
            setBackgroundColor(theme.backgroundColor)
        }

        val addBtn = TextView(context).apply {
            text = "+ Custom"
            setTextColor(theme.accentColor)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(context, 10f), dp(context, 5f), dp(context, 10f), dp(context, 5f))
            background = roundBg(OpsPrefs.adjustAlpha(theme.accentColor, 0.18f), dp(context, 14f).toFloat())
            setOnClickListener { onOpenCustomPicker() }
        }
        root.addView(makeHeaderBar(context, theme, "All Stickers", onBack, addBtn))

        val contentLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 6f), dp(context, 6f), dp(context, 6f), dp(context, 8f))
        }
        val scroll = ScrollView(context).apply { addView(contentLayout) }

        val tabsBar = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(theme.toolbarColor)
        }
        val tabsLinear = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6f), dp(context, 4f), dp(context, 6f), dp(context, 4f))
        }
        tabsBar.addView(tabsLinear)

        var selectedTab = StickerRepository.PACKS.first().id
        val tabButtons = mutableMapOf<String, TextView>()

        fun updateTabs() {
            tabButtons.forEach { (id, tv) ->
                val active = id == selectedTab
                tv.setTextColor(if (active) theme.accentColor else theme.hintTextColor)
                tv.background = if (active) {
                    roundBg(OpsPrefs.adjustAlpha(theme.accentColor, 0.2f), dp(context, 12f).toFloat())
                } else null
            }
        }

        fun renderStickerGrid(stickers: List<StickerSpec>, showEmptyCustom: Boolean = false) {
            contentLayout.removeAllViews()
            if (stickers.isEmpty() && showEmptyCustom) {
                val empty = TextView(context).apply {
                    text = "No custom stickers yet!\nTap '+ Custom' above to add photos from your gallery."
                    setTextColor(theme.hintTextColor)
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setPadding(dp(context, 20f), dp(context, 36f), dp(context, 20f), dp(context, 20f))
                }
                contentLayout.addView(empty)
                return
            }
            val grid = GridLayout(context).apply {
                columnCount = 4
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            val cellSize = (context.resources.displayMetrics.widthPixels - dp(context, 36f)) / 4
            for (spec in stickers) {
                val iv = ImageView(context).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setPadding(dp(context, 4f), dp(context, 4f), dp(context, 4f), dp(context, 4f))
                    background = roundBg(OpsPrefs.adjustAlpha(theme.keyColor, 0.55f), dp(context, 12f).toFloat())
                    setOnClickListener { onStickerClick(spec) }
                }
                val cached = stickerCache[spec.id]
                if (cached != null && !cached.isRecycled) {
                    iv.setImageBitmap(cached)
                } else {
                    stickerExecutor.execute {
                        val bmp = StickerRepository.renderStickerBitmap(spec, 200)
                        stickerCache[spec.id] = bmp
                        iv.post { iv.setImageBitmap(bmp) }
                    }
                }
                val lp = GridLayout.LayoutParams().apply {
                    width = cellSize
                    height = cellSize
                    setMargins(dp(context, 3f), dp(context, 3f), dp(context, 3f), dp(context, 3f))
                }
                grid.addView(iv, lp)
            }
            contentLayout.addView(grid)
            scroll.scrollTo(0, 0)
        }

        fun renderKaomoji() {
            contentLayout.removeAllViews()
            val grid = GridLayout(context).apply { columnCount = 2 }
            val cellWidth = (context.resources.displayMetrics.widthPixels - dp(context, 28f)) / 2
            for (item in StickerRepository.KAOMOJI_STICKERS) {
                val tv = TextView(context).apply {
                    text = item
                    setTextColor(theme.keyTextColor)
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setPadding(dp(context, 8f), dp(context, 12f), dp(context, 8f), dp(context, 12f))
                    background = roundBg(theme.keyColor, dp(context, 10f).toFloat(), theme.borderColor, if (theme.showBorders) dp(context, 1f) else 0)
                    setOnClickListener { onKaomojiClick(item) }
                }
                val lp = GridLayout.LayoutParams().apply {
                    width = cellWidth
                    setMargins(dp(context, 3f), dp(context, 3f), dp(context, 3f), dp(context, 3f))
                }
                grid.addView(tv, lp)
            }
            contentLayout.addView(grid)
            scroll.scrollTo(0, 0)
        }

        for (pack: StickerPack in StickerRepository.PACKS) {
            val tv = TextView(context).apply {
                text = "${pack.icon} ${pack.title}"
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 6f))
                setOnClickListener {
                    selectedTab = pack.id
                    updateTabs()
                    renderStickerGrid(pack.stickers)
                }
            }
            tabButtons[pack.id] = tv
            tabsLinear.addView(tv)
        }

        val customTab = TextView(context).apply {
            text = "⭐ Mine"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 6f))
            setOnClickListener {
                selectedTab = "custom"
                updateTabs()
                renderStickerGrid(StickerRepository.getCustomStickers(context), showEmptyCustom = true)
            }
        }
        tabButtons["custom"] = customTab
        tabsLinear.addView(customTab)

        val kaomojiTab = TextView(context).apply {
            text = "ʕ•ᴥ•ʔ Text"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 6f))
            setOnClickListener {
                selectedTab = "kaomoji"
                updateTabs()
                renderKaomoji()
            }
        }
        tabButtons["kaomoji"] = kaomojiTab
        tabsLinear.addView(kaomojiTab)

        root.addView(tabsBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 38f)))
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        updateTabs()
        renderStickerGrid(StickerRepository.PACKS.first().stickers)
        return root
    }

    // ------------------- CLIPBOARD PANEL -------------------
    fun buildClipboardPanel(
        context: Context,
        theme: KeyboardTheme,
        store: ClipboardStore,
        panelHeightPx: Int,
        onPaste: (String) -> Unit,
        onCaptureNow: () -> Unit,
        onBack: () -> Unit
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, panelHeightPx)
            setBackgroundColor(theme.backgroundColor)
        }

        val listContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 10f))
        }

        lateinit var refresh: () -> Unit

        val clearBtn = TextView(context).apply {
            text = "Clear"
            setTextColor(theme.accentColor)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(context, 10f), dp(context, 5f), dp(context, 10f), dp(context, 5f))
            setOnClickListener {
                store.clearUnpinned()
                refresh()
            }
        }
        val rightActions = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val saveNowBtn = TextView(context).apply {
                text = "+ Save"
                setTextColor(theme.keyTextColor)
                textSize = 12f
                background = roundBg(theme.keyColor, dp(context, 12f).toFloat())
                setPadding(dp(context, 10f), dp(context, 4f), dp(context, 10f), dp(context, 4f))
                setOnClickListener {
                    onCaptureNow()
                    refresh()
                }
            }
            addView(saveNowBtn)
            addView(clearBtn)
        }
        root.addView(makeHeaderBar(context, theme, "Clipboard History", onBack, rightActions))

        val scroll = ScrollView(context).apply { addView(listContainer) }
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        refresh = {
            listContainer.removeAllViews()
            val items: List<ClipItem> = store.getAll()
            if (items.isEmpty()) {
                val empty = TextView(context).apply {
                    text = "Clipboard is empty.\nCopy any text anywhere and it will show up here automatically."
                    setTextColor(theme.hintTextColor)
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setPadding(dp(context, 20f), dp(context, 40f), dp(context, 20f), dp(context, 20f))
                }
                listContainer.addView(empty)
            } else {
                for (item in items) {
                    val row = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        background = roundBg(
                            theme.keyColor,
                            dp(context, 10f).toFloat(),
                            if (item.pinned) theme.accentColor else theme.borderColor,
                            if (item.pinned) dp(context, 1.5f) else 0
                        )
                        setPadding(dp(context, 12f), dp(context, 10f), dp(context, 6f), dp(context, 10f))
                        setOnClickListener { onPaste(item.text) }
                    }
                    val tv = TextView(context).apply {
                        text = item.text
                        setTextColor(theme.keyTextColor)
                        textSize = 13f
                        maxLines = 2
                        ellipsize = TextUtils.TruncateAt.END
                    }
                    row.addView(tv, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

                    val pinBtn = ImageButton(context).apply {
                        setImageResource(R.drawable.ic_pin)
                        imageTintList = ColorStateList.valueOf(if (item.pinned) theme.accentColor else theme.hintTextColor)
                        background = null
                        setOnClickListener {
                            store.togglePin(item.id)
                            refresh()
                        }
                    }
                    row.addView(pinBtn, LinearLayout.LayoutParams(dp(context, 34f), dp(context, 34f)))

                    val delBtn = ImageButton(context).apply {
                        setImageResource(R.drawable.ic_delete)
                        imageTintList = ColorStateList.valueOf(theme.hintTextColor)
                        background = null
                        setOnClickListener {
                            store.delete(item.id)
                            refresh()
                        }
                    }
                    row.addView(delBtn, LinearLayout.LayoutParams(dp(context, 34f), dp(context, 34f)))

                    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        bottomMargin = dp(context, 6f)
                    }
                    listContainer.addView(row, lp)
                }
            }
        }

        refresh()
        return root
    }

    // ------------------- QUICK THEME SWITCHER PANEL -------------------
    fun buildThemesPanel(
        context: Context,
        theme: KeyboardTheme,
        prefs: OpsPrefs,
        panelHeightPx: Int,
        onSelectTheme: (String) -> Unit,
        onOpenThemeStudio: () -> Unit,
        onBack: () -> Unit
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, panelHeightPx)
            setBackgroundColor(theme.backgroundColor)
        }

        val studioBtn = TextView(context).apply {
            text = "Customize"
            setTextColor(theme.accentColor)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            background = roundBg(OpsPrefs.adjustAlpha(theme.accentColor, 0.18f), dp(context, 14f).toFloat())
            setPadding(dp(context, 10f), dp(context, 5f), dp(context, 10f), dp(context, 5f))
            setOnClickListener { onOpenThemeStudio() }
        }
        root.addView(makeHeaderBar(context, theme, "Themes", onBack, studioBtn))

        val grid = GridLayout(context).apply {
            columnCount = 2
            setPadding(dp(context, 8f), dp(context, 8f), dp(context, 8f), dp(context, 8f))
        }
        val scroll = ScrollView(context).apply { addView(grid) }
        val cellWidth = (context.resources.displayMetrics.widthPixels - dp(context, 32f)) / 2

        val options = listOf(prefs.loadCustomTheme()) + ThemePresets.ALL_PRESETS
        for (preset in options) {
            val isActive = prefs.themeMode == preset.id || (preset.id == "custom" && prefs.themeMode == "custom")
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundBg(
                    preset.backgroundColor,
                    dp(context, 10f).toFloat(),
                    if (isActive) theme.accentColor else preset.borderColor,
                    if (isActive) dp(context, 2f) else dp(context, 1f)
                )
                setPadding(dp(context, 10f), dp(context, 12f), dp(context, 10f), dp(context, 12f))
                setOnClickListener { onSelectTheme(preset.id) }
            }
            val swatch = View(context).apply {
                background = roundBg(preset.accentColor, dp(context, 8f).toFloat())
            }
            card.addView(swatch, LinearLayout.LayoutParams(dp(context, 16f), dp(context, 16f)))

            val nameTv = TextView(context).apply {
                text = if (isActive) "✓ ${preset.name}" else preset.name
                setTextColor(preset.keyTextColor)
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(context, 8f), 0, 0, 0)
            }
            card.addView(nameTv, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            val lp = GridLayout.LayoutParams().apply {
                width = cellWidth
                setMargins(dp(context, 4f), dp(context, 4f), dp(context, 4f), dp(context, 4f))
            }
            grid.addView(card, lp)
        }

        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return root
    }

    // ------------------- QUICK LANGUAGE SWITCHER PANEL -------------------
    fun buildLanguagesPanel(
        context: Context,
        theme: KeyboardTheme,
        prefs: OpsPrefs,
        panelHeightPx: Int,
        onSelectLanguage: (LanguageSpec) -> Unit,
        onOpenLanguageSettings: () -> Unit,
        onBack: () -> Unit
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, panelHeightPx)
            setBackgroundColor(theme.backgroundColor)
        }

        val manageBtn = TextView(context).apply {
            text = "Manage"
            setTextColor(theme.accentColor)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            background = roundBg(OpsPrefs.adjustAlpha(theme.accentColor, 0.18f), dp(context, 14f).toFloat())
            setPadding(dp(context, 10f), dp(context, 5f), dp(context, 10f), dp(context, 5f))
            setOnClickListener { onOpenLanguageSettings() }
        }
        root.addView(makeHeaderBar(context, theme, "All Languages (25)", onBack, manageBtn))

        val list = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10f), dp(context, 6f), dp(context, 10f), dp(context, 10f))
        }
        val scroll = ScrollView(context).apply { addView(list) }

        val activeId = prefs.activeLanguageId
        val enabled = prefs.enabledLanguages
        val ordered = LanguageRegistry.ALL_LANGUAGES.sortedWith(
            compareByDescending<LanguageSpec> { it.id == activeId }
                .thenByDescending { it.id in enabled }
        )

        for (lang in ordered) {
            val isCurrent = lang.id == activeId
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundBg(
                    if (isCurrent) OpsPrefs.adjustAlpha(theme.accentColor, 0.22f) else theme.keyColor,
                    dp(context, 10f).toFloat(),
                    if (isCurrent) theme.accentColor else theme.borderColor,
                    if (isCurrent) dp(context, 1.5f) else 0
                )
                setPadding(dp(context, 14f), dp(context, 10f), dp(context, 14f), dp(context, 10f))
                setOnClickListener { onSelectLanguage(lang) }
            }
            val nativeTv = TextView(context).apply {
                text = lang.nativeName
                setTextColor(theme.keyTextColor)
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
            }
            val subTv = TextView(context).apply {
                text = lang.displayName
                setTextColor(theme.hintTextColor)
                textSize = 11.5f
            }
            val col = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(nativeTv)
                addView(subTv)
            }
            row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            if (isCurrent) {
                val badge = TextView(context).apply {
                    text = "ACTIVE"
                    setTextColor(theme.accentColor)
                    textSize = 10f
                    typeface = Typeface.DEFAULT_BOLD
                }
                row.addView(badge)
            } else if (lang.id in enabled) {
                val badge = TextView(context).apply {
                    text = "✓"
                    setTextColor(theme.accentColor)
                    textSize = 14f
                }
                row.addView(badge)
            }

            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(context, 5f)
            }
            list.addView(row, lp)
        }

        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return root
    }
}
