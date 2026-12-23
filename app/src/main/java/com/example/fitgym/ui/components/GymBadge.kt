package com.example.fitgym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.YellowHighlight

@Composable
fun GymBadge(text: String, highlighted: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(999.dp)
    Text(
        text = text.westernDigits(),
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = if (highlighted) OnYellow else MutedBlueGrey,
        maxLines = 1,
        modifier = modifier
            .clip(shape)
            .background(if (highlighted) YellowHighlight else CardLight)
            .then(if (highlighted) Modifier else Modifier.border(1.dp, LineColor, shape))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}
