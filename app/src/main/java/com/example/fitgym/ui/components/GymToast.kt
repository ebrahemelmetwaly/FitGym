package com.example.fitgym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.ErrorBg
import com.example.fitgym.ui.theme.ErrorBorder
import com.example.fitgym.ui.theme.ErrorText
import com.example.fitgym.ui.theme.SuccessBg
import com.example.fitgym.ui.theme.SuccessBorder
import com.example.fitgym.ui.theme.SuccessText

@Composable
fun GymToast(text: String, modifier: Modifier = Modifier, isError: Boolean = false) {
    val shape = RoundedCornerShape(12.dp)
    Text(
        text = text.westernDigits(),
        fontFamily = AppFontFamily,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = if (isError) ErrorText else SuccessText,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isError) ErrorBg else SuccessBg)
            .border(1.dp, if (isError) ErrorBorder else SuccessBorder, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}
