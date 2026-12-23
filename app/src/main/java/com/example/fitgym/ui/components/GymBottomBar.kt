package com.example.fitgym.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.navigation.Routes
import com.example.fitgym.navigation.navigateToTab
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedDark
import com.example.fitgym.ui.theme.NavBackground
import com.example.fitgym.ui.theme.YellowHighlight

private data class BottomItem(val route: String, val label: String, @DrawableRes val icon: Int)

private val bottomItems = listOf(
    BottomItem(Routes.PLANS, "الرئيسية", R.drawable.ic_nav_home),
    BottomItem(Routes.MUSCLES, "التمارين", R.drawable.ic_nav_exercises),
    BottomItem(Routes.WORKOUT, "اليوم", R.drawable.ic_nav_workout),
    BottomItem(Routes.STATS, "إحصائيات", R.drawable.ic_nav_stats),
    BottomItem(Routes.HISTORY, "السجل", R.drawable.ic_nav_history),
    BottomItem(Routes.FAVORITES, "المفضلة", R.drawable.ic_nav_favorites),
    BottomItem(Routes.PROFILE, "الملف", R.drawable.ic_nav_profile)
)

@Composable
fun GymBottomBar(navController: NavController, currentRoute: String) {
    Column(modifier = Modifier.background(NavBackground)) {
        HorizontalDivider(thickness = 1.dp, color = LineColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            bottomItems.forEach { item ->
                val active = item.route == currentRoute
                val color = if (active) YellowHighlight else MutedDark

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .selectable(selected = active, role = Role.Tab) {
                            // Active tab: pop back to its root (e.g. from an
                            // exercise list/detail). If that route is not on
                            // the back stack (detail opened from Favorites
                            // highlights MUSCLES), navigate to it instead of
                            // leaving the tap dead.
                            val popped = active &&
                                navController.popBackStack(item.route, inclusive = false)
                            if (!popped) navController.navigateToTab(item.route)
                        }
                        .semantics { contentDescription = item.label },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) YellowHighlight.copy(alpha = 0.16f) else Color.Transparent)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        color = color
                    )
                }
            }
        }
    }
}
