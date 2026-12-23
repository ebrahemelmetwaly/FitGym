package com.example.fitgym.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.DangerRed
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight

/**
 * Shared confirmation dialog (switch plan/day with unsaved progress, clear
 * history, delete a session...). Buttons keep a >=48dp touch target.
 */
@Composable
fun GymConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String = "إلغاء",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(
                text = title,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TextWhite
            )
        },
        text = {
            Text(
                text = message,
                fontFamily = AppFontFamily,
                fontSize = 14.sp,
                lineHeight = 24.sp,
                color = MutedBlueGrey
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    text = confirmText,
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (destructive) DangerRed else YellowHighlight
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    text = cancelText,
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MutedBlueGrey
                )
            }
        }
    )
}
