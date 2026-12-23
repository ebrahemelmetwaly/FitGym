package com.example.fitgym.ui.components

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Display-number policy (FitGym v3): western digits (0-9) everywhere in the
 * UI, for consistency with weights. Arabic-Indic input is still accepted in
 * text fields (parsed by `util.parseLocalizedFloat/Int`); this file only
 * normalizes what is *shown*, including strings that come from the data
 * layer with Arabic-Indic digits baked in (plan descriptions, day names,
 * exercise steps, sets labels, Arabic-locale dates).
 */
fun String.westernDigits(): String = map { ch ->
    when (ch) {
        in '٠'..'٩' -> '0' + (ch - '٠') // Arabic-Indic
        in '۰'..'۹' -> '0' + (ch - '۰') // Extended Arabic-Indic
        '٫' -> '.' // Arabic decimal separator
        '٬' -> ',' // Arabic thousands separator
        else -> ch
    }
}.joinToString("")

/** Kilograms are the stored unit; pounds are display-only. */
const val LB_PER_KG: Float = 2.20462f

fun kgToDisplay(kg: Float, usePounds: Boolean): Float =
    if (usePounds) kg * LB_PER_KG else kg

fun displayToKg(value: Float, usePounds: Boolean): Float =
    if (usePounds) value / LB_PER_KG else value

fun weightUnitLabel(usePounds: Boolean): String = if (usePounds) "رطل" else "كجم"

/**
 * Formats a weight already expressed in the display unit: integers without a
 * decimal part, otherwise up to [maxDecimals] trimmed decimals.
 */
fun formatDisplayWeight(value: Float, maxDecimals: Int = 1): String {
    if (value == 0f) return "0"
    val rounded = (value * 10f).roundToInt() / 10f
    if (maxDecimals <= 1 || rounded == value) {
        return if (rounded % 1f == 0f) rounded.toInt().toString()
        else String.format(Locale.US, "%.1f", rounded)
    }
    val two = (value * 100f).roundToInt() / 100f
    return String.format(Locale.US, "%.2f", two).trimEnd('0').trimEnd('.')
}

/** Whole-unit volume for summaries: "1250 كجم" / "2756 رطل". */
fun formatVolumeWithUnit(kg: Float, usePounds: Boolean): String =
    "${kgToDisplay(kg, usePounds).roundToInt()} ${weightUnitLabel(usePounds)}"

/** "8 تمارين" — never "أشكال". Western digits. */
fun exercisesCountLabel(count: Int): String = when (count) {
    0 -> "لا تمارين"
    1 -> "تمرين واحد"
    2 -> "تمرينين"
    in 3..10 -> "$count تمارين"
    else -> "$count تمرين"
}
