package com.example.fitgym.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.fitgym.data.UserSettings
import com.example.fitgym.navigation.Routes
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.GymButton
import com.example.fitgym.ui.components.GymTextField
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.DangerRed
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.SuccessBg
import com.example.fitgym.ui.theme.SuccessBorder
import com.example.fitgym.ui.theme.SuccessText
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.util.WorkoutReminders
import com.example.fitgym.viewmodel.GymViewModel
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Profile & settings screen (FitGym v3).
 *
 * Data used:
 * - [GymViewModel.settings]: StateFlow<UserSettings> with fields name,
 *   bodyWeightKg, heightCm, goal (String), usePounds, defaultRestSeconds,
 *   reminderEnabled, reminderDays (Set<Int>, Calendar.DAY_OF_WEEK values:
 *   1=Sunday .. 7=Saturday),
 *   reminderHour, reminderMinute.
 * - [GymViewModel.updateSettings] — every change is saved immediately.
 * - [GymViewModel.exportBackupJson] / [GymViewModel.importBackupJson].
 *
 * Reminder changes are also pushed to [WorkoutReminders] so the alarm always
 * matches the saved settings. POST_NOTIFICATIONS is requested from this
 * screen on Android 13+ when reminders are switched on.
 *
 * Text fields keep local state (initialised once from settings, re-synced
 * after a successful import) so typing is never fought by the settings flow
 * echoing back. Numeric fields accept Arabic-Indic digits and show Western
 * digits.
 */

private val GoalOptions = listOf(
    "بناء عضلات",
    "خسارة دهون",
    "زيادة قوة",
    "لياقة عامة",
    "الحفاظ على الوزن"
)

private val RestSecondOptions = listOf(30, 60, 90, 120, 180)

/**
 * Chips are displayed Monday-first, but stored reminderDays values are
 * Calendar.DAY_OF_WEEK numbers (1=Sunday .. 7=Saturday), matching
 * UserSettings.
 */
private val WeekdayLabels = listOf(
    "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد"
)
private val WeekdayValues = listOf(2, 3, 4, 5, 6, 7, 1) // Mon..Sun as DAY_OF_WEEK

private const val KG_PER_POUND = 0.45359237

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: GymViewModel,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsState()

    // Local field state, initialised from the first settings value.
    var nameText by remember { mutableStateOf(settings.name) }
    var weightText by remember {
        mutableStateOf(formatFieldNumber(kgToDisplayValue(settings.bodyWeightKg, settings.usePounds)))
    }
    var heightText by remember { mutableStateOf(formatFieldNumber(settings.heightCm.toDouble())) }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    fun showStatus(message: String, isError: Boolean = false) {
        statusMessage = message
        statusIsError = isError
    }

    fun resetFieldsFrom(s: UserSettings) {
        nameText = s.name
        weightText = formatFieldNumber(kgToDisplayValue(s.bodyWeightKg, s.usePounds))
        heightText = formatFieldNumber(s.heightCm.toDouble())
    }

    fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    var notificationGranted by remember { mutableStateOf(hasNotificationPermission()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationGranted = granted
        if (granted) {
            showStatus("تمام، إذن الإشعارات اتفعّل والتذكير هيوصلك في معاده ✅")
        } else {
            showStatus(
                "إذن الإشعارات مرفوض، فالتذكير مش هيظهر. تقدر تفعّله من إعدادات التطبيق.",
                isError = true
            )
        }
    }

    fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasNotificationPermission()
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /** Saves settings and re-arms (or cancels) the reminder alarm to match. */
    fun saveReminderSettings(newSettings: UserSettings) {
        viewModel.updateSettings(newSettings)
        WorkoutReminders.scheduleWorkoutReminders(
            context = context,
            enabled = newSettings.reminderEnabled,
            days = newSettings.reminderDays,
            hour = newSettings.reminderHour,
            minute = newSettings.reminderMinute
        )
    }

    // -- Backup export / import launchers ------------------------------------

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val written = withContext(Dispatchers.IO) {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("تعذّر فتح الملف للكتابة")
                }.isSuccess
            }
            if (written) {
                showStatus("اتحفظت النسخة الاحتياطية بنجاح ✅")
            } else {
                showStatus("حصلت مشكلة أثناء حفظ النسخة الاحتياطية، جرّب تاني.", isError = true)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val imported = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: return@runCatching false
                    viewModel.importBackupJson(text)
                }.getOrDefault(false)
            }
            if (imported) {
                val restored = viewModel.settings.value
                resetFieldsFrom(restored)
                WorkoutReminders.scheduleWorkoutReminders(
                    context = context,
                    enabled = restored.reminderEnabled,
                    days = restored.reminderDays,
                    hour = restored.reminderHour,
                    minute = restored.reminderMinute
                )
                showStatus("تم استيراد النسخة الاحتياطية بنجاح ✅")
            } else {
                showStatus(
                    "الملف ده مش نسخة احتياطية صالحة من FitGym، ومفيش حاجة اتغيّرت.",
                    isError = true
                )
            }
        }
    }

    fun shareBackup() {
        val json = viewModel.exportBackupJson()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "نسخة FitGym الاحتياطية")
            putExtra(Intent.EXTRA_TEXT, json)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "مشاركة النسخة الاحتياطية"))
        } catch (_: ActivityNotFoundException) {
            showStatus("مفيش تطبيق متاح للمشاركة على الجهاز ده.", isError = true)
        }
    }

    // -- UI -------------------------------------------------------------------

    FeatureScaffold(
        title = "الملف الشخصي",
        onBack = onBack,
        bottomBar = {
            GymBottomBar(navController = navController, currentRoute = Routes.PROFILE)
        }
    ) { padding ->
        FeatureColumn(padding) {

            statusMessage?.let { message ->
                StatusBanner(message = message, isError = statusIsError)
            }

            // Personal data ---------------------------------------------------
            SectionCard(title = "بياناتك") {
                FieldLabel("الاسم")
                GymTextField(
                    value = nameText,
                    onValueChange = { newName ->
                        nameText = newName
                        viewModel.updateSettings(settings.copy(name = newName))
                    },
                    placeholder = "اكتب اسمك",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "حقل الاسم" }
                )

                Spacer(Modifier.height(16.dp))
                FieldLabel(if (settings.usePounds) "وزن الجسم (رطل)" else "وزن الجسم (كجم)")
                GymTextField(
                    value = weightText,
                    onValueChange = { raw ->
                        val normalized = normalizeNumericInput(raw)
                        weightText = normalized
                        val displayValue = normalized.toDoubleOrNull()
                        val kg = when {
                            normalized.isEmpty() -> 0.0
                            displayValue == null -> null
                            else -> displayValueToKg(displayValue, settings.usePounds)
                        }
                        if (kg != null) {
                            viewModel.updateSettings(settings.copy(bodyWeightKg = kg.toFloat()))
                        }
                    },
                    placeholder = if (settings.usePounds) "مثال: 165" else "مثال: 75",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "حقل وزن الجسم" }
                )

                Spacer(Modifier.height(16.dp))
                FieldLabel("الطول (سم)")
                GymTextField(
                    value = heightText,
                    onValueChange = { raw ->
                        val normalized = normalizeNumericInput(raw)
                        heightText = normalized
                        val cm = when {
                            normalized.isEmpty() -> 0.0
                            else -> normalized.toDoubleOrNull()
                        }
                        if (cm != null) {
                            viewModel.updateSettings(settings.copy(heightCm = cm.toFloat()))
                        }
                    },
                    placeholder = "مثال: 175",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "حقل الطول بالسنتيمتر" }
                )

                Spacer(Modifier.height(16.dp))
                FieldLabel("هدفك")
                val goalLabels = if (settings.goal.isNotBlank() && settings.goal !in GoalOptions) {
                    GoalOptions + settings.goal
                } else {
                    GoalOptions
                }
                ChipRows(
                    labels = goalLabels,
                    perRow = 2,
                    isSelected = { index -> goalLabels[index] == settings.goal },
                    onSelect = { index ->
                        viewModel.updateSettings(settings.copy(goal = goalLabels[index]))
                    }
                )
            }

            // Preferences -----------------------------------------------------
            SectionCard(title = "تفضيلات التدريب") {
                FieldLabel("وحدة الوزن")
                ChipRows(
                    labels = listOf("كيلوجرام (كجم)", "رطل (lb)"),
                    perRow = 2,
                    isSelected = { index -> (index == 1) == settings.usePounds },
                    onSelect = { index ->
                        val usePounds = index == 1
                        if (usePounds != settings.usePounds) {
                            viewModel.updateSettings(settings.copy(usePounds = usePounds))
                            weightText = formatFieldNumber(
                                kgToDisplayValue(settings.bodyWeightKg, usePounds)
                            )
                        }
                    }
                )

                Spacer(Modifier.height(16.dp))
                FieldLabel("مدة الراحة الافتراضية بين المجموعات")
                val restLabels = RestSecondOptions.map { seconds ->
                    if (seconds < 60) {
                        "${formatWesternInt(seconds)} ثانية"
                    } else {
                        "${formatWesternNumber(seconds / 60.0)} دقيقة"
                    }
                }
                ChipRows(
                    labels = restLabels,
                    perRow = 3,
                    isSelected = { index ->
                        RestSecondOptions[index] == settings.defaultRestSeconds
                    },
                    onSelect = { index ->
                        viewModel.updateSettings(
                            settings.copy(defaultRestSeconds = RestSecondOptions[index])
                        )
                    }
                )
                if (settings.defaultRestSeconds !in RestSecondOptions) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "القيمة الحالية: ${formatWesternInt(settings.defaultRestSeconds)} ثانية",
                        fontFamily = AppFontFamily,
                        fontSize = 12.sp,
                        color = MutedBlueGrey
                    )
                }
            }

            // Reminders -------------------------------------------------------
            SectionCard(title = "تذكير أيام التمرين") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تفعيل التذكير",
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextWhite
                        )
                        Text(
                            text = "إشعار في أيام التمرين اللي تختارها",
                            fontFamily = AppFontFamily,
                            fontSize = 12.sp,
                            color = MutedBlueGrey
                        )
                    }
                    Switch(
                        checked = settings.reminderEnabled,
                        onCheckedChange = { enabled ->
                            saveReminderSettings(settings.copy(reminderEnabled = enabled))
                            if (enabled) maybeRequestNotificationPermission()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnYellow,
                            checkedTrackColor = YellowHighlight,
                            uncheckedThumbColor = MutedBlueGrey,
                            uncheckedTrackColor = BackgroundDark,
                            uncheckedBorderColor = LineColor
                        ),
                        modifier = Modifier.semantics {
                            contentDescription = "تفعيل تذكير أيام التمرين"
                        }
                    )
                }

                if (settings.reminderEnabled) {
                    Spacer(Modifier.height(14.dp))
                    FieldLabel("أيام التمرين")
                    ChipRows(
                        labels = WeekdayLabels,
                        perRow = 4,
                        isSelected = { index -> WeekdayValues[index] in settings.reminderDays },
                        onSelect = { index ->
                            val day = WeekdayValues[index]
                            val newDays = if (day in settings.reminderDays) {
                                settings.reminderDays - day
                            } else {
                                settings.reminderDays + day
                            }
                            saveReminderSettings(settings.copy(reminderDays = newDays))
                        },
                        role = Role.Checkbox
                    )
                    if (settings.reminderDays.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "اختار يوم واحد على الأقل عشان التذكير يشتغل.",
                            fontFamily = AppFontFamily,
                            fontSize = 12.sp,
                            color = DangerRed
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    FieldLabel("وقت التذكير")
                    SecondaryButton(
                        text = "🕐  ${formatTime12h(settings.reminderHour, settings.reminderMinute)}",
                        contentDescription = "تغيير وقت التذكير، الوقت الحالي " +
                            formatTime12h(settings.reminderHour, settings.reminderMinute),
                        onClick = { showTimePicker = true }
                    )

                    val nextMillis = WorkoutReminders.nextReminderMillis(
                        days = settings.reminderDays,
                        hour = settings.reminderHour,
                        minute = settings.reminderMinute
                    )
                    if (nextMillis != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "التذكير الجاي: ${formatSessionDateTime(nextMillis)}",
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            color = MutedBlueGrey
                        )
                    }

                    if (!notificationGranted) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "إذن الإشعارات مش مفعّل، فالتذكير مش هيظهر لحد ما تسمح بيه.",
                            fontFamily = AppFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 24.sp,
                            color = DangerRed
                        )
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton(
                            text = "السماح بالإشعارات",
                            contentDescription = "طلب إذن إظهار الإشعارات",
                            onClick = { maybeRequestNotificationPermission() }
                        )
                    }
                }
            }

            // Backup ----------------------------------------------------------
            SectionCard(title = "النسخة الاحتياطية") {
                Text(
                    text = "صدّر بياناتك (الجلسات، المفضلة، الإعدادات) في ملف JSON " +
                        "واحتفظ بيه، أو استورد نسخة محفوظة قبل كده. الاستيراد بيستبدل البيانات الحالية.",
                    fontFamily = AppFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 24.sp,
                    color = MutedBlueGrey
                )
                Spacer(Modifier.height(14.dp))
                GymButton(
                    text = "تصدير نسخة احتياطية (ملف JSON)",
                    onClick = { exportLauncher.launch("fitgym-backup.json") }
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "مشاركة النسخة كنص",
                    contentDescription = "مشاركة النسخة الاحتياطية كنص JSON",
                    onClick = { shareBackup() }
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "استيراد نسخة احتياطية",
                    contentDescription = "استيراد نسخة احتياطية من ملف JSON",
                    onClick = {
                        importLauncher.launch(
                            arrayOf("application/json", "text/plain", "*/*")
                        )
                    }
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = settings.reminderHour.coerceIn(0, 23),
            initialMinute = settings.reminderMinute.coerceIn(0, 59),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = CardDark,
            title = {
                Text(
                    text = "وقت التذكير",
                    fontFamily = AppFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        saveReminderSettings(
                            settings.copy(
                                reminderHour = timePickerState.hour,
                                reminderMinute = timePickerState.minute
                            )
                        )
                        showTimePicker = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = "حفظ",
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = YellowHighlight
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTimePicker = false },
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
}

@Composable
private fun StatusBanner(message: String, isError: Boolean) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isError) CardDark else SuccessBg)
            .border(1.dp, if (isError) DangerRed else SuccessBorder, shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(14.dp)
    ) {
        Text(
            text = message,
            fontFamily = AppFontFamily,
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = if (isError) DangerRed else SuccessText
        )
    }
}

/** Full-width outlined button with a 48dp minimum touch target. */
@Composable
private fun SecondaryButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(BackgroundDark)
            .border(1.dp, LineColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextWhite
        )
    }
}

// -- unit conversion / field formatting --------------------------------------

private fun kgToDisplayValue(kg: Float, usePounds: Boolean): Double =
    if (usePounds) kg / KG_PER_POUND else kg.toDouble()

private fun displayValueToKg(displayValue: Double, usePounds: Boolean): Double =
    if (usePounds) displayValue * KG_PER_POUND else displayValue

/** Plain Western-digit field text without thousands separators; empty when unset (0). */
private fun formatFieldNumber(value: Double): String {
    if (!value.isFinite() || value <= 0.0) return ""
    var text = String.format(Locale.US, "%.1f", value)
    if (text.contains('.')) {
        text = text.trimEnd('0').trimEnd('.')
    }
    return text
}
