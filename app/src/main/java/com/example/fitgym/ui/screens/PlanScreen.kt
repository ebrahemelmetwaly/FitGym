package com.example.fitgym.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.data.GymData
import com.example.fitgym.data.Plan
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.navigation.Routes
import com.example.fitgym.navigation.navigateToTab
import com.example.fitgym.ui.components.GymBadge
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.GymButton
import com.example.fitgym.ui.components.GymConfirmDialog
import com.example.fitgym.ui.components.GymTopBar
import com.example.fitgym.ui.components.IconBox
import com.example.fitgym.ui.components.exercisesCountLabel
import com.example.fitgym.ui.components.formatVolumeWithUnit
import com.example.fitgym.ui.components.westernDigits
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.DisplayFontFamily
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.MutedDark
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.viewmodel.GymViewModel
import com.example.fitgym.viewmodel.WeeklySummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Home / plans. Stats, history, favorites and profile live in the bottom bar. */
@Composable
fun PlanScreen(
    navController: NavController,
    viewModel: GymViewModel
) {
    val selectedId by viewModel.selectedPlanId.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val summary by viewModel.weeklySummary.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var pendingPlanId by rememberSaveable { mutableStateOf<String?>(null) }
    var showClearHistoryConfirm by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteSessionId by rememberSaveable { mutableStateOf<Long?>(null) }

    fun requestSelectPlan(planId: String) {
        if (planId == selectedId) return
        if (viewModel.hasUnsavedProgress) pendingPlanId = planId
        else viewModel.selectPlan(planId)
    }

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = { GymBottomBar(navController = navController, currentRoute = Routes.PLANS) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                GymTopBar(
                    title = "FitGym · الرئيسية",
                    start = { IconBox { Text("🏋️", fontSize = 18.sp) } }
                )
            }

            item {
                Text(
                    text = "اختار نظام التدريب اللي يناسب هدفك وعدد أيامك. تقدر تغيّره في أي وقت، وتقدّمك المسجّل مش هيضيع.",
                    fontFamily = AppFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 24.7.sp,
                    color = MutedBlueGrey,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 13.dp)
                )
            }

            item {
                WeeklySummaryCard(
                    summary = summary,
                    usePounds = settings.usePounds,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
                )
            }

            item {
                Text(
                    text = "اختر خطتك",
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TextWhite,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                )
            }

            items(GymData.plans, key = { it.id }) { plan ->
                PlanCard(
                    plan = plan,
                    selected = plan.id == selectedId,
                    onClick = { requestSelectPlan(plan.id) },
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
                )
            }

            item {
                GymButton(
                    text = "ابدأ الخطة المختارة ← تمرين اليوم",
                    onClick = { navController.navigateToTab(Routes.WORKOUT) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سجل الجلسات",
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = TextWhite
                    )
                    if (sessions.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button) { showClearHistoryConfirm = true }
                                .semantics { contentDescription = "مسح سجل الجلسات بالكامل" }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "مسح السجل",
                                fontFamily = AppFontFamily,
                                fontSize = 13.sp,
                                color = MutedBlueGrey
                            )
                        }
                    }
                }
            }

            if (sessions.isEmpty()) {
                item {
                    Text(
                        text = "لسه مفيش جلسات محفوظة. خلّص أول تمرين من شاشة «تمرين اليوم» وهيظهر هنا.",
                        fontFamily = AppFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 24.sp,
                        color = MutedBlueGrey,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(sessions.take(10), key = { it.id }) { session ->
                    PlanSessionCard(
                        session = session,
                        usePounds = settings.usePounds,
                        onDelete = { pendingDeleteSessionId = session.id },
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 10.dp)
                    )
                }
                if (sessions.size > 10) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, LineColor, RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) { navController.navigateToTab(Routes.HISTORY) }
                                .semantics { contentDescription = "عرض كل الجلسات في السجل الكامل" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "عرض كل الجلسات (${sessions.size}) ←",
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = YellowHighlight
                            )
                        }
                    }
                }
            }
        }
    }

    pendingPlanId?.let { target ->
        val targetName = GymData.planById(target)?.nameAr ?: ""
        GymConfirmDialog(
            title = "تبديل الخطة؟",
            message = "عندك تقدم مش محفوظ في تمرين النهارده. لو بدّلت لخطة «$targetName» دلوقتي، التقدم ده هيضيع. كمّل وانهي التمرين الأول لو عايز تحفظه.",
            confirmText = "بدّل وضيّع التقدم",
            cancelText = "خليك هنا",
            destructive = true,
            onConfirm = {
                pendingPlanId = null
                viewModel.selectPlan(target)
            },
            onDismiss = { pendingPlanId = null }
        )
    }

    if (showClearHistoryConfirm) {
        GymConfirmDialog(
            title = "مسح سجل الجلسات؟",
            message = "هيتمسح كل سجل الجلسات المحفوظ (${sessions.size} جلسة) ومش هتقدر ترجّعه.",
            confirmText = "امسح السجل",
            destructive = true,
            onConfirm = {
                showClearHistoryConfirm = false
                viewModel.clearHistory()
            },
            onDismiss = { showClearHistoryConfirm = false }
        )
    }

    pendingDeleteSessionId?.let { sessionId ->
        GymConfirmDialog(
            title = "حذف الجلسة؟",
            message = "هتتمسح الجلسة دي من السجل ومش هتقدر ترجّعها.",
            confirmText = "احذف الجلسة",
            destructive = true,
            onConfirm = {
                pendingDeleteSessionId = null
                viewModel.deleteSession(sessionId)
            },
            onDismiss = { pendingDeleteSessionId = null }
        )
    }
}

@Composable
private fun PlanCard(
    plan: Plan,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) YellowHighlight else LineColor,
                shape = shape
            )
            .selectable(selected = selected, role = Role.RadioButton) { onClick() }
            .semantics {
                contentDescription =
                    "خطة ${plan.nameAr}، ${plan.daysPerWeek} أيام في الأسبوع، مستوى ${plan.level}" +
                        if (selected) "، مختارة حاليًا" else ""
            }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = TextWhite
                            )
                        ) {
                            append(plan.nameAr)
                        }
                        append(" ")
                        withStyle(
                            SpanStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 13.sp,
                                color = MutedDark
                            )
                        ) {
                            append(plan.nameEn)
                        }
                    }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = plan.description.westernDigits(),
                    fontFamily = AppFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 23.4.sp,
                    color = MutedBlueGrey
                )
            }

            if (selected) {
                GymBadge(text = "مختارة ✓", highlighted = true)
            } else {
                GymBadge(text = plan.level, highlighted = false)
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            MetaText {
                append("📅 ")
                withStyle(SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) {
                    append("${plan.daysPerWeek} أيام")
                }
                append(" / أسبوع")
            }
            MetaText {
                append("المستوى: ")
                withStyle(SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) {
                    append(plan.level)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        MetaText { append(plan.split.westernDigits()) }
    }
}

@Composable
private fun MetaText(build: androidx.compose.ui.text.AnnotatedString.Builder.() -> Unit) {
    Text(
        text = buildAnnotatedString(build),
        fontFamily = AppFontFamily,
        fontSize = 12.5.sp,
        color = MutedBlueGrey
    )
}

@Composable
private fun WeeklySummaryCard(
    summary: WeeklySummary,
    usePounds: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(1.dp, YellowHighlight, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ملخص تقدمك الأسبوعي",
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = TextWhite
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryStat(value = summary.sessionsThisWeek.toString(), label = "جلسة الأسبوع ده")
            SummaryStat(value = summary.doneSetsThisWeek.toString(), label = "مجموعة منجزة")
            SummaryStat(
                value = formatVolumeWithUnit(summary.totalVolumeKgThisWeek, usePounds),
                label = "حجم تدريب"
            )
            SummaryStat(value = summary.favoritesCount.toString(), label = "تمرين مفضل")
        }
        if (summary.currentStreakDays > 0) {
            Text(
                text = "🔥 سلسلة ${summary.currentStreakDays} يوم تمرين متواصل — كمّل!",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = YellowHighlight
            )
        }
        Text(
            text = "مكتبة التمارين: ${exercisesCountLabel(GymData.exercises.size)} · " +
                "${GymData.muscles.size} عضلات · ${GymData.plans.size} خطط",
            fontFamily = AppFontFamily,
            fontSize = 12.5.sp,
            color = MutedBlueGrey
        )
    }
}

@Composable
private fun SummaryStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = YellowHighlight
        )
        Text(
            text = label,
            fontFamily = AppFontFamily,
            fontSize = 11.sp,
            color = MutedBlueGrey
        )
    }
}

@Composable
private fun PlanSessionCard(
    session: WorkoutSession,
    usePounds: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val dateText = SimpleDateFormat("EEEE d MMMM · h:mm a", Locale("ar"))
        .format(Date(session.finishedAtMillis))
        .westernDigits()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (session.planName.isEmpty()) {
                    "جلسة تمرين"
                } else {
                    "خطة ${session.planName.westernDigits()}"
                },
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextWhite
            )
            Text(
                text = dateText,
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                color = MutedBlueGrey
            )
            Text(
                text = "خلّصت ${session.doneSets} من ${session.totalSets} مجموعات · " +
                    "حجم ${formatVolumeWithUnit(session.totalVolumeKg, usePounds)}",
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                color = MutedBlueGrey
            )
        }
        GymBadge(
            text = "${session.completionPercent}%",
            highlighted = session.completionPercent == 100
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onDelete)
                .semantics { contentDescription = "حذف جلسة $dateText" },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✕",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MutedBlueGrey
            )
        }
    }
}
