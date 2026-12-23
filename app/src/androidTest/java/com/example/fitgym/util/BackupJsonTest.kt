package com.example.fitgym.util

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.fitgym.data.GymStateData
import com.example.fitgym.data.SessionExerciseBest
import com.example.fitgym.data.UserSettings
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.data.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Backup JSON round-trip. This lives in androidTest because BackupJson uses
 * Android's org.json, which is only a throwing stub in local JVM tests.
 */
@RunWith(AndroidJUnit4::class)
class BackupJsonTest {

    private fun sampleState() = GymStateData(
        sessions = listOf(
            WorkoutSession(
                id = 1700000000000L,
                finishedAtMillis = 1700000000000L,
                planName = "بوش بول ليج · يوم الدفع",
                doneSets = 18,
                totalSets = 18,
                totalVolume = 4200.5f,
                exercisesCount = 1,
                exerciseBests = listOf(
                    SessionExerciseBest(1, "ضغط بار مستوي", 50f, 700f)
                )
            )
        ),
        favorites = setOf(1, 7, 12),
        settings = UserSettings(
            name = "يوسف",
            bodyWeightKg = 80.5f,
            heightCm = 175f,
            goal = "بناء عضلات",
            usePounds = true,
            defaultRestSeconds = 120,
            reminderEnabled = true,
            reminderDays = setOf(2, 4, 6),
            reminderHour = 18,
            reminderMinute = 30
        ),
        selectedPlanId = "arnold",
        selectedDayIndex = 1,
        workoutSets = listOf(
            WorkoutSet(
                id = 1,
                exerciseId = 1,
                exerciseName = "ضغط بار مستوي",
                setNumber = 1,
                targetReps = 10,
                actualReps = 9,
                weight = 42.5f,
                done = true
            )
        )
    )

    @Test
    fun encodeDecode_roundTripsFullState() {
        val original = sampleState()
        val decoded = BackupJson.decode(BackupJson.encode(original, exportedAtMillis = 123L))
        assertNotNull(decoded)
        assertEquals(original, decoded)
    }

    @Test
    fun decode_rejectsJunkAndNewerVersions() {
        assertNull(BackupJson.decode("not json"))
        assertNull(BackupJson.decode("{}"))
        assertNull(BackupJson.decode("""{"version": 99, "sessions": []}"""))
    }

    @Test
    fun decode_distinguishesMissingFromEmptyWorkoutSets() {
        // No workoutSets key: progress is regenerated for the plan/day.
        val withoutSets = BackupJson.decode(
            """{"version": 3, "selectedPlanId": "ppl", "selectedDayIndex": 0}"""
        )
        assertNotNull(withoutSets)
        assertNull(withoutSets!!.workoutSets)

        // An explicit empty list means the user removed every set.
        val emptySets = BackupJson.decode(
            """{"version": 3, "selectedPlanId": "ppl", "workoutSets": []}"""
        )
        assertNotNull(emptySets)
        assertTrue(emptySets!!.workoutSets!!.isEmpty())
    }
}
