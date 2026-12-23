package com.example.fitgym.util

import com.example.fitgym.data.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Migration from the pre-v3 SharedPreferences format must not lose the
 * user's existing sessions or favorites.
 */
class LegacyDataTest {

    @Test
    fun parseLegacySessions_readsPipeFormat() {
        val raw = "1700000000000|1700000000000|بوش بول ليج · يوم الدفع|18|18|4200.5\n" +
            "1700100000000|1700100000000|بوش بول ليج · يوم السحب|12|18|2600.0"
        val sessions = parseLegacySessions(raw)
        assertEquals(2, sessions.size)
        assertEquals("بوش بول ليج · يوم الدفع", sessions[0].planName)
        assertEquals(18, sessions[0].doneSets)
        assertEquals(18, sessions[0].totalSets)
        assertEquals(4200.5f, sessions[0].totalVolume, 0.001f)
        assertEquals(100, sessions[0].percent)
        // Unknown for legacy sessions.
        assertEquals(0, sessions[0].exercisesCount)
        assertTrue(sessions[0].exerciseBests.isEmpty())
    }

    @Test
    fun parseLegacySessions_skipsMalformedLines() {
        val raw = "\n" +
            "garbage line\n" +
            "1|2|only|three\n" +
            "abc|1700000000000|خطة|1|2|3.0\n" +
            "1700000000000|1700000000000|خطة|1|2|not-a-number\n" +
            "1700000000001|1700000000001|خطة سليمة|2|2|100.0\n"
        val sessions = parseLegacySessions(raw)
        assertEquals(1, sessions.size)
        assertEquals("خطة سليمة", sessions[0].planName)
        assertTrue(parseLegacySessions(null).isEmpty())
        assertTrue(parseLegacySessions("").isEmpty())
    }

    @Test
    fun parseLegacyFavorites_readsCommaIds() {
        assertEquals(setOf(1, 7, 12), parseLegacyFavorites("1,7,12"))
        assertEquals(setOf(1, 7), parseLegacyFavorites("1,1,7"))
        assertEquals(setOf(3), parseLegacyFavorites(" 3 , junk, "))
        assertTrue(parseLegacyFavorites(null).isEmpty())
        assertTrue(parseLegacyFavorites("").isEmpty())
    }

    @Test
    fun legacySessions_roundTripThroughEncoder() {
        val original = parseLegacySessions(
            "1700000000000|1700000000000|خطة · يوم|10|12|1234.5"
        )
        val reparsed = parseLegacySessions(encodeLegacySessions(original))
        assertEquals(original, reparsed)

        // A plan name containing the separator/newline cannot corrupt the
        // line format: the encoder blanks those characters out.
        val tricky = WorkoutSession(
            id = 7L,
            finishedAtMillis = 1700000000000L,
            planName = "خطة|يوم\nثانٍ",
            doneSets = 1,
            totalSets = 2,
            totalVolume = 10f
        )
        val roundTripped = parseLegacySessions(encodeLegacySessions(listOf(tricky)))
        assertEquals(1, roundTripped.size)
        assertEquals("خطة يوم ثانٍ", roundTripped[0].planName)
    }
}
