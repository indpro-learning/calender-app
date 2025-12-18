package com.indpro.calendarapp.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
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
import kotlinx.coroutines.delay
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

    // Pager state with optimized snap behavior for rapid swiping
    val initialPage = 1000
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { 3000 }
    )
    val scope = rememberCoroutineScope()
    var syncing by remember { mutableStateOf(false) }

    // Base month kept stable; use derivedStateOf for computed values
    var baseMonth by remember { mutableStateOf(currentYearMonth) }
    val pageOffset = remember(pagerState.currentPage) { pagerState.currentPage - initialPage }
    val displayYearMonth = remember(baseMonth, pageOffset) { 
        baseMonth.plusMonths(pageOffset.toLong()) 
    }

    // External month changes (e.g., selecting from dialog) reset pager to center without animation
    LaunchedEffect(currentYearMonth) {
        if (currentYearMonth != baseMonth) {
            syncing = true
            baseMonth = currentYearMonth
            pagerState.scrollToPage(initialPage)
            syncing = false
        }
    }

    // Track view mode to prevent auto-switching
    var lastViewMode by remember { mutableStateOf(calendarViewMode) }
    
    // Debounced date selection for rapid clicks
    val dateSelectionFlow = remember { MutableSharedFlow<LocalDate>(extraBufferCapacity = 1) }
    
    LaunchedEffect(calendarViewMode) {
        lastViewMode = calendarViewMode
    }
    
    @OptIn(FlowPreview::class)
    LaunchedEffect(Unit) {
        dateSelectionFlow
            .debounce(50) // 50ms debounce for rapid clicks
            .collect { date ->
                onDateSelected(date)
            }
    }

    // Notify ViewModel when user swipes pages (only once per gesture), then snap pager back to center
    LaunchedEffect(pagerState.currentPage) {
        if (!syncing) {
            val offset = pagerState.currentPage - initialPage
            if (offset != 0) {
                syncing = true
                if (lastViewMode == CalendarViewMode.WEEK) {
                    // In WEEK mode: change by 7 days (one week)
                    val newDate = selectedDate.plusWeeks(offset.toLong())
                    val newMonth = YearMonth.from(newDate)
                    baseMonth = newMonth
                    onMonthYearSelected(newMonth)
                    onDateSelected(newDate)
                } else {
                    // In MONTH mode: change by one month
                    val newMonth = baseMonth.plusMonths(offset.toLong())
                    val safeDay = minOf(selectedDate.dayOfMonth, newMonth.lengthOfMonth())
                    baseMonth = newMonth
                    onMonthYearSelected(newMonth)
                    onDateSelected(newMonth.atDay(safeDay))
                }
                pagerState.scrollToPage(initialPage)
                syncing = false
            }
        }
    }

    val firstDayOfMonth = remember(displayYearMonth) { displayYearMonth.atDay(1) }
    val firstDayOfWeek = remember(firstDayOfMonth) { firstDayOfMonth.dayOfWeek.value % 7 }
    val daysInMonth = remember(displayYearMonth) { displayYearMonth.lengthOfMonth() }

    // Calculate visible date range using derivedStateOf for optimization
    val dateRangeData = remember(firstDayOfMonth, firstDayOfWeek, daysInMonth) {
        derivedStateOf {
            val totalRows = maxOf(6, (daysInMonth + firstDayOfWeek + 6) / 7)
            val visibleStartDate = firstDayOfMonth.minusDays(firstDayOfWeek.toLong())
            val visibleEndDate = visibleStartDate.plusDays((totalRows * 7 - 1).toLong())
            Triple(totalRows, visibleStartDate, visibleEndDate)
        }
    }.value
    val (totalRows, visibleStartDate, visibleEndDate) = dateRangeData

    LaunchedEffect(visibleStartDate, visibleEndDate) {
        onVisibleDateRangeChanged(visibleStartDate, visibleEndDate)
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard()
                .padding(16.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
        ) {
        /* ========== HEADER ========== */

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = if (calendarViewMode == CalendarViewMode.WEEK) "Previous Week" else "Previous Month",
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                    }
                }
            )

            Text(
                text = if (calendarViewMode == CalendarViewMode.WEEK) {
                    val weekStart = selectedDate.with(WeekFields.ISO.dayOfWeek(), 1)
                    val weekEnd = weekStart.plusDays(6)
                    if (weekStart.month == weekEnd.month) {
                        weekStart.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"))
                    } else {
                        "${weekStart.format(java.time.format.DateTimeFormatter.ofPattern("MMM"))} - ${weekEnd.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy"))}"
                    }
                } else {
                    displayYearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"))
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable { showPicker = true }
            )

            NavIconButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (calendarViewMode == CalendarViewMode.WEEK) "Next Week" else "Next Month",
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
            modifier = Modifier.fillMaxWidth(),
            key = { page -> page }
        ) { page ->
            val pageYearMonth = remember(currentYearMonth, page) {
                currentYearMonth.plusMonths((page - initialPage).toLong())
            }

            when (calendarViewMode) {
                CalendarViewMode.MONTH -> MonthGridContent(
                    cellSize = cellSize,
                    cellSpacing = cellSpacing,
                    weekNumberWidth = weekNumberWidth,
                    gridWidth = gridWidth,
                    selectedDate = selectedDate,
                    currentYearMonth = pageYearMonth,
                    onDateSelected = onDateSelected
                )

                CalendarViewMode.WEEK -> WeekGridContent(
                    cellSize = cellSize,
                    cellSpacing = cellSpacing,
                    weekNumberWidth = weekNumberWidth,
                    gridWidth = gridWidth,
                    selectedDate = selectedDate,
                    onDateSelected = { date -> dateSelectionFlow.tryEmit(date) }
                )
            }
        }
    }

        /* ========== MONTH / YEAR PICKER DIALOG OVERLAY ========== */

        if (showPicker) {
            // Fullscreen translucent backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .size(2000.dp) // Ensure it extends beyond any constraints
                    .offset(x = -500.dp, y = -500.dp) // Position to cover entire screen
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.92f),
                                Color(0xFF0D1238).copy(alpha = 0.95f)
                            )
                        )
                    )
                    .clickable { showPicker = false },
                contentAlignment = Alignment.Center
            ) {
                // Dialog with opaque background for clear text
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
    onDateSelected: (LocalDate) -> Unit
) {
    // Each page tracks its own selector position
    var selectedBounds by remember { mutableStateOf<DateCellBounds?>(null) }
    var gridOrigin by remember { mutableStateOf(IntOffset.Zero) }
    
    // Compute nearest date in this month for the selector
    val targetDate = remember(selectedDate, currentYearMonth) {
        val selectedDay = selectedDate.dayOfMonth
        val maxDay = currentYearMonth.lengthOfMonth()
        val safeDay = minOf(selectedDay, maxDay)
        currentYearMonth.atDay(safeDay)
    }
    
    // Animate selector position with bounce effect
    val animatedOffset by animateIntOffsetAsState(
        targetValue = selectedBounds?.offset ?: IntOffset.Zero,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "selectorOffset"
    )
    val firstDayOfMonth = remember(currentYearMonth) { currentYearMonth.atDay(1) }
    val firstDayOfWeek = remember(firstDayOfMonth) { firstDayOfMonth.dayOfWeek.value % 7 }
    val totalRows = 6 // fixed to keep shape stable
    val startDate = remember(firstDayOfMonth, firstDayOfWeek) {
        firstDayOfMonth.minusDays(firstDayOfWeek.toLong())
    }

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
                        gridOrigin = IntOffset(
                            pos.x.roundToInt(),
                            pos.y.roundToInt()
                        )
                    }
            ) {
                // Start from the first visible cell (pre-calculated)

                repeat(totalRows) { week ->
                    val weekStartDate = remember(startDate, week) { 
                        startDate.plusDays((week * 7).toLong()) 
                    }
                    val isoWeekNumber = remember(weekStartDate) {
                        weekStartDate.get(WeekFields.ISO.weekOfWeekBasedYear())
                    }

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
                                // Track position when this cell matches the target date
                                if (date == targetDate) {
                                    selectedBounds = it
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
    onDateSelected: (LocalDate) -> Unit
) {
    // Each page tracks its own selector position
    var selectedBounds by remember { mutableStateOf<DateCellBounds?>(null) }
    var gridOrigin by remember { mutableStateOf(IntOffset.Zero) }
    
    // Animate selector position with bounce effect
    val animatedOffset by animateIntOffsetAsState(
        targetValue = selectedBounds?.offset ?: IntOffset.Zero,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "selectorOffset"
    )
    // Calculate week start (Sunday) - memoized for performance
    val weekStartDate = remember(selectedDate) { 
        selectedDate.minusDays(selectedDate.dayOfWeek.value.toLong() % 7) 
    }
    val isoWeekNumber = remember(weekStartDate) {
        weekStartDate.get(WeekFields.ISO.weekOfWeekBasedYear())
    }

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
                        gridOrigin = IntOffset(
                            pos.x.roundToInt(),
                            pos.y.roundToInt()
                        )
                    }
            ) {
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
                                selectedBounds = it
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
        animationSpec = snap(delayMillis = 0),
        label = "dateText"
    )
    
    val haptic = LocalHapticFeedback.current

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
                if (isClickable) Modifier.clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDateSelected(date)
                }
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
