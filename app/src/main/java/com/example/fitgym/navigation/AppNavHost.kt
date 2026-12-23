package com.example.fitgym.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fitgym.data.GymData
import com.example.fitgym.ui.screens.ExerciseDetailScreen
import com.example.fitgym.ui.screens.ExerciseListScreen
import com.example.fitgym.ui.screens.FavoritesScreen
import com.example.fitgym.ui.screens.HistoryScreen
import com.example.fitgym.ui.screens.MuscleScreen
import com.example.fitgym.ui.screens.PlanScreen
import com.example.fitgym.ui.screens.ProfileScreen
import com.example.fitgym.ui.screens.SplashScreen
import com.example.fitgym.ui.screens.StatsScreen
import com.example.fitgym.ui.screens.WorkoutScreen
import com.example.fitgym.util.WorkoutReminders
import com.example.fitgym.viewmodel.GymViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val gymViewModel: GymViewModel = viewModel()
    val context = LocalContext.current

    // Re-arm the workout reminder from saved settings on every launch, so a
    // reminder enabled before an update/reinstall is scheduled again.
    LaunchedEffect(Unit) {
        val settings = gymViewModel.settings.value
        WorkoutReminders.scheduleWorkoutReminders(
            context,
            enabled = settings.reminderEnabled,
            days = settings.reminderDays,
            hour = settings.reminderHour,
            minute = settings.reminderMinute
        )
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }

        composable(Routes.PLANS) {
            PlanScreen(navController, gymViewModel)
        }

        composable(Routes.MUSCLES) {
            MuscleScreen(navController)
        }

        composable(
            route = Routes.EXERCISES,
            arguments = listOf(navArgument(Routes.ARG_MUSCLE_ID) { type = NavType.StringType })
        ) { entry ->
            val muscleId = entry.arguments?.getString(Routes.ARG_MUSCLE_ID) ?: GymData.ALL_MUSCLES
            ExerciseListScreen(navController, muscleId, gymViewModel)
        }

        composable(
            route = Routes.EXERCISE_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_EXERCISE_ID) { type = NavType.IntType })
        ) { entry ->
            val exerciseId = entry.arguments?.getInt(Routes.ARG_EXERCISE_ID) ?: 1
            ExerciseDetailScreen(navController, exerciseId, gymViewModel)
        }

        composable(Routes.WORKOUT) {
            WorkoutScreen(navController, gymViewModel)
        }

        composable(Routes.STATS) {
            StatsScreen(navController, gymViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.HISTORY) {
            HistoryScreen(navController, gymViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController, gymViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                navController,
                gymViewModel,
                onBack = { navController.popBackStack() },
                onOpenExercise = { exerciseId ->
                    navController.navigate(Routes.exerciseDetail(exerciseId))
                }
            )
        }
    }
}
