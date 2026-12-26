package com.ops.keyboard.engine

import android.content.Context
import org.json.JSONObject

class SuggestionEngine(context: Context) {
    private val prefs = context.getSharedPreferences("ops_user_dict", Context.MODE_PRIVATE)
    private val userWords = mutableMapOf<String, Int>()

    init {
        loadUserWords()
    }

    private fun loadUserWords() {
        try {
            val raw = prefs.getString("words", "{}") ?: "{}"
            val obj = JSONObject(raw)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                userWords[k] = obj.optInt(k, 1)
            }
        } catch (_: Exception) {
        }
    }

    fun learnWord(word: String) {
        val clean = word.trim()
        if (clean.length < 2 || clean.length > 30) return
        if (clean.all { it.isDigit() }) return
        userWords[clean] = (userWords[clean] ?: 0) + 1
        // Cap dictionary size at 600 words
        if (userWords.size > 600) {
            val sorted = userWords.entries.sortedByDescending { it.value }.take(500)
            userWords.clear()
            sorted.forEach { userWords[it.key] = it.value }
        }
        val obj = JSONObject()
        userWords.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString("words", obj.toString()).apply()
    }

    fun suggest(prefix: String, languageId: String): List<String> {
        val clean = prefix.trim()
        if (clean.isEmpty()) return emptyList()

        if (languageId == "bn_phonetic") {
            return BanglaPhoneticEngine.getCandidates(clean)
        }

        val lower = clean.lowercase()
        val matches = linkedMapOf<String, Int>()

        // 1. User learned words get highest boost
        userWords.forEach { (word, freq) ->
            if (word.lowercase().startsWith(lower) && word.lowercase() != lower) {
                matches[word] = 1000 + freq * 10
            }
        }

        // 2. Built-in language words
        val dict = DICTIONARIES[languageId] ?: EN_WORDS
        dict.forEachIndexed { idx, word ->
            if (word.lowercase().startsWith(lower) && word.lowercase() != lower) {
                val score = 500 - idx
                if (!matches.containsKey(word)) {
                    matches[word] = score
                }
            }
        }

        val topMatches = matches.entries
            .sortedByDescending { it.value }
            .take(2)
            .map { entry ->
                if (clean.first().isUpperCase() && entry.key.first().isLowerCase()) {
                    entry.key.replaceFirstChar { it.uppercase() }
                } else {
                    entry.key
                }
            }

        return (listOf(clean) + topMatches).distinct().take(3)
    }

    companion object {
        private val EN_WORDS = listOf(
            "the", "be", "to", "of", "and", "in", "that", "have", "it", "for",
            "not", "on", "with", "he", "as", "you", "do", "at", "this", "but",
            "his", "by", "from", "they", "we", "say", "her", "she", "or", "an",
            "will", "my", "one", "all", "would", "there", "their", "what", "so", "up",
            "out", "if", "about", "who", "get", "which", "go", "me", "when", "make",
            "can", "like", "time", "no", "just", "him", "know", "take", "people", "into",
            "year", "your", "good", "some", "could", "them", "see", "other", "than", "then",
            "now", "look", "only", "come", "its", "over", "think", "also", "back", "after",
            "use", "two", "how", "our", "work", "first", "well", "way", "even", "new",
            "want", "because", "any", "these", "give", "day", "most", "us", "hello", "hey",
            "thanks", "thank", "please", "sorry", "love", "happy", "awesome", "great", "nice", "cool",
            "friend", "family", "morning", "night", "today", "tomorrow", "yesterday", "really", "always", "never",
            "maybe", "where", "here", "doing", "going", "coming", "waiting", "calling", "message", "photo",
            "video", "phone", "keyboard", "android", "github", "app", "update", "send", "done", "okay",
            "sure", "fine", "best", "beautiful", "welcome", "congratulations", "birthday", "bro", "sister", "brother",
            "mother", "father", "home", "school", "office", "money", "music", "game", "food", "water",
            "coffee", "sleep", "ready", "busy", "help", "need", "call", "text", "meet", "soon",
            "everyone", "everything", "nothing", "something", "anything", "someone", "understand", "remember", "forget", "believe"
        )

        private val BN_WORDS = listOf(
            "আমি", "তুমি", "আপনি", "আমরা", "আমার", "তোমার", "কেমন", "ভালো", "আছি", "আছে",
            "ধন্যবাদ", "স্বাগতম", "বাংলা", "বাংলাদেশ", "ঢাকা", "ভাই", "আপু", "বন্ধু", "মা", "বাবা",
            "আজ", "কাল", "এখন", "সকাল", "রাত", "দিন", "সময়", "কাজ", "কথা", "ভালোবাসা",
            "ভালোবাসি", "শুভ", "সুন্দর", "দারুণ", "অনেক", "খুব", "একটু", "সবাই", "সব", "হ্যাঁ",
            "না", "আচ্ছা", "ঠিক", "চলো", "যাই", "আসো", "বলো", "করো", "খাবো", "দেখো"
        )

        private val HI_WORDS = listOf(
            "नमस्ते", "आप", "मैं", "हम", "कैसे", "अच्छा", "धन्यवाद", "प्यार", "दोस्त", "भाई",
            "बहन", "घर", "काम", "आज", "कल", "अभी", "सुबह", "रात", "बहुत", "ठीक",
            "हाँ", "नहीं", "क्या", "क्यों", "कहाँ", "समय", "खाना", "पानी", "मदद", "खुशी"
        )

        private val ES_WORDS = listOf(
            "hola", "como", "estas", "gracias", "buenos", "dias", "noches", "amigo", "amor", "familia",
            "bien", "mal", "si", "no", "por", "favor", "que", "donde", "cuando", "ahora",
            "hoy", "manana", "siempre", "nunca", "todo", "nada", "mucho", "tiempo", "casa", "trabajo"
        )

        private val FR_WORDS = listOf(
            "bonjour", "bonsoir", "salut", "merci", "comment", "allez", "vous", "bien", "oui", "non",
            "amour", "ami", "famille", "temps", "aujourd'hui", "demain", "toujours", "jamais", "maison", "travail"
        )

        private val DE_WORDS = listOf(
            "hallo", "guten", "morgen", "abend", "danke", "bitte", "wie", "geht", "gut", "nicht",
            "liebe", "freund", "familie", "heute", "immer", "haus", "arbeit", "zeit", "wasser", "hilfe"
        )

        private val AR_WORDS = listOf(
            "السلام", "عليكم", "مرحبا", "شكرا", "كيف", "حالك", "بخير", "الحمد", "لله", "نعم",
            "لا", "اليوم", "غدا", "الآن", "أحبك", "صديق", "عائلة", "صباح", "مساء", "الخير"
        )

        private val ID_WORDS = listOf(
            "halo", "apa", "kabar", "baik", "terima", "kasih", "sama", "selamat", "pagi", "malam",
            "saya", "kamu", "kita", "tidak", "iya", "bisa", "mau", "hari", "ini", "besok"
        )

        private val TR_WORDS = listOf(
            "merhaba", "nasılsın", "iyiyim", "teşekkürler", "lütfen", "evet", "hayır", "bugün", "yarın", "şimdi",
            "arkadaş", "aile", "günaydın", "akşam", "gece", "sevgi", "güzel", "tamam", "hoşgeldin", "yardım"
        )

        private val DICTIONARIES: Map<String, List<String>> = mapOf(
            "en" to EN_WORDS,
            "bn_probhat" to BN_WORDS,
            "hi" to HI_WORDS,
            "es" to ES_WORDS,
            "fr" to FR_WORDS,
            "de" to DE_WORDS,
            "ar" to AR_WORDS,
            "id" to ID_WORDS,
            "tr" to TR_WORDS
        )
    }
}
