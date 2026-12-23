package com.example.fitgym.navigation

import androidx.navigation.NavController

object Routes {
    const val SPLASH = "splash"
    const val PLANS = "plans"
    const val MUSCLES = "muscles"
    const val WORKOUT = "workout"

    /** v3 destinations: statistics, full history, profile/settings, favorites. */
    const val STATS = "stats"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val FAVORITES = "favorites"

    const val ARG_MUSCLE_ID = "muscleId"
    const val ARG_EXERCISE_ID = "exerciseId"

    const val EXERCISES = "exercises/{$ARG_MUSCLE_ID}"
    const val EXERCISE_DETAIL = "exercise/{$ARG_EXERCISE_ID}"

    fun exercises(muscleId: String) = "exercises/$muscleId"
    fun exerciseDetail(exerciseId: Int) = "exercise/$exerciseId"
}

fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.PLANS) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
