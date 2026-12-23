package com.example.fitgym.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.fitgym.R
import com.example.fitgym.data.ExerciseImages
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.ThumbDark
import com.example.fitgym.ui.theme.YellowHighlight

/**
 * Exercise image (`res/drawable-nodpi/ex_01.png` ..
 * `ex_48.png`, resolved through [ExerciseImages.resId]). When it returns 0
 * (no image for that exercise yet) we fall back to the muscle image when one
 * is supplied, otherwise the dumbbell icon, on the usual gradient thumb.
 *
 * The caller owns size/clip via [modifier]; this fills it.
 */
@Composable
fun ExerciseImage(
    exerciseId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    @DrawableRes fallbackIcon: Int = R.drawable.ic_dumbbell,
    fallbackIconSize: Dp = 40.dp,
    contentScale: ContentScale = ContentScale.Crop
) {
    val resId = ExerciseImages.resId(exerciseId)
    if (resId != 0) {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(colors = listOf(CardLight, ThumbDark))
            ),
            contentAlignment = Alignment.Center
        ) {
            if (fallbackIcon == R.drawable.ic_dumbbell) {
                Icon(
                    painter = painterResource(fallbackIcon),
                    contentDescription = contentDescription,
                    tint = YellowHighlight,
                    modifier = Modifier.size(fallbackIconSize)
                )
            } else {
                // Muscle fallback is a muscle image; fill the thumb.
                Image(
                    painter = painterResource(fallbackIcon),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
