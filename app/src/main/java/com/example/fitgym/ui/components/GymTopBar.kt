package com.example.fitgym.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.DisplayFontFamily
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight

@Composable
fun GymTopBar(
    title: String,
    start: @Composable () -> Unit = { Spacer(Modifier.size(48.dp)) },
    end: @Composable () -> Unit = { Spacer(Modifier.size(48.dp)) }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        start()
        Text(
            text = title.westernDigits(),
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = TextWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        end()
    }
}

/**
 * 48dp icon button (minimum touch target). Pass [checked] for toggle buttons
 * (e.g. favorite) so screen readers announce the on/off state; otherwise it
 * is a plain button when [onClick] is set.
 */
@Composable
fun IconBox(
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    highlighted: Boolean = false,
    checked: Boolean? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(if (highlighted) YellowHighlight else CardDark)
            .border(1.dp, if (highlighted) YellowHighlight else LineColor, shape)
            .then(
                when {
                    checked != null && onClick != null -> Modifier.toggleable(
                        value = checked,
                        role = Role.Checkbox,
                        onValueChange = { onClick() }
                    )
                    onClick != null -> Modifier.clickable(role = Role.Button, onClick = onClick)
                    else -> Modifier
                }
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun BackIconBox(onClick: () -> Unit) {
    IconBox(onClick = onClick, contentDescription = "رجوع") {
        Text("→", fontSize = 18.sp, color = TextWhite)
    }
}
