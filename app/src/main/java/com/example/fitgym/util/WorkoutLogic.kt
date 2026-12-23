package com.example.fitgym.util

import com.example.fitgym.data.Exercise
import com.example.fitgym.data.SessionExerciseBest
import com.example.fitgym.data.UserSettings
import com.example.fitgym.data.WeeklySummary
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.data.WorkoutSet
import java.util.Calendar

/**
 * Pure workout logic (no Android dependencies) so it can be unit-tested
 * on the JVM. GymViewModel delegates to these functions.
 */

/** A load is usable only when finite and positive; anything else is 0 kg. */
internal fun safeWeightKg(weight: Float): Float =
    if (weight.isFinite() && weight > 0f) weight.coerceAtMost(MAX_WEIGHT_KG) else 0f

/** A stored volume is usable only when finite and positive. */
internal fun safeVolumeKg(volume: Float): Float =
    if (volume.isFinite() && volume > 0f) volume else 0f

/** Upper bound for a single set's load, far above any real lift. */
internal const val MAX_WEIGHT_KG = 2_000f

private fun setVolumeKg(set: WorkoutSet): Double =
    safeWeightKg(set.weight).toDouble() * set.actualReps.coerceAtLeast(0)

/** Training volume: Σ weight(kg) × actual reps over done sets only. */
fun workoutVolumeKg(sets: List<WorkoutSet>): Float =
    sets.filter { it.done }.sumOf { setVolumeKg(it) }.toFloat()

/** Per-exercise best load and volume, from done sets only. */
fun exerciseBestsOf(sets: List<WorkoutSet>): List<SessionExerciseBest> =
    sets.filter { it.done }
        .groupBy { it.exerciseId }
        .map { (exerciseId, exerciseSets) ->
            SessionExerciseBest(
                exerciseId = exerciseId,
                exerciseName = exerciseSets.first().exerciseName,
                bestWeightKg = exerciseSets.maxOf { safeWeightKg(it.weight) },
                volume = exerciseSets.sumOf { setVolumeKg(it) }.toFloat()
            )
        }

/**
 * Builds a history session from today's sets, or null when nothing was
 * completed — a zero-progress workout must never be saved.
 */
fun buildSession(
    sets: List<WorkoutSet>,
    id: Long,
    finishedAtMillis: Long,
    planName: String
): WorkoutSession? {
    val doneSets = sets.count { it.done }
    if (doneSets == 0) return null
    val bests = exerciseBestsOf(sets)
    return WorkoutSession(
        id = id,
        finishedAtMillis = finishedAtMillis,
        planName = planName,
        doneSets = doneSets,
        totalSets = sets.size,
        totalVolume = workoutVolumeKg(sets),
        exercisesCount = bests.size,
        exerciseBests = bests
    )
}

/**
 * True when [sets] differ from the freshly generated [baseline] for the
 * current plan/day: any done set, edited weight/reps, or a changed
 * exercise composition (added / removed / replaced / reordered).
 */
fun hasUnsavedProgress(sets: List<WorkoutSet>, baseline: List<WorkoutSet>): Boolean {
    if (sets.size != baseline.size) return true
    return sets.zip(baseline).any { (current, fresh) ->
        current.exerciseId != fresh.exerciseId ||
            current.done ||
            current.weight != fresh.weight ||
            current.actualReps != fresh.actualReps ||
            current.targetReps != fresh.targetReps
    }
}

/** Renumbers sets 1..n inside each exercise, preserving order. */
fun renumberSets(sets: List<WorkoutSet>): List<WorkoutSet> {
    val counters = mutableMapOf<Int, Int>()
    return sets.map { set ->
        val next = (counters[set.exerciseId] ?: 0) + 1
        counters[set.exerciseId] = next
        if (set.setNumber == next) set else set.copy(setNumber = next)
    }
}

private fun nextSetId(sets: List<WorkoutSet>): Int {
    val maxId = sets.maxOfOrNull { it.id } ?: 0
    if (maxId < Int.MAX_VALUE) return maxId + 1
    // A restored set already holds Int.MAX_VALUE: reuse the smallest free
    // positive id instead of overflowing into a negative/duplicate one.
    val usedIds = sets.mapTo(mutableSetOf()) { it.id }
    return generateSequence(1) { it + 1 }.first { it !in usedIds }
}

/**
 * Adds one set. If the exercise is already in the workout the new set goes
 * right after its last set, copying its weight/target; otherwise a first
 * set for [exercise] is appended at the end.
 */
fun addSetTo(sets: List<WorkoutSet>, exercise: Exercise, startingWeightKg: Float): List<WorkoutSet> {
    val existing = sets.filter { it.exerciseId == exercise.id }
    return if (existing.isEmpty()) {
        val target = targetRepsOf(exercise)
        sets + WorkoutSet(
            id = nextSetId(sets),
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            setNumber = 1,
            targetReps = target,
            actualReps = target,
            weight = safeWeightKg(startingWeightKg)
        )
    } else {
        val last = existing.last()
        val newSet = last.copy(
            id = nextSetId(sets),
            weight = safeWeightKg(last.weight),
            setNumber = existing.size + 1,
            actualReps = last.targetReps,
            done = false
        )
        val insertAt = sets.indexOfLast { it.exerciseId == exercise.id } + 1
        renumberSets(sets.toMutableList().apply { add(insertAt, newSet) })
    }
}

/** Appends a full block of sets for an exercise not yet in the workout. */
fun addExerciseBlockTo(
    sets: List<WorkoutSet>,
    exercise: Exercise,
    startingWeightKg: Float
): List<WorkoutSet> {
    if (sets.any { it.exerciseId == exercise.id }) return sets
    val target = targetRepsOf(exercise)
    var id = nextSetId(sets)
    val block = List(exercise.setCount.coerceAtLeast(1)) { index ->
        WorkoutSet(
            id = id++,
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            setNumber = index + 1,
            targetReps = target,
            actualReps = target,
            weight = safeWeightKg(startingWeightKg)
        )
    }
    return sets + block
}

/** Removes one set and renumbers the remaining sets of its exercise. */
fun removeSetFrom(sets: List<WorkoutSet>, setId: Int): List<WorkoutSet> {
    if (sets.none { it.id == setId }) return sets
    return renumberSets(sets.filterNot { it.id == setId })
}

/**
 * Replaces every set of [oldExerciseId] with [newExercise], keeping the
 * position and the number of sets. Weight/reps/done reset to the new
 * exercise's starting values. No-op if the old exercise is absent, the
 * new one is the same, or the new one is already in the workout.
 */
fun replaceExerciseIn(
    sets: List<WorkoutSet>,
    oldExerciseId: Int,
    newExercise: Exercise,
    startingWeightKg: Float
): List<WorkoutSet> {
    if (oldExerciseId == newExercise.id) return sets
    if (sets.none { it.exerciseId == oldExerciseId }) return sets
    if (sets.any { it.exerciseId == newExercise.id }) return sets
    val target = targetRepsOf(newExercise)
    return renumberSets(
        sets.map { set ->
            if (set.exerciseId != oldExerciseId) set else set.copy(
                exerciseId = newExercise.id,
                exerciseName = newExercise.name,
                targetReps = target,
                actualReps = target,
                weight = safeWeightKg(startingWeightKg),
                done = false
            )
        }
    )
}

/**
 * Moves the whole block of [exerciseId] one exercise up or down.
 * No-op at the edges or when the exercise is absent.
 */
fun moveExerciseIn(sets: List<WorkoutSet>, exerciseId: Int, up: Boolean): List<WorkoutSet> {
    // Split into contiguous blocks (one block per exercise in normal use).
    val blocks = mutableListOf<MutableList<WorkoutSet>>()
    for (set in sets) {
        val last = blocks.lastOrNull()
        if (last != null && last.first().exerciseId == set.exerciseId) last.add(set)
        else blocks.add(mutableListOf(set))
    }
    val index = blocks.indexOfFirst { it.first().exerciseId == exerciseId }
    if (index < 0) return sets
    val target = if (up) index - 1 else index + 1
    if (target !in blocks.indices) return sets
    val moved = blocks.removeAt(index)
    blocks.add(target, moved)
    return renumberSets(blocks.flatten())
}

/**
 * Numeric rep target parsed from an exercise's reps label:
 * "10-12" -> 10, "45 ثانية" -> 45, "10 لكل رجل" -> 10,
 * "أكبر عدد" (no number) -> 10.
 */
fun targetRepsOf(exercise: Exercise): Int {
    // Accept Arabic-Indic digits too ("١٠-١٢" -> 10), not only Western ones.
    val westernDigits = exercise.reps.map { ch ->
        when (ch) {
            in '٠'..'٩' -> '0' + (ch - '٠')
            in '۰'..'۹' -> '0' + (ch - '۰')
            else -> ch
        }
    }.joinToString("")
    return Regex("\\d+").find(westernDigits)?.value?.toIntOrNull()?.coerceIn(1, 999) ?: 10
}

/** Clamps settings to sane ranges; non-finite numbers become 0. */
fun sanitizeSettings(settings: UserSettings): UserSettings = settings.copy(
    bodyWeightKg = settings.bodyWeightKg
        .takeIf { it.isFinite() && it > 0f }?.coerceAtMost(1_000f) ?: 0f,
    heightCm = settings.heightCm
        .takeIf { it.isFinite() && it > 0f }?.coerceAtMost(300f) ?: 0f,
    defaultRestSeconds = settings.defaultRestSeconds.coerceIn(5, 900),
    reminderDays = settings.reminderDays.filter { it in 1..7 }.toSet(),
    reminderHour = settings.reminderHour.coerceIn(0, 23),
    reminderMinute = settings.reminderMinute.coerceIn(0, 59)
)

// ---- Statistics ----

/** Start of the current week (Saturday 00:00 local, as in Egypt). */
fun startOfWeekMillis(nowMillis: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = nowMillis
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val daysSinceSaturday = (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7
    calendar.add(Calendar.DAY_OF_YEAR, -daysSinceSaturday)
    return calendar.timeInMillis
}

fun weeklySummaryOf(
    sessions: List<WorkoutSession>,
    favoritesCount: Int,
    nowMillis: Long = System.currentTimeMillis()
): WeeklySummary {
    val weekStart = startOfWeekMillis(nowMillis)
    val thisWeek = sessions.filter { it.finishedAtMillis >= weekStart }
    return WeeklySummary(
        sessionsThisWeek = thisWeek.size,
        doneSetsThisWeek = thisWeek.sumOf { it.doneSets.coerceAtLeast(0) },
        totalVolumeKgThisWeek = thisWeek
            .sumOf { safeVolumeKg(it.totalVolume).toDouble() }.toFloat(),
        favoritesCount = favoritesCount.coerceAtLeast(0),
        currentStreakDays = currentStreakDays(sessions, nowMillis),
        totalSessions = sessions.size
    )
}

/**
 * Total volume for each of the last [weeks] weeks (default 8), oldest
 * first. The label is the week's start date as "day/month" (Western
 * digits; convert with toArabicDigits for display if wanted).
 */
fun weeklyVolumes(
    sessions: List<WorkoutSession>,
    nowMillis: Long = System.currentTimeMillis(),
    weeks: Int = 8
): List<Pair<String, Float>> {
    // Cap the range so a corrupt/huge argument cannot build a giant list.
    val count = weeks.coerceIn(1, 260)
    val currentWeekStart = startOfWeekMillis(nowMillis)
    return (count - 1 downTo 0).map { weeksAgo ->
        val start = Calendar.getInstance().apply {
            timeInMillis = currentWeekStart
            add(Calendar.DAY_OF_YEAR, -7 * weeksAgo)
        }
        val end = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) }
        val volume = sessions
            .filter { it.finishedAtMillis >= start.timeInMillis && it.finishedAtMillis < end.timeInMillis }
            .sumOf { safeVolumeKg(it.totalVolume).toDouble() }
            .toFloat()
        val label = "${start.get(Calendar.DAY_OF_MONTH)}/${start.get(Calendar.MONTH) + 1}"
        label to volume
    }
}

private fun startOfDayMillis(millis: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

/**
 * Consecutive days with at least one session, counting back from today.
 * If today has no session yet the streak is measured from yesterday, so
 * it only breaks after a full missed day.
 */
fun currentStreakDays(
    sessions: List<WorkoutSession>,
    nowMillis: Long = System.currentTimeMillis()
): Int {
    if (sessions.isEmpty()) return 0
    val days = sessions.map { startOfDayMillis(it.finishedAtMillis) }.toSet()
    val cursor = Calendar.getInstance()
    cursor.timeInMillis = startOfDayMillis(nowMillis)
    if (cursor.timeInMillis !in days) {
        cursor.add(Calendar.DAY_OF_YEAR, -1)
        if (cursor.timeInMillis !in days) return 0
    }
    var streak = 0
    while (cursor.timeInMillis in days) {
        streak++
        cursor.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
}

/**
 * All-time best load per exercise across sessions (from each session's
 * stored [SessionExerciseBest] details), with total volume summed.
 * Legacy sessions without exercise details contribute nothing.
 * Sorted by best weight, heaviest first.
 */
fun bestWeightByExercise(sessions: List<WorkoutSession>): List<SessionExerciseBest> =
    sessions.flatMap { it.exerciseBests }
        .filter { it.exerciseId > 0 }
        .groupBy { it.exerciseId }
        .map { (exerciseId, bests) ->
            val heaviest = bests.maxByOrNull { safeWeightKg(it.bestWeightKg) } ?: bests.first()
            SessionExerciseBest(
                exerciseId = exerciseId,
                exerciseName = heaviest.exerciseName,
                bestWeightKg = safeWeightKg(heaviest.bestWeightKg),
                volume = bests.sumOf { safeVolumeKg(it.volume).toDouble() }.toFloat()
            )
        }
        .sortedByDescending { it.bestWeightKg }
