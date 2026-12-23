package com.example.fitgym.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.data.Exercise
import com.example.fitgym.data.GymData
import com.example.fitgym.navigation.Routes
import com.example.fitgym.navigation.navigateToTab
import com.example.fitgym.ui.components.BackIconBox
import com.example.fitgym.ui.components.ExerciseImage
import com.example.fitgym.ui.components.GymBadge
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.GymButton
import com.example.fitgym.ui.components.GymTopBar
import com.example.fitgym.ui.components.IconBox
import com.example.fitgym.ui.components.westernDigits
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.DangerRed
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.viewmodel.GymViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(navController: NavController, exerciseId: Int, viewModel: GymViewModel) {
    val exercise = GymData.exerciseById(exerciseId) ?: GymData.exercises.first()
    val favoriteIds by viewModel.favorites.collectAsState()
    val isFavorite = exercise.id in favoriteIds

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = { GymBottomBar(navController = navController, currentRoute = Routes.MUSCLES) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            GymTopBar(
                title = exercise.name,
                start = { BackIconBox(onClick = { navController.popBackStack() }) },
                end = {
                    // Accessible favorite toggle: 48dp, spoken label, checked state.
                    IconBox(
                        onClick = { viewModel.toggleFavorite(exercise.id) },
                        contentDescription = if (isFavorite) {
                            "إزالة ${exercise.name} من المفضلة"
                        } else {
                            "إضافة ${exercise.name} للمفضلة"
                        },
                        highlighted = isFavorite,
                        checked = isFavorite
                    ) {
                        Text(
                            text = if (isFavorite) "♥" else "♡",
                            fontSize = 20.sp,
                            color = if (isFavorite) OnYellow else YellowHighlight
                        )
                    }
                }
            )

            ExerciseHero(exercise)

            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp)) {
                FlowRow(
                    modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GymBadge(text = exercise.setsLabel.westernDigits(), highlighted = true)
                    GymBadge(text = "المعدّة: ${exercise.equipment}", highlighted = false)
                    GymBadge(text = exercise.level, highlighted = false)
                    if (exercise.featured) {
                        GymBadge(text = "مميز ⭐", highlighted = false)
                    }
                }

                ExerciseInfoCard(exercise)

                SectionTitle("خطوات الأداء", TextWhite, Modifier.padding(top = 16.dp, bottom = 4.dp))
                exercise.steps.forEachIndexed { index, step ->
                    StepRow(
                        number = index + 1,
                        text = step.westernDigits(),
                        showDivider = index < exercise.steps.lastIndex
                    )
                }

                SectionTitle("أخطاء شائعة", DangerRed, Modifier.padding(top = 18.dp, bottom = 6.dp))
                exercise.mistakes.forEach { BulletItem(it.westernDigits()) }

                SectionTitle("نصيحة أمان", YellowHighlight, Modifier.padding(top = 18.dp, bottom = 6.dp))
                Text(
                    text = exercise.tip.westernDigits(),
                    fontFamily = AppFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 24.7.sp,
                    color = MutedBlueGrey
                )

                Spacer(Modifier.height(20.dp))

                GymButton(
                    text = if (isFavorite) "♥ في المفضلة — دوس للإزالة" else "♡ أضف للمفضلة",
                    selected = isFavorite,
                    onClick = { viewModel.toggleFavorite(exercise.id) }
                )

                Spacer(Modifier.height(12.dp))

                // Plain navigation to today's workout; this button does not
                // add the exercise (GymViewModel.addExerciseToWorkout exists
                // but is not wired up here).
                GymButton(
                    text = "روح لتمرين اليوم ←",
                    onClick = { navController.navigateToTab(Routes.WORKOUT) }
                )
            }
        }
    }
}

/** Large exercise image with muscle/dumbbell fallback. */
@Composable
private fun ExerciseHero(exercise: Exercise) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 6.dp)
            .fillMaxWidth()
            .height(230.dp)
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
    ) {
        ExerciseImage(
            exerciseId = exercise.id,
            contentDescription = "صورة تمرين ${exercise.name}",
            fallbackIcon = GymData.muscles.find { it.id == exercise.muscleId }?.icon
                ?: R.drawable.ic_dumbbell,
            fallbackIconSize = 84.dp,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(BackgroundDark.copy(alpha = 0.72f))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = exercise.name,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextWhite
            )
            Text(
                text = listOfNotNull(
                    exercise.nameEn.takeIf { it.isNotBlank() },
                    "عضلة ${GymData.muscleName(exercise.muscleId)}",
                    exercise.equipment,
                    "مستوى ${exercise.level}"
                ).joinToString(" · "),
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                color = MutedBlueGrey
            )
        }
    }
}

/** Organized label/value info: muscle, equipment, level, sets × reps. */
@Composable
private fun ExerciseInfoCard(exercise: Exercise) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .padding(top = 14.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        InfoRow(label = "العضلة المستهدفة", value = GymData.muscleName(exercise.muscleId))
        InfoRow(label = "المعدّة", value = exercise.equipment)
        InfoRow(label = "المستوى", value = exercise.level)
        InfoRow(
            label = "المجموعات × العدات",
            value = exercise.setsLabel.westernDigits(),
            showDivider = false
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, showDivider: Boolean = true) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                color = MutedBlueGrey
            )
            Text(
                text = value,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextWhite
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(LineColor)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        color = color,
        modifier = modifier
    )
}

@Composable
private fun StepRow(number: Int, text: String, showDivider: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                if (showDivider) {
                    val stroke = 1.dp.toPx()
                    val y = size.height - stroke / 2
                    drawLine(
                        color = LineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = stroke,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))
                    )
                }
            }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(YellowHighlight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = OnYellow
            )
        }
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontSize = 14.sp,
            lineHeight = 26.6.sp,
            color = TextWhite,
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        )
    }
}

@Composable
private fun BulletItem(text: String) {
    Row(modifier = Modifier.padding(bottom = 6.dp)) {
        Text(
            text = "•",
            fontSize = 14.sp,
            lineHeight = 26.6.sp,
            color = TextWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(20.dp)
        )
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontSize = 14.sp,
            lineHeight = 26.6.sp,
            color = TextWhite,
            modifier = Modifier.weight(1f)
        )
    }
}
