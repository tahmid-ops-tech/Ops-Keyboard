package com.ops.keyboard.ui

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
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.ops.keyboard.data.StickerRepository

class StickerPickerActivity : AppCompatActivity() {

    private lateinit var customGrid: GridLayout
    private lateinit var emptyTv: TextView

    private val pickStickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val ok = StickerRepository.saveCustomStickerFromUri(this, uri)
            if (ok) {
                Toast.makeText(this, "Custom sticker added! Find it in Sticker → Mine.", Toast.LENGTH_SHORT).show()
                refreshCustomStickers()
            } else {
                Toast.makeText(this, "Failed to import sticker", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildUi())
        refreshCustomStickers()
    }

    private fun dp(v: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics).toInt()

    private fun roundBg(color: Int, radius: Float = 14f, stroke: Int = Color.TRANSPARENT): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) setStroke(dp(1f), stroke)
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
            text = "Custom Stickers"
            setTextColor(Color.WHITE)
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
        })
        outer.addView(topBar)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(16f), dp(16f), dp(28f))
        }
        scroll.addView(body)
        outer.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        body.addView(Button(this).apply {
            text = "+ Add Photo as Custom Sticker"
            isAllCaps = false
            setTextColor(Color.WHITE)
            textSize = 14.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundBg(Color.parseColor("#0284C7"), 14f)
            setOnClickListener { pickStickerLauncher.launch("image/*") }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48f)))

        body.addView(TextView(this).apply {
            text = "My Stickers (tap X to remove)"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(18f), 0, dp(8f))
        })

        emptyTv = TextView(this).apply {
            text = "No custom stickers added yet.\nPick any photo from your gallery to turn it into a 512×512 PNG sticker!"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 13f
            gravity = Gravity.CENTER
            background = roundBg(Color.parseColor("#131C31"), 14f, Color.parseColor("#24324D"))
            setPadding(dp(18f), dp(26f), dp(18f), dp(26f))
        }
        body.addView(emptyTv)

        customGrid = GridLayout(this).apply { columnCount = 3 }
        body.addView(customGrid)

        // Built-in packs preview
        body.addView(TextView(this).apply {
            text = "Built-in Sticker Packs (${StickerRepository.PACKS.sumOf { it.stickers.size }} PNG Stickers + ${StickerRepository.KAOMOJI_STICKERS.size} Text Stickers)"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(22f), 0, dp(8f))
        })

        for (pack in StickerRepository.PACKS) {
            body.addView(TextView(this).apply {
                text = "${pack.icon} ${pack.title} Pack (${pack.stickers.size} stickers)"
                setTextColor(Color.WHITE)
                textSize = 13.5f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, dp(8f), 0, dp(4f))
            })
            val previewRow = GridLayout(this).apply { columnCount = 4 }
            val cellSize = (resources.displayMetrics.widthPixels - dp(56f)) / 4
            for (spec in pack.stickers.take(4)) {
                val iv = ImageView(this).apply {
                    setImageBitmap(StickerRepository.renderStickerBitmap(spec, 180))
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                val lp = GridLayout.LayoutParams().apply {
                    width = cellSize
                    height = cellSize
                    setMargins(dp(3f), dp(3f), dp(3f), dp(3f))
                }
                previewRow.addView(iv, lp)
            }
            body.addView(previewRow)
        }

        return outer
    }

    private fun refreshCustomStickers() {
        val list = StickerRepository.getCustomStickers(this)
        customGrid.removeAllViews()
        emptyTv.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        val cellSize = (resources.displayMetrics.widthPixels - dp(52f)) / 3
        for (spec in list) {
            val frame = FrameLayout(this).apply {
                background = roundBg(Color.parseColor("#131C31"), 12f, Color.parseColor("#24324D"))
                setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
            }
            frame.addView(ImageView(this).apply {
                setImageBitmap(StickerRepository.renderStickerBitmap(spec, 240))
                scaleType = ImageView.ScaleType.CENTER_CROP
            }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

            val del = TextView(this).apply {
                text = "✕"
                setTextColor(Color.WHITE)
                textSize = 11f
                gravity = Gravity.CENTER
                background = roundBg(Color.parseColor("#DC2626"), 12f)
                setOnClickListener {
                    StickerRepository.deleteCustomSticker(spec)
                    refreshCustomStickers()
                }
            }
            frame.addView(del, FrameLayout.LayoutParams(dp(24f), dp(24f), Gravity.TOP or Gravity.END))

            val lp = GridLayout.LayoutParams().apply {
                width = cellSize
                height = cellSize
                setMargins(dp(4f), dp(4f), dp(4f), dp(4f))
            }
            customGrid.addView(frame, lp)
        }
    }
}
