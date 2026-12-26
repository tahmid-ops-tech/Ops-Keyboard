package com.ops.keyboard.engine

/**
 * Lightweight offline Avro-style Bangla phonetic transliteration engine.
 * Combines a fast common-word table with rule-based consonant + kar + juktoborno conversion.
 */
object BanglaPhoneticEngine {

    private val COMMON_WORDS: Map<String, String> = mapOf(
        "ami" to "আমি",
        "amra" to "আমরা",
        "amar" to "আমার",
        "amader" to "আমাদের",
        "amake" to "আমাকে",
        "amakey" to "আমাকে",
        "tumi" to "তুমি",
        "tomra" to "তোমরা",
        "tomar" to "তোমার",
        "tomader" to "তোমাদের",
        "tomake" to "তোমাকে",
        "tui" to "তুই",
        "tor" to "তোর",
        "apni" to "আপনি",
        "apnar" to "আপনার",
        "apnara" to "আপনারা",
        "she" to "সে",
        "se" to "সে",
        "tar" to "তার",
        "tara" to "তারা",
        "tader" to "তাদের",
        "eta" to "এটা",
        "eita" to "এইটা",
        "ota" to "ওটা",
        "sheta" to "সেটা",
        "ki" to "কি",
        "kivabe" to "কিভাবে",
        "keno" to "কেন",
        "kothay" to "কোথায়",
        "kobe" to "কবে",
        "kokhon" to "কখন",
        "ke" to "কে",
        "kar" to "কার",
        "kemon" to "কেমন",
        "kmn" to "কেমন",
        "valo" to "ভালো",
        "bhalo" to "ভালো",
        "bhalobashi" to "ভালোবাসি",
        "valobashi" to "ভালোবাসি",
        "bhalobasha" to "ভালোবাসা",
        "valobasha" to "ভালোবাসা",
        "ache" to "আছে",
        "acho" to "আছো",
        "achi" to "আছি",
        "achen" to "আছেন",
        "nai" to "নাই",
        "nei" to "নেই",
        "na" to "না",
        "hya" to "হ্যাঁ",
        "ha" to "হ্যাঁ",
        "han" to "হ্যাঁ",
        "ji" to "জী",
        "ok" to "ওকে",
        "acha" to "আচ্ছা",
        "accha" to "আচ্ছা",
        "dhonnobad" to "ধন্যবাদ",
        "dhonyobad" to "ধন্যবাদ",
        "shukriya" to "শুকরিয়া",
        "assalamualaikum" to "আসসালামু আলাইকুম",
        "salam" to "সালাম",
        "walaikum" to "ওয়ালাইকুম",
        "alhamdulillah" to "আলহামদুলিল্লাহ",
        "inshallah" to "ইনশাআল্লাহ",
        "mashallah" to "মাশাআল্লাহ",
        "subhanallah" to "সুবহানাল্লাহ",
        "allahu" to "আল্লাহু",
        "allah" to "আল্লাহ",
        "dua" to "দোয়া",
        "doya" to "দোয়া",
        "khoda" to "খোদা",
        "bangla" to "বাংলা",
        "bangladesh" to "বাংলাদেশ",
        "dhaka" to "ঢাকা",
        "chattogram" to "চট্টগ্রাম",
        "sylhet" to "সিলেট",
        "rajshahi" to "রাজশাহী",
        "khulna" to "খুলনা",
        "barishal" to "বরিশাল",
        "bhai" to "ভাই",
        "vai" to "ভাই",
        "apu" to "আপু",
        "bon" to "বোন",
        "baba" to "বাবা",
        "ma" to "মা",
        "maa" to "মা",
        "bondhu" to "বন্ধু",
        "dost" to "দোস্ত",
        "manush" to "মানুষ",
        "shob" to "সব",
        "sob" to "সব",
        "sobai" to "সবাই",
        "shobai" to "সবাই",
        "onek" to "অনেক",
        "khub" to "খুব",
        "ektu" to "একটু",
        "ekhon" to "এখন",
        "ekhoni" to "এখনি",
        "aj" to "আজ",
        "ajke" to "আজকে",
        "kal" to "কাল",
        "kalke" to "কালকে",
        "shokal" to "সকাল",
        "sokal" to "সকাল",
        "rat" to "রাত",
        "ratri" to "রাত্রি",
        "din" to "দিন",
        "bikal" to "বিকাল",
        "sondha" to "সন্ধ্যা",
        "somoy" to "সময়",
        "shomoy" to "সময়",
        "kaj" to "কাজ",
        "kotha" to "কথা",
        "bolchi" to "বলছি",
        "bolo" to "বলো",
        "bolbo" to "বলবো",
        "bole" to "বলে",
        "koro" to "করো",
        "korchi" to "করছি",
        "korbo" to "করবো",
        "korte" to "করতে",
        "kore" to "করে",
        "korle" to "করলে",
        "khabo" to "খাবো",
        "khai" to "খাই",
        "kheyecho" to "খেয়েছো",
        "khabar" to "খাবার",
        "jabo" to "যাবো",
        "jai" to "যাই",
        "jao" to "যাও",
        "jacchi" to "যাচ্ছি",
        "asho" to "আসো",
        "ashchi" to "আসছি",
        "ashbo" to "আসবো",
        "dekho" to "দেখো",
        "dekhchi" to "দেখছি",
        "dekhte" to "দেখতে",
        "dekha" to "দেখা",
        "shuno" to "শোনো",
        "parbo" to "পারবো",
        "pari" to "পারি",
        "parba" to "পারবা",
        "lagbe" to "লাগবে",
        "lage" to "লাগে",
        "chai" to "চাই",
        "chao" to "চাও",
        "hobe" to "হবে",
        "hoy" to "হয়",
        "hoyeche" to "হয়েছে",
        "holo" to "হলো",
        "thak" to "থাক",
        "thako" to "থাকো",
        "thakbe" to "থাকবে",
        "basha" to "বাসা",
        "bari" to "বাড়ি",
        "ghor" to "ঘর",
        "pani" to "পানি",
        "cha" to "চা",
        "bhat" to "ভাত",
        "mach" to "মাছ",
        "dim" to "ডিম",
        "taka" to "টাকা",
        "poisha" to "পয়সা",
        "phone" to "ফোন",
        "mobile" to "মোবাইল",
        "message" to "মেসেজ",
        "video" to "ভিডিও",
        "photo" to "ফটো",
        "chobi" to "ছবি",
        "gaan" to "গান",
        "gan" to "গান",
        "bohi" to "বই",
        "boi" to "বই",
        "school" to "স্কুল",
        "college" to "কলেজ",
        "office" to "অফিস",
        "sundor" to "সুন্দর",
        "shundor" to "সুন্দর",
        "darun" to "দারুণ",
        "osthir" to "অস্থির",
        "moja" to "মজা",
        "mojar" to "মজার",
        "kharap" to "খারাপ",
        "kosto" to "কষ্ট",
        "dukkho" to "দুঃখ",
        "sorry" to "সরি",
        "shubho" to "শুভ",
        "shuvo" to "শুভ",
        "jonmodin" to "জন্মদিন",
        "eid" to "ঈদ",
        "mubarak" to "মোবারক",
        "notun" to "নতুন",
        "purono" to "পুরোনো",
        "boro" to "বড়",
        "choto" to "ছোট",
        "beshi" to "বেশি",
        "kom" to "কম",
        "thik" to "ঠিক",
        "vul" to "ভুল",
        "ekta" to "একটা",
        "duita" to "দুইটা",
        "tinta" to "তিনটা",
        "nam" to "নাম",
        "naam" to "নাম",
        "proshno" to "প্রশ্ন",
        "uttor" to "উত্তর",
        "khela" to "খেলা",
        "cricket" to "ক্রিকেট",
        "football" to "ফুটবল",
        "khobor" to "খবর",
        "bazar" to "বাজার",
        "rasta" to "রাস্তা",
        "gari" to "গাড়ি",
        "akash" to "আকাশ",
        "brishti" to "বৃষ্টি",
        "bristi" to "বৃষ্টি",
        "gorom" to "গরম",
        "thanda" to "ঠান্ডা",
        "swapno" to "স্বপ্ন",
        "mon" to "মন",
        "hridoy" to "হৃদয়",
        "jibon" to "জীবন",
        "shanti" to "শান্তি",
        "hashi" to "হাসি",
        "kanna" to "কান্না",
        "poth" to "পথ",
        "desh" to "দেশ",
        "probhat" to "প্রভাত",
        "bidesh" to "বিদেশ",
        "dada" to "দাদা",
        "didi" to "দিদি",
        "mama" to "মামা",
        "chacha" to "চাচা",
        "khala" to "খালা",
        "fupu" to "ফুপু",
        "kaka" to "কাকা"
    )

    private val CONSONANTS: List<Pair<String, String>> = listOf(
        "ksh" to "ক্ষ",
        "kh" to "খ",
        "gh" to "ঘ",
        "ng" to "ঙ",
        "chh" to "ছ",
        "ch" to "চ",
        "jh" to "ঝ",
        "ny" to "ঞ",
        "th" to "থ",
        "dh" to "ধ",
        "ph" to "ফ",
        "bh" to "ভ",
        "sh" to "শ",
        "Sh" to "ষ",
        "Th" to "ঠ",
        "Dh" to "ঢ",
        "Ng" to "ং",
        "Rh" to "ঢ়",
        "k" to "ক",
        "g" to "গ",
        "c" to "চ",
        "j" to "জ",
        "J" to "ঝ",
        "T" to "ট",
        "D" to "ড",
        "N" to "ণ",
        "t" to "ত",
        "d" to "দ",
        "n" to "ন",
        "p" to "প",
        "f" to "ফ",
        "b" to "ব",
        "v" to "ভ",
        "m" to "ম",
        "z" to "য",
        "y" to "য়",
        "r" to "র",
        "R" to "ড়",
        "l" to "ল",
        "s" to "স",
        "S" to "শ",
        "h" to "হ",
        "w" to "ও"
    )

    private val VOWELS_INDEP: List<Pair<String, String>> = listOf(
        "oi" to "ঐ",
        "ou" to "ঔ",
        "aa" to "আ",
        "ee" to "ঈ",
        "oo" to "উ",
        "ri" to "ঋ",
        "o" to "অ",
        "a" to "আ",
        "i" to "ই",
        "I" to "ঈ",
        "u" to "উ",
        "U" to "ঊ",
        "e" to "এ",
        "O" to "ও"
    )

    private val VOWELS_KAR: List<Pair<String, String>> = listOf(
        "oi" to "ৈ",
        "ou" to "ৌ",
        "aa" to "া",
        "ee" to "ী",
        "oo" to "ু",
        "ri" to "ৃ",
        "a" to "া",
        "i" to "ি",
        "I" to "ী",
        "u" to "ু",
        "U" to "ূ",
        "e" to "ে",
        "O" to "ো",
        "o" to "" // inherent vowel
    )

    fun transliterate(input: String): String {
        if (input.isEmpty()) return ""
        val lower = input.lowercase()
        COMMON_WORDS[lower]?.let { return it }

        val sb = StringBuilder()
        var i = 0
        var prevWasConsonant = false

        while (i < input.length) {
            val c = input[i]
            // Digits to Bangla
            if (c in '0'..'9') {
                sb.append(BANGLA_DIGITS[c - '0'])
                prevWasConsonant = false
                i++
                continue
            }
            if (c == '.') {
                sb.append('।')
                prevWasConsonant = false
                i++
                continue
            }
            if (c == '^') {
                sb.append('ঁ')
                prevWasConsonant = false
                i++
                continue
            }
            if (c == ':') {
                sb.append('ঃ')
                prevWasConsonant = false
                i++
                continue
            }

            // Try matching consonant
            val consMatch = CONSONANTS.firstOrNull { (k, _) ->
                input.startsWith(k, startIndex = i)
            }
            if (consMatch != null) {
                if (prevWasConsonant) {
                    // Add hasanta for consonant clusters (e.g. "kto" -> "ক্ত")
                    sb.append('্')
                }
                sb.append(consMatch.second)
                i += consMatch.first.length
                prevWasConsonant = true
                continue
            }

            // Try matching vowel (kar if preceded by consonant, else independent)
            val table = if (prevWasConsonant) VOWELS_KAR else VOWELS_INDEP
            val vowelMatch = table.firstOrNull { (k, _) ->
                input.startsWith(k, startIndex = i)
            }
            if (vowelMatch != null) {
                sb.append(vowelMatch.second)
                i += vowelMatch.first.length
                prevWasConsonant = false
                continue
            }

            sb.append(c)
            prevWasConsonant = false
            i++
        }

        return sb.toString()
    }

    fun getCandidates(roman: String): List<String> {
        if (roman.isEmpty()) return emptyList()
        val results = linkedSetOf<String>()
        val lower = roman.lowercase()
        COMMON_WORDS[lower]?.let { results.add(it) }
        val converted = transliterate(roman)
        if (converted.isNotEmpty()) results.add(converted)

        // Prefix suggestions from common words
        val prefixes = COMMON_WORDS.entries
            .filter { it.key.startsWith(lower) && it.key != lower }
            .take(3)
            .map { it.value }
        results.addAll(prefixes)

        // Always keep raw English as final option
        results.add(roman)
        return results.take(3).toList()
    }
}
