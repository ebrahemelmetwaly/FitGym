package com.example.fitgym.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.YellowHighlight

@Composable
fun GymButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** When non-null, exposed as the selected state (e.g. favorite toggle). */
    selected: Boolean? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = YellowHighlight,
            contentColor = OnYellow,
            disabledContainerColor = CardLight,
            disabledContentColor = MutedBlueGrey
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(
                if (selected != null) Modifier.semantics(mergeDescendants = true) { this.selected = selected }
                else Modifier
            )
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
