package com.ops.keyboard.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

data class StickerSpec(
    val id: String,
    val packId: String,
    val emoji: String,
    val label: String,
    val colorStart: Int,
    val colorEnd: Int,
    val textColor: Int = Color.WHITE,
    val customFilePath: String? = null
)

data class StickerPack(
    val id: String,
    val title: String,
    val icon: String,
    val stickers: List<StickerSpec>
)

object StickerRepository {

    val PACKS: List<StickerPack> = listOf(
        StickerPack(
            id = "bn_react",
            title = "বাংলা",
            icon = "🇧🇩",
            stickers = listOf(
                StickerSpec("bn_1", "bn_react", "👋", "হ্যালো!", Color.parseColor("#006A4E"), Color.parseColor("#10B981")),
                StickerSpec("bn_2", "bn_react", "😊", "কেমন আছো?", Color.parseColor("#0284C7"), Color.parseColor("#38BDF8")),
                StickerSpec("bn_3", "bn_react", "❤️", "ভালোবাসা", Color.parseColor("#BE123C"), Color.parseColor("#FB7185")),
                StickerSpec("bn_4", "bn_react", "🙏", "ধন্যবাদ", Color.parseColor("#7C3AED"), Color.parseColor("#A78BFA")),
                StickerSpec("bn_5", "bn_react", "😂", "হাহাহা!", Color.parseColor("#D97706"), Color.parseColor("#FBBF24")),
                StickerSpec("bn_6", "bn_react", "🔥", "দারুণ!", Color.parseColor("#DC2626"), Color.parseColor("#F97316")),
                StickerSpec("bn_7", "bn_react", "☀️", "শুভ সকাল", Color.parseColor("#EA580C"), Color.parseColor("#FACC15")),
                StickerSpec("bn_8", "bn_react", "🌙", "শুভ রাত্রি", Color.parseColor("#1E1B4B"), Color.parseColor("#6366F1")),
                StickerSpec("bn_9", "bn_react", "👍", "একদম ঠিক", Color.parseColor("#0F766E"), Color.parseColor("#2DD4BF")),
                StickerSpec("bn_10", "bn_react", "🥺", "মিস করছি", Color.parseColor("#9D174D"), Color.parseColor("#F472B6")),
                StickerSpec("bn_11", "bn_react", "🤲", "আলহামদুলিল্লাহ", Color.parseColor("#065F46"), Color.parseColor("#34D399")),
                StickerSpec("bn_12", "bn_react", "✨", "মাশাআল্লাহ", Color.parseColor("#4C1D95"), Color.parseColor("#C084FC"))
            )
        ),
        StickerPack(
            id = "en_vibes",
            title = "Vibes",
            icon = "🔥",
            stickers = listOf(
                StickerSpec("en_1", "en_vibes", "👋", "HELLO!", Color.parseColor("#2563EB"), Color.parseColor("#22D3EE")),
                StickerSpec("en_2", "en_vibes", "😱", "OMG!", Color.parseColor("#DC2626"), Color.parseColor("#F43F5E")),
                StickerSpec("en_3", "en_vibes", "💖", "LOVE U", Color.parseColor("#DB2777"), Color.parseColor("#FB7185")),
                StickerSpec("en_4", "en_vibes", "🙏", "THANK YOU", Color.parseColor("#6D28D9"), Color.parseColor("#8B5CF6")),
                StickerSpec("en_5", "en_vibes", "😂", "LOL!", Color.parseColor("#D97706"), Color.parseColor("#FCD34D")),
                StickerSpec("en_6", "en_vibes", "😎", "SO COOL", Color.parseColor("#0F172A"), Color.parseColor("#38BDF8")),
                StickerSpec("en_7", "en_vibes", "🎉", "YAY!", Color.parseColor("#C026D3"), Color.parseColor("#F472B6")),
                StickerSpec("en_8", "en_vibes", "🏃", "ON MY WAY", Color.parseColor("#0284C7"), Color.parseColor("#34D399")),
                StickerSpec("en_9", "en_vibes", "💯", "PERFECT", Color.parseColor("#059669"), Color.parseColor("#4ADE80")),
                StickerSpec("en_10", "en_vibes", "🥺", "SORRY!", Color.parseColor("#4F46E5"), Color.parseColor("#818CF8")),
                StickerSpec("en_11", "en_vibes", "🎮", "GG WP", Color.parseColor("#1E293B"), Color.parseColor("#A855F7")),
                StickerSpec("en_12", "en_vibes", "💤", "GOOD NIGHT", Color.parseColor("#0F172A"), Color.parseColor("#4338CA"))
            )
        ),
        StickerPack(
            id = "love_party",
            title = "Love",
            icon = "💖",
            stickers = listOf(
                StickerSpec("lv_1", "love_party", "🥰", "MISS U", Color.parseColor("#E11D48"), Color.parseColor("#FDA4AF")),
                StickerSpec("lv_2", "love_party", "😘", "XOXO", Color.parseColor("#BE185D"), Color.parseColor("#F9A8D4")),
                StickerSpec("lv_3", "love_party", "🎂", "HAPPY BDAY", Color.parseColor("#9333EA"), Color.parseColor("#F472B6")),
                StickerSpec("lv_4", "love_party", "🏆", "CONGRATS", Color.parseColor("#B45309"), Color.parseColor("#FDE047")),
                StickerSpec("lv_5", "love_party", "🫂", "BIG HUG", Color.parseColor("#0D9488"), Color.parseColor("#5EEAD4")),
                StickerSpec("lv_6", "love_party", "🌹", "FOR YOU", Color.parseColor("#9F1239"), Color.parseColor("#FB7185")),
                StickerSpec("lv_7", "love_party", "💍", "FOREVER", Color.parseColor("#4338CA"), Color.parseColor("#C084FC")),
                StickerSpec("lv_8", "love_party", "✨", "BESTIE", Color.parseColor("#0284C7"), Color.parseColor("#38BDF8"))
            )
        ),
        StickerPack(
            id = "cute_mood",
            title = "Mood",
            icon = "😎",
            stickers = listOf(
                StickerSpec("md_1", "cute_mood", "🥳", "PARTY", Color.parseColor("#EC4899"), Color.parseColor("#8B5CF6")),
                StickerSpec("md_2", "cute_mood", "☕", "CHAI TIME", Color.parseColor("#78350F"), Color.parseColor("#D97706")),
                StickerSpec("md_3", "cute_mood", "🤯", "MIND BLOWN", Color.parseColor("#DC2626"), Color.parseColor("#9333EA")),
                StickerSpec("md_4", "cute_mood", "🤫", "SECRET", Color.parseColor("#1E293B"), Color.parseColor("#475569")),
                StickerSpec("md_5", "cute_mood", "💪", "STAY STRONG", Color.parseColor("#047857"), Color.parseColor("#10B981")),
                StickerSpec("md_6", "cute_mood", "🤔", "THINKING", Color.parseColor("#1D4ED8"), Color.parseColor("#60A5FA")),
                StickerSpec("md_7", "cute_mood", "😴", "SLEEPY", Color.parseColor("#312E81"), Color.parseColor("#6366F1")),
                StickerSpec("md_8", "cute_mood", "🤑", "BUSY", Color.parseColor("#065F46"), Color.parseColor("#34D399"))
            )
        )
    )

    val KAOMOJI_STICKERS: List<String> = listOf(
        "(づ｡◕‿‿◕｡)づ",
        "¯\\_(ツ)_/¯",
        "(╯°□°）╯︵ ┻━┻",
        "┬─┬ノ( º _ ºノ)",
        "♡( ◡‿◡ )",
        "(ง •̀_•́)ง",
        "ʕ•ᴥ•ʔ",
        "(｡♥‿♥｡)",
        "(¬‿¬)",
        "(っ˘̩╭╮˘̩)っ",
        "♪┏(・o･)┛♪",
        "(⌐■_■)",
        "( •_•)>⌐■-■",
        "(*^‿^*)",
        "(>_<)",
        "(T_T)",
        "(づ￣ ³￣)づ",
        "✧*｡٩(ˊᗜˋ*)و✧*｡",
        "ヾ(＾-＾)ノ",
        "( ͡° ͜ʖ ͡°)",
        "ಠ_ಠ",
        "♥‿♥",
        "＼(＾O＾)／",
        "(つ✧ω✧)つ"
    )

    fun renderStickerBitmap(spec: StickerSpec, sizePx: Int = 256): Bitmap {
        if (spec.customFilePath != null) {
            val file = File(spec.customFilePath)
            if (file.exists()) {
                val decoded = BitmapFactory.decodeFile(file.absolutePath)
                if (decoded != null) return decoded
            }
        }

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val pad = sizePx * 0.06f
        val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)
        val radius = sizePx * 0.22f

        // Soft drop shadow background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                spec.colorStart, spec.colorEnd, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        // Subtle inner glossy highlight border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = sizePx * 0.025f
            color = Color.argb(95, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        // Decorative circle glow
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, 255, 255, 255)
        }
        canvas.drawCircle(sizePx * 0.5f, sizePx * 0.39f, sizePx * 0.26f, glowPaint)

        // Emoji
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = sizePx * 0.38f
            textAlign = Paint.Align.CENTER
        }
        val emojiY = sizePx * 0.44f - (emojiPaint.descent() + emojiPaint.ascent()) / 2f
        canvas.drawText(spec.emoji, sizePx * 0.5f, emojiY, emojiPaint)

        // Label text
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.textColor
            textSize = if (spec.label.length > 9) sizePx * 0.105f else sizePx * 0.13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, Color.argb(140, 0, 0, 0))
        }
        val maxTextWidth = (sizePx * 0.80f).toInt()
        val staticLayout = StaticLayout.Builder
            .obtain(spec.label, 0, spec.label.length, textPaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(sizePx * 0.10f, sizePx * 0.67f)
        staticLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    fun getOrCreateStickerUri(context: Context, spec: StickerSpec): Uri? {
        return try {
            val file: File = if (spec.customFilePath != null) {
                File(spec.customFilePath)
            } else {
                val dir = File(context.cacheDir, "stickers").apply { mkdirs() }
                val outFile = File(dir, "${spec.id}.png")
                if (!outFile.exists()) {
                    val bmp = renderStickerBitmap(spec, 512)
                    FileOutputStream(outFile).use { fos ->
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                    }
                    bmp.recycle()
                }
                outFile
            }
            if (!file.exists()) return null
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (_: Exception) {
            null
        }
    }

    fun getCustomStickers(context: Context): List<StickerSpec> {
        val dir = File(context.filesDir, "custom_stickers")
        if (!dir.exists()) return emptyList()
        val files = dir.listFiles { f -> f.extension.lowercase() == "png" }
            ?.sortedByDescending { it.lastModified() }
            ?: return emptyList()
        return files.map { file ->
            StickerSpec(
                id = "custom_${file.nameWithoutExtension}",
                packId = "custom",
                emoji = "⭐",
                label = "Custom",
                colorStart = Color.TRANSPARENT,
                colorEnd = Color.TRANSPARENT,
                customFilePath = file.absolutePath
            )
        }
    }

    fun saveCustomStickerFromUri(context: Context, sourceUri: Uri): Boolean {
        return try {
            val dir = File(context.filesDir, "custom_stickers").apply { mkdirs() }
            val input = context.contentResolver.openInputStream(sourceUri) ?: return false
            val original = input.use { BitmapFactory.decodeStream(it) } ?: return false
            // Center-crop / scale cleanly to 512x512 PNG
            val size = 512
            val minDim = minOf(original.width, original.height)
            val x = (original.width - minDim) / 2
            val y = (original.height - minDim) / 2
            val cropped = Bitmap.createBitmap(original, x, y, minDim, minDim)
            val scaled = Bitmap.createScaledBitmap(cropped, size, size, true)
            val outFile = File(dir, "stk_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            if (cropped != original) cropped.recycle()
            if (scaled != cropped) scaled.recycle()
            original.recycle()
            true
        } catch (_: Exception) {
            false
        }
    }

    fun deleteCustomSticker(spec: StickerSpec): Boolean {
        val path = spec.customFilePath ?: return false
        return try {
            File(path).delete()
        } catch (_: Exception) {
            false
        }
    }
}
