package com.example.fitgym.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.data.WorkoutSession
import com.example.fitgym.navigation.Routes
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.util.bestWeightByExercise
import com.example.fitgym.util.currentStreakDays
import com.example.fitgym.util.weeklyVolumes
import com.example.fitgym.viewmodel.GymViewModel
import kotlin.math.max

/**
 * Statistics screen (FitGym v3).
 *
 * Data used:
 * - [GymViewModel.sessions]: StateFlow<List<WorkoutSession>> where each session
 *   exposes id, timestamp (epoch millis), planName, completedSets, totalSets,
 *   percent (0..100) and volume (kg x reps).
 *
 * Per-exercise best weights come from each session's `exerciseBests`
 * (List<SessionExerciseBest>) aggregated by util.bestWeightByExercise;
 * legacy sessions without exercise details contribute nothing, and if no
 * session has details yet an honest empty state is shown instead.
 * Weekly volumes and the streak use util.weeklyVolumes /
 * util.currentStreakDays.
 *
 * Weeks start on Saturday, matching the existing weekly summary in
 * GymViewModel (Egyptian week convention).
 */
@Composable
fun StatsScreen(
    navController: NavController,
    viewModel: GymViewModel,
    onBack: (() -> Unit)? = null
) {
    val sessions by viewModel.sessions.collectAsState()

    FeatureScaffold(
        title = "الإحصائيات",
        onBack = onBack,
        bottomBar = {
            GymBottomBar(navController = navController, currentRoute = Routes.STATS)
        }
    ) { padding ->
        FeatureColumn(padding) {
            if (sessions.isEmpty()) {
                EmptyStateCard(
                    emoji = "📊",
                    title = "لسه مفيش إحصائيات",
                    message = "خلّص أول تمرين من شاشة «تمرين اليوم» واحفظ الجلسة، " +
                        "وهتلاقي هنا حجم تدريبك الأسبوعي وسلسلة أيامك ومتوسط إنجازك."
                )
            } else {
                StatsContent(sessions = sessions)
            }
        }
    }
}

@Composable
private fun StatsContent(sessions: List<WorkoutSession>) {
    val nowMillis = remember(sessions) { System.currentTimeMillis() }
    val weekly = remember(sessions, nowMillis) {
        weeklyVolumes(sessions, nowMillis, weeks = 8).mapIndexed { index, (label, volume) ->
            WeekVolume(label = label, volumeKg = volume.toDouble(), isCurrentWeek = index == 7)
        }
    }
    val streakDays = remember(sessions, nowMillis) { currentStreakDays(sessions, nowMillis) }
    val averagePercent = remember(sessions) {
        sessions.map { it.percent.toDouble().coerceIn(0.0, 100.0) }.average()
    }
    val totalVolume = remember(sessions) { sessions.sumOf { it.volume.toDouble() } }
    val thisWeekVolume = weekly.lastOrNull()?.volumeKg ?: 0.0

    // Summary tiles, two per row.
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            emoji = "🏋️",
            value = formatWesternInt(sessions.size),
            label = "إجمالي الجلسات",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            emoji = "🔥",
            value = formatWesternInt(streakDays),
            label = "سلسلة أيام متتالية",
            modifier = Modifier.weight(1f)
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            emoji = "🎯",
            value = "${formatWesternNumber(averagePercent, maxDecimals = 0)}%",
            label = "متوسط الإنجاز",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            emoji = "⚖️",
            value = "${formatWesternNumber(thisWeekVolume)} كجم",
            label = "حجم تدريب الأسبوع ده",
            modifier = Modifier.weight(1f)
        )
    }

    SectionCard(title = "حجم التدريب الأسبوعي — آخر 8 أسابيع") {
        Text(
            text = "الحجم = مجموع (الوزن × العدّات) بالكيلوجرام في كل أسبوع، " +
                "والأسبوع بيبدأ يوم السبت. العمود الأصفر الفاتح هو الأسبوع الحالي.",
            fontFamily = AppFontFamily,
            fontSize = 12.sp,
            lineHeight = 22.sp,
            color = MutedBlueGrey
        )
        Spacer(Modifier.height(14.dp))
        WeeklyVolumeChart(weeks = weekly)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "إجمالي حجم التدريب المسجّل كله: ${formatWesternNumber(totalVolume)} كجم",
            fontFamily = AppFontFamily,
            fontSize = 13.sp,
            color = MutedBlueGrey
        )
    }

    // Best weights per exercise, from stored per-exercise session details.
    val bestWeights = remember(sessions) { bestWeightByExercise(sessions) }
    SectionCard(title = "أفضل الأوزان لكل تمرين") {
        if (bestWeights.isEmpty()) {
            // Honest empty state: older sessions stored only total volume.
            Text(
                text = "لسه مش متاحة للجلسات المحفوظة دي: الجلسات القديمة " +
                    "اتسجّلت بالحجم الكلي بس، من غير تفاصيل وزن كل تمرين " +
                    "لوحده. الجلسات الجديدة هتتسجّل بتفاصيل كل تمرين، " +
                    "وأفضل أوزانك هتظهر هنا تلقائيًا.",
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                lineHeight = 24.sp,
                color = MutedBlueGrey
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bestWeights.forEach { best ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = best.exerciseName,
                            fontFamily = AppFontFamily,
                            fontSize = 14.sp,
                            color = TextWhite,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${formatWesternNumber(best.bestWeightKg.toDouble())} كجم",
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = YellowHighlight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(6.dp))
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
            fontSize = 12.sp,
            color = MutedBlueGrey
        )
    }
}

private data class WeekVolume(
    /** Week-start label "day/month" with Western digits, from util.weeklyVolumes. */
    val label: String,
    val volumeKg: Double,
    val isCurrentWeek: Boolean
)

/**
 * Bar chart drawn with Compose Canvas only (no chart library).
 * Oldest week first; in RTL the first bar is drawn at the right, so time
 * flows right-to-left like the rest of the Arabic UI.
 */
@Composable
private fun WeeklyVolumeChart(weeks: List<WeekVolume>) {
    val textMeasurer = rememberTextMeasurer()
    val maxVolume = max(weeks.maxOfOrNull { it.volumeKg } ?: 0.0, 1.0)
    val valueLabelStyle = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = 10.sp,
        color = MutedBlueGrey,
        textAlign = TextAlign.Center
    )
    val chartDescription = remember(weeks) {
        weeks.joinToString(separator = "، ") { week ->
            "أسبوع ${week.label}: " +
                "${formatWesternNumber(week.volumeKg)} كيلوجرام" +
                if (week.isCurrentWeek) " (الأسبوع الحالي)" else ""
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .semantics {
                    contentDescription = "رسم أعمدة لحجم التدريب الأسبوعي. $chartDescription"
                }
        ) {
            if (weeks.isEmpty()) return@Canvas

            val labelSpacePx = 22.dp.toPx()
            val chartHeight = size.height - labelSpacePx
            val slotWidth = size.width / weeks.size
            val barWidth = slotWidth * 0.55f
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            // Baseline.
            drawLine(
                color = LineColor,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 1.5.dp.toPx()
            )

            weeks.forEachIndexed { index, week ->
                // RTL: oldest week at the right edge.
                val slotLeft = size.width - slotWidth * (index + 1)
                val barLeft = slotLeft + (slotWidth - barWidth) / 2f
                val fraction = (week.volumeKg / maxVolume).toFloat().coerceIn(0f, 1f)
                // Keep a visible sliver for zero weeks so the axis reads clearly.
                val barHeight = max(chartHeight * fraction, 3.dp.toPx())
                val barTop = chartHeight - barHeight

                drawRoundRect(
                    color = if (week.isCurrentWeek) {
                        YellowHighlight
                    } else {
                        YellowHighlight.copy(alpha = 0.38f)
                    },
                    topLeft = Offset(barLeft, barTop),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )

                val label = formatWesternNumber(week.volumeKg, maxDecimals = 0)
                val layout = textMeasurer.measure(label, valueLabelStyle)
                val labelX = (slotLeft + (slotWidth - layout.size.width) / 2f)
                    .coerceIn(0f, max(size.width - layout.size.width, 0f))
                val labelY = max(barTop - layout.size.height - 4.dp.toPx(), 0f)
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(labelX, labelY)
                )
            }
        }

        // Week-start date labels, aligned with the RTL bar order above.
        Row(modifier = Modifier.fillMaxWidth()) {
            weeks.forEach { week ->
                Box(modifier = Modifier.weight(1f)) {
                    Text(
                        text = week.label,
                        fontFamily = AppFontFamily,
                        fontSize = 10.sp,
                        fontWeight = if (week.isCurrentWeek) FontWeight.Bold else FontWeight.Normal,
                        color = if (week.isCurrentWeek) YellowHighlight else MutedBlueGrey,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        Text(
            text = "تاريخ بداية كل أسبوع (يوم/شهر) — الأحدث على الشمال",
            fontFamily = AppFontFamily,
            fontSize = 11.sp,
            color = MutedBlueGrey,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
