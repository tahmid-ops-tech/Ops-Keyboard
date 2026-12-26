package com.ops.keyboard.engine

/**
 * Simple Korean 2-set Hangul Jamo composer.
 * Composes standalone choseong + jungseong (+ jongseong) into precomposed Hangul syllables.
 */
object HangulComposer {
    private val CHOSEONG = listOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )
    private val JUNGSEONG = listOf(
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ', 'ㅙ',
        'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    )
    private val JONGSEONG = listOf(
        '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ', 'ㄻ', 'ㄼ',
        'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ',
        'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    fun isJamo(ch: Char): Boolean = ch in CHOSEONG || ch in JUNGSEONG

    /**
     * Given the character immediately before the cursor and the newly typed jamo,
     * returns a replacement string (length 1 means merge with previous char, length 0/null means just append).
     */
    fun combine(prev: Char?, incoming: Char): Pair<Int, String>? {
        if (prev == null) return null

        // Case 1: prev is consonant (choseong), incoming is vowel (jungseong)
        val choIdx = CHOSEONG.indexOf(prev)
        val jungIdx = JUNGSEONG.indexOf(incoming)
        if (choIdx >= 0 && jungIdx >= 0) {
            val code = 0xAC00 + (choIdx * 21 + jungIdx) * 28
            return 1 to code.toChar().toString()
        }

        // Case 2: prev is already a composed Hangul syllable
        if (prev.code in 0xAC00..0xD7A3) {
            val sIdx = prev.code - 0xAC00
            val c = sIdx / (21 * 28)
            val v = (sIdx % (21 * 28)) / 28
            val t = sIdx % 28

            // If no final consonant yet and incoming can be jongseong
            if (t == 0) {
                val jongIdx = JONGSEONG.indexOf(incoming)
                if (jongIdx > 0) {
                    val code = 0xAC00 + (c * 21 + v) * 28 + jongIdx
                    return 1 to code.toChar().toString()
                }
            } else if (jungIdx >= 0) {
                // Split final consonant into next syllable's choseong
                val finalChar = JONGSEONG[t]
                val nextCho = CHOSEONG.indexOf(finalChar)
                if (nextCho >= 0) {
                    val first = (0xAC00 + (c * 21 + v) * 28).toChar()
                    val second = (0xAC00 + (nextCho * 21 + jungIdx) * 28).toChar()
                    return 1 to "$first$second"
                }
            }
        }

        return null
    }
}
