package com.example.fitgym.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.data.GymData
import com.example.fitgym.data.Muscle
import com.example.fitgym.navigation.Routes
import com.example.fitgym.navigation.navigateToTab
import com.example.fitgym.ui.components.BackIconBox
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.GymTopBar
import com.example.fitgym.ui.components.exercisesCountLabel
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.MutedDark
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowDim
import com.example.fitgym.ui.theme.YellowHighlight

/**
 * Accent color per muscle (image border, card border, count). The muscle
 * images themselves (ic_muscle_*.png) are realistic close-ups of each muscle.
 */
private fun muscleAccent(muscleId: String): Color = when (muscleId) {
    "chest" -> Color(0xFFFFC400)      // yellow
    "back" -> Color(0xFF4CC9F0)       // sky
    "legs" -> Color(0xFF80ED99)       // green
    "shoulders" -> Color(0xFFFF9E5E)  // orange
    "arms" -> Color(0xFFF15BB5)       // pink
    "core" -> Color(0xFFB388FF)       // violet
    else -> YellowHighlight
}

@Composable
fun MuscleScreen(navController: NavController) {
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
                title = "عضلات الجسم",
                start = { BackIconBox(onClick = { navController.navigateToTab(Routes.PLANS) }) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally)
            ) {
                BodyFigure(caption = "الجزء الأمامي", image = R.drawable.body_front)
                BodyFigure(caption = "الجزء الخلفي", image = R.drawable.body_back)
            }

            Text(
                text = "اختر عضلة من تحت وشوف تمارينها.",
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                lineHeight = 24.7.sp,
                color = MutedBlueGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 12.dp)
            )

            // Browse-everything entry (search + filters live in the list).
            Box(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(YellowDim)
                    .border(1.dp, YellowHighlight, RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) {
                        navController.navigate(Routes.exercises(GymData.ALL_MUSCLES))
                    }
                    .semantics {
                        contentDescription =
                            "تصفح كل التمارين، ${exercisesCountLabel(GymData.exercises.size)}، مع البحث والفلترة"
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "تصفح كل التمارين (${GymData.exercises.size}) مع البحث والفلترة ←",
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextWhite
                )
            }

            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GymData.muscles.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { muscle ->
                            MuscleCard(
                                muscle = muscle,
                                onClick = { navController.navigate(Routes.exercises(muscle.id)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuscleCard(muscle: Muscle, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    val count = GymData.exerciseCount(muscle.id)
    val accent = muscleAccent(muscle.id)

    Column(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(shape)
            .background(CardDark)
            .border(1.dp, accent.copy(alpha = 0.45f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "عضلة ${muscle.name}، ${exercisesCountLabel(count)}"
            }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(muscle.icon),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }

        Column {
            Text(
                text = muscle.name,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TextWhite
            )
            Text(
                text = "${exercisesCountLabel(count)} · ${muscle.note}",
                fontFamily = AppFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = MutedBlueGrey
            )
        }

        Text(
            text = "←",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 18.sp,
            color = accent,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Composable
private fun BodyFigure(caption: String, @DrawableRes image: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(image),
            contentDescription = caption,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(width = 84.dp, height = 215.dp)
        )
        Text(
            text = caption,
            fontFamily = AppFontFamily,
            fontSize = 11.5.sp,
            color = MutedDark
        )
    }
}
