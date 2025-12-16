package com.indpro.calendarapp.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import kotlinx.coroutines.launch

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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MonthCalendarTile(
    selectedDate: LocalDate,
    currentYearMonth: YearMonth,
    onDateSelected: (LocalDate) -> Unit,
    onMonthYearSelected: (YearMonth) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onVisibleDateRangeChanged: (LocalDate, LocalDate) -> Unit = { _, _ -> },
    onCalendarViewModeChanged: (CalendarViewMode) -> Unit = {},
    calendarViewMode: CalendarViewMode = CalendarViewMode.MONTH,
    modifier: Modifier = Modifier
) {
    // Dynamic sizing based on screen width with safe padding
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    // Conservative padding accounting for:
    // - Screen edges padding (24dp)
    // - Card padding (32dp = 16dp per side)
    // - Safe margin for rounding (8dp)
    val safePadding = 64.dp
    val availableWidth = screenWidth - safePadding
    
    // Calculate cell size dynamically to fit screen
    val cellSpacing = 2.dp
    val weekNumberWidth = 22.dp
    
    // Total width = weekNumberWidth + (7 * cellSize) + (7 * cellSpacing)
    // Solve for cellSize: cellSize = (availableWidth - weekNumberWidth - (7 * cellSpacing)) / 7
    val calculatedCellSize = (availableWidth - weekNumberWidth - (cellSpacing * 7)) / 7
    val cellSize = calculatedCellSize.coerceIn(30.dp, 44.dp)
    
    // Fixed grid width to prevent column alignment issues
    val gridWidth = weekNumberWidth + (cellSize * 7) + (cellSpacing * 7)

    var showPicker by remember { mutableStateOf(false) }
    var selectedBounds by remember { mutableStateOf<DateCellBounds?>(null) }
    var gridOrigin by remember { mutableStateOf(IntOffset.Zero) }

    // Pager state for month navigation (smooth animation, no flicker)
    val initialPage = 1000
    val pagerState = rememberPagerState(initialPage = initialPage) { 3000 }
    val scope = rememberCoroutineScope()
    var syncing by remember { mutableStateOf(false) }

    // Base month kept stable; pager supplies relative offset
    var baseMonth by remember { mutableStateOf(currentYearMonth) }
    val pageOffset = pagerState.currentPage - initialPage
    val displayYearMonth = baseMonth.plusMonths(pageOffset.toLong())

    // External month changes (e.g., selecting from dialog) reset pager to center without animation
    LaunchedEffect(currentYearMonth) {
        if (currentYearMonth != baseMonth) {
            syncing = true
            baseMonth = currentYearMonth
            pagerState.scrollToPage(initialPage)
            syncing = false
        }
    }

    // Notify ViewModel when user swipes pages (only once per gesture), then snap pager back to center
    LaunchedEffect(pagerState.currentPage) {
        if (!syncing) {
            val offset = pagerState.currentPage - initialPage
            if (offset != 0) {
                syncing = true
                val newMonth = baseMonth.plusMonths(offset.toLong())
                val safeDay = minOf(selectedDate.dayOfMonth, newMonth.lengthOfMonth())
                baseMonth = newMonth
                onMonthYearSelected(newMonth)
                onDateSelected(newMonth.atDay(safeDay))
                pagerState.scrollToPage(initialPage)
                syncing = false
            }
        }
    }

    val firstDayOfMonth = displayYearMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = displayYearMonth.lengthOfMonth()

    // Calculate visible date range (always 6 rows to keep shape stable)
    val totalRows = maxOf(6, (daysInMonth + firstDayOfWeek + 6) / 7)
    val visibleStartDate = firstDayOfMonth.minusDays(firstDayOfWeek.toLong())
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

    // Vertical swipe gesture detection for Month ↔ Week switching
    val SWIPE_THRESHOLD = 80f
    var gestureConsumed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glassCard()
            .padding(16.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        // Ignore small drags and don't trigger on tap
                        if (!gestureConsumed && kotlin.math.abs(dragAmount) > SWIPE_THRESHOLD) {
                            gestureConsumed = true
                            when {
                                dragAmount < -SWIPE_THRESHOLD -> {
                                    // Swipe UP: Month → Week
                                    if (calendarViewMode == CalendarViewMode.MONTH) {
                                        onCalendarViewModeChanged(CalendarViewMode.WEEK)
                                    }
                                }
                                dragAmount > SWIPE_THRESHOLD -> {
                                    // Swipe DOWN: Week → Month
                                    if (calendarViewMode == CalendarViewMode.WEEK) {
                                        onCalendarViewModeChanged(CalendarViewMode.MONTH)
                                    }
                                }
                            }
                        }
                    }
                )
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
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                    }
                }
            )

            Text(
                text = displayYearMonth.format(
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
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        /* ========== WEEKDAY HEADERS (STATIONARY) ========== */

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.width(gridWidth),
                horizontalArrangement = Arrangement.spacedBy(cellSpacing)
            ) {
                // Week number column header (empty)
                Box(modifier = Modifier.width(weekNumberWidth))

                // Weekday headers
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Box(
                        modifier = Modifier.size(cellSize),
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
        }

        Spacer(Modifier.height(12.dp))

        /* ========== DATE GRID WITH HORIZONTAL PAGER ========== */

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val pageYearMonth = currentYearMonth.plusMonths((page - initialPage).toLong())

            when (calendarViewMode) {
                CalendarViewMode.MONTH -> MonthGridContent(
                    cellSize = cellSize,
                    cellSpacing = cellSpacing,
                    weekNumberWidth = weekNumberWidth,
                    gridWidth = gridWidth,
                    selectedDate = selectedDate,
                    currentYearMonth = pageYearMonth,
                    gridOrigin = gridOrigin,
                    onGridOriginChange = { gridOrigin = it },
                    animatedOffset = animatedOffset,
                    selectedBounds = selectedBounds,
                    onBoundsChange = { selectedBounds = it },
                    onDateSelected = onDateSelected
                )

                CalendarViewMode.WEEK -> WeekGridContent(
                    cellSize = cellSize,
                    cellSpacing = cellSpacing,
                    weekNumberWidth = weekNumberWidth,
                    gridWidth = gridWidth,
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
    }

    /* ========== MONTH / YEAR PICKER DIALOG ========== */

    if (showPicker) {
        MonthYearPickerDialog(
            initial = displayYearMonth,
            onDismiss = { showPicker = false },
            onConfirm = { yearMonth ->
                val safeDay = minOf(
                    selectedDate.dayOfMonth,
                    yearMonth.lengthOfMonth()
                )
                scope.launch {
                    pagerState.scrollToPage(initialPage)
                }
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
   MONTH GRID CONTENT (DATE GRID ONLY - NO HEADERS)
============================================================ */

@Composable
private fun MonthGridContent(
    cellSize: Dp,
    cellSpacing: Dp,
    weekNumberWidth: Dp,
    gridWidth: Dp,
    selectedDate: LocalDate,
    currentYearMonth: YearMonth,
    gridOrigin: IntOffset,
    onGridOriginChange: (IntOffset) -> Unit,
    animatedOffset: IntOffset,
    selectedBounds: DateCellBounds?,
    onBoundsChange: (DateCellBounds?) -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val firstDayOfMonth = currentYearMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val totalRows = 6 // fixed to keep shape stable

    /* ---------- GRID WITH WEEK NUMBERS (FIXED 8-COLUMN LAYOUT) ---------- */

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box {
            // Moving glass selector (positioned within grid, no extra padding)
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
                )
            }

            Column(
                modifier = Modifier
                    .width(gridWidth)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        onGridOriginChange(
                            IntOffset(
                                pos.x.roundToInt(),
                                pos.y.roundToInt()
                            )
                        )
                    }
            ) {
                // Start from the first visible cell (may include previous/next month) and render 6 rows * 7 columns
                val startDate = firstDayOfMonth.minusDays(firstDayOfWeek.toLong())

                repeat(totalRows) { week ->
                    val weekStartDate = startDate.plusDays((week * 7).toLong())
                    val isoWeekNumber = weekStartDate.get(WeekFields.ISO.weekOfWeekBasedYear())

                    Row(
                        modifier = Modifier.width(gridWidth),
                        horizontalArrangement = Arrangement.spacedBy(cellSpacing)
                    ) {
                    // Week number column (fixed width)
                    Box(
                        modifier = Modifier
                            .width(weekNumberWidth)
                            .size(cellSize),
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

                    // Date cells (with quick peek for prev/next month)
                    repeat(7) { day ->
                        val date = weekStartDate.plusDays(day.toLong())
                        val inMonth = date.month == currentYearMonth.month
                        val isSelected = inMonth && date == selectedDate
                        val textColor = if (inMonth) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                        }

                        DateCell(
                            date = date,
                            size = cellSize,
                            isSelected = isSelected,
                            isClickable = inMonth,
                            gridOrigin = gridOrigin,
                            onDateSelected = onDateSelected,
                            onPositioned = {
                                if (isSelected) {
                                    onBoundsChange(it)
                                }
                            },
                            textColorOverride = textColor
                        )
                    }
                }
            }
        }
    }
    }
}

/* ============================================================
   WEEK GRID CONTENT (DATE GRID ONLY - NO HEADERS)
============================================================ */

@Composable
private fun WeekGridContent(
    cellSize: Dp,
    cellSpacing: Dp,
    weekNumberWidth: Dp,
    gridWidth: Dp,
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

    /* ---------- SINGLE WEEK ROW (FIXED 8-COLUMN LAYOUT) ---------- */

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box {
            // Moving glass selector (positioned within grid, no extra padding)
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
                )
            }

            Column(
                modifier = Modifier
                    .width(gridWidth)
                    .onGloballyPositioned { coords ->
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
                    modifier = Modifier.width(gridWidth),
                    horizontalArrangement = Arrangement.spacedBy(cellSpacing)
                ) {
                // Week number column (fixed width)
                Box(
                    modifier = Modifier
                        .width(weekNumberWidth)
                        .size(cellSize),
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

                // 7 date cells for the week (identical columns)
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
}

/* ============================================================
   DATE CELL
============================================================ */

@Composable
private fun DateCell(
    date: LocalDate,
    size: Dp,
    isSelected: Boolean,
    isClickable: Boolean = true,
    gridOrigin: IntOffset,
    onDateSelected: (LocalDate) -> Unit,
    onPositioned: (DateCellBounds) -> Unit,
    textColorOverride: Color? = null
) {
    val targetColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        textColorOverride ?: MaterialTheme.colorScheme.onSurface
    }

    val textColor by animateColorAsState(
        targetColor,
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
            .then(
                if (isClickable) Modifier.clickable { onDateSelected(date) }
                else Modifier
            ),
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
