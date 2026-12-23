package com.example.fitgym.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.data.Exercise
import com.example.fitgym.data.ExerciseImages
import com.example.fitgym.data.GymData
import com.example.fitgym.navigation.Routes
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.westernDigits
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.ThumbDark
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.viewmodel.GymViewModel

/**
 * Favorite exercises (FitGym v3).
 *
 * Shows the exercises whose ids are in [GymViewModel.favorites], resolved
 * against [GymData.exercises] (stale/unknown ids are ignored), ordered by
 * muscle group (in [GymData.muscles] order) and then by Arabic name.
 * Tapping a card opens its details via [onOpenExercise]; the heart removes
 * the exercise from favorites via [GymViewModel.toggleFavorite].
 *
 * Western digits everywhere, like the other v3 feature screens.
 */
@Composable
fun FavoritesScreen(
    navController: NavController,
    viewModel: GymViewModel,
    onBack: (() -> Unit)? = null,
    onOpenExercise: (Int) -> Unit = {}
) {
    val favoriteIds by viewModel.favorites.collectAsState()

    val favoriteExercises = remember(favoriteIds) {
        val muscleOrder = GymData.muscles
            .mapIndexed { index, muscle -> muscle.id to index }
            .toMap()
        GymData.exercises
            .filter { exercise -> exercise.id in favoriteIds }
            .sortedWith(
                compareBy<Exercise>(
                    { exercise -> muscleOrder[exercise.muscleId] ?: Int.MAX_VALUE },
                    { exercise -> exercise.name }
                )
            )
    }

    FeatureScaffold(
        title = "المفضلة",
        onBack = onBack,
        bottomBar = {
            GymBottomBar(navController = navController, currentRoute = Routes.FAVORITES)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = FeatureContentPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تمارينك المفضلة",
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextWhite
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "مرتبة حسب العضلة ثم الاسم · دوس على أي تمرين لعرض تفاصيله",
                            fontFamily = AppFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            color = MutedBlueGrey
                        )
                    }
                    Spacer(Modifier.size(10.dp))
                    // Favorites counter, Western digits.
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(YellowHighlight)
                            .semantics {
                                contentDescription =
                                    "عدد التمارين المفضلة ${formatWesternInt(favoriteExercises.size)}"
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "♥ ${formatWesternInt(favoriteExercises.size)}",
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = OnYellow
                        )
                    }
                }
            }

            if (favoriteExercises.isEmpty()) {
                item {
                    EmptyStateCard(
                        emoji = "♡",
                        title = "لسه مفيش تمارين مفضلة",
                        message = "دوّر على تمرين يعجبك في مكتبة التمارين ودوس على علامة " +
                            "القلب ♡ اللي على كارت التمرين، وهيظهر هنا على طول " +
                            "عشان توصله بسرعة في أي وقت."
                    )
                }
            } else {
                items(favoriteExercises, key = { exercise -> exercise.id }) { exercise ->
                    FavoriteExerciseCard(
                        exercise = exercise,
                        onClick = { onOpenExercise(exercise.id) },
                        onRemoveFavorite = { viewModel.toggleFavorite(exercise.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteExerciseCard(
    exercise: Exercise,
    onClick: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val muscleName = GymData.muscleName(exercise.muscleId)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .clickable(
                role = Role.Button,
                onClickLabel = "عرض تفاصيل التمرين",
                onClick = onClick
            )
            .semantics {
                contentDescription = "تمرين ${exercise.name}، عضلة $muscleName، " +
                    "المعدات ${exercise.equipment}، المستوى ${exercise.level}، " +
                    exercise.setsLabel.westernDigits()
            }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FavoriteExerciseImage(exercise = exercise)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = exercise.name,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                lineHeight = 23.sp,
                color = TextWhite
            )
            if (exercise.nameEn.isNotBlank()) {
                Text(
                    text = exercise.nameEn,
                    fontFamily = AppFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MutedBlueGrey
                )
            }
            Text(
                text = "$muscleName · ${exercise.equipment} · ${exercise.level}"
                    .westernDigits(),
                fontFamily = AppFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = MutedBlueGrey
            )
            Text(
                text = exercise.setsLabel.westernDigits(),
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = YellowHighlight
            )
        }

        FavoriteHeartButton(
            exerciseName = exercise.name,
            onRemoveFavorite = onRemoveFavorite
        )
    }
}

/**
 * Exercise image via [ExerciseImages.resId]; when it returns 0 (no
 * image for that exercise) falls back to the muscle image, or the dumbbell
 * icon when the muscle is unknown, on the usual gradient thumb.
 */
@Composable
private fun FavoriteExerciseImage(exercise: Exercise) {
    val shape = RoundedCornerShape(12.dp)
    val resId = ExerciseImages.resId(exercise.id)

    if (resId != 0) {
        Image(
            painter = painterResource(resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(shape)
        )
    } else {
        val fallbackIcon = GymData.muscles
            .find { muscle -> muscle.id == exercise.muscleId }
            ?.icon
            ?: R.drawable.ic_dumbbell
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(shape)
                .background(
                    Brush.linearGradient(colors = listOf(CardLight, ThumbDark))
                ),
            contentAlignment = Alignment.Center
        ) {
            if (fallbackIcon == R.drawable.ic_dumbbell) {
                Icon(
                    painter = painterResource(fallbackIcon),
                    contentDescription = null,
                    tint = YellowHighlight,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                // Muscle fallback image: keep its own colors.
                Image(
                    painter = painterResource(fallbackIcon),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                )
            }
        }
    }
}

/**
 * Filled heart that removes the exercise from favorites. Full 48dp touch
 * target, spoken label, and a checked (on) toggle state for screen readers;
 * it consumes its own tap so the card behind it does not also open.
 */
@Composable
private fun FavoriteHeartButton(
    exerciseName: String,
    onRemoveFavorite: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(CardLight)
            .border(1.dp, LineColor, shape)
            .toggleable(value = true, role = Role.Checkbox) { onRemoveFavorite() }
            .semantics {
                contentDescription = "إزالة $exerciseName من المفضلة"
                stateDescription = "في المفضلة"
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "♥",
            fontSize = 20.sp,
            color = YellowHighlight
        )
    }
}
