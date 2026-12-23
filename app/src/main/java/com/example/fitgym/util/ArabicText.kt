package com.example.fitgym.util

fun String.toArabicDigits(): String =
    map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun Int.toArabicDigits(): String = toString().toArabicDigits()

private val WHITESPACE_REGEX = Regex("\\s+")
private val LOCALIZED_NUMBER_REGEX = Regex("-?\\d+(\\.\\d*)?|-?\\.\\d+")

/** "8 تمارين" — exercise count with correct Arabic pluralisation. */
fun exercisesCountLabel(count: Int): String {
    val safeCount = count.coerceAtLeast(0)
    return when (safeCount) {
        1 -> "تمرين واحد"
        2 -> "تمرينين"
        in 3..10 -> "$safeCount تمارين"
        else -> "$safeCount تمرين"
    }
}

/** Kept name for existing screens; now says تمارين, not أشكال. */

/**
 * Normalises Arabic text for search: unifies ة/ه, ي/ى, إ/أ/آ/ٱ/ا (and ؤ/و, ئ/ي),
 * strips diacritics (تشكيل) and tatweel (تطويل), converts Arabic-Indic
 * digits to Western digits, lowercases Latin letters and collapses spaces.
 * Apply to both the query and the searched text.
 */
fun normalizeArabic(text: String): String {
    val builder = StringBuilder(text.length)
    for (ch in text) {
        when {
            // Tatweel (U+0640) and diacritics (U+064B..U+065F, U+0670, U+06D6..U+06ED): drop.
            ch == '\u0640' || ch in '\u064B'..'\u065F' || ch == '\u0670' || ch in '\u06D6'..'\u06ED' -> Unit
            ch == 'ة' -> builder.append('ه')
            ch == 'ى' || ch == 'ئ' -> builder.append('ي')
            ch == 'إ' || ch == 'أ' || ch == 'آ' || ch == 'ٱ' -> builder.append('ا')
            ch == 'ؤ' -> builder.append('و')
            ch in '٠'..'٩' -> builder.append('0' + (ch - '٠'))
            ch in '۰'..'۹' -> builder.append('0' + (ch - '۰'))
            else -> builder.append(ch.lowercaseChar())
        }
    }
    return builder.toString().trim().replace(WHITESPACE_REGEX, " ")
}

/**
 * Parses a number typed with Arabic or Western digits, accepting the Arabic
 * decimal separator (٫), a comma or a dot as the decimal mark, and Arabic
 * thousands separators (٬) / spaces. Returns null for anything unparseable.
 * Examples: "١٢٫٥" -> 12.5f, "12,5" -> 12.5f, "١٬٢٠٠" -> 1200f.
 */
fun parseLocalizedFloat(text: String): Float? {
    val cleaned = buildString {
        for (ch in text.trim()) {
            when {
                ch in '٠'..'٩' -> append('0' + (ch - '٠'))
                ch in '۰'..'۹' -> append('0' + (ch - '۰'))
                ch == '٫' || ch == ',' -> append('.')
                ch == '٬' || ch == ' ' || ch == '\u00A0' -> Unit
                ch == '−' || ch == '–' -> append('-')
                else -> append(ch)
            }
        }
    }
    if (cleaned.isEmpty() || cleaned == "." || cleaned == "-" || cleaned == "-.") return null
    // Reject things like "1.2.3" or "12kg" instead of silently truncating.
    if (!cleaned.matches(LOCALIZED_NUMBER_REGEX)) return null
    return cleaned.toFloatOrNull()?.takeIf { it.isFinite() }
}

/**
 * Integer version of [parseLocalizedFloat]: "١٢" -> 12, "12,0" -> 12.
 * A fractional part is truncated toward zero ("12,9" -> 12).
 */
fun parseLocalizedInt(text: String): Int? =
    parseLocalizedFloat(text)?.let { value ->
        if (value > Int.MAX_VALUE || value < Int.MIN_VALUE) null else value.toInt()
    }
