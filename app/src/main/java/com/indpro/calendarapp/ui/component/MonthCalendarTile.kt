package com.indpro.calendarapp.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.indpro.calendarapp.ui.theme.glassCard
import com.indpro.calendarapp.ui.theme.glassCardLight
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

/* -------------------------------------------------------------
   INTERNAL MODEL
------------------------------------------------------------- */

private data class DateCellBounds(
    val date: LocalDate,
    val offset: IntOffset
)

/* -------------------------------------------------------------
   MONTH CALENDAR TILE
------------------------------------------------------------- */

@Composable
fun MonthCalendarTile(
    selectedDate: LocalDate,
    currentYearMonth: YearMonth,
    onDateSelected: (LocalDate) -> Unit,
    onMonthYearSelected: (YearMonth) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateCellSize = 44.dp

    var showPicker by remember { mutableStateOf(false) }
    var selectedBounds by remember { mutableStateOf<DateCellBounds?>(null) }

    // 🔑 grid origin (shared coordinate space)
    var gridOrigin by remember { mutableStateOf(IntOffset.Zero) }

    val firstDayOfMonth = currentYearMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = currentYearMonth.lengthOfMonth()

    val animatedOffset by animateIntOffsetAsState(
        targetValue = selectedBounds?.offset ?: IntOffset.Zero,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "selectorOffset"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glassCard()
            .padding(16.dp)
    ) {

        /* ---------- HEADER ---------- */

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavButton("‹", onPreviousMonth)

            Text(
                text = currentYearMonth.format(
                    java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable { showPicker = true }
            )

            NavButton("›", onNextMonth)
        }

        Spacer(Modifier.height(16.dp))

        /* ---------- WEEK HEADER ---------- */

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(
                    text = it,
                    modifier = Modifier.width(dateCellSize),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        /* ---------- GRID + SELECTOR ---------- */

        Box {
            // 🟦 MOVING GLASS SELECTOR (behind cells)
            selectedBounds?.let {
                Box(
                    modifier = Modifier
                        .offset { animatedOffset }
                        .size(dateCellSize)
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
                modifier = Modifier.onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    gridOrigin = IntOffset(
                        pos.x.roundToInt(),
                        pos.y.roundToInt()
                    )
                }
            ) {
                repeat((daysInMonth + firstDayOfWeek + 6) / 7) { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(7) { day ->
                            val index = week * 7 + day - firstDayOfWeek + 1

                            if (index in 1..daysInMonth) {
                                val date = firstDayOfMonth.plusDays((index - 1).toLong())

                                DateCell(
                                    date = date,
                                    size = dateCellSize,
                                    isSelected = date == selectedDate,
                                    gridOrigin = gridOrigin,
                                    onDateSelected = onDateSelected,
                                    onPositioned = {
                                        if (it.date == selectedDate) {
                                            selectedBounds = it
                                        }
                                    }
                                )
                            } else {
                                Spacer(Modifier.size(dateCellSize))
                            }
                        }
                    }
                }
            }
        }
    }

    /* ---------- MONTH / YEAR PICKER ---------- */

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

/* -------------------------------------------------------------
   DATE CELL
------------------------------------------------------------- */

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

/* -------------------------------------------------------------
   NAV BUTTON
------------------------------------------------------------- */

@Composable
private fun NavButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .glassCardLight()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/* -------------------------------------------------------------
   MONTH / YEAR PICKER
------------------------------------------------------------- */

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
