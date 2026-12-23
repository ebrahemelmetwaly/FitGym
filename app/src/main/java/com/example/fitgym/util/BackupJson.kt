package com.example.fitgym.util

import com.example.fitgym.data.GymData
import com.example.fitgym.data.GymStateData
import com.example.fitgym.data.SessionExerciseBest
import com.example.fitgym.data.UserSettings
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.data.WorkoutSet
import org.json.JSONArray
import org.json.JSONObject

/**
 * Versioned JSON (version 3) for local persistence and backup export/import,
 * using Android's built-in org.json — no extra libraries.
 *
 * NOTE: org.json is an Android framework class; in local JVM unit tests it
 * is only a stub that throws. The pure logic around it (legacy migration
 * parsing in LegacyData.kt, settings sanitising and all workout maths in
 * WorkoutLogic.kt) is unit-tested; this encode/decode layer is kept thin
 * and symmetric, and should be covered by an instrumented test if needed.
 *
 * Schema:
 * {
 *   "version": 3, "exportedAtMillis": …,
 *   "selectedPlanId": "ppl", "selectedDayIndex": 0,
 *   "favorites": [exerciseId, …],
 *   "settings": { name, bodyWeightKg, heightCm, goal, usePounds,
 *                 defaultRestSeconds, reminderEnabled, reminderDays[],
 *                 reminderHour, reminderMinute },
 *   "sessions": [{ id, finishedAtMillis, planName, doneSets, totalSets,
 *                  totalVolume, exercisesCount,
 *                  exerciseBests: [{exerciseId, exerciseName,
 *                                   bestWeightKg, volume}] }],
 *   "workoutSets": [{ id, exerciseId, exerciseName, setNumber, targetReps,
 *                     actualReps, weight, done }]   // in-progress workout
 * }
 */
object BackupJson {

    const val CURRENT_VERSION = 3

    fun encode(state: GymStateData, exportedAtMillis: Long = System.currentTimeMillis()): String {
        val root = JSONObject()
        root.put("version", CURRENT_VERSION)
        root.put("exportedAtMillis", exportedAtMillis)
        root.put("selectedPlanId", state.selectedPlanId)
        root.put("selectedDayIndex", state.selectedDayIndex)
        root.put("favorites", JSONArray().apply { state.favorites.sorted().forEach { put(it) } })
        root.put("settings", encodeSettings(state.settings))
        root.put("sessions", JSONArray().apply { state.sessions.forEach { put(encodeSession(it)) } })
        state.workoutSets?.let { sets ->
            root.put("workoutSets", JSONArray().apply { sets.forEach { put(encodeSet(it)) } })
        }
        return root.toString(2)
    }

    /**
     * Decodes a backup/state JSON, or returns null when the text is not a
     * recognisable FitGym backup (bad JSON, newer version, no known keys).
     * Individual malformed entries are skipped rather than failing all.
     */
    fun decode(json: String): GymStateData? {
        val root = try {
            JSONObject(json)
        } catch (_: Exception) {
            return null
        }
        // A present version must be one we understand; a missing version is
        // tolerated only for pre-versioning exports with recognisable keys.
        if (root.has("version")) {
            val version = root.optInt("version", -1)
            if (version !in 1..CURRENT_VERSION) return null
        }
        // Require at least one known key holding the right JSON type.
        // Without this, "{}" / {"version":3} / {"sessions":"junk"} would
        // decode to an empty state and importing it would wipe user data.
        val hasKnownKeys = root.optJSONArray("sessions") != null ||
            root.optJSONArray("favorites") != null ||
            root.optJSONObject("settings") != null ||
            root.optJSONArray("workoutSets") != null ||
            root.opt("selectedPlanId") is String
        if (!hasKnownKeys) return null

        return GymStateData(
            sessions = decodeSessions(root.optJSONArray("sessions")),
            favorites = decodeIntSet(root.optJSONArray("favorites")),
            settings = sanitizeSettings(decodeSettings(root.optJSONObject("settings"))),
            selectedPlanId = root.optString("selectedPlanId", GymData.DEFAULT_PLAN_ID)
                .ifBlank { GymData.DEFAULT_PLAN_ID },
            selectedDayIndex = root.optInt("selectedDayIndex", 0),
            // Only a real array counts: "workoutSets":null (or junk) means
            // "no in-progress workout carried", not "all sets removed".
            workoutSets = root.optJSONArray("workoutSets")?.let { decodeSets(it) }
        )
    }

    private fun encodeSettings(settings: UserSettings): JSONObject = JSONObject().apply {
        put("name", settings.name)
        put("bodyWeightKg", safeJsonDouble(settings.bodyWeightKg))
        put("heightCm", safeJsonDouble(settings.heightCm))
        put("goal", settings.goal)
        put("usePounds", settings.usePounds)
        put("defaultRestSeconds", settings.defaultRestSeconds)
        put("reminderEnabled", settings.reminderEnabled)
        put("reminderDays", JSONArray().apply { settings.reminderDays.sorted().forEach { put(it) } })
        put("reminderHour", settings.reminderHour)
        put("reminderMinute", settings.reminderMinute)
    }

    private fun decodeSettings(obj: JSONObject?): UserSettings {
        if (obj == null) return UserSettings()
        return UserSettings(
            name = obj.optString("name", ""),
            bodyWeightKg = obj.optDouble("bodyWeightKg", 0.0).toFloat(),
            heightCm = obj.optDouble("heightCm", 0.0).toFloat(),
            goal = obj.optString("goal", ""),
            usePounds = obj.optBoolean("usePounds", false),
            defaultRestSeconds = obj.optInt("defaultRestSeconds", 90),
            reminderEnabled = obj.optBoolean("reminderEnabled", false),
            reminderDays = decodeIntSet(obj.optJSONArray("reminderDays")),
            reminderHour = obj.optInt("reminderHour", 18),
            reminderMinute = obj.optInt("reminderMinute", 0)
        )
    }

    private fun encodeSession(session: WorkoutSession): JSONObject = JSONObject().apply {
        put("id", session.id)
        put("finishedAtMillis", session.finishedAtMillis)
        put("planName", session.planName)
        put("doneSets", session.doneSets)
        put("totalSets", session.totalSets)
        put("totalVolume", safeJsonDouble(session.totalVolume))
        put("exercisesCount", session.exercisesCount)
        put("exerciseBests", JSONArray().apply {
            session.exerciseBests.forEach { best ->
                put(JSONObject().apply {
                    put("exerciseId", best.exerciseId)
                    put("exerciseName", best.exerciseName)
                    put("bestWeightKg", safeJsonDouble(best.bestWeightKg))
                    put("volume", safeJsonDouble(best.volume))
                })
            }
        })
    }

    private fun decodeSessions(array: JSONArray?): List<WorkoutSession> {
        if (array == null) return emptyList()
        val sessions = mutableListOf<WorkoutSession>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optLong("id", 0L)
            // Older exports may use "timestamp" instead of finishedAtMillis.
            val finishedAt = obj.optLong("finishedAtMillis", obj.optLong("timestamp", 0L))
            if (id <= 0L || finishedAt <= 0L) continue
            val doneSets = obj.optInt("doneSets", obj.optInt("completedSets", 0))
                .coerceAtLeast(0)
            val bests = decodeBests(obj.optJSONArray("exerciseBests"))
            sessions.add(
                WorkoutSession(
                    id = id,
                    finishedAtMillis = finishedAt,
                    planName = obj.optString("planName", ""),
                    doneSets = doneSets,
                    totalSets = obj.optInt("totalSets", 0).coerceAtLeast(doneSets),
                    totalVolume = safeVolumeKg(
                        obj.optDouble(
                            "totalVolume",
                            obj.optDouble("volume", obj.optDouble("totalVolumeKg", 0.0))
                        ).toFloat()
                    ),
                    exercisesCount = obj.optInt("exercisesCount", 0)
                        .coerceAtLeast(bests.size),
                    exerciseBests = bests
                )
            )
        }
        // One entry per session id: a duplicated entry in a hand-edited or
        // merged backup must not double-count history/statistics.
        return sessions
            .sortedByDescending { it.finishedAtMillis }
            .distinctBy { it.id }
    }

    private fun decodeBests(array: JSONArray?): List<SessionExerciseBest> {
        if (array == null) return emptyList()
        val bests = mutableListOf<SessionExerciseBest>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val exerciseId = obj.optInt("exerciseId", 0)
            if (exerciseId <= 0) continue
            bests.add(
                SessionExerciseBest(
                    exerciseId = exerciseId,
                    exerciseName = obj.optString("exerciseName", ""),
                    bestWeightKg = safeWeightKg(obj.optDouble("bestWeightKg", 0.0).toFloat()),
                    volume = safeVolumeKg(obj.optDouble("volume", 0.0).toFloat())
                )
            )
        }
        return bests
    }

    private fun encodeSet(set: WorkoutSet): JSONObject = JSONObject().apply {
        put("id", set.id)
        put("exerciseId", set.exerciseId)
        put("exerciseName", set.exerciseName)
        put("setNumber", set.setNumber)
        put("targetReps", set.targetReps)
        put("actualReps", set.actualReps)
        put("weight", safeJsonDouble(set.weight))
        put("done", set.done)
    }

    private fun decodeSets(array: JSONArray?): List<WorkoutSet> {
        if (array == null) return emptyList()
        val sets = mutableListOf<WorkoutSet>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val exerciseId = obj.optInt("exerciseId", 0)
            if (exerciseId <= 0) continue
            val target = obj.optInt("targetReps", 10).coerceIn(1, 999)
            sets.add(
                WorkoutSet(
                    id = obj.optInt("id", 0),
                    exerciseId = exerciseId,
                    exerciseName = obj.optString("exerciseName", ""),
                    setNumber = obj.optInt("setNumber", 1).coerceAtLeast(1),
                    targetReps = target,
                    actualReps = obj.optInt("actualReps", target).coerceIn(0, 999),
                    weight = safeWeightKg(obj.optDouble("weight", 0.0).toFloat()),
                    done = obj.optBoolean("done", false)
                )
            )
        }
        return sets
    }

    private fun decodeIntSet(array: JSONArray?): Set<Int> {
        if (array == null) return emptySet()
        val values = mutableSetOf<Int>()
        for (i in 0 until array.length()) {
            // optInt with a sentinel so a stored 0 is not confused with junk.
            // Only positive ids/days are meaningful (exercise ids, reminder
            // days 1..7 are filtered further by sanitizeSettings).
            val value = array.optInt(i, Int.MIN_VALUE)
            if (value > 0) values.add(value)
        }
        return values
    }

    /**
     * org.json refuses NaN/Infinity doubles (put throws), so a single corrupt
     * float must never be able to crash saving/exporting: it becomes 0.0.
     */
    private fun safeJsonDouble(value: Float): Double =
        if (value.isFinite()) value.toDouble() else 0.0
}
