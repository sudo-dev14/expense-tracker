package com.expensetracker.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expensetracker.app.R
import com.expensetracker.app.data.TransactionEntity
import com.expensetracker.app.data.accountLabel
import com.expensetracker.app.data.categoryEnum
import com.expensetracker.app.ui.displayName
import com.expensetracker.app.ui.merchantName
import com.expensetracker.app.ui.theme.Corners
import com.expensetracker.app.ui.theme.Sizes
import com.expensetracker.app.ui.theme.Space
import com.expensetracker.core.analytics.Bucket
import com.expensetracker.core.analytics.DateRange
import com.expensetracker.core.analytics.RangePreset
import com.expensetracker.core.format.Money
import com.expensetracker.core.model.Category
import com.expensetracker.core.model.TransactionType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

val Category.color: Color get() = Color(colorArgb)

@Composable
fun isDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * The colour for initials drawn on [MerchantAvatar]'s category-tinted background.
 *
 * The branches differ because the backgrounds do. In dark mode the tint sits at 28% over a
 * near-black surface, so lightening the category colour halfway to white clears 4.5:1 while
 * keeping the hue. In light mode the same trick cannot work by construction: it would put the
 * category colour on a 14% wash of that same colour, which barely separates — 10 of the 12
 * categories failed 4.5:1, the fallback OTHER worst at 1.7:1. The category still reads from the
 * background tint, so the initials use the ordinary text colour instead.
 */
@Composable
fun Category.textColor(): Color =
    if (isDark()) lerp(color, Color.White, 0.5f) else MaterialTheme.colorScheme.onSurface

/** The lock + "Offline" pill shown in every top bar. */
@Composable
fun OfflineBadge(onClick: (() -> Unit)? = null) {
    val badgeDescription = stringResource(R.string.comp_offline_badge_cd)
    // The pill keeps its 32dp look, but when it is tappable the hit target around it grows to the
    // 48dp minimum. This is the entry point to the Privacy Center and it sits on every top bar,
    // so it was the most-repeated undersized target in the app.
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .then(if (onClick != null) Modifier.heightIn(min = Sizes.Touch).clickable(onClick = onClick) else Modifier)
            .semantics(mergeDescendants = true) { contentDescription = badgeDescription },
    ) {
        Surface(
            shape = Corners.Medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.height(Sizes.Badge),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = Space.S12),
                horizontalArrangement = Arrangement.spacedBy(Space.S6),
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                Text(stringResource(R.string.comp_offline), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * The add-expense FAB. Both tab screens show the same one; they had drifted into two identical
 * copies, which is two places to change and two places to forget.
 */
@Composable
fun AddExpenseFab(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.padding(Space.S20),
    ) { Icon(Icons.Outlined.Add, contentDescription = contentDescription) }
}

/**
 * The back arrow and title above a pushed screen.
 *
 * The 8dp inset is what lines the arrow up with the 20dp content gutter below it: an IconButton is
 * 48dp around a 24dp icon, so the glyph starts 12dp inside its own bounds. Review, Export and
 * Rules each had their own copy of this row and Review used 20dp, which pushed its arrow 12dp
 * right of the other two — visible when moving between them.
 */
@Composable
fun BackBar(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().height(Sizes.TopBar).padding(horizontal = Space.S8),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        trailing()
    }
}

@Composable
fun ScreenHeader(title: String, onBadgeClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.S20, vertical = Space.S12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            // Marked as a heading so TalkBack and Switch Access can jump between sections
            // instead of swiping through every row of a long list.
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        OfflineBadge(onBadgeClick)
    }
}

/**
 * The app's section divider. Marked as a heading by default, since this is what heading
 * navigation lands on; pass [isHeading] = false where the style is reused for a value rather
 * than a label, so screen readers don't announce two headings for one section.
 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, isHeading: Boolean = true) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = if (isHeading) modifier.semantics { heading() } else modifier,
    )
}

@Composable
fun AppCard(modifier: Modifier = Modifier, padding: Dp = Space.S18, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .border(Sizes.Hairline, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .padding(padding),
    ) { content() }
}

/** Chip row: This month · 3M · 6M · 1Y · 3Y · All · Custom. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RangeChips(
    selected: RangePreset,
    customRange: DateRange?,
    onSelect: (RangePreset) -> Unit,
    onCustomRange: (DateRange) -> Unit,
    contentPadding: PaddingValues = PaddingValues(horizontal = Space.S20),
) {
    var showPicker by remember { mutableStateOf(false) }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Space.S8), contentPadding = contentPadding) {
        items(RangePreset.entries) { preset ->
            val label = if (preset == RangePreset.CUSTOM && selected == RangePreset.CUSTOM && customRange != null) {
                stringResource(R.string.comp_custom_range, customRange.start.format(SHORT_DATE), customRange.endInclusive.format(SHORT_DATE))
            } else preset.displayName()
            FilterChip(
                selected = preset == selected,
                onClick = { if (preset == RangePreset.CUSTOM) showPicker = true else onSelect(preset) },
                label = { Text(label) },
                shape = Corners.Chip,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
    if (showPicker) {
        val state = rememberDateRangePickerState(
            initialSelectedStartDateMillis = customRange?.start?.toUtcMillis(),
            initialSelectedEndDateMillis = customRange?.endInclusive?.toUtcMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedStartDateMillis != null,
                    onClick = {
                        val start = state.selectedStartDateMillis!!.utcToLocalDate()
                        val end = (state.selectedEndDateMillis ?: state.selectedStartDateMillis!!).utcToLocalDate()
                        onCustomRange(DateRange(start, maxOf(start, end)))
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.comp_apply)) }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.action_cancel)) } },
        ) {
            DateRangePicker(state = state, modifier = Modifier.weight(1f))
        }
    }
}

private fun LocalDate.toUtcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.utcToLocalDate() = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Rounded square with the merchant's initials, tinted by category. */
@Composable
fun MerchantAvatar(name: String, category: Category, size: Dp = Sizes.Avatar) {
    val initials = name.split(' ', '.', '-').filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" }
        .let { if (it.length == 1 && name.length > 1) name.take(2).uppercase() else it }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(Corners.Avatar)
            .background(category.color.copy(alpha = if (isDark()) 0.28f else 0.14f)),
    ) {
        // Sized in dp-converted-to-sp rather than plain sp, so the glyphs stay inside the fixed
        // box at any font scale. Plain sp grows with the user's setting while the box does not,
        // and at 2x the second initial stopped being drawn — "Wonder World" and "Mega Mart" both
        // rendered as a single letter. The merchant's full name sits beside every avatar and does
        // scale, so nothing is lost by holding the initials at a constant size.
        val initialsSize = with(LocalDensity.current) { (size * 0.33f).toSp() }
        Text(initials, color = category.textColor(), fontWeight = FontWeight.Bold, fontSize = initialsSize)
    }
}

@Composable
fun TransactionRow(tx: TransactionEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val credit = tx.type == TransactionType.CREDIT
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.S12),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Space.S20, vertical = Space.S10),
    ) {
        MerchantAvatar(tx.merchantName(), tx.categoryEnum)
        Column(Modifier.weight(1f)) {
            Text(tx.merchantName(), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(
                    tx.categoryEnum.displayName(),
                    tx.accountLabel,
                    if (tx.channel.name != "OTHER") tx.channel.displayName() else null,
                )
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            Money.format(if (credit) tx.amountMinor else -tx.amountMinor, signed = true),
            fontWeight = FontWeight.Bold,
            color = if (credit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

data class DonutSlice(val color: Color, val fraction: Float)

@Composable
fun DonutChart(slices: List<DonutSlice>, modifier: Modifier = Modifier, strokeWidth: Dp = Sizes.DonutStroke) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier) {
        val stroke = strokeWidth.toPx()
        val diameter = size.minDimension - stroke
        val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
        val arcSize = Size(diameter, diameter)
        drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
        var start = -90f
        val gap = if (slices.size > 1) 1.5f else 0f
        slices.forEach { s ->
            val sweep = 360f * s.fraction
            if (sweep > gap) drawArc(s.color, start, sweep - gap, false, topLeft, arcSize, style = Stroke(stroke))
            start += sweep
        }
    }
}

/** Simple bar chart; the tallest bar is highlighted in amber. */
@Composable
fun SpendingBars(buckets: List<Bucket>, modifier: Modifier = Modifier) {
    val bar = MaterialTheme.colorScheme.primary
    val peak = MaterialTheme.colorScheme.tertiary
    val baseline = MaterialTheme.colorScheme.outlineVariant
    val max = buckets.maxOfOrNull { it.amountMinor } ?: 0L
    Canvas(modifier) {
        drawLine(baseline, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = Sizes.Hairline.toPx())
        if (buckets.isEmpty() || max == 0L) return@Canvas
        val slot = size.width / buckets.size
        val barWidth = (slot * 0.7f).coerceAtMost(Sizes.BarMax.toPx())
        buckets.forEachIndexed { i, b ->
            if (b.amountMinor == 0L) return@forEachIndexed
            val h = (b.amountMinor.toFloat() / max * size.height).coerceAtLeast(Space.S2.toPx())
            drawRoundRect(
                color = if (b.amountMinor == max) peak else bar,
                topLeft = Offset(i * slot + (slot - barWidth) / 2, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(Corners.BarRadius.toPx(), Corners.BarRadius.toPx()),
            )
        }
    }
}

@Composable
fun VerticalSpace(height: Dp) = Spacer(Modifier.height(height))

@Composable
fun HorizontalSpace(width: Dp) = Spacer(Modifier.width(width))

// Getters, not cached values: the app language can change while the process is running.
// Month and day names follow the app language; digits stay Latin (DateTimeFormatter's default).
val SHORT_DATE: DateTimeFormatter get() = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
val FULL_DATE: DateTimeFormatter get() = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
val DATE_TIME: DateTimeFormatter get() = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.getDefault())
val DAY_HEADER: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())

fun Long.toLocalDate(zone: ZoneId = ZoneId.systemDefault()): LocalDate = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

fun Long.formatDateTime(zone: ZoneId = ZoneId.systemDefault()): String = Instant.ofEpochMilli(this).atZone(zone).format(DATE_TIME)
