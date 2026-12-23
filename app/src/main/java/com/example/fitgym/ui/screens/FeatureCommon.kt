package com.example.fitgym.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitgym.ui.components.GymTopBar
import com.example.fitgym.ui.theme.AppFontFamily
import com.example.fitgym.ui.theme.BackgroundDark
import com.example.fitgym.ui.theme.CardDark
import com.example.fitgym.ui.theme.LineColor
import com.example.fitgym.ui.theme.MutedBlueGrey
import com.example.fitgym.ui.theme.OnYellow
import com.example.fitgym.ui.theme.TextWhite
import com.example.fitgym.ui.theme.YellowHighlight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Shared building blocks for the v3 feature screens
 * (Stats / Profile / History / Favorites).
 *
 * Digit policy for these screens: Western digits (0-9) everywhere in the UI,
 * while numeric *input* also accepts Arabic-Indic digits and converts them
 * locally (see [normalizeNumericInput]).
 */

// ---------------------------------------------------------------------------
// Number / date formatting (Western digits, Arabic labels)
// ---------------------------------------------------------------------------

/** Locale that renders Arabic month/day names with Latin (Western) digits. */
internal val ArabicWesternDigitsLocale: Locale =
    Locale.forLanguageTag("ar-EG-u-nu-latn")

/** Formats a number with Western digits and thousands separators, e.g. 12,500 or 72.5. */
internal fun formatWesternNumber(value: Double, maxDecimals: Int = 1): String {
    if (!value.isFinite()) return "0"
    val rounded = if (maxDecimals == 0) {
        value.roundToLong().toDouble()
    } else {
        value
    }
    var text = String.format(Locale.US, "%,.${maxDecimals}f", rounded)
    if (text.contains('.')) {
        text = text.trimEnd('0').trimEnd('.')
    }
    return if (text == "-0") "0" else text
}

internal fun formatWesternInt(value: Int): String =
    String.format(Locale.US, "%,d", value)

/** e.g. "الاثنين 22 ديسمبر 2026 · 6:30 م" — Arabic words, Western digits. */
internal fun formatSessionDateTime(timestampMillis: Long): String =
    SimpleDateFormat("EEEE d MMMM yyyy · h:mm a", ArabicWesternDigitsLocale)
        .format(Date(timestampMillis))

/** e.g. "6:30 م" from 24-hour values, with Western digits. */
internal fun formatTime12h(hour24: Int, minute: Int): String {
    val suffix = if (hour24 < 12) "ص" else "م"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, suffix)
}

// ---------------------------------------------------------------------------
// Numeric input: accept Arabic-Indic digits, store/show Western digits
// ---------------------------------------------------------------------------

/**
 * Converts Arabic-Indic digits (٠-٩), Eastern Arabic digits (۰-۹), the Arabic
 * decimal separator (٫) and a comma decimal separator to plain Western form,
 * dropping anything that is not a digit or a single decimal point.
 */
internal fun normalizeNumericInput(raw: String): String {
    val builder = StringBuilder()
    var dotSeen = false
    for (ch in raw) {
        when {
            ch in '0'..'9' -> builder.append(ch)
            ch in '٠'..'٩' -> builder.append('0' + (ch - '٠'))
            ch in '۰'..'۹' -> builder.append('0' + (ch - '۰'))
            ch == '.' || ch == '٫' || ch == ',' -> {
                if (!dotSeen) {
                    builder.append('.')
                    dotSeen = true
                }
            }
            // Arabic thousands separator (٬) and anything else: ignore.
            else -> Unit
        }
    }
    return builder.toString()
}

// ---------------------------------------------------------------------------
// Layout building blocks
// ---------------------------------------------------------------------------

/** Dark scaffold with the shared top bar and a 48dp back button. */
@Composable
internal fun FeatureScaffold(
    title: String,
    onBack: (() -> Unit)?,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            GymTopBar(
                title = title,
                start = {
                    if (onBack != null) {
                        FeatureBackButton(onClick = onBack)
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }
                },
                end = { Spacer(Modifier.size(48.dp)) }
            )
        },
        bottomBar = bottomBar,
        content = content
    )
}

@Composable
internal fun FeatureBackButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "رجوع" },
        contentAlignment = Alignment.Center
    ) {
        // RTL: "back" points right.
        Text("→", fontSize = 20.sp, color = TextWhite)
    }
}

@Composable
internal fun SectionCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardDark)
            .border(1.dp, LineColor, shape)
            .padding(16.dp)
    ) {
        if (title != null) {
            Text(
                text = title,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextWhite
            )
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

@Composable
internal fun EmptyStateCard(
    emoji: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 40.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextWhite,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                lineHeight = 24.sp,
                color = MutedBlueGrey,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Selectable chip with a minimum 48dp touch target and proper selected-state
 * semantics for screen readers.
 */
@Composable
internal fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) YellowHighlight else BackgroundDark)
            .border(1.dp, if (selected) YellowHighlight else LineColor, shape)
            .clickable(onClick = onClick)
            .semantics {
                this.role = role
                this.selected = selected
                contentDescription = label
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = AppFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp,
            color = if (selected) OnYellow else TextWhite,
            textAlign = TextAlign.Center
        )
    }
}

/** Lays chips out in rows of [perRow], each chip taking an equal share. */
@Composable
internal fun ChipRows(
    labels: List<String>,
    perRow: Int,
    isSelected: (Int) -> Boolean,
    onSelect: (Int) -> Unit,
    role: Role = Role.RadioButton
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.indices.chunked(perRow).forEach { rowIndices ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowIndices.forEach { index ->
                    ChoiceChip(
                        label = labels[index],
                        selected = isSelected(index),
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f),
                        role = role
                    )
                }
                // Keep chip widths consistent on a short last row.
                repeat(perRow - rowIndices.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun FieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = TextWhite,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

/** Full-screen scrollable column padding used by the feature screens. */
internal val FeatureContentPadding = PaddingValues(
    start = 16.dp,
    end = 16.dp,
    top = 8.dp,
    bottom = 24.dp
)

@Composable
internal fun FeatureColumn(
    padding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(FeatureContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}
