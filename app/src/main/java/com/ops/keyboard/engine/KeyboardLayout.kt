package com.ops.keyboard.engine

enum class KeyType {
    CHAR,
    SHIFT,
    BACKSPACE,
    ENTER,
    SPACE,
    SYMBOLS,
    ALPHA,
    SYMBOLS_MORE,
    GLOBE,
    EMOJI
}

data class KeySpec(
    val label: String,
    val output: String = label,
    val type: KeyType = KeyType.CHAR,
    val weight: Float = 1f,
    val popupChars: List<String> = emptyList(),
    val hint: String? = null
)

data class LanguageSpec(
    val id: String,
    val displayName: String,
    val shortName: String,
    val nativeName: String,
    val digits: List<String> = DEFAULT_DIGITS,
    val rowsNormal: List<List<String>>,
    val rowsShifted: List<List<String>>,
    val isPhoneticBangla: Boolean = false,
    val isHangul: Boolean = false,
    val isRtl: Boolean = false,
    val extraPopups: Map<String, List<String>> = emptyMap(),
    val commaChar: String = ",",
    val periodChar: String = ".",
    val currencySymbol: String = "$"
)

val DEFAULT_DIGITS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
val BANGLA_DIGITS = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")
val ARABIC_DIGITS = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")
val HINDI_DIGITS = listOf("१", "२", "३", "४", "५", "६", "७", "८", "९", "०")
val PERSIAN_DIGITS = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰")
val THAI_DIGITS = listOf("๑", "๒", "๓", "๔", "๕", "๖", "๗", "๘", "๙", "๐")

object LanguageRegistry {

    val COMMON_POPUPS: Map<String, List<String>> = mapOf(
        "a" to listOf("á", "à", "â", "ä", "ã", "å", "æ", "ā", "ą"),
        "c" to listOf("ç", "ć", "č"),
        "e" to listOf("é", "è", "ê", "ë", "ē", "ę", "ě"),
        "i" to listOf("í", "ì", "î", "ï", "ī", "ı"),
        "n" to listOf("ñ", "ń", "ň"),
        "o" to listOf("ó", "ò", "ô", "ö", "õ", "ø", "œ", "ō"),
        "s" to listOf("ß", "ś", "š", "ş"),
        "u" to listOf("ú", "ù", "û", "ü", "ū", "ů"),
        "y" to listOf("ý", "ÿ"),
        "z" to listOf("ź", "ż", "ž"),
        "g" to listOf("ğ", "ģ"),
        "l" to listOf("ł"),
        "1" to listOf("¹", "½", "⅓", "¼", "⅛"),
        "2" to listOf("²", "⅔"),
        "3" to listOf("³", "¾", "⅜"),
        "4" to listOf("⁴"),
        "0" to listOf("⁰", "°", "∅"),
        "?" to listOf("¿"),
        "!" to listOf("¡"),
        "." to listOf("…", ",", "!", "?", ";", ":", "-", "।"),
        "," to listOf(";", ":", "،", "、", "'", "\""),
        "-" to listOf("–", "—", "_", "·")
    )

    private fun qwertyNormal() = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    private fun qwertyShifted() = listOf(
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
        listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
        listOf("Z", "X", "C", "V", "B", "N", "M")
    )

    val ALL_LANGUAGES: List<LanguageSpec> = listOf(
        LanguageSpec(
            id = "en",
            displayName = "English (US)",
            shortName = "EN",
            nativeName = "English",
            rowsNormal = qwertyNormal(),
            rowsShifted = qwertyShifted(),
            currencySymbol = "$"
        ),
        LanguageSpec(
            id = "bn_phonetic",
            displayName = "Bangla (Phonetic / Avro)",
            shortName = "বাংলা",
            nativeName = "বাংলা (ফোনেটিক)",
            digits = BANGLA_DIGITS,
            rowsNormal = qwertyNormal(),
            rowsShifted = qwertyShifted(),
            isPhoneticBangla = true,
            periodChar = "।",
            currencySymbol = "৳"
        ),
        LanguageSpec(
            id = "bn_probhat",
            displayName = "Bangla (Probhat Layout)",
            shortName = "প্রভাত",
            nativeName = "বাংলা (প্রভাত)",
            digits = BANGLA_DIGITS,
            rowsNormal = listOf(
                listOf("দ", "ূ", "ী", "র", "ট", "এ", "ু", "ি", "ও", "প"),
                listOf("া", "স", "ড", "ত", "গ", "হ", "জ", "ক", "ল"),
                listOf("য়", "শ", "চ", "আ", "ব", "ন", "ম", "্")
            ),
            rowsShifted = listOf(
                listOf("ধ", "ঊ", "ঈ", "ড়", "ঠ", "ঐ", "উ", "ই", "ঔ", "ফ"),
                listOf("অ", "ষ", "ঢ", "থ", "ঘ", "ঃ", "ঝ", "খ", "ং"),
                listOf("য", "স", "ছ", "ঋ", "ভ", "ণ", "ঙ", "ঁ")
            ),
            extraPopups = mapOf(
                "া" to listOf("আ", "অ"),
                "ি" to listOf("ই", "ঈ", "ী"),
                "ু" to listOf("উ", "ঊ", "ূ"),
                "র" to listOf("ড়", "ঢ়", "ৃ", "ৎ"),
                "ক" to listOf("খ", "ক্ষ"),
                "জ" to listOf("ঝ", "জ্ঞ"),
                "ন" to listOf("ণ", "ঙ", "ঞ"),
                "স" to listOf("শ", "ষ", "ঃ"),
                "এ" to listOf("ে", "ৈ", "ঐ"),
                "ও" to listOf("ো", "ৌ", "ঔ")
            ),
            periodChar = "।",
            currencySymbol = "৳"
        ),
        LanguageSpec(
            id = "hi",
            displayName = "Hindi (Devanagari)",
            shortName = "हिन्दी",
            nativeName = "हिन्दी",
            digits = HINDI_DIGITS,
            rowsNormal = listOf(
                listOf("ौ", "ै", "ा", "ी", "ू", "ब", "ह", "ग", "द", "ज"),
                listOf("ो", "े", "्", "ि", "ु", "प", "र", "क", "त", "च"),
                listOf("ं", "म", "न", "व", "ल", "स", "य", "ट", "ड")
            ),
            rowsShifted = listOf(
                listOf("औ", "ऐ", "आ", "ई", "ऊ", "भ", "ङ", "घ", "ध", "झ"),
                listOf("ओ", "ए", "अ", "इ", "उ", "फ", "ऱ", "ख", "थ", "छ"),
                listOf("ँ", "ण", "ञ", "ष", "श", "क्ष", "त्र", "ठ", "ढ")
            ),
            periodChar = "।",
            currencySymbol = "₹"
        ),
        LanguageSpec(
            id = "ar",
            displayName = "Arabic",
            shortName = "عربي",
            nativeName = "العربية",
            digits = ARABIC_DIGITS,
            rowsNormal = listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
                listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
                listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")
            ),
            rowsShifted = listOf(
                listOf("َ", "ً", "ُ", "ٌ", "لإ", "إ", "‘", "÷", "×", "؛", "د"),
                listOf("ِ", "ٍ", "]", "[", "لأ", "أ", "ـ", "،", "/", ":", "ذ"),
                listOf("ْ", "ّ", "}", "{", "لآ", "آ", "’", ",", ".", "؟")
            ),
            isRtl = true,
            commaChar = "،",
            periodChar = ".",
            currencySymbol = "﷼"
        ),
        LanguageSpec(
            id = "ur",
            displayName = "Urdu",
            shortName = "اردو",
            nativeName = "اردو",
            digits = ARABIC_DIGITS,
            rowsNormal = listOf(
                listOf("ق", "و", "ع", "ر", "ت", "ے", "ء", "ی", "ہ", "پ"),
                listOf("ا", "س", "د", "ف", "گ", "ح", "ج", "ک", "ل"),
                listOf("ز", "خ", "چ", "ط", "ب", "ن", "م")
            ),
            rowsShifted = listOf(
                listOf("ض", "ص", "غ", "ڑ", "ٹ", "ث", "ذ", "ڈ", "ھ", "ژ"),
                listOf("آ", "ش", "ڈ", "ظ", "ؤ", "ئ", "خ", "خ", "ۃ"),
                listOf("ں", "ء", "ے", "ۃ", "ؤ", "غ", "ظ")
            ),
            isRtl = true,
            commaChar = "،",
            periodChar = "۔",
            currencySymbol = "₨"
        ),
        LanguageSpec(
            id = "fa",
            displayName = "Persian (Farsi)",
            shortName = "فارسی",
            nativeName = "فارسی",
            digits = PERSIAN_DIGITS,
            rowsNormal = listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
                listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ"),
                listOf("ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و", "چ")
            ),
            rowsShifted = listOf(
                listOf("َ", "ً", "ُ", "ٌ", "ِ", "ٍ", "ْ", "ّ", "]", "[", "ژ"),
                listOf("ء", "ئ", "ؤ", "أ", "إ", "آ", "ة", "«", "»", ":", "؛"),
                listOf("ك", "ي", "أ", "،", "؟", "!", "-", "_", "‌")
            ),
            isRtl = true,
            commaChar = "،",
            currencySymbol = "﷼"
        ),
        LanguageSpec(
            id = "es",
            displayName = "Spanish",
            shortName = "ES",
            nativeName = "Español",
            rowsNormal = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ñ"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            ),
            rowsShifted = listOf(
                listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "Ñ"),
                listOf("Z", "X", "C", "V", "B", "N", "M")
            ),
            currencySymbol = "€"
        ),
        LanguageSpec(
            id = "fr",
            displayName = "French (AZERTY)",
            shortName = "FR",
            nativeName = "Français",
            rowsNormal = listOf(
                listOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m"),
                listOf("w", "x", "c", "v", "b", "n", "'")
            ),
            rowsShifted = listOf(
                listOf("A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P"),
                listOf("Q", "S", "D", "F", "G", "H", "J", "K", "L", "M"),
                listOf("W", "X", "C", "V", "B", "N", "?")
            ),
            currencySymbol = "€"
        ),
        LanguageSpec(
            id = "de",
            displayName = "German (QWERTZ)",
            shortName = "DE",
            nativeName = "Deutsch",
            rowsNormal = listOf(
                listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ö", "ä"),
                listOf("y", "x", "c", "v", "b", "n", "m")
            ),
            rowsShifted = listOf(
                listOf("Q", "W", "E", "R", "T", "Z", "U", "I", "O", "P", "Ü"),
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "Ö", "Ä"),
                listOf("Y", "X", "C", "V", "B", "N", "M")
            ),
            currencySymbol = "€"
        ),
        LanguageSpec(
            id = "pt",
            displayName = "Portuguese",
            shortName = "PT",
            nativeName = "Português",
            rowsNormal = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ç"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            ),
            rowsShifted = listOf(
                listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "Ç"),
                listOf("Z", "X", "C", "V", "B", "N", "M")
            ),
            currencySymbol = "R$"
        ),
        LanguageSpec(
            id = "it",
            displayName = "Italian",
            shortName = "IT",
            nativeName = "Italiano",
            rowsNormal = qwertyNormal(),
            rowsShifted = qwertyShifted(),
            currencySymbol = "€"
        ),
        LanguageSpec(
            id = "ru",
            displayName = "Russian",
            shortName = "RU",
            nativeName = "Русский",
            rowsNormal = listOf(
                listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
                listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
                listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю")
            ),
            rowsShifted = listOf(
                listOf("Й", "Ц", "У", "К", "Е", "Н", "Г", "Ш", "Щ", "З", "Х"),
                listOf("Ф", "Ы", "В", "А", "П", "Р", "О", "Л", "Д", "Ж", "Э"),
                listOf("Я", "Ч", "С", "М", "И", "Т", "Ъ", "Б", "Ю")
            ),
            currencySymbol = "₽"
        ),
        LanguageSpec(
            id = "uk",
            displayName = "Ukrainian",
            shortName = "UK",
            nativeName = "Українська",
            rowsNormal = listOf(
                listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
                listOf("ф", "і", "в", "а", "п", "р", "о", "л", "д", "ж", "є"),
                listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю")
            ),
            rowsShifted = listOf(
                listOf("Й", "Ц", "У", "К", "Е", "Н", "Г", "Ш", "Щ", "З", "Х"),
                listOf("Ф", "І", "В", "А", "П", "Р", "О", "Л", "Д", "Ж", "Є"),
                listOf("Я", "Ч", "С", "М", "И", "Т", "Ї", "Б", "Ю")
            ),
            currencySymbol = "₴"
        ),
        LanguageSpec(
            id = "tr",
            displayName = "Turkish",
            shortName = "TR",
            nativeName = "Türkçe",
            rowsNormal = listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i"),
                listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç")
            ),
            rowsShifted = listOf(
                listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "Ğ", "Ü"),
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "Ş", "İ"),
                listOf("Z", "X", "C", "V", "B", "N", "M", "Ö", "Ç")
            ),
            currencySymbol = "₺"
        ),
        LanguageSpec(
            id = "id",
            displayName = "Indonesian / Melayu",
            shortName = "ID",
            nativeName = "Bahasa Indonesia",
            rowsNormal = qwertyNormal(),
            rowsShifted = qwertyShifted(),
            currencySymbol = "Rp"
        ),
        LanguageSpec(
            id = "vi",
            displayName = "Vietnamese",
            shortName = "VI",
            nativeName = "Tiếng Việt",
            rowsNormal = qwertyNormal(),
            rowsShifted = qwertyShifted(),
            extraPopups = mapOf(
                "a" to listOf("à", "á", "ả", "ã", "ạ", "ă", "ằ", "ắ", "â", "ầ", "ấ"),
                "d" to listOf("đ", "Đ"),
                "e" to listOf("è", "é", "ẻ", "ẽ", "ẹ", "ê", "ề", "ế", "ể", "ễ", "ệ"),
                "i" to listOf("ì", "í", "ỉ", "ĩ", "ị"),
                "o" to listOf("ò", "ó", "ỏ", "õ", "ọ", "ô", "ồ", "ố", "ơ", "ờ", "ớ"),
                "u" to listOf("ù", "ú", "ủ", "ũ", "ụ", "ư", "ừ", "ứ", "ử", "ữ", "ự"),
                "y" to listOf("ỳ", "ý", "ỷ", "ỹ", "ỵ")
            ),
            currencySymbol = "₫"
        ),
        LanguageSpec(
            id = "pl",
            displayName = "Polish",
            shortName = "PL",
            nativeName = "Polski",
            rowsNormal = qwertyNormal(),
            rowsShifted = qwertyShifted(),
            currencySymbol = "zł"
        ),
        LanguageSpec(
            id = "el",
            displayName = "Greek",
            shortName = "EL",
            nativeName = "Ελληνικά",
            rowsNormal = listOf(
                listOf(";", "ς", "ε", "ρ", "τ", "υ", "θ", "ι", "ο", "π"),
                listOf("α", "σ", "δ", "φ", "γ", "η", "ξ", "κ", "λ"),
                listOf("ζ", "χ", "ψ", "ω", "β", "ν", "μ")
            ),
            rowsShifted = listOf(
                listOf(":", "Σ", "Ε", "Ρ", "Τ", "Υ", "Θ", "Ι", "Ο", "Π"),
                listOf("Α", "Σ", "Δ", "Φ", "Γ", "Η", "Ξ", "Κ", "Λ"),
                listOf("Ζ", "Χ", "Ψ", "Ω", "Β", "Ν", "Μ")
            ),
            currencySymbol = "€"
        ),
        LanguageSpec(
            id = "ko",
            displayName = "Korean (Hangul)",
            shortName = "한국어",
            nativeName = "한국어",
            rowsNormal = listOf(
                listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ", "ㅐ", "ㅔ"),
                listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ"),
                listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅠ", "ㅜ", "ㅡ")
            ),
            rowsShifted = listOf(
                listOf("ㅃ", "ㅉ", "ㄸ", "ㄲ", "ㅆ", "ㅛ", "ㅕ", "ㅑ", "ㅒ", "ㅖ"),
                listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ"),
                listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅠ", "ㅜ", "ㅡ")
            ),
            isHangul = true,
            currencySymbol = "₩"
        ),
        LanguageSpec(
            id = "ja",
            displayName = "Japanese (Hiragana)",
            shortName = "日本語",
            nativeName = "日本語 (かな)",
            rowsNormal = listOf(
                listOf("あ", "い", "う", "え", "お", "か", "き", "く", "け", "こ"),
                listOf("さ", "し", "す", "せ", "そ", "た", "ち", "つ", "て", "と"),
                listOf("な", "に", "ぬ", "ね", "の", "は", "ひ", "ふ", "へ", "ほ")
            ),
            rowsShifted = listOf(
                listOf("ま", "み", "む", "め", "も", "や", "ゆ", "よ", "わ", "を"),
                listOf("ら", "り", "る", "れ", "ろ", "ん", "が", "ぎ", "ぐ", "げ"),
                listOf("ご", "ざ", "じ", "ず", "だ", "ば", "ぱ", "っ", "ー", "。")
            ),
            commaChar = "、",
            periodChar = "。",
            currencySymbol = "¥"
        ),
        LanguageSpec(
            id = "th",
            displayName = "Thai",
            shortName = "ไทย",
            nativeName = "ภาษาไทย",
            digits = THAI_DIGITS,
            rowsNormal = listOf(
                listOf("ๆ", "ไ", "ำ", "พ", "ะ", "ั", "ี", "ร", "น", "ย", "บ"),
                listOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า", "ส", "ว", "ง"),
                listOf("ผ", "ป", "แ", "อ", "ิ", "ื", "ท", "ม", "ใ", "ฝ")
            ),
            rowsShifted = listOf(
                listOf("๐", "ฎ", "ฑ", "ธ", "ํ", "๊", "ณ", "ฯ", "ญ", "ฐ", "ฅ"),
                listOf("ฤ", "ฆ", "ฏ", "โ", "ฌ", "็", "๋", "ษ", "ศ", "ซ", "ฉ"),
                listOf("ฮ", "ฺ", "์", "ฒ", "ฬ", "ฦ", "ภ", "ถ", "ค", "ต")
            ),
            currencySymbol = "฿"
        ),
        LanguageSpec(
            id = "as",
            displayName = "Assamese",
            shortName = "অসমীয়া",
            nativeName = "অসমীয়া",
            digits = BANGLA_DIGITS,
            rowsNormal = listOf(
                listOf("দ", "ূ", "ী", "ৰ", "ট", "এ", "ু", "ি", "ও", "প"),
                listOf("া", "স", "ড", "ত", "গ", "হ", "জ", "ক", "ল"),
                listOf("ৱ", "শ", "চ", "আ", "ব", "ন", "ম", "্")
            ),
            rowsShifted = listOf(
                listOf("ধ", "ঊ", "ঈ", "ড়", "ঠ", "ঐ", "উ", "ই", "ঔ", "ফ"),
                listOf("অ", "ষ", "ঢ", "থ", "ঘ", "ঃ", "ঝ", "খ", "ং"),
                listOf("য", "স", "ছ", "ঋ", "ভ", "ণ", "ঙ", "ঁ")
            ),
            periodChar = "।",
            currencySymbol = "₹"
        ),
        LanguageSpec(
            id = "ta",
            displayName = "Tamil",
            shortName = "தமிழ்",
            nativeName = "தமிழ்",
            rowsNormal = listOf(
                listOf("அ", "ஆ", "இ", "ஈ", "உ", "ஊ", "எ", "ஏ", "ஐ", "ஒ"),
                listOf("க", "ங", "ச", "ஞ", "ட", "ண", "த", "ந", "ப", "ம"),
                listOf("ய", "ர", "ல", "வ", "ழ", "ள", "ற", "ன", "்")
            ),
            rowsShifted = listOf(
                listOf("ஓ", "ஔ", "ா", "ி", "ீ", "ு", "ூ", "ெ", "ே", "ை"),
                listOf("ொ", "ோ", "ௌ", "ஃ", "ஜ", "ஷ", "ஸ", "ஹ", "க்ஷ", "ஸ்ரீ"),
                listOf("ய", "ர", "ல", "வ", "ழ", "ள", "ற", "ன", "।")
            ),
            currencySymbol = "₹"
        ),
        LanguageSpec(
            id = "te",
            displayName = "Telugu",
            shortName = "తెలుగు",
            nativeName = "తెలుగు",
            rowsNormal = listOf(
                listOf("అ", "ఆ", "ఇ", "ఈ", "ఉ", "ఊ", "ఎ", "ఏ", "ఐ", "ఒ"),
                listOf("క", "ఖ", "గ", "ఘ", "చ", "జ", "ట", "డ", "ణ", "త"),
                listOf("ద", "ధ", "న", "ప", "బ", "మ", "య", "ర", "ల", "వ")
            ),
            rowsShifted = listOf(
                listOf("ఓ", "ఔ", "ా", "ి", "ీ", "ు", "ూ", "ె", "ే", "ై"),
                listOf("ొ", "ో", "ౌ", "్", "శ", "ష", "స", "హ", "ళ", "క్ష"),
                listOf("ం", "ః", "ృ", "ఫ", "భ", "ఛ", "ఝ", "ఠ", "ఢ", "థ")
            ),
            currencySymbol = "₹"
        )
    )

    fun byId(id: String): LanguageSpec =
        ALL_LANGUAGES.firstOrNull { it.id == id } ?: ALL_LANGUAGES.first()

    fun symbolsPage1(currency: String = "$"): List<List<String>> = listOf(
        listOf("@", "#", currency, "%", "&", "-", "+", "(", ")", "/"),
        listOf("*", "\"", "'", ":", ";", "!", "?", "_", "~", "`"),
        listOf("\\", "|", "=", "<", ">", "[", "]", "{", "}")
    )

    val SYMBOLS_PAGE_2: List<List<String>> = listOf(
        listOf("€", "£", "¥", "৳", "₹", "¢", "₩", "₽", "₺", "°"),
        listOf("^", "•", "√", "π", "÷", "×", "¶", "∆", "§", "©"),
        listOf("®", "™", "✓", "★", "♥", "♦", "♣", "♠", "…")
    )
}
