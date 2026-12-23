package com.example.fitgym.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.navigation.Routes
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.DangerRed
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.viewmodel.GymViewModel

/**
 * Full workout history (FitGym v3).
 *
 * Uses [GymViewModel.sessions] (each session exposes id,
 * timestamp, planName, completedSets, totalSets, percent, volume),
 * [GymViewModel.deleteSession] and [GymViewModel.clearHistory].
 * Deleting one session and clearing everything both ask for confirmation.
 */
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: GymViewModel,
    onBack: (() -> Unit)? = null
) {
    val sessions by viewModel.sessions.collectAsState()
    val sortedSessions = remember(sessions) {
        sessions.sortedByDescending { it.timestamp }
    }

    var sessionToDelete by remember { mutableStateOf<WorkoutSession?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    FeatureScaffold(
        title = "سجل الجلسات",
        onBack = onBack,
        bottomBar = {
            GymBottomBar(navController = navController, currentRoute = Routes.HISTORY)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = FeatureContentPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sortedSessions.isEmpty()) {
                item {
                    EmptyStateCard(
                        emoji = "🗂️",
                        title = "السجل فاضي",
                        message = "لسه مفيش جلسات محفوظة. خلّص تمرين من شاشة " +
                            "«تمرين اليوم» وهيظهر هنا بتاريخه ونسبة إنجازه وحجم التدريب."
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "كل الجلسات (${formatWesternInt(sortedSessions.size)})",
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextWhite
                        )
                        DangerTextButton(
                            text = "مسح الكل",
                            contentDescription = "مسح كل جلسات السجل",
                            onClick = { showClearAllDialog = true }
                        )
                    }
                }

                items(sortedSessions, key = { it.id }) { session ->
                    HistorySessionCard(
                        session = session,
                        onDelete = { sessionToDelete = session }
                    )
                }
            }
        }
    }

    sessionToDelete?.let { session ->
        HistoryConfirmDialog(
            title = "حذف الجلسة؟",
            message = "هيتم حذف جلسة «${session.planName.ifBlank { "جلسة تدريب" }}» " +
                "بتاريخ ${formatSessionDateTime(session.timestamp)} نهائيًا من السجل، " +
                "ومش هتقدر ترجعها.",
            confirmText = "حذف",
            onConfirm = {
                viewModel.deleteSession(session.id)
                sessionToDelete = null
            },
            onDismiss = { sessionToDelete = null }
        )
    }

    if (showClearAllDialog) {
        HistoryConfirmDialog(
            title = "مسح السجل كله؟",
            message = "هيتم حذف كل الجلسات المحفوظة (${formatWesternInt(sortedSessions.size)} جلسة) " +
                "نهائيًا، والإحصائيات هترجع من الصفر. الخطط والمفضلة مش هيتأثروا.",
            confirmText = "مسح الكل",
            onConfirm = {
                viewModel.clearHistory()
                showClearAllDialog = false
            },
            onDismiss = { showClearAllDialog = false }
        )
    }
}

@Composable
private fun HistorySessionCard(
    session: WorkoutSession,
    onDelete: () -> Unit
) {
    val percent = session.percent.toDouble().coerceIn(0.0, 100.0)
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.planName.ifBlank { "جلسة تدريب" },
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextWhite
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatSessionDateTime(session.timestamp),
                    fontFamily = AppFontFamily,
                    fontSize = 12.sp,
                    color = MutedBlueGrey
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "${formatWesternNumber(percent, maxDecimals = 0)}%",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = YellowHighlight
            )
        }

        Spacer(Modifier.height(12.dp))
        CompletionBar(percent = percent)
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "المجموعات: ${formatWesternInt(session.completedSets)} من " +
                    "${formatWesternInt(session.totalSets)}" +
                    "  ·  الحجم: ${formatWesternNumber(session.volume.toDouble())} كجم",
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                color = MutedBlueGrey,
                modifier = Modifier.weight(1f)
            )
            DangerTextButton(
                text = "حذف",
                contentDescription = "حذف جلسة ${session.planName.ifBlank { "تدريب" }} " +
                    "بتاريخ ${formatSessionDateTime(session.timestamp)}",
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun CompletionBar(percent: Double) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(shape)
            .background(BackgroundDark)
            .border(1.dp, LineColor, shape)
            .semantics {
                contentDescription =
                    "نسبة إنجاز الجلسة ${formatWesternNumber(percent, maxDecimals = 0)} بالمئة"
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = (percent / 100.0).toFloat().coerceIn(0f, 1f))
                .height(10.dp)
                .clip(shape)
                .background(YellowHighlight)
        )
    }
}

/** Bordered danger button with a full 48dp touch target. */
@Composable
private fun DangerTextButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(CardDark)
            .border(1.dp, DangerRed, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = DangerRed
        )
    }
}

@Composable
private fun HistoryConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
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
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = confirmText,
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = DangerRed
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = "إلغاء",
                    fontFamily = AppFontFamily,
                    color = TextWhite
                )
            }
        }
    )
}
