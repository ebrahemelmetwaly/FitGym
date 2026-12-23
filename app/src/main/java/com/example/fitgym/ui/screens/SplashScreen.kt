package com.example.fitgym.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.navigation.Routes
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.DisplayFontFamily
import com.example.fitgym.ui.theme.MutedDark
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import kotlinx.coroutines.delay

/** Short splash (~900ms) with the unified app name: FitGym. */
@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        delay(900)
        navController.navigate(Routes.PLANS) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_dumbbell),
                contentDescription = "FitGym",
                tint = YellowHighlight,
                modifier = Modifier.size(96.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "FitGym",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                color = TextWhite
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "بداية جسم أقوى",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = YellowHighlight
            )
            Spacer(Modifier.height(26.dp))
            LoadBar()
        }

        Text(
            text = "معك في كل تمرين",
            fontFamily = AppFontFamily,
            fontSize = 12.5.sp,
            color = MutedDark,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 6.dp)
        )
    }
}

@Composable
private fun LoadBar() {
    val transition = rememberInfiniteTransition(label = "loadbar")
    val left by transition.animateFloat(
        initialValue = 72f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loadbarOffset"
    )

    Box(
        modifier = Modifier
            .width(120.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(CardLight)
    ) {
        Box(
            modifier = Modifier
                .align(AbsoluteAlignment.TopLeft)
                .absoluteOffset(x = left.dp)
                .width(48.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(99.dp))
                .background(YellowHighlight)
        )
    }
}
