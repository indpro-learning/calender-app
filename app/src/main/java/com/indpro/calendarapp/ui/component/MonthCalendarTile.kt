package com.indpro.calendarapp.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.indpro.calendarapp.ui.theme.glassCard
import com.indpro.calendarapp.ui.theme.glassCardLight
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.WeekFields
import kotlin.math.roundToInt

/* ============================================================
   CALENDAR VIEW MODE ENUM
============================================================ */

enum class CalendarViewMode {
    MONTH,
    WEEK
}

/* ============================================================
   INTERNAL MODELS
============================================================ */

private data class DateCellBounds(
    val date: LocalDate,
    val offset: IntOffset
)

/* ============================================================
   MONTH CALENDAR TILE - UNIFIED COMPONENT
============================================================ */

@Composable
fun MonthCalendarTile(
    selectedDate: LocalDate,
    currentYearMonth: YearMonth,
    onDateSelected: (LocalDate) -> Unit,
    onMonthYearSelected: (YearMonth) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onVisibleDateRangeChanged: (LocalDate, LocalDate) -> Unit = { _, _ -> },
    calendarViewMode: CalendarViewMode = CalendarViewMode.MONTH,
    modifier: Modifier = Modifier
) {
    val cellSize = 44.dp
    val cellSpacing = 4.dp
    val weekNumberWidth = 28.dp

    var showPicker by remember { mutableStateOf(false) }
    var selectedBounds by remember { mutableStateOf<DateCellBounds?>(null) }
    var gridOrigin by remember { mutableStateOf(IntOffset.Zero) }

    val firstDayOfMonth = currentYearMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = currentYearMonth.lengthOfMonth()

    // Calculate visible date range
    val visibleStartDate = firstDayOfMonth.minusDays(firstDayOfWeek.toLong())
    val totalRows = (daysInMonth + firstDayOfWeek + 6) / 7
    val visibleEndDate = visibleStartDate.plusDays((totalRows * 7 - 1).toLong())

    LaunchedEffect(visibleStartDate, visibleEndDate) {
        onVisibleDateRangeChanged(visibleStartDate, visibleEndDate)
    }

    val animatedOffset by animateIntOffsetAsState(
        targetValue = selectedBounds?.offset ?: IntOffset.Zero,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "selectorOffset"
    )

    // Swipe detection state
    var swipeSensitivity by remember { mutableStateOf(50f) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glassCard()
            .padding(16.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount > swipeSensitivity) {
                        onPreviousMonth()
                    } else if (dragAmount < -swipeSensitivity) {
                        onNextMonth()
                    }
                }
            }
    ) {
        /* ========== HEADER ========== */

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous Month",
                onClick = onPreviousMonth
            )

            Text(
                text = currentYearMonth.format(
                    java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable { showPicker = true }
            )

            NavIconButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next Month",
                onClick = onNextMonth
            )
        }

        Spacer(Modifier.height(16.dp))

        /* ========== CALENDAR CONTENT ========== */

        when (calendarViewMode) {
            CalendarViewMode.MONTH -> MonthViewContent(
                cellSize = cellSize,
                cellSpacing = cellSpacing,
                weekNumberWidth = weekNumberWidth,
                selectedDate = selectedDate,
                currentYearMonth = currentYearMonth,
                firstDayOfMonth = firstDayOfMonth,
                firstDayOfWeek = firstDayOfWeek,
                daysInMonth = daysInMonth,
                totalRows = totalRows,
                gridOrigin = gridOrigin,
                onGridOriginChange = { gridOrigin = it },
                animatedOffset = animatedOffset,
                selectedBounds = selectedBounds,
                onBoundsChange = { selectedBounds = it },
                onDateSelected = onDateSelected
            )

            CalendarViewMode.WEEK -> WeekViewContent(
                cellSize = cellSize,
                cellSpacing = cellSpacing,
                weekNumberWidth = weekNumberWidth,
                selectedDate = selectedDate,
                gridOrigin = gridOrigin,
                onGridOriginChange = { gridOrigin = it },
                animatedOffset = animatedOffset,
                selectedBounds = selectedBounds,
                onBoundsChange = { selectedBounds = it },
                onDateSelected = onDateSelected
            )
        }
    }

    /* ========== MONTH / YEAR PICKER DIALOG ========== */

    if (showPicker) {
        MonthYearPickerDialog(
            initial = currentYearMonth,
            onDismiss = { showPicker = false },
            onConfirm = { yearMonth ->
                val safeDay = minOf(
                    selectedDate.dayOfMonth,
                    yearMonth.lengthOfMonth()
                )
                onMonthYearSelected(yearMonth)
                onDateSelected(
                    LocalDate.of(
                        yearMonth.year,
                        yearMonth.monthValue,
                        safeDay
                    )
                )
                showPicker = false
            }
        )
    }
}

/* ============================================================
   MONTH VIEW CONTENT
============================================================ */

@Composable
private fun MonthViewContent(
    cellSize: Dp,
    cellSpacing: Dp,
    weekNumberWidth: Dp,
    selectedDate: LocalDate,
    currentYearMonth: YearMonth,
    firstDayOfMonth: LocalDate,
    firstDayOfWeek: Int,
    daysInMonth: Int,
    totalRows: Int,
    gridOrigin: IntOffset,
    onGridOriginChange: (IntOffset) -> Unit,
    animatedOffset: IntOffset,
    selectedBounds: DateCellBounds?,
    onBoundsChange: (DateCellBounds?) -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    /* ---------- WEEK HEADERS ---------- */

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = weekNumberWidth + 4.dp)
    ) {
        listOf("S", "M", "T", "W", "T", "F", "S").forEach {
            Box(
                modifier = Modifier
                    .size(cellSize)
                    .padding(cellSpacing / 2),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = it,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    /* ---------- GRID WITH WEEK NUMBERS ---------- */

    Box {
        // Moving glass selector
        selectedBounds?.let {
            Box(
                modifier = Modifier
                    .offset { animatedOffset }
                    .size(cellSize)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.18f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.35f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(start = weekNumberWidth + 4.dp)
            )
        }

        Column(
            modifier = Modifier.onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onGridOriginChange(
                    IntOffset(
                        pos.x.roundToInt(),
                        pos.y.roundToInt()
                    )
                )
            }
        ) {
            repeat(totalRows) { week ->
                val weekStartDate = firstDayOfMonth.minusDays(firstDayOfWeek.toLong())
                    .plusDays((week * 7).toLong())
                val isoWeekNumber = weekStartDate.get(WeekFields.ISO.weekOfWeekBasedYear())

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellSize + cellSpacing),
                    horizontalArrangement = Arrangement.spacedBy(cellSpacing)
                ) {
                    // Week number column
                    Box(
                        modifier = Modifier
                            .width(weekNumberWidth)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = isoWeekNumber.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        )
                    }

                    // Date cells
                    repeat(7) { day ->
                        val index = week * 7 + day - firstDayOfWeek + 1

                        if (index in 1..daysInMonth) {
                            val date = firstDayOfMonth.plusDays((index - 1).toLong())

                            DateCell(
                                date = date,
                                size = cellSize,
                                isSelected = date == selectedDate,
                                gridOrigin = gridOrigin,
                                onDateSelected = onDateSelected,
                                onPositioned = {
                                    if (it.date == selectedDate) {
                                        onBoundsChange(it)
                                    }
                                }
                            )
                        } else {
                            Spacer(Modifier.size(cellSize))
                        }
                    }
                }
            }
        }
    }
}

/* ============================================================
   WEEK VIEW CONTENT
============================================================ */

@Composable
private fun WeekViewContent(
    cellSize: Dp,
    cellSpacing: Dp,
    weekNumberWidth: Dp,
    selectedDate: LocalDate,
    gridOrigin: IntOffset,
    onGridOriginChange: (IntOffset) -> Unit,
    animatedOffset: IntOffset,
    selectedBounds: DateCellBounds?,
    onBoundsChange: (DateCellBounds?) -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    // Calculate week start (Sunday)
    val weekStartDate = selectedDate.minusDays(selectedDate.dayOfWeek.value.toLong() % 7)

    /* ---------- WEEK HEADERS ---------- */

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = weekNumberWidth + 4.dp)
    ) {
        listOf("S", "M", "T", "W", "T", "F", "S").forEach {
            Box(
                modifier = Modifier
                    .size(cellSize)
                    .padding(cellSpacing / 2),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = it,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    /* ---------- SINGLE WEEK ROW ---------- */

    Box {
        // Moving glass selector
        selectedBounds?.let {
            Box(
                modifier = Modifier
                    .offset { animatedOffset }
                    .size(cellSize)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.18f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.35f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(start = weekNumberWidth + 4.dp)
            )
        }

        Column(
            modifier = Modifier.onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onGridOriginChange(
                    IntOffset(
                        pos.x.roundToInt(),
                        pos.y.roundToInt()
                    )
                )
            }
        ) {
            val isoWeekNumber = weekStartDate.get(WeekFields.ISO.weekOfWeekBasedYear())

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cellSize + cellSpacing),
                horizontalArrangement = Arrangement.spacedBy(cellSpacing)
            ) {
                // Week number column
                Box(
                    modifier = Modifier
                        .width(weekNumberWidth)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = isoWeekNumber.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }

                // 7 date cells for the week
                repeat(7) { day ->
                    val date = weekStartDate.plusDays(day.toLong())

                    DateCell(
                        date = date,
                        size = cellSize,
                        isSelected = date == selectedDate,
                        gridOrigin = gridOrigin,
                        onDateSelected = onDateSelected,
                        onPositioned = {
                            if (it.date == selectedDate) {
                                onBoundsChange(it)
                            }
                        }
                    )
                }
            }
        }
    }
}

/* ============================================================
   DATE CELL
============================================================ */

@Composable
private fun DateCell(
    date: LocalDate,
    size: Dp,
    isSelected: Boolean,
    gridOrigin: IntOffset,
    onDateSelected: (LocalDate) -> Unit,
    onPositioned: (DateCellBounds) -> Unit
) {
    val textColor by animateColorAsState(
        if (isSelected)
            MaterialTheme.colorScheme.onPrimary
        else
            MaterialTheme.colorScheme.onSurface,
        tween(200),
        label = "dateText"
    )

    Box(
        modifier = Modifier
            .size(size)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onPositioned(
                    DateCellBounds(
                        date = date,
                        offset = IntOffset(
                            pos.x.roundToInt() - gridOrigin.x,
                            pos.y.roundToInt() - gridOrigin.y
                        )
                    )
                )
            }
            .clickable { onDateSelected(date) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}

/* ============================================================
   NAV ICON BUTTON
============================================================ */

@Composable
private fun NavIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .glassCardLight()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

/* ============================================================
   MONTH / YEAR PICKER DIALOG
============================================================ */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthYearPickerDialog(
    initial: YearMonth,
    onDismiss: () -> Unit,
    onConfirm: (YearMonth) -> Unit
) {
    var month by remember { mutableStateOf(initial.monthValue) }
    var year by remember { mutableStateOf(initial.year) }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Text(
                    "Select Month & Year",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    WheelPicker(
                        items = (1..12).toList(),
                        selectedItem = month,
                        onItemSelected = { month = it },
                        label = {
                            java.time.Month.of(it)
                                .getDisplayName(
                                    java.time.format.TextStyle.FULL,
                                    java.util.Locale.getDefault()
                                )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    WheelPicker(
                        items = (2020..2035).toList(),
                        selectedItem = year,
                        onItemSelected = { year = it },
                        label = { it.toString() },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                    }
                    TextButton(onClick = {
                        onConfirm(YearMonth.of(year, month))
                    }) {
                        Text("Confirm", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
