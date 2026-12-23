package com.example.fitgym.data

import androidx.annotation.DrawableRes

data class Plan(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val daysPerWeek: Int,
    val level: String,
    val description: String,
    val split: String,
    val days: List<PlanDay>
)

/** One training day inside a plan: its focus and the library exercises it uses. */
data class PlanDay(
    val name: String,
    val focus: String,
    val exerciseIds: List<Int>
)

data class Muscle(
    val id: String,
    val name: String,
    val note: String,
    @DrawableRes val icon: Int
)

data class Exercise(
    val id: Int,
    val name: String,
    val nameEn: String = "",
    val muscleId: String,
    val setCount: Int,
    val reps: String,
    val equipment: String,
    val level: String,
    val featured: Boolean,
    val steps: List<String>,
    val mistakes: List<String>,
    val tip: String
) {
    val setsLabel: String get() = "$setCount × $reps"
}

/**
 * One set of today's workout. [weight] is always kilograms internally;
 * convert only for display when the user prefers pounds.
 * [actualReps] starts at [targetReps] and is editable per set.
 */
data class WorkoutSet(
    val id: Int,
    val exerciseId: Int,
    val exerciseName: String,
    val setNumber: Int,
    val targetReps: Int,
    val actualReps: Int,
    val weight: Float,
    val done: Boolean = false
) {
    /** Volume contributed by this set (kg × actual reps), 0 until done. */
    val volumeKg: Float
        get() = if (done && weight.isFinite() && weight > 0f && actualReps > 0) {
            weight * actualReps
        } else {
            0f
        }

    /** Backwards-compatible label for screens still reading `detail`. */
    val detail: String
        get() = "مجموعة ${setNumber.toArabicDigitsLabel()} · ${targetReps.toArabicDigitsLabel()} عدّة"

    private fun Int.toArabicDigitsLabel(): String =
        toString().map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")
}

/** Best load and total volume for one exercise inside a finished session. */
data class SessionExerciseBest(
    val exerciseId: Int,
    val exerciseName: String,
    val bestWeightKg: Float,
    val volume: Float
)

/**
 * A finished (or partially finished) workout session kept in the history.
 * [totalVolume] is the real volume in kg × actual reps of done sets.
 * The old field names (finishedAtMillis / doneSets / totalVolumeKg /
 * completionPercent) stay available as aliases below.
 */
data class WorkoutSession(
    val id: Long,
    val finishedAtMillis: Long,
    val planName: String,
    val doneSets: Int,
    val totalSets: Int,
    val totalVolume: Float,
    val exercisesCount: Int = 0,
    val exerciseBests: List<SessionExerciseBest> = emptyList()
) {
    val completionPercent: Int
        get() = if (totalSets <= 0) {
            0
        } else {
            // Long maths so a corrupt huge doneSets cannot overflow Int.
            ((doneSets.coerceAtLeast(0).toLong() * 100L) / totalSets)
                .coerceIn(0L, 100L)
                .toInt()
        }

    // Aliases agreed with the screens team / kept from earlier versions.
    val timestamp: Long get() = finishedAtMillis
    val completedSets: Int get() = doneSets
    val percent: Int get() = completionPercent
    val volume: Float get() = totalVolume
    val totalVolumeKg: Float get() = totalVolume
}

/**
 * User profile and preferences. Weights/heights are stored metric
 * ([bodyWeightKg], [heightCm]); [usePounds] only changes display.
 * [reminderDays] uses Calendar.DAY_OF_WEEK numbers (1 = Sunday … 7 = Saturday),
 * matching util/Reminders.kt and the profile screen chips.
 */
data class UserSettings(
    val name: String = "",
    val bodyWeightKg: Float = 0f,
    val heightCm: Float = 0f,
    val goal: String = "",
    val usePounds: Boolean = false,
    val defaultRestSeconds: Int = 90,
    val reminderEnabled: Boolean = false,
    val reminderDays: Set<Int> = emptySet(),
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0
)

/** Weekly roll-up shown on the home (plans) screen. */
data class WeeklySummary(
    val sessionsThisWeek: Int = 0,
    val doneSetsThisWeek: Int = 0,
    val totalVolumeKgThisWeek: Float = 0f,
    val favoritesCount: Int = 0,
    val currentStreakDays: Int = 0,
    val totalSessions: Int = 0
)

/**
 * Everything persisted locally / carried by a backup file.
 * [workoutSets] is null when a backup carries no in-progress workout
 * (the sets are then regenerated for [selectedPlanId]/[selectedDayIndex]);
 * an empty list means the user deliberately removed every set.
 */
data class GymStateData(
    val sessions: List<WorkoutSession> = emptyList(),
    val favorites: Set<Int> = emptySet(),
    val settings: UserSettings = UserSettings(),
    val selectedPlanId: String = GymData.DEFAULT_PLAN_ID,
    val selectedDayIndex: Int = 0,
    val workoutSets: List<WorkoutSet>? = null
)
