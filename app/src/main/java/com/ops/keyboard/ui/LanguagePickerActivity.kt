package com.ops.keyboard.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ops.keyboard.data.OpsPrefs
import com.ops.keyboard.engine.LanguageRegistry

class LanguagePickerActivity : AppCompatActivity() {

    private lateinit var prefs: OpsPrefs
    private lateinit var listContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = OpsPrefs(this)
        setContentView(buildUi())
    }

    private fun dp(v: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics).toInt()

    private fun roundBg(color: Int, stroke: Int = Color.parseColor("#24324D")): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12f).toFloat()
            setStroke(dp(1f), stroke)
        }

    private fun buildUi(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B1120"))
        }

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
            text = "Languages (${LanguageRegistry.ALL_LANGUAGES.size})"
            setTextColor(Color.WHITE)
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
        })
        outer.addView(topBar)

        val searchBox = EditText(this).apply {
            hint = "Search language (Bangla, Arabic, Hindi, Spanish...)"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 14f
            isSingleLine = true
            background = roundBg(Color.parseColor("#131C31"))
            setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
        }
        outer.addView(searchBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(dp(16f), dp(12f), dp(16f), dp(8f))
        })

        outer.addView(TextView(this).apply {
            text = "Check languages to cycle with the Globe (🌐) key. Tap a language to set it active."
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12f
            setPadding(dp(18f), 0, dp(18f), dp(8f))
        })

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(4f), dp(16f), dp(24f))
        }
        val scroll = ScrollView(this).apply { addView(listContainer) }
        outer.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderList(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        renderList("")
        return outer
    }

    private fun renderList(query: String) {
        listContainer.removeAllViews()
        val q = query.trim().lowercase()
        val enabled = prefs.enabledLanguages.toMutableSet()
        val activeId = prefs.activeLanguageId

        val filtered = LanguageRegistry.ALL_LANGUAGES.filter {
            q.isEmpty() ||
                it.displayName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.id.lowercase().contains(q)
        }

        for (lang in filtered) {
            val isActive = lang.id == activeId
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundBg(
                    if (isActive) Color.parseColor("#112944") else Color.parseColor("#131C31"),
                    if (isActive) Color.parseColor("#38BDF8") else Color.parseColor("#24324D")
                )
                setPadding(dp(12f), dp(10f), dp(14f), dp(10f))
                setOnClickListener {
                    prefs.activeLanguageId = lang.id
                    val set = prefs.enabledLanguages.toMutableSet()
                    set.add(lang.id)
                    prefs.enabledLanguages = set
                    Toast.makeText(this@LanguagePickerActivity, "Active: ${lang.displayName}", Toast.LENGTH_SHORT).show()
                    renderList(query)
                }
            }

            val cb = CheckBox(this).apply {
                isChecked = lang.id in enabled
                setOnCheckedChangeListener { _, checked ->
                    val set = prefs.enabledLanguages.toMutableSet()
                    if (checked) {
                        set.add(lang.id)
                    } else if (set.size > 1) {
                        set.remove(lang.id)
                    } else {
                        isChecked = true
                        Toast.makeText(this@LanguagePickerActivity, "Keep at least 1 language enabled", Toast.LENGTH_SHORT).show()
                        return@setOnCheckedChangeListener
                    }
                    prefs.enabledLanguages = set
                }
            }
            row.addView(cb)

            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(8f), 0, 0, 0)
                addView(TextView(this@LanguagePickerActivity).apply {
                    text = lang.nativeName
                    setTextColor(Color.WHITE)
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                })
                addView(TextView(this@LanguagePickerActivity).apply {
                    text = lang.displayName
                    setTextColor(Color.parseColor("#94A3B8"))
                    textSize = 12f
                })
            }
            row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

            if (isActive) {
                row.addView(TextView(this).apply {
                    text = "ACTIVE"
                    setTextColor(Color.parseColor("#38BDF8"))
                    textSize = 10.5f
                    typeface = Typeface.DEFAULT_BOLD
                })
            }

            listContainer.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(8f)
            })
        }
    }
}
