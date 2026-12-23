package com.example.fitgym.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitgym.data.Exercise
import com.example.fitgym.data.GymData
import com.example.fitgym.data.GymStateData
import com.example.fitgym.data.SessionExerciseBest
import com.example.fitgym.data.UserSettings
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.data.WorkoutSet
import com.example.fitgym.util.BackupJson
import com.example.fitgym.util.addExerciseBlockTo
import com.example.fitgym.util.addSetTo
import com.example.fitgym.util.bestWeightByExercise as bestWeightByExerciseOf
import com.example.fitgym.util.buildSession
import com.example.fitgym.util.currentStreakDays as currentStreakDaysOf
import com.example.fitgym.util.encodeLegacySessions
import com.example.fitgym.util.hasUnsavedProgress as hasUnsavedProgressOf
import com.example.fitgym.util.moveExerciseIn
import com.example.fitgym.util.parseLegacyFavorites
import com.example.fitgym.util.parseLegacySessions
import com.example.fitgym.util.removeSetFrom
import com.example.fitgym.util.renumberSets
import com.example.fitgym.util.replaceExerciseIn
import com.example.fitgym.util.safeVolumeKg
import com.example.fitgym.util.safeWeightKg
import com.example.fitgym.util.sanitizeSettings
import com.example.fitgym.util.toArabicDigits
import com.example.fitgym.util.weeklySummaryOf
import com.example.fitgym.util.weeklyVolumes as weeklyVolumesOf
import com.example.fitgym.util.workoutVolumeKg
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RestTimerState(
    val restSeconds: Int = 90,
    val secondsLeft: Int = 90,
    val running: Boolean = false
)

/** Kept for screens importing it from the viewmodel package. */
typealias WeeklySummary = com.example.fitgym.data.WeeklySummary

/**
 * Holds today's workout, history, favorites and settings.
 *
 * Persistence: one versioned JSON document (version 3, see BackupJson) in
 * SharedPreferences under [KEY_STATE_V3], including the in-progress
 * workout so progress survives closing the app. On first run after the
 * upgrade, the legacy pipe/comma format is migrated without losing
 * sessions, favorites or the selected plan/day; the legacy keys are kept
 * and mirrored on every save as a downgrade safety net.
 *
 * All weights are kilograms internally.
 */
class GymViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var migratedFromLegacy = false
    private val initialState: GymStateData = loadInitialState()

    private val _selectedPlanId = MutableStateFlow(initialState.selectedPlanId)
    val selectedPlanId: StateFlow<String> = _selectedPlanId.asStateFlow()

    private val _selectedDayIndex = MutableStateFlow(initialState.selectedDayIndex)
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex.asStateFlow()

    private val _workoutSets = MutableStateFlow(initialState.workoutSets ?: emptyList())
    val workoutSets: StateFlow<List<WorkoutSet>> = _workoutSets.asStateFlow()

    private val _hasUnsavedProgress = MutableStateFlow(false)

    /** Reactive version of [hasUnsavedProgress] for Compose screens. */
    val hasUnsavedProgressState: StateFlow<Boolean> = _hasUnsavedProgress.asStateFlow()

    /**
     * True when today's workout differs from a fresh one (done sets,
     * edited weights/reps, customised exercises). Screens should ask for
     * confirmation before switching plan/day while this is true.
     */
    val hasUnsavedProgress: Boolean get() = _hasUnsavedProgress.value

    private val _favoriteIds = MutableStateFlow(initialState.favorites)
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    /** Same flow as [favoriteIds], under the name agreed with the screens team. */
    val favorites: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    private val _sessions = MutableStateFlow(initialState.sessions)
    val sessions: StateFlow<List<WorkoutSession>> = _sessions.asStateFlow()

    private val _weeklySummary = MutableStateFlow(
        weeklySummaryOf(initialState.sessions, initialState.favorites.size)
    )

    /** This week's roll-up; refreshed whenever sessions or favorites change. */
    val weeklySummary: StateFlow<WeeklySummary> = _weeklySummary.asStateFlow()

    private val _settings = MutableStateFlow(initialState.settings)
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _restTimer = MutableStateFlow(
        RestTimerState(
            restSeconds = initialState.settings.defaultRestSeconds,
            secondsLeft = initialState.settings.defaultRestSeconds
        )
    )
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _workoutMessage = MutableStateFlow<String?>(null)
    val workoutMessage: StateFlow<String?> = _workoutMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        refreshHasUnsavedProgress()
        if (migratedFromLegacy) saveState()
    }

    // ---- Plan / day selection ----

    fun selectPlan(planId: String) {
        if (planId == _selectedPlanId.value) return
        if (GymData.planById(planId) == null) return
        _selectedPlanId.value = planId
        // A new plan starts from its first day with that day's exercises.
        _selectedDayIndex.value = 0
        regenerateWorkout()
        saveState()
    }

    fun selectDay(dayIndex: Int) {
        val days = GymData.planById(_selectedPlanId.value)?.days ?: return
        if (days.isEmpty()) return
        val clamped = dayIndex.coerceIn(0, days.lastIndex)
        if (clamped == _selectedDayIndex.value) return
        _selectedDayIndex.value = clamped
        regenerateWorkout()
        saveState()
    }

    /** Discards today's progress and rebuilds the current plan/day fresh. */
    fun resetWorkout() {
        regenerateWorkout()
        saveState()
    }

    private fun regenerateWorkout() {
        _workoutSets.value =
            GymData.workoutSetsFor(_selectedPlanId.value, _selectedDayIndex.value)
        _workoutMessage.value = null
        refreshHasUnsavedProgress()
    }

    // ---- Today's sets ----

    fun toggleSet(setId: Int) {
        updateSets(_workoutSets.value.map {
            if (it.id == setId) it.copy(done = !it.done) else it
        })
    }

    /** Kept name for existing screens. */
    fun toggleSetDone(setId: Int) = toggleSet(setId)

    fun updateWeight(setId: Int, weight: Float) {
        val safeWeight = safeWeightKg(weight)
        updateSets(_workoutSets.value.map {
            if (it.id == setId) it.copy(weight = safeWeight) else it
        })
    }

    fun updateReps(setId: Int, reps: Int) {
        val safeReps = reps.coerceIn(0, 999)
        updateSets(_workoutSets.value.map {
            if (it.id == setId) it.copy(actualReps = safeReps) else it
        })
    }

    /**
     * Adds one set of [exerciseId]: after its existing sets when already in
     * today's workout, otherwise as a new first set at the end.
     */
    fun addSet(exerciseId: Int): Boolean {
        val exercise = GymData.exerciseById(exerciseId) ?: return false
        updateSets(addSetTo(_workoutSets.value, exercise, GymData.startingWeightKg(exercise)))
        return true
    }

    fun removeSet(setId: Int): Boolean {
        if (_workoutSets.value.none { it.id == setId }) return false
        updateSets(removeSetFrom(_workoutSets.value, setId))
        return true
    }

    fun replaceExercise(oldExerciseId: Int, newExerciseId: Int): Boolean {
        val newExercise = GymData.exerciseById(newExerciseId) ?: return false
        val updated = replaceExerciseIn(
            _workoutSets.value, oldExerciseId, newExercise,
            GymData.startingWeightKg(newExercise)
        )
        if (updated == _workoutSets.value) return false
        updateSets(updated)
        return true
    }

    fun moveExercise(exerciseId: Int, up: Boolean): Boolean {
        val updated = moveExerciseIn(_workoutSets.value, exerciseId, up)
        if (updated == _workoutSets.value) return false
        updateSets(updated)
        return true
    }

    /** Adds the exercise's full set block; false if already in the workout. */
    fun addExerciseToWorkout(exercise: Exercise): Boolean {
        // Use the library's canonical exercise so an unknown/modified copy
        // cannot enter today's workout (it would vanish on next restore).
        val libraryExercise = GymData.exerciseById(exercise.id) ?: return false
        if (_workoutSets.value.any { it.exerciseId == libraryExercise.id }) return false
        updateSets(
            addExerciseBlockTo(
                _workoutSets.value, libraryExercise,
                GymData.startingWeightKg(libraryExercise)
            )
        )
        return true
    }

    /** Current volume of done sets: Σ weight(kg) × actual reps. */
    fun currentVolumeKg(): Float = workoutVolumeKg(_workoutSets.value)

    private fun updateSets(newSets: List<WorkoutSet>) {
        if (newSets == _workoutSets.value) return
        _workoutSets.value = newSets
        refreshHasUnsavedProgress()
        saveState()
    }

    private fun refreshHasUnsavedProgress() {
        val baseline = GymData.workoutSetsFor(_selectedPlanId.value, _selectedDayIndex.value)
        _hasUnsavedProgress.value = hasUnsavedProgressOf(_workoutSets.value, baseline)
    }

    // ---- Finishing / history ----

    /**
     * Saves today's workout to history and advances to the next day of the
     * plan with fresh sets. Returns false (saving nothing) when no set is
     * done — which also makes a second call after a successful save a
     * no-op, so the same workout can never be saved twice.
     */
    fun finishWorkout(): Boolean {
        val sets = _workoutSets.value
        val plan = GymData.planById(_selectedPlanId.value)
        val day = GymData.planDay(_selectedPlanId.value, _selectedDayIndex.value)
        val planName = listOfNotNull(plan?.nameAr, day?.name).joinToString(" · ")
        val now = System.currentTimeMillis()
        val sessionId = maxOf(now, (_sessions.value.maxOfOrNull { it.id } ?: 0L) + 1L)
        val session = buildSession(sets, sessionId, now, planName)
        if (session == null) {
            _workoutMessage.value = "لسه مفيش مجموعات منجزة — علّم على مجموعة واحدة على الأقل قبل الحفظ."
            return false
        }

        _sessions.update { listOf(session) + it }

        val done = session.doneSets
        val total = session.totalSets
        val days = plan?.days.orEmpty()
        if (days.isNotEmpty()) {
            _selectedDayIndex.value = (_selectedDayIndex.value + 1) % days.size
        }
        regenerateWorkout()
        _workoutMessage.value = if (total > 0 && done == total) {
            "🎉 تمرين كامل! خلّصت كل المجموعات واتحفظت الجلسة في السجل."
        } else {
            "اتحفظت الجلسة في السجل: خلّصت ${done.toArabicDigits()} من ${total.toArabicDigits()} مجموعات. كمّل الباقي المرة الجاية 💪"
        }
        saveState()
        return true
    }

    fun clearHistory() {
        _sessions.value = emptyList()
        saveState()
    }

    fun deleteSession(sessionId: Long): Boolean {
        if (_sessions.value.none { it.id == sessionId }) return false
        _sessions.update { sessions -> sessions.filterNot { it.id == sessionId } }
        saveState()
        return true
    }

    // ---- Favorites ----

    fun toggleFavorite(exerciseId: Int) {
        if (GymData.exerciseById(exerciseId) == null) return
        _favoriteIds.update { current ->
            if (exerciseId in current) current - exerciseId else current + exerciseId
        }
        saveState()
    }

    fun isFavorite(exerciseId: Int): Boolean = exerciseId in _favoriteIds.value

    // ---- Settings ----

    fun updateSettings(newSettings: UserSettings) {
        val sanitized = sanitizeSettings(newSettings)
        _settings.value = sanitized
        if (!_restTimer.value.running &&
            _restTimer.value.restSeconds != sanitized.defaultRestSeconds
        ) {
            _restTimer.value = RestTimerState(
                restSeconds = sanitized.defaultRestSeconds,
                secondsLeft = sanitized.defaultRestSeconds
            )
        }
        saveState()
    }

    // ---- Backup ----

    /** Full backup (sessions, favorites, settings, plan/day, progress), version 3 JSON. */
    fun exportBackupJson(): String = BackupJson.encode(currentState())

    /**
     * Restores a backup produced by [exportBackupJson]. Returns false and
     * changes nothing when the text is not a valid FitGym backup.
     */
    fun importBackupJson(json: String): Boolean {
        // A real backup is well under a few MB even with years of history;
        // reject absurd inputs instead of trying to parse them.
        if (json.length > MAX_BACKUP_JSON_CHARS) return false
        val decoded = try {
            BackupJson.decode(json)
        } catch (_: Exception) {
            null
        } ?: return false
        applyState(normalizeState(decoded))
        return true
    }

    // ---- Statistics ----

    /** Weekly summary computed for a specific moment (see [weeklySummary] flow). */
    fun weeklySummaryAt(nowMillis: Long = System.currentTimeMillis()): WeeklySummary =
        weeklySummaryOf(_sessions.value, _favoriteIds.value.size, nowMillis)

    private fun refreshWeeklySummary() {
        _weeklySummary.value = weeklySummaryOf(_sessions.value, _favoriteIds.value.size)
    }

    /** Volume per week for the last 8 weeks, oldest first: (label, kg×reps). */
    fun weeklyVolumes(nowMillis: Long = System.currentTimeMillis()): List<Pair<String, Float>> =
        weeklyVolumesOf(_sessions.value, nowMillis)

    fun currentStreakDays(nowMillis: Long = System.currentTimeMillis()): Int =
        currentStreakDaysOf(_sessions.value, nowMillis)

    /** All-time best load per exercise, heaviest first. */
    fun bestWeightByExercise(): List<SessionExerciseBest> =
        bestWeightByExerciseOf(_sessions.value)

    // ---- Rest timer ----

    fun setRestSeconds(seconds: Int) {
        stopTimer()
        val safeSeconds = seconds.coerceIn(5, 900)
        _restTimer.value = RestTimerState(restSeconds = safeSeconds, secondsLeft = safeSeconds)
    }

    fun toggleRestTimer() {
        if (timerJob?.isActive == true) {
            stopTimer()
            return
        }
        _restTimer.update {
            it.copy(
                secondsLeft = if (it.secondsLeft <= 0) it.restSeconds else it.secondsLeft,
                running = true
            )
        }
        // Count against a wall-clock deadline instead of delay(1000) ticks,
        // so scheduling jank cannot stretch the rest. The job lives in
        // viewModelScope, so it is cancelled with the ViewModel (no leak);
        // cancelling mid-delay throws, skipping the completion message.
        val deadlineMillis =
            System.currentTimeMillis() + _restTimer.value.secondsLeft * 1000L
        timerJob = viewModelScope.launch {
            while (true) {
                val remainingMillis = deadlineMillis - System.currentTimeMillis()
                if (remainingMillis <= 0L) break
                _restTimer.update {
                    it.copy(secondsLeft = ((remainingMillis + 999L) / 1000L).toInt())
                }
                delay(minOf(remainingMillis, 250L))
            }
            timerJob = null
            _restTimer.update { it.copy(secondsLeft = it.restSeconds, running = false) }
            _workoutMessage.value = "⏰ الراحة خلصت! يلا على المجموعة اللي بعدها."
        }
    }

    fun resetRestTimer() {
        stopTimer()
        _restTimer.update { it.copy(secondsLeft = it.restSeconds) }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _restTimer.update { it.copy(running = false) }
    }

    // ---- Persistence (SharedPreferences, versioned JSON + legacy mirror) ----

    private fun currentState(): GymStateData = GymStateData(
        sessions = _sessions.value,
        favorites = _favoriteIds.value,
        settings = _settings.value,
        selectedPlanId = _selectedPlanId.value,
        selectedDayIndex = _selectedDayIndex.value,
        workoutSets = _workoutSets.value
    )

    private fun applyState(state: GymStateData) {
        stopTimer()
        _selectedPlanId.value = state.selectedPlanId
        _selectedDayIndex.value = state.selectedDayIndex
        _workoutSets.value = state.workoutSets ?: emptyList()
        _favoriteIds.value = state.favorites
        _sessions.value = state.sessions
        _settings.value = state.settings
        _restTimer.value = RestTimerState(
            restSeconds = state.settings.defaultRestSeconds,
            secondsLeft = state.settings.defaultRestSeconds
        )
        _workoutMessage.value = null
        refreshHasUnsavedProgress()
        saveState()
    }

    private fun saveState() {
        refreshWeeklySummary()
        val state = currentState()
        prefs.edit()
            .putString(KEY_STATE_V3, BackupJson.encode(state))
            // Legacy mirror, so downgrading the app keeps plan/favorites/history.
            .putString(KEY_PLAN_ID, state.selectedPlanId)
            .putInt(KEY_DAY_INDEX, state.selectedDayIndex)
            .putString(KEY_FAVORITES, state.favorites.sorted().joinToString(","))
            .putString(KEY_SESSIONS, encodeLegacySessions(state.sessions))
            .apply()
    }

    private fun loadInitialState(): GymStateData {
        val storedJson = prefs.getString(KEY_STATE_V3, null)
        if (storedJson != null) {
            val decoded = try {
                BackupJson.decode(storedJson)
            } catch (_: Exception) {
                null
            }
            if (decoded != null) return normalizeState(decoded)
            // Corrupt v3 data: fall through to the legacy keys instead of
            // wiping the user's history.
        }
        val hasLegacyData = prefs.contains(KEY_PLAN_ID) || prefs.contains(KEY_DAY_INDEX) ||
            prefs.contains(KEY_FAVORITES) || prefs.contains(KEY_SESSIONS)
        migratedFromLegacy = hasLegacyData
        return normalizeState(
            GymStateData(
                sessions = parseLegacySessions(prefs.getString(KEY_SESSIONS, "")),
                favorites = parseLegacyFavorites(prefs.getString(KEY_FAVORITES, "")),
                settings = UserSettings(),
                selectedPlanId = prefs.getString(KEY_PLAN_ID, GymData.DEFAULT_PLAN_ID)
                    ?: GymData.DEFAULT_PLAN_ID,
                selectedDayIndex = prefs.getInt(KEY_DAY_INDEX, 0),
                workoutSets = null
            )
        )
    }

    /** Validates plan/day and sanitises sessions, favorites, settings and sets. */
    private fun normalizeState(state: GymStateData): GymStateData {
        val plan = GymData.planById(state.selectedPlanId)
        val planId = plan?.id ?: GymData.DEFAULT_PLAN_ID
        val days = GymData.planById(planId)?.days.orEmpty()
        val dayIndex = if (plan == null || days.isEmpty()) {
            0
        } else {
            state.selectedDayIndex.coerceIn(0, days.lastIndex)
        }
        val sets = when {
            plan == null -> GymData.workoutSetsFor(planId, dayIndex)
            state.workoutSets == null -> GymData.workoutSetsFor(planId, dayIndex)
            else -> sanitizeSets(state.workoutSets)
        }
        return state.copy(
            // Drop favorites pointing at exercises that no longer exist and
            // sanitise/dedupe history, whichever source the state came from
            // (v3 JSON, legacy migration, or an imported backup).
            sessions = sanitizeSessions(state.sessions),
            favorites = state.favorites.filter { GymData.exerciseById(it) != null }.toSet(),
            settings = sanitizeSettings(state.settings),
            selectedPlanId = planId,
            selectedDayIndex = dayIndex,
            workoutSets = sets
        )
    }

    private fun sanitizeSessions(sessions: List<WorkoutSession>): List<WorkoutSession> =
        sessions
            .filter { it.id > 0L && it.finishedAtMillis > 0L }
            .distinctBy { it.id }
            .map { session ->
                val doneSets = session.doneSets.coerceAtLeast(0)
                val bests = session.exerciseBests
                    .filter { it.exerciseId > 0 }
                    .map { best ->
                        best.copy(
                            bestWeightKg = safeWeightKg(best.bestWeightKg),
                            volume = safeVolumeKg(best.volume)
                        )
                    }
                session.copy(
                    doneSets = doneSets,
                    totalSets = session.totalSets.coerceAtLeast(doneSets),
                    totalVolume = safeVolumeKg(session.totalVolume),
                    exercisesCount = session.exercisesCount.coerceAtLeast(bests.size),
                    exerciseBests = bests
                )
            }

    private fun sanitizeSets(sets: List<WorkoutSet>): List<WorkoutSet> {
        val known = sets.mapNotNull { set ->
            val exercise = GymData.exerciseById(set.exerciseId) ?: return@mapNotNull null
            set.copy(
                exerciseName = exercise.name,
                targetReps = set.targetReps.coerceIn(1, 999),
                actualReps = set.actualReps.coerceIn(0, 999),
                weight = safeWeightKg(set.weight)
            )
        }
        val idsValid = known.all { it.id > 0 } &&
            known.map { it.id }.distinct().size == known.size
        val withIds = if (idsValid) {
            known
        } else {
            known.mapIndexed { index, set -> set.copy(id = index + 1) }
        }
        return renumberSets(withIds)
    }

    private companion object {
        const val MAX_BACKUP_JSON_CHARS = 20_000_000
        const val PREFS_NAME = "fitgym_prefs"
        const val KEY_STATE_V3 = "fitgym_state_v3"
        // Legacy (pre-v3) keys, read for migration and mirrored on save.
        const val KEY_PLAN_ID = "selected_plan_id"
        const val KEY_DAY_INDEX = "selected_day_index"
        const val KEY_FAVORITES = "favorite_exercise_ids"
        const val KEY_SESSIONS = "workout_sessions"
    }
}
