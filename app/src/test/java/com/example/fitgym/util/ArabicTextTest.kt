package com.example.fitgym.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArabicTextTest {

    @Test
    fun exercisesCountLabel_usesTamarinNotAshkal() {
        assertEquals("0 تمرين", exercisesCountLabel(0))
        assertEquals("تمرين واحد", exercisesCountLabel(1))
        assertEquals("تمرينين", exercisesCountLabel(2))
        assertEquals("3 تمارين", exercisesCountLabel(3))
        assertEquals("10 تمارين", exercisesCountLabel(10))
        assertEquals("11 تمرين", exercisesCountLabel(11))
        assertEquals("48 تمرين", exercisesCountLabel(48))
    }

    @Test
    fun normalizeArabic_unifiesLetters() {
        assertEquals("مدرسه", normalizeArabic("مدرسة"))
        assertEquals("علي", normalizeArabic("على"))
        assertEquals("احمد ابراهيم ايه", normalizeArabic("أحمد إبراهيم آيه"))
        assertEquals(normalizeArabic("ضغط بار مستوي"), normalizeArabic("ضغط بار مستوى"))
        assertEquals("مومن سايل", normalizeArabic("مؤمن سائل"))
        assertEquals("الاسلام", normalizeArabic("ٱلإسلام"))
    }

    @Test
    fun normalizeArabic_stripsDiacriticsAndTatweel() {
        assertEquals("ضغط", normalizeArabic("ضَغْط"))
        assertEquals("تمرين", normalizeArabic("تمريـــن"))
        assertEquals("سكوات", normalizeArabic("سْكوات"))
    }

    @Test
    fun normalizeArabic_digitsCaseAndSpaces() {
        assertEquals("bench 12", normalizeArabic("  Bench   ١٢ "))
        // Eastern Arabic-Indic digits (۰۱۲…) normalise the same way.
        assertEquals("bench 12", normalizeArabic("Bench ۱۲"))
        assertEquals("", normalizeArabic("   "))
    }

    @Test
    fun parseLocalizedFloat_acceptsArabicDigitsAndSeparators() {
        assertEquals(12.5f, parseLocalizedFloat("١٢٫٥")!!, 0.001f)
        assertEquals(12.5f, parseLocalizedFloat("12,5")!!, 0.001f)
        assertEquals(12.5f, parseLocalizedFloat("12.5")!!, 0.001f)
        assertEquals(1200f, parseLocalizedFloat("١٬٢٠٠")!!, 0.001f)
        assertEquals(40f, parseLocalizedFloat(" ٤٠ ")!!, 0.001f)
        assertEquals(0.5f, parseLocalizedFloat("٫٥")!!, 0.001f)
    }

    @Test
    fun parseLocalizedFloat_rejectsJunk() {
        assertNull(parseLocalizedFloat(""))
        assertNull(parseLocalizedFloat("abc"))
        assertNull(parseLocalizedFloat("12kg"))
        assertNull(parseLocalizedFloat("1.2.3"))
        assertNull(parseLocalizedFloat("-"))
        assertNull(parseLocalizedFloat("."))
        assertNull(parseLocalizedFloat("-."))
    }

    @Test
    fun parseLocalizedInt_acceptsArabicDigits() {
        assertEquals(12, parseLocalizedInt("١٢"))
        assertEquals(12, parseLocalizedInt("12,0"))
        assertEquals(12, parseLocalizedInt("12,9")) // truncates toward zero
        assertEquals(0, parseLocalizedInt("٠"))
        assertNull(parseLocalizedInt("عدات"))
        assertNull(parseLocalizedInt(""))
    }

    @Test
    fun toArabicDigits_convertsOnlyWesternDigits() {
        assertEquals("٤٨ تمرين", "48 تمرين".toArabicDigits())
        assertEquals("٩٠", 90.toArabicDigits())
        assertEquals("abc", "abc".toArabicDigits())
    }
}
