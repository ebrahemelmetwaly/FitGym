package com.example.fitgym.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitgym.R
import com.example.fitgym.data.Exercise
import com.example.fitgym.data.GymData
import com.example.fitgym.navigation.Routes
import com.example.fitgym.ui.components.BackIconBox
import com.example.fitgym.ui.components.ExerciseImage
import com.example.fitgym.ui.components.GymBottomBar
import com.example.fitgym.ui.components.GymTextField
import com.example.fitgym.ui.components.GymTopBar
import com.example.fitgym.ui.components.IconBox
import com.example.fitgym.ui.components.exercisesCountLabel
import com.example.fitgym.ui.components.westernDigits
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.CardLight
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import com.example.fitgym.util.normalizeArabic
import com.example.fitgym.viewmodel.GymViewModel

@Composable
fun ExerciseListScreen(navController: NavController, initialMuscleId: String, viewModel: GymViewModel) {
    var selectedMuscle by rememberSaveable { mutableStateOf(initialMuscleId) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedEquipment by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedLevel by rememberSaveable { mutableStateOf<String?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    val favoriteIds by viewModel.favorites.collectAsState()
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    val tabs = listOf(GymData.ALL_MUSCLES to "الكل") + GymData.muscles.map { it.id to it.name }
    val selectedTabIndex = tabs.indexOfFirst { it.first == selectedMuscle }.coerceAtLeast(0)
    val tabsState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedTabIndex - 1).coerceAtLeast(0)
    )

    // Arabic-normalized search: ة/ه, ي/ى, hamza forms, diacritics and digit
    // shapes all match, on both the query and the library fields.
    val normalizedQuery = remember(query) { normalizeArabic(query.trim().lowercase()) }
    val exercises = remember(
        selectedMuscle, selectedEquipment, selectedLevel, favoritesOnly, favoriteIds, normalizedQuery
    ) {
        GymData.exercises.filter { exercise ->
            (selectedMuscle == GymData.ALL_MUSCLES || exercise.muscleId == selectedMuscle) &&
                (selectedEquipment == null || exercise.equipment == selectedEquipment) &&
                (selectedLevel == null || exercise.level == selectedLevel) &&
                (!favoritesOnly || exercise.id in favoriteIds) &&
                (normalizedQuery.isEmpty() ||
                    normalizeArabic(exercise.name.lowercase()).contains(normalizedQuery) ||
                    normalizeArabic(exercise.nameEn.lowercase()).contains(normalizedQuery) ||
                    normalizeArabic(exercise.equipment.lowercase()).contains(normalizedQuery) ||
                    normalizeArabic(GymData.muscleName(exercise.muscleId).lowercase())
                        .contains(normalizedQuery))
        }
    }

    val activeFilterCount =
        (if (selectedEquipment != null) 1 else 0) +
            (if (selectedLevel != null) 1 else 0) +
            (if (favoritesOnly) 1 else 0)
    val hasAnyFilter = activeFilterCount > 0 ||
        query.isNotBlank() || selectedMuscle != GymData.ALL_MUSCLES

    fun clearAllFilters() {
        query = ""
        selectedMuscle = GymData.ALL_MUSCLES
        selectedEquipment = null
        selectedLevel = null
        favoritesOnly = false
    }

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = { GymBottomBar(navController = navController, currentRoute = Routes.MUSCLES) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            item {
                GymTopBar(
                    title = "اختر التمرين",
                    start = { BackIconBox(onClick = { navController.popBackStack() }) },
                    end = {
                        IconBox(
                            onClick = {
                                searchFocus.requestFocus()
                                keyboard?.show()
                            },
                            contentDescription = "بحث",
                            highlighted = true
                        ) {
                            Text("⌕", fontSize = 18.sp, color = OnYellow)
                        }
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GymTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "دوّر على تمرين… مثال: ضغط، سحب، سكوات",
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(searchFocus),
                        contentDescription = "بحث عن تمرين بالاسم أو العضلة أو المعدة"
                    )
                    if (query.isNotEmpty()) {
                        IconBox(
                            onClick = { query = "" },
                            contentDescription = "مسح البحث"
                        ) {
                            Text("✕", fontSize = 16.sp, color = TextWhite)
                        }
                    }
                }
            }

            item {
                LazyRow(
                    state = tabsState,
                    modifier = Modifier.padding(bottom = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tabs, key = { it.first }) { (id, name) ->
                        FilterChip(
                            text = name,
                            selected = id == selectedMuscle,
                            role = Role.Tab,
                            contentDescription = if (id == GymData.ALL_MUSCLES) {
                                "عرض تمارين كل العضلات"
                            } else {
                                "عرض تمارين عضلة $name"
                            },
                            onClick = { selectedMuscle = id }
                        )
                    }
                }
            }

            // Collapsible filters: one slim row until the user opens them.
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (activeFilterCount > 0) YellowHighlight else CardDark)
                            .border(
                                1.dp,
                                if (activeFilterCount > 0) YellowHighlight else LineColor,
                                RoundedCornerShape(999.dp)
                            )
                            .toggleable(value = filtersExpanded, role = Role.Button) {
                                filtersExpanded = !filtersExpanded
                            }
                            .semantics {
                                contentDescription = "الفلاتر" +
                                    if (activeFilterCount > 0) {
                                        "، $activeFilterCount فلتر مفعّل"
                                    } else {
                                        ""
                                    }
                                stateDescription = if (filtersExpanded) "مفتوحة" else "مقفولة"
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "الفلاتر" +
                                (if (activeFilterCount > 0) " ($activeFilterCount)" else "") +
                                if (filtersExpanded) " ▴" else " ▾",
                            fontFamily = AppFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = if (activeFilterCount > 0) OnYellow else MutedBlueGrey
                        )
                    }

                    Text(
                        text = exercisesCountLabel(exercises.size),
                        fontFamily = AppFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MutedBlueGrey
                    )
                }
            }

            if (filtersExpanded) {
                item {
                    FilterRow(
                        label = "المعدات",
                        options = GymData.equipmentOptions,
                        selected = selectedEquipment,
                        onSelect = { selectedEquipment = it }
                    )
                }
                item {
                    FilterRow(
                        label = "المستوى",
                        options = GymData.levelOptions,
                        selected = selectedLevel,
                        onSelect = { selectedLevel = it }
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            text = if (favoritesOnly) "♥ المفضلة بس" else "♡ المفضلة بس",
                            selected = favoritesOnly,
                            role = Role.Checkbox,
                            contentDescription = "عرض التمارين المفضلة بس",
                            onClick = { favoritesOnly = !favoritesOnly }
                        )
                        if (hasAnyFilter) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(role = Role.Button) { clearAllFilters() }
                                    .semantics {
                                        contentDescription = "مسح البحث وكل الفلاتر"
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "مسح الفلاتر",
                                    fontFamily = AppFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = YellowHighlight
                                )
                            }
                        }
                    }
                }
            }

            if (exercises.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 26.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = "🔍", fontSize = 36.sp)
                        Text(
                            text = "مفيش تمرين مطابق للبحث والفلاتر دي.\nجرّب كلمة تانية أو امسح الفلاتر.",
                            fontFamily = AppFontFamily,
                            fontSize = 16.sp,
                            lineHeight = 32.sp,
                            color = MutedBlueGrey,
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(YellowHighlight)
                                .clickable(role = Role.Button) { clearAllFilters() }
                                .semantics { contentDescription = "مسح البحث وكل الفلاتر" }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "مسح البحث والفلاتر",
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = OnYellow
                            )
                        }
                    }
                }
            } else {
                items(exercises.chunked(2), key = { row -> row.first().id }) { row ->
                    Row(
                        modifier = Modifier
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { exercise ->
                            LibraryExerciseCard(
                                exercise = exercise,
                                isFavorite = exercise.id in favoriteIds,
                                onToggleFavorite = { viewModel.toggleFavorite(exercise.id) },
                                onClick = {
                                    navController.navigate(Routes.exerciseDetail(exercise.id))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    label: String,
    options: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        Text(
            text = label,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = MutedBlueGrey,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    text = "الكل",
                    selected = selected == null,
                    contentDescription = "$label: الكل",
                    onClick = { onSelect(null) }
                )
            }
            items(options, key = { it }) { option ->
                FilterChip(
                    text = option,
                    selected = option == selected,
                    contentDescription = "$label: $option",
                    onClick = { onSelect(if (option == selected) null else option) }
                )
            }
        }
    }
}

/** >=48dp chip with a proper selected state for screen readers. */
@Composable
private fun FilterChip(
    text: String,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    role: Role = Role.RadioButton
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) YellowHighlight else CardDark)
            .border(1.dp, if (selected) YellowHighlight else LineColor, shape)
            .then(
                if (role == Role.Checkbox) {
                    Modifier.toggleable(value = selected, role = role) { onClick() }
                } else {
                    Modifier.selectable(selected = selected, role = role) { onClick() }
                }
            )
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = if (selected) OnYellow else MutedBlueGrey,
            maxLines = 1
        )
    }
}

@Composable
private fun LibraryExerciseCard(
    exercise: Exercise,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .heightIn(min = 150.dp)
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "تمرين ${exercise.name}، " +
                    "عضلة ${GymData.muscleName(exercise.muscleId)}، " +
                    "${exercise.setsLabel.westernDigits()}، ${exercise.equipment}، ${exercise.level}"
            }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExerciseImage(
                exerciseId = exercise.id,
                contentDescription = null,
                fallbackIcon = GymData.muscles.find { it.id == exercise.muscleId }?.icon
                    ?: R.drawable.ic_dumbbell,
                fallbackIconSize = 40.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Text(
                text = exercise.name,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                lineHeight = 23.sp,
                color = TextWhite
            )
            if (exercise.nameEn.isNotEmpty()) {
                Text(
                    text = exercise.nameEn,
                    fontFamily = AppFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MutedBlueGrey
                )
            }
            Text(
                text = "${GymData.muscleName(exercise.muscleId)} · ${exercise.setsLabel.westernDigits()}",
                fontFamily = AppFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = MutedBlueGrey
            )
            Text(
                text = "${exercise.equipment} · ${exercise.level}",
                fontFamily = AppFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = MutedBlueGrey
            )
        }

        if (exercise.featured) {
            Text(
                text = "مميز",
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = OnYellow,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 20.dp, start = 20.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(YellowHighlight)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        // 48dp favorite toggle with spoken label + checked state.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 14.dp)
                .size(48.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(CardLight)
                .border(1.dp, LineColor, RoundedCornerShape(999.dp))
                .toggleable(value = isFavorite, role = Role.Checkbox) { onToggleFavorite() }
                .semantics {
                    contentDescription = if (isFavorite) {
                        "إزالة ${exercise.name} من المفضلة"
                    } else {
                        "إضافة ${exercise.name} للمفضلة"
                    }
                    stateDescription = if (isFavorite) "في المفضلة" else "مش في المفضلة"
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isFavorite) "♥" else "♡",
                fontSize = 20.sp,
                color = if (isFavorite) YellowHighlight else MutedBlueGrey
            )
        }
    }
}
