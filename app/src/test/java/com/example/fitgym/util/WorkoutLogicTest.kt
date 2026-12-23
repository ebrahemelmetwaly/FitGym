package com.example.fitgym.util

import com.example.fitgym.data.GymData
import com.example.fitgym.data.SessionExerciseBest
import com.example.fitgym.data.UserSettings
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.data.WorkoutSet
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutLogicTest {

    private fun set(
        id: Int,
        exerciseId: Int = 1,
        setNumber: Int = 1,
        targetReps: Int = 10,
        actualReps: Int = 10,
        weight: Float = 40f,
        done: Boolean = false
    ) = WorkoutSet(
        id = id,
        exerciseId = exerciseId,
        exerciseName = "تمرين $exerciseId",
        setNumber = setNumber,
        targetReps = targetReps,
        actualReps = actualReps,
        weight = weight,
        done = done
    )

    private fun session(
        id: Long,
        finishedAtMillis: Long,
        volume: Float,
        doneSets: Int = 3,
        bests: List<SessionExerciseBest> = emptyList()
    ) = WorkoutSession(
        id = id,
        finishedAtMillis = finishedAtMillis,
        planName = "خطة",
        doneSets = doneSets,
        totalSets = doneSets,
        totalVolume = volume,
        exercisesCount = bests.size,
        exerciseBests = bests
    )

    private fun millis(year: Int, month: Int, day: Int, hour: Int = 12): Long {
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month - 1, day, hour, 0, 0)
        return calendar.timeInMillis
    }

    // ---- Volume & session building ----

    @Test
    fun volume_isWeightTimesActualReps_ofDoneSetsOnly() {
        val sets = listOf(
            set(id = 1, weight = 40f, actualReps = 10, done = true),
            set(id = 2, weight = 40f, actualReps = 8, done = true),
            set(id = 3, weight = 100f, actualReps = 10, done = false)
        )
        assertEquals(40f * 10 + 40f * 8, workoutVolumeKg(sets), 0.001f)
    }

    @Test
    fun buildSession_rejectsZeroProgress() {
        val sets = listOf(set(id = 1, done = false), set(id = 2, done = false))
        assertNull(buildSession(sets, id = 1L, finishedAtMillis = 1000L, planName = "خطة"))
        assertNull(buildSession(emptyList(), id = 1L, finishedAtMillis = 1000L, planName = "خطة"))
    }

    @Test
    fun buildSession_savesBodyweightSession_evenWithZeroVolume() {
        // Zero-progress rejection is about done sets, not volume: a done
        // bodyweight set (0 kg) still makes a real, saveable session.
        val sets = listOf(set(id = 1, weight = 0f, actualReps = 12, done = true))
        val built = buildSession(sets, id = 2L, finishedAtMillis = 2000L, planName = "خطة")
        assertNotNull(built)
        assertEquals(0f, built!!.totalVolume, 0.001f)
        assertEquals(1, built.doneSets)
        assertEquals(100, built.percent)
    }

    @Test
    fun buildSession_computesVolumeCountsAndBests() {
        val sets = listOf(
            set(id = 1, exerciseId = 1, weight = 40f, actualReps = 10, done = true),
            set(id = 2, exerciseId = 1, setNumber = 2, weight = 50f, actualReps = 6, done = true),
            set(id = 3, exerciseId = 7, weight = 60f, actualReps = 8, done = true),
            set(id = 4, exerciseId = 7, setNumber = 2, weight = 60f, actualReps = 8, done = false)
        )
        val built = buildSession(sets, id = 9L, finishedAtMillis = 1234L, planName = "بوش")
        assertNotNull(built)
        built!!
        assertEquals(3, built.doneSets)
        assertEquals(3, built.completedSets)
        assertEquals(4, built.totalSets)
        assertEquals(75, built.percent)
        assertEquals(40f * 10 + 50f * 6 + 60f * 8, built.totalVolume, 0.001f)
        assertEquals(built.totalVolume, built.volume, 0.001f)
        assertEquals(built.totalVolume, built.totalVolumeKg, 0.001f)
        assertEquals(1234L, built.timestamp)
        assertEquals(2, built.exercisesCount)
        val bench = built.exerciseBests.first { it.exerciseId == 1 }
        assertEquals(50f, bench.bestWeightKg, 0.001f)
        assertEquals(40f * 10 + 50f * 6, bench.volume, 0.001f)
    }

    @Test
    fun hasUnsavedProgress_detectsEditsAndCustomisation() {
        val baseline = GymData.workoutSetsFor("ppl", 0)
        assertFalse(hasUnsavedProgress(baseline, baseline))
        assertTrue(hasUnsavedProgress(baseline.mapIndexed { i, s ->
            if (i == 0) s.copy(done = true) else s
        }, baseline))
        assertTrue(hasUnsavedProgress(baseline.mapIndexed { i, s ->
            if (i == 0) s.copy(weight = s.weight + 2.5f) else s
        }, baseline))
        assertTrue(hasUnsavedProgress(baseline.mapIndexed { i, s ->
            if (i == 0) s.copy(actualReps = s.actualReps - 1) else s
        }, baseline))
        assertTrue(hasUnsavedProgress(baseline.drop(1), baseline))
        // Reordering whole exercise blocks (same size) is also progress.
        val firstExerciseId = baseline.first().exerciseId
        val reordered = baseline.filter { it.exerciseId != firstExerciseId } +
            baseline.filter { it.exerciseId == firstExerciseId }
        assertTrue(hasUnsavedProgress(reordered, baseline))
    }

    // ---- Customisation ----

    @Test
    fun addSet_appendsAfterExistingSetsWithRenumbering() {
        val exercise = GymData.exerciseById(1)!!
        val sets = listOf(
            set(id = 1, exerciseId = 1, setNumber = 1, weight = 45f),
            set(id = 2, exerciseId = 1, setNumber = 2, weight = 45f),
            set(id = 3, exerciseId = 2, setNumber = 1)
        )
        val updated = addSetTo(sets, exercise, startingWeightKg = 40f)
        assertEquals(4, updated.size)
        // New set sits right after exercise 1's block, numbered 3, copying weight.
        assertEquals(1, updated[2].exerciseId)
        assertEquals(3, updated[2].setNumber)
        assertEquals(45f, updated[2].weight, 0.001f)
        assertFalse(updated[2].done)
        assertEquals(updated[2].targetReps, updated[2].actualReps)
        assertEquals(2, updated[3].exerciseId)
    }

    @Test
    fun addSet_newExerciseAppendsFirstSet() {
        val exercise = GymData.exerciseById(7)!!
        val updated = addSetTo(listOf(set(id = 5)), exercise, startingWeightKg = 60f)
        assertEquals(2, updated.size)
        assertEquals(7, updated[1].exerciseId)
        assertEquals(1, updated[1].setNumber)
        assertEquals(60f, updated[1].weight, 0.001f)
        assertTrue(updated[1].id > 5)
    }

    @Test
    fun addExerciseBlock_appendsFullNumberedBlock_andRefusesDuplicates() {
        val exercise = GymData.exerciseById(7)!! // squat, setCount = 4
        val existing = listOf(set(id = 5, exerciseId = 1, setNumber = 1))
        val updated = addExerciseBlockTo(existing, exercise, startingWeightKg = 60f)
        assertEquals(1 + exercise.setCount, updated.size)
        val block = updated.drop(1)
        assertTrue(block.all { it.exerciseId == 7 && it.weight == 60f && !it.done })
        assertEquals((1..exercise.setCount).toList(), block.map { it.setNumber })
        assertTrue(block.all { it.actualReps == it.targetReps })
        assertEquals(updated.size, updated.map { it.id }.distinct().size)
        assertTrue(block.all { it.id > 5 })
        // Adding an exercise that is already in the workout is a no-op.
        assertEquals(updated, addExerciseBlockTo(updated, exercise, startingWeightKg = 60f))
    }

    @Test
    fun removeSet_renumbersRemainingSets() {
        val sets = listOf(
            set(id = 1, setNumber = 1),
            set(id = 2, setNumber = 2),
            set(id = 3, setNumber = 3)
        )
        val updated = removeSetFrom(sets, setId = 2)
        assertEquals(listOf(1, 3), updated.map { it.id })
        assertEquals(listOf(1, 2), updated.map { it.setNumber })
        assertEquals(sets, removeSetFrom(sets, setId = 99))
    }

    @Test
    fun replaceExercise_keepsPositionAndCount_resetsProgress() {
        val replacement = GymData.exerciseById(2)!!
        val sets = listOf(
            set(id = 1, exerciseId = 1, setNumber = 1, weight = 40f, done = true),
            set(id = 2, exerciseId = 1, setNumber = 2, weight = 40f, done = true),
            set(id = 3, exerciseId = 9, setNumber = 1)
        )
        val updated = replaceExerciseIn(sets, oldExerciseId = 1, replacement, startingWeightKg = 16f)
        assertEquals(listOf(2, 2, 9), updated.map { it.exerciseId })
        assertEquals(listOf(1, 2, 1), updated.map { it.setNumber })
        assertTrue(updated.take(2).all { !it.done && it.weight == 16f })
        assertEquals(replacement.name, updated[0].exerciseName)
        // No-ops: same exercise, absent old exercise, already-present new one.
        assertEquals(sets, replaceExerciseIn(sets, 1, GymData.exerciseById(1)!!, 40f))
        assertEquals(sets, replaceExerciseIn(sets, 99, replacement, 16f))
        assertEquals(sets, replaceExerciseIn(sets, 1, GymData.exerciseById(9)!!, 12f))
    }

    @Test
    fun moveExercise_swapsWholeBlocks() {
        val sets = listOf(
            set(id = 1, exerciseId = 1, setNumber = 1),
            set(id = 2, exerciseId = 1, setNumber = 2),
            set(id = 3, exerciseId = 2, setNumber = 1),
            set(id = 4, exerciseId = 3, setNumber = 1)
        )
        assertEquals(
            listOf(2, 1, 1, 3),
            moveExerciseIn(sets, exerciseId = 2, up = true).map { it.exerciseId }
        )
        assertEquals(
            listOf(2, 1, 1, 3),
            moveExerciseIn(sets, exerciseId = 1, up = false).map { it.exerciseId }
        )
        // Edges and absent exercise are no-ops.
        assertEquals(sets, moveExerciseIn(sets, exerciseId = 1, up = true))
        assertEquals(sets, moveExerciseIn(sets, exerciseId = 3, up = false))
        assertEquals(sets, moveExerciseIn(sets, exerciseId = 99, up = true))
    }

    @Test
    fun targetReps_parsesLabels() {
        assertEquals(10, targetRepsOf(GymData.exerciseById(1)!!))  // "10-12"
        assertEquals(45, targetRepsOf(GymData.exerciseById(13)!!)) // "45 ثانية"
        assertEquals(10, targetRepsOf(GymData.exerciseById(6)!!))  // "أكبر عدد"
        assertEquals(10, targetRepsOf(GymData.exerciseById(25)!!)) // "10 لكل رجل"
    }

    @Test
    fun sanitizeSettings_clampsRanges() {
        val sanitized = sanitizeSettings(
            UserSettings(
                bodyWeightKg = -5f,
                heightCm = Float.NaN,
                defaultRestSeconds = 10_000,
                reminderDays = setOf(0, 1, 7, 8),
                reminderHour = 25,
                reminderMinute = -3
            )
        )
        assertEquals(0f, sanitized.bodyWeightKg, 0.001f)
        assertEquals(0f, sanitized.heightCm, 0.001f)
        assertEquals(900, sanitized.defaultRestSeconds)
        assertEquals(setOf(1, 7), sanitized.reminderDays)
        assertEquals(23, sanitized.reminderHour)
        assertEquals(0, sanitized.reminderMinute)

        val lower = sanitizeSettings(
            UserSettings(
                bodyWeightKg = Float.POSITIVE_INFINITY,
                defaultRestSeconds = 1,
                reminderMinute = 99
            )
        )
        assertEquals(0f, lower.bodyWeightKg, 0.001f)
        assertEquals(5, lower.defaultRestSeconds)
        assertEquals(59, lower.reminderMinute)
    }

    // ---- Statistics ----

    @Test
    fun weeklySummary_countsOnlyCurrentWeekFromSaturday() {
        // Wednesday 2026-12-23; the week started Saturday 2026-12-19.
        val now = millis(2026, 12, 23)
        val sessions = listOf(
            session(id = 1, finishedAtMillis = millis(2026, 12, 20), volume = 1000f, doneSets = 10),
            session(id = 2, finishedAtMillis = millis(2026, 12, 19, hour = 1), volume = 500f, doneSets = 5),
            session(id = 3, finishedAtMillis = millis(2026, 12, 18), volume = 9999f, doneSets = 99)
        )
        val summary = weeklySummaryOf(sessions, favoritesCount = 4, nowMillis = now)
        assertEquals(2, summary.sessionsThisWeek)
        assertEquals(15, summary.doneSetsThisWeek)
        assertEquals(1500f, summary.totalVolumeKgThisWeek, 0.001f)
        assertEquals(4, summary.favoritesCount)
        assertEquals(3, summary.totalSessions)
    }

    @Test
    fun weeklyVolumes_returnsLastEightWeeksOldestFirst() {
        val now = millis(2026, 12, 23) // Wednesday; week start Sat 2026-12-19
        val sessions = listOf(
            session(id = 1, finishedAtMillis = millis(2026, 12, 21), volume = 100f),
            session(id = 2, finishedAtMillis = millis(2026, 12, 13), volume = 50f), // previous week
            session(id = 3, finishedAtMillis = millis(2026, 9, 1), volume = 777f)   // too old
        )
        val volumes = weeklyVolumes(sessions, nowMillis = now)
        assertEquals(8, volumes.size)
        assertEquals("19/12", volumes.last().first)
        assertEquals(100f, volumes.last().second, 0.001f)
        assertEquals("12/12", volumes[6].first)
        assertEquals(50f, volumes[6].second, 0.001f)
        assertTrue(volumes.dropLast(2).all { it.second == 0f })
        // A non-positive week count still returns the current week.
        assertEquals(1, weeklyVolumes(sessions, nowMillis = now, weeks = 0).size)
    }

    @Test
    fun currentStreakDays_countsConsecutiveDays() {
        val now = millis(2026, 12, 23)
        val threeDays = listOf(
            session(id = 1, finishedAtMillis = millis(2026, 12, 23, hour = 8), volume = 1f),
            session(id = 2, finishedAtMillis = millis(2026, 12, 22), volume = 1f),
            session(id = 3, finishedAtMillis = millis(2026, 12, 21), volume = 1f),
            session(id = 4, finishedAtMillis = millis(2026, 12, 19), volume = 1f) // gap on 20th
        )
        assertEquals(3, currentStreakDays(threeDays, now))

        // No session today yet: streak still alive from yesterday.
        val fromYesterday = listOf(
            session(id = 1, finishedAtMillis = millis(2026, 12, 22), volume = 1f),
            session(id = 2, finishedAtMillis = millis(2026, 12, 21), volume = 1f)
        )
        assertEquals(2, currentStreakDays(fromYesterday, now))

        // Last session two days ago: streak broken. Empty history: zero.
        assertEquals(
            0,
            currentStreakDays(
                listOf(session(id = 1, finishedAtMillis = millis(2026, 12, 21), volume = 1f)),
                now
            )
        )
        assertEquals(0, currentStreakDays(emptyList(), now))

        // Two sessions on the same day count once.
        val sameDay = listOf(
            session(id = 1, finishedAtMillis = millis(2026, 12, 23, hour = 8), volume = 1f),
            session(id = 2, finishedAtMillis = millis(2026, 12, 23, hour = 20), volume = 1f)
        )
        assertEquals(1, currentStreakDays(sameDay, now))

        // The streak crosses a month boundary (31 Dec -> 1 Jan).
        val newYear = millis(2027, 1, 1)
        val acrossMonths = listOf(
            session(id = 1, finishedAtMillis = millis(2026, 12, 31), volume = 1f),
            session(id = 2, finishedAtMillis = millis(2026, 12, 30), volume = 1f)
        )
        assertEquals(2, currentStreakDays(acrossMonths, newYear))
    }

    @Test
    fun bestWeightByExercise_aggregatesAcrossSessions() {
        val sessions = listOf(
            session(
                id = 1, finishedAtMillis = millis(2026, 12, 20), volume = 900f,
                bests = listOf(
                    SessionExerciseBest(1, "ضغط بار مستوي", 40f, 400f),
                    SessionExerciseBest(7, "سكوات", 60f, 500f)
                )
            ),
            session(
                id = 2, finishedAtMillis = millis(2026, 12, 22), volume = 600f,
                bests = listOf(SessionExerciseBest(1, "ضغط بار مستوي", 50f, 600f))
            ),
            // Legacy session without details contributes nothing.
            session(id = 3, finishedAtMillis = millis(2026, 12, 10), volume = 100f)
        )
        val bests = bestWeightByExercise(sessions)
        assertEquals(2, bests.size)
        assertEquals(7, bests[0].exerciseId) // heaviest first
        assertEquals(60f, bests[0].bestWeightKg, 0.001f)
        assertEquals(1, bests[1].exerciseId)
        assertEquals(50f, bests[1].bestWeightKg, 0.001f)
        assertEquals(1000f, bests[1].volume, 0.001f)
    }
}
