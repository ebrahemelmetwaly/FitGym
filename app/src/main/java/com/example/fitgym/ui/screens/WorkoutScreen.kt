package com.example.fitgym.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.data.Exercise
import com.example.fitgym.data.GymData
import com.example.fitgym.data.WorkoutSet
import com.example.fitgym.navigation.Routes
import com.example.fitgym.navigation.navigateToTab
import com.example.fitgym.ui.components.BackIconBox
import com.example.fitgym.ui.components.ExerciseImage
import com.example.fitgym.ui.components.GymBadge
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.GymButton
import com.example.fitgym.ui.components.GymConfirmDialog
import com.example.fitgym.ui.components.GymTextField
import com.example.fitgym.ui.components.GymToast
import com.example.fitgym.ui.components.GymTopBar
import com.example.fitgym.ui.components.displayToKg
import com.example.fitgym.ui.components.formatDisplayWeight
import com.example.fitgym.ui.components.kgToDisplay
import com.example.fitgym.ui.components.weightUnitLabel
import com.example.fitgym.ui.components.westernDigits
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.DangerRed
import com.example.fitgym.ui.theme.DoneBg
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.SuccessBorder
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.util.WorkoutReminders
import com.example.fitgym.util.parseLocalizedFloat
import com.example.fitgym.util.parseLocalizedInt
import com.example.fitgym.viewmodel.GymViewModel
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(navController: NavController, viewModel: GymViewModel) {
    val sets by viewModel.workoutSets.collectAsState()
    val planId by viewModel.selectedPlanId.collectAsState()
    val dayIndex by viewModel.selectedDayIndex.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val plan = GymData.planById(planId)
    val day = GymData.planDay(planId, dayIndex)
    val doneCount = sets.count { it.done }

    // One card per exercise, in workout order (groupBy keeps first-seen order).
    val exerciseGroups = sets.groupBy { it.exerciseId }.entries.toList()
    val presentExerciseIds = exerciseGroups.map { it.key }.toSet()

    var pendingDayIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var replaceExerciseId by rememberSaveable { mutableStateOf<Int?>(null) }
    var finishMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var finishIsError by rememberSaveable { mutableStateOf(false) }

    fun requestSelectDay(index: Int) {
        if (index == dayIndex) return
        if (viewModel.hasUnsavedProgress) pendingDayIndex = index
        else viewModel.selectDay(index)
    }

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = { GymBottomBar(navController = navController, currentRoute = Routes.WORKOUT) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                GymTopBar(
                    title = "برنامج التمرين",
                    start = { BackIconBox(onClick = { navController.navigateToTab(Routes.PLANS) }) }
                )
            }

            item {
                WorkoutHeader(
                    planName = plan?.nameAr ?: "",
                    dayName = (day?.name ?: "").westernDigits(),
                    dayFocus = day?.focus ?: "",
                    done = doneCount,
                    total = sets.size
                )
            }

            item {
                DaySelector(
                    dayNames = plan?.days?.map { it.name.westernDigits() } ?: emptyList(),
                    selectedIndex = dayIndex,
                    onSelect = ::requestSelectDay
                )
            }

            if (exerciseGroups.isEmpty()) {
                item {
                    Text(
                        text = "مفيش تمارين في اليوم ده. اختر يوم تاني أو غيّر الخطة من الرئيسية.",
                        fontFamily = AppFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 26.sp,
                        color = MutedBlueGrey,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 26.dp, vertical = 24.dp)
                    )
                }
            }

            items(
                exerciseGroups,
                key = { (exerciseId, _) -> "$planId-$dayIndex-$exerciseId" }
            ) { (exerciseId, exerciseSets) ->
                val position = exerciseGroups.indexOfFirst { it.key == exerciseId }
                WorkoutExerciseCard(
                    exerciseId = exerciseId,
                    exerciseName = exerciseSets.first().exerciseName,
                    sets = exerciseSets,
                    usePounds = settings.usePounds,
                    canMoveUp = position > 0,
                    canMoveDown = position < exerciseGroups.lastIndex,
                    onToggleSet = viewModel::toggleSet,
                    onWeightChange = viewModel::updateWeight,
                    onRepsChange = viewModel::updateReps,
                    onAddSet = { viewModel.addSet(exerciseId) },
                    onRemoveSet = viewModel::removeSet,
                    onReplace = { replaceExerciseId = exerciseId },
                    onMove = { up -> viewModel.moveExercise(exerciseId, up) }
                )
            }

            item {
                RestTimerCard(defaultRestSeconds = settings.defaultRestSeconds)
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    GymButton(
                        text = "إنهاء التمرين وحفظ الجلسة ✓",
                        enabled = doneCount > 0,
                        onClick = {
                            val saved = viewModel.finishWorkout()
                            finishIsError = !saved
                            finishMessage = if (saved) {
                                if (sets.isNotEmpty() && doneCount == sets.size) {
                                    "🎉 تمرين كامل! خلّصت كل المجموعات واتحفظت الجلسة في السجل."
                                } else {
                                    "اتحفظت الجلسة في السجل: خلّصت $doneCount من ${sets.size} مجموعات. كمّل الباقي المرة الجاية 💪"
                                }
                            } else {
                                "مقدرناش نحفظ الجلسة. علّم مجموعة واحدة على الأقل منجزة وحاول تاني."
                            }
                        }
                    )
                    if (doneCount == 0) {
                        Text(
                            text = "علّم مجموعة واحدة على الأقل إنها خلصت عشان تقدر تنهي التمرين وتحفظ الجلسة.",
                            fontFamily = AppFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 22.sp,
                            color = MutedBlueGrey,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    finishMessage?.let {
                        GymToast(
                            text = it,
                            isError = finishIsError,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }

    pendingDayIndex?.let { target ->
        GymConfirmDialog(
            title = "تبديل اليوم؟",
            message = "عندك تقدم مش محفوظ في تمرين النهارده. لو بدّلت اليوم دلوقتي، التقدم ده هيضيع. كمّل وانهي التمرين الأول لو عايز تحفظه.",
            confirmText = "بدّل وضيّع التقدم",
            cancelText = "خليك هنا",
            destructive = true,
            onConfirm = {
                pendingDayIndex = null
                finishMessage = null
                viewModel.selectDay(target)
            },
            onDismiss = { pendingDayIndex = null }
        )
    }

    replaceExerciseId?.let { oldId ->
        ReplaceExerciseDialog(
            currentExerciseId = oldId,
            presentExerciseIds = presentExerciseIds,
            onPick = { newId ->
                replaceExerciseId = null
                viewModel.replaceExercise(oldId, newId)
            },
            onDismiss = { replaceExerciseId = null }
        )
    }
}

@Composable
private fun WorkoutHeader(
    planName: String,
    dayName: String,
    dayFocus: String,
    done: Int,
    total: Int
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = "اليوم: $dayName · $dayFocus",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                color = TextWhite
            )
            Text(
                text = "الخطة: $planName",
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                lineHeight = 24.7.sp,
                color = MutedBlueGrey
            )
        }
        GymBadge(text = "$done / $total مجموعات", highlighted = true)
    }
}

@Composable
private fun DaySelector(dayNames: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    if (dayNames.size < 2) return
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(dayNames) { index, name ->
            val selected = index == selectedIndex
            val shape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(shape)
                    .background(if (selected) YellowHighlight else CardDark)
                    .border(1.dp, if (selected) YellowHighlight else LineColor, shape)
                    .selectable(selected = selected, role = Role.Tab) { onSelect(index) }
                    .semantics { contentDescription = "اختيار $name" }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name,
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (selected) OnYellow else TextWhite
                )
            }
        }
    }
}

/**
 * One exercise with all of its sets grouped inside a single card: photo,
 * replace/move actions, one row per set (actual reps + weight), add-set.
 */
@Composable
private fun WorkoutExerciseCard(
    exerciseId: Int,
    exerciseName: String,
    sets: List<WorkoutSet>,
    usePounds: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleSet: (Int) -> Unit,
    onWeightChange: (Int, Float) -> Unit,
    onRepsChange: (Int, Int) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onReplace: () -> Unit,
    onMove: (Boolean) -> Unit
) {
    val exercise = remember(exerciseId) { GymData.exerciseById(exerciseId) }
    val doneCount = sets.count { it.done }
    val allDone = sets.isNotEmpty() && doneCount == sets.size
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(if (allDone) DoneBg else CardDark)
            .border(1.dp, if (allDone) SuccessBorder else LineColor, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseImage(
                exerciseId = exerciseId,
                contentDescription = "صورة تمرين $exerciseName",
                fallbackIcon = exercise?.let { ex ->
                    GymData.muscles.find { it.id == ex.muscleId }?.icon
                } ?: R.drawable.ic_dumbbell,
                fallbackIconSize = 30.dp,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exerciseName,
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = listOfNotNull(
                    exercise?.nameEn?.takeIf { it.isNotBlank() },
                    exercise?.let { GymData.muscleName(it.muscleId) }?.takeIf { it.isNotBlank() },
                    exercise?.equipment?.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = AppFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MutedBlueGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            GymBadge(
                text = if (allDone) "خلص ✓" else "$doneCount / ${sets.size}",
                highlighted = allDone
            )
        }

        // Replace / reorder actions, each a >=48dp target.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionChip(
                text = "⇄ استبدال التمرين",
                contentDescription = "استبدال تمرين $exerciseName بتمرين آخر لنفس العضلة",
                onClick = onReplace
            )
            Spacer(Modifier.weight(1f))
            SquareAction(
                text = "↑",
                contentDescription = "تحريك $exerciseName لأعلى",
                enabled = canMoveUp,
                onClick = { onMove(true) }
            )
            SquareAction(
                text = "↓",
                contentDescription = "تحريك $exerciseName لأسفل",
                enabled = canMoveDown,
                onClick = { onMove(false) }
            )
        }

        sets.forEachIndexed { index, set ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(1.dp)
                        .background(LineColor)
                )
            }
            key(set.id) {
                SetRow(
                    set = set,
                    exerciseName = exerciseName,
                    usePounds = usePounds,
                    canRemove = sets.size > 1,
                    onToggle = { onToggleSet(set.id) },
                    onWeightChange = { onWeightChange(set.id, it) },
                    onRepsChange = { onRepsChange(set.id, it) },
                    onRemove = { onRemoveSet(set.id) }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, LineColor, RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onAddSet)
                .semantics { contentDescription = "إضافة مجموعة لتمرين $exerciseName" },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+ إضافة مجموعة",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = YellowHighlight
            )
        }
    }
}

@Composable
private fun ActionChip(text: String, contentDescription: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(CardLight)
            .border(1.dp, LineColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = TextWhite
        )
    }
}

@Composable
private fun SquareAction(
    text: String,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(shape)
            .background(CardLight)
            .border(1.dp, LineColor, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextWhite
        )
    }
}

/**
 * A single set: done toggle + target, then actual-reps and weight fields.
 * Weight is shown/typed in the chosen unit (kg or lb) and stored in kg.
 * Both fields accept Arabic-Indic digits via the util parsers.
 */
@Composable
private fun SetRow(
    set: WorkoutSet,
    exerciseName: String,
    usePounds: Boolean,
    canRemove: Boolean,
    onToggle: () -> Unit,
    onWeightChange: (Float) -> Unit,
    onRepsChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    var repsText by remember(set.id, set.exerciseId) {
        mutableStateOf(if (set.actualReps > 0) set.actualReps.toString() else "")
    }
    var repsFocused by remember(set.id) { mutableStateOf(false) }
    // Sync if the value changes elsewhere (reset after finish, replace...),
    // without fighting the user while they are typing.
    LaunchedEffect(set.actualReps) {
        if (!repsFocused && parseLocalizedInt(repsText) != set.actualReps) {
            repsText = if (set.actualReps > 0) set.actualReps.toString() else ""
        }
    }

    var weightText by remember(set.id, set.exerciseId, usePounds) {
        mutableStateOf(
            if (set.weight > 0f) {
                formatDisplayWeight(
                    kgToDisplay(set.weight, usePounds),
                    maxDecimals = if (usePounds) 1 else 2
                )
            } else {
                ""
            }
        )
    }
    var weightFocused by remember(set.id) { mutableStateOf(false) }
    LaunchedEffect(set.weight, usePounds) {
        if (!weightFocused) {
            val currentKg = parseLocalizedFloat(weightText)?.let { displayToKg(it, usePounds) } ?: 0f
            if (abs(currentKg - set.weight) > 0.01f) {
                weightText = if (set.weight > 0f) {
                    formatDisplayWeight(
                        kgToDisplay(set.weight, usePounds),
                        maxDecimals = if (usePounds) 1 else 2
                    )
                } else {
                    ""
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (set.done) YellowHighlight else CardLight)
                    .border(2.dp, if (set.done) YellowHighlight else LineColor, CircleShape)
                    .toggleable(value = set.done, role = Role.Checkbox) { onToggle() }
                    .semantics {
                        contentDescription =
                            "إنهاء مجموعة ${set.setNumber} من $exerciseName"
                    },
                contentAlignment = Alignment.Center
            ) {
                if (set.done) {
                    Text("✓", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnYellow)
                }
            }

            Text(
                text = "مجموعة ${set.setNumber} · هدف ${set.targetReps} عدّة",
                fontFamily = AppFontFamily,
                fontWeight = if (set.done) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.5.sp,
                color = if (set.done) TextWhite else MutedBlueGrey,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .alpha(if (canRemove) 1f else 0.35f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canRemove, role = Role.Button, onClick = onRemove)
                    .semantics {
                        contentDescription = if (canRemove) {
                            "حذف مجموعة ${set.setNumber} من $exerciseName"
                        } else {
                            "لا يمكن حذف المجموعة الوحيدة في $exerciseName"
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DangerRed)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 58.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "عدات فعلية",
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                color = MutedBlueGrey
            )
            GymTextField(
                value = repsText,
                onValueChange = { input ->
                    val clean = input.filter { it.isDigit() || it in '٠'..'٩' || it in '۰'..'۹' }
                        .take(3)
                    repsText = clean
                    onRepsChange(parseLocalizedInt(clean) ?: 0)
                },
                modifier = Modifier
                    .width(64.dp)
                    .onFocusChanged { repsFocused = it.isFocused },
                placeholder = set.targetReps.toString(),
                centered = true,
                keyboardType = KeyboardType.Number,
                minHeight = 48.dp,
                contentPadding = PaddingValues(6.dp),
                contentDescription = "العدات الفعلية، مجموعة ${set.setNumber} من $exerciseName"
            )

            Text(
                text = "وزن",
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                color = MutedBlueGrey
            )
            GymTextField(
                value = weightText,
                onValueChange = { input ->
                    val clean = input.filter {
                        it.isDigit() || it in '٠'..'٩' || it in '۰'..'۹' ||
                            it == '.' || it == '٫' || it == ','
                    }.take(7)
                    val separators = clean.count { it == '.' || it == '٫' || it == ',' }
                    if (separators <= 1) {
                        weightText = clean
                        val parsed = parseLocalizedFloat(clean)
                        when {
                            clean.isEmpty() -> onWeightChange(0f)
                            parsed != null -> onWeightChange(displayToKg(parsed, usePounds))
                            // Lone separator etc.: keep typing, don't store yet.
                        }
                    }
                },
                modifier = Modifier
                    .width(76.dp)
                    .onFocusChanged { weightFocused = it.isFocused },
                placeholder = "0",
                centered = true,
                keyboardType = KeyboardType.Decimal,
                minHeight = 48.dp,
                contentPadding = PaddingValues(6.dp),
                contentDescription =
                    "الوزن بـ${weightUnitLabel(usePounds)}، مجموعة ${set.setNumber} من $exerciseName"
            )
            Text(
                text = weightUnitLabel(usePounds),
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                color = MutedBlueGrey
            )
        }
    }
}

/** Pick a same-muscle library exercise to swap in for the current one. */
@Composable
private fun ReplaceExerciseDialog(
    currentExerciseId: Int,
    presentExerciseIds: Set<Int>,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val current = GymData.exerciseById(currentExerciseId)
    val candidates = remember(currentExerciseId, presentExerciseIds) {
        GymData.exercises.filter { exercise ->
            exercise.id != currentExerciseId &&
                exercise.id !in presentExerciseIds &&
                (current == null || exercise.muscleId == current.muscleId)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(
                text = "استبدال «${current?.name ?: "التمرين"}»",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TextWhite
            )
        },
        text = {
            Column {
                Text(
                    text = if (current != null) {
                        "اختر تمرين بديل لعضلة ${GymData.muscleName(current.muscleId)} من المكتبة:"
                    } else {
                        "اختر تمرين بديل من المكتبة:"
                    },
                    fontFamily = AppFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    color = MutedBlueGrey,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                if (candidates.isEmpty()) {
                    Text(
                        text = "مفيش بدائل متاحة لنفس العضلة دلوقتي.",
                        fontFamily = AppFontFamily,
                        fontSize = 14.sp,
                        color = MutedBlueGrey
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(candidates, key = { it.id }) { exercise ->
                            ReplaceCandidateRow(exercise = exercise, onClick = { onPick(exercise.id) })
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    text = "إلغاء",
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MutedBlueGrey
                )
            }
        }
    )
}

@Composable
private fun ReplaceCandidateRow(exercise: Exercise, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "استبدال بـ${exercise.name}" }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExerciseImage(
            exerciseId = exercise.id,
            contentDescription = null,
            fallbackIcon = GymData.muscles.find { it.id == exercise.muscleId }?.icon
                ?: R.drawable.ic_dumbbell,
            fallbackIconSize = 26.dp,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exercise.name,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${exercise.equipment} · ${exercise.level} · ${exercise.setsLabel.westernDigits()}",
                fontFamily = AppFontFamily,
                fontSize = 12.sp,
                color = MutedBlueGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Rest timer, local to this screen. Counts against a wall-clock end time
 * (not delay-per-second), so backgrounding/jank cannot stretch the rest.
 * Default duration comes from settings; finishing beeps and vibrates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RestTimerCard(defaultRestSeconds: Int) {
    val context = LocalContext.current
    val clampedDefault = defaultRestSeconds.coerceIn(5, 900)

    var restSeconds by rememberSaveable { mutableIntStateOf(clampedDefault) }
    var remainingMs by rememberSaveable { mutableLongStateOf(clampedDefault * 1000L) }
    var running by rememberSaveable { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var endTimeMs by remember { mutableLongStateOf(0L) }
    var previousDefault by rememberSaveable { mutableIntStateOf(clampedDefault) }

    // Follow a changed settings default while idle (not on first composition,
    // and never mid-countdown).
    LaunchedEffect(clampedDefault) {
        if (clampedDefault != previousDefault) {
            previousDefault = clampedDefault
            if (!running) {
                restSeconds = clampedDefault
                remainingMs = clampedDefault * 1000L
                finished = false
            }
        }
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        if (endTimeMs == 0L) endTimeMs = System.currentTimeMillis() + remainingMs
        while (true) {
            val left = endTimeMs - System.currentTimeMillis()
            if (left <= 0L) {
                remainingMs = 0L
                endTimeMs = 0L
                running = false
                finished = true
                playRestFinishedSound(context)
                vibrateRestFinished(context)
                WorkoutReminders.showRestFinishedNotification(context)
                break
            }
            remainingMs = left
            delay(100L)
        }
    }

    fun startOrPause() {
        if (running) {
            remainingMs = (endTimeMs - System.currentTimeMillis()).coerceAtLeast(0L)
            endTimeMs = 0L
            running = false
        } else {
            if (remainingMs <= 0L) remainingMs = restSeconds * 1000L
            endTimeMs = System.currentTimeMillis() + remainingMs
            finished = false
            running = true
        }
    }

    fun restart() {
        running = false
        endTimeMs = 0L
        remainingMs = restSeconds * 1000L
        finished = false
    }

    val secondsLeft = ceil(remainingMs / 1000.0).toInt()

    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(YellowHighlight)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⏱ الراحة بين المجموعات",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = OnYellow
            )
            Text(
                text = formatRestTime(secondsLeft),
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
                color = OnYellow,
                modifier = Modifier.semantics {
                    contentDescription = "الوقت المتبقي للراحة ${formatRestTime(secondsLeft)}"
                }
            )
        }

        if (finished) {
            Text(
                text = "⏰ الراحة خلصت! يلا على المجموعة اللي بعدها.",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = OnYellow,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Slider(
            value = restSeconds.toFloat(),
            onValueChange = {
                val seconds = it.roundToInt()
                if (seconds != restSeconds) {
                    restSeconds = seconds
                    remainingMs = seconds * 1000L
                    finished = false
                }
            },
            valueRange = 30f..300f,
            steps = 17,
            enabled = !running,
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = "مدة الراحة بالثواني" },
            thumb = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(OnYellow, CircleShape)
                )
            },
            track = { state -> RestTrack(state) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TimerLabel("30 ثانية")
            TimerLabel("$restSeconds ثانية")
            TimerLabel("300 ثانية")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimerButton(
                text = when {
                    running -> "إيقاف مؤقت"
                    remainingMs in 1L until restSeconds * 1000L -> "استئناف الراحة"
                    else -> "ابدأ الراحة"
                },
                dark = true,
                onClick = ::startOrPause,
                modifier = Modifier.weight(1f)
            )
            TimerButton(
                text = "إعادة",
                dark = false,
                onClick = ::restart,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RestTrack(state: SliderState) {
    val range = state.valueRange
    val fraction = (state.value - range.start) / (range.endInclusive - range.start)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val y = size.height / 2
        drawLine(
            color = OnYellow.copy(alpha = 0.25f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = size.height,
            cap = StrokeCap.Round
        )
        val activeWidth = size.width * fraction
        val start = if (isRtl) size.width else 0f
        val end = if (isRtl) size.width - activeWidth else activeWidth
        drawLine(
            color = OnYellow,
            start = Offset(start, y),
            end = Offset(end, y),
            strokeWidth = size.height,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun TimerLabel(text: String) {
    Text(
        text = text,
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = OnYellow
    )
}

@Composable
private fun TimerButton(text: String, dark: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (dark) OnYellow else Color.Black.copy(alpha = 0.14f))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (dark) YellowHighlight else OnYellow
        )
    }
}

private fun formatRestTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

/** Short beep via ToneGenerator — no audio assets or libraries needed. */
private fun playRestFinishedSound(context: Context) {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 700)
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 900L)
    } catch (_: Exception) {
        // Sound is best-effort; vibration + on-screen message still fire.
    }
}

/**
 * Vibration via the system Vibrator (VIBRATE is declared in the manifest).
 * Any failure is swallowed so the timer never crashes.
 */
private fun vibrateRestFinished(context: Context) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        val pattern = longArrayOf(0L, 350L, 150L, 350L)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, -1)
        }
    } catch (_: Exception) {
        // Missing VIBRATE permission or no vibrator: ignore.
    }
}
