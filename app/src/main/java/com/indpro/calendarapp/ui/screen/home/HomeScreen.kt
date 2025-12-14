package com.indpro.calendarapp.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.ui.navigation.Screen
import com.indpro.calendarapp.ui.theme.glassButton
import com.indpro.calendarapp.ui.theme.glassCard
import com.indpro.calendarapp.ui.theme.glassCardLight
import com.indpro.calendarapp.ui.theme.glassTopBar
import com.indpro.calendarapp.ui.theme.matteContainer
import com.indpro.calendarapp.ui.viewmodel.HomeViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.delay

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsState().value
    
    // Set status bar color to match background
    LaunchedEffect(Unit) {
        // Status bar will match the dark background
    }

    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )

    val fabRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 12000,
                easing = androidx.compose.animation.core.CubicBezierEasing(0.4f, 0.0f, 0.6f, 1.0f)
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "fabRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1238),
                        Color(0xFF1A1F4A),
                        Color(0xFF252D5C),
                        Color(0xFF1A1F4A)
                    )
                )
            )
    ) {
        // Animated circular pattern overlays - cozy ambient animations
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(shimmerAlpha * 0.3f)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = (-50).dp, y = (100 + shimmerAlpha * 30).dp)
                    .size(300.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF6B8FCD).copy(alpha = 0.15f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .offset(x = 250.dp, y = (400 - shimmerAlpha * 20).dp)
                    .size(250.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF4A6FA5).copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Additional floating orbs for cozy effect
            Box(
                modifier = Modifier
                    .offset(x = 150.dp, y = (600 + shimmerAlpha * 40).dp)
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF8FAEF5).copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0D1238),
                                    Color(0xFF0A0E27)
                                )
                            )
                        )
                ) {
                    TopAppBar(
                        title = { 
                            Text(
                                "Calendar",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE8F0FF)
                            ) 
                        },
                        actions = {
                            val settingsInteraction = remember { MutableInteractionSource() }
                            val isSettingsPressed by settingsInteraction.collectIsPressedAsState()
                            val settingsScale by animateFloatAsState(
                                targetValue = if (isSettingsPressed) 0.85f else 1f,
                                animationSpec = spring(),
                                label = "settingsScale"
                            )
                            
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(40.dp)
                                    .scale(settingsScale)
                                    .glassCardLight()
                                    .clickable(
                                        interactionSource = settingsInteraction,
                                        indication = null
                                    ) { navController.navigate(Screen.Settings.route) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = Color(0xFFE8F0FF)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            },
            floatingActionButton = {
                val fabInteraction = remember { MutableInteractionSource() }
                val isFabPressed by fabInteraction.collectIsPressedAsState()
                val fabScale by animateFloatAsState(
                    targetValue = if (isFabPressed) 0.9f else 1f,
                    animationSpec = spring(),
                    label = "fabScale"
                )
                
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(fabScale)
                        .graphicsLayer {
                            rotationZ = fabRotation * 0.3f // More visible rotation
                        }
                        .glassButton()
                        .clickable(
                            interactionSource = fabInteraction,
                            indication = null
                        ) { navController.navigate(Screen.CreateEvent.createRoute(uiState.selectedDate.toString())) },
                    contentAlignment = Alignment.Center
                ) {
                    // Pulsing glow effect
                    Box(
                        modifier = Modifier
                            .size((60 + shimmerAlpha * 30).dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Color(0xFF6B8FCD).copy(alpha = shimmerAlpha * 0.4f)
                            )
                    )
                    
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Create Event",
                        tint = Color.White,
                        modifier = Modifier
                            .size(28.dp)
                            .rotate(fabRotation % 360f) // Ensure stops at exact 360
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                    if (uiState.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF6B8FCD))
                        }
                    } else if (uiState.error != null && !uiState.isLoadingEvents) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error: ${uiState.error}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    MonthCalendarView(
                        selectedDate = uiState.selectedDate,
                        currentYearMonth = uiState.currentYearMonth,
                        onDateSelected = { viewModel.onDateSelected(it) },
                        onPreviousMonth = { viewModel.onPreviousMonth() },
                        onNextMonth = { viewModel.onNextMonth() }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Events",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE8F0FF),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    EventsList(
                        key = uiState.selectedDate,
                        events = uiState.events,
                        isLoading = uiState.isLoadingEvents,
                        onEventClick = { event ->
                            navController.navigate(Screen.EventDetail.createRoute(event.id))
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MonthYearPickerDialog(
    initialYearMonth: YearMonth,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selectedYear by remember { mutableStateOf(initialYearMonth.year) }
    var selectedMonth by remember { mutableStateOf(initialYearMonth.monthValue) }
    
    val years = (2020..2030).toList()
    val months = (1..12).toList()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1F4A).copy(alpha = 0.95f),
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Select Date",
                color = Color(0xFFE8F0FF),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Month picker
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp)
                        .glassCardLight()
                        .padding(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 80.dp)
                    ) {
                        items(months) { month ->
                            val monthName = YearMonth.of(2025, month).format(
                                java.time.format.DateTimeFormatter.ofPattern("MMMM")
                            )
                            Text(
                                text = monthName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (month == selectedMonth) Color(0xFF8FAEF5) else Color(0xFFB8C9E8),
                                fontWeight = if (month == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .clickable { selectedMonth = month }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Year picker
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp)
                        .glassCardLight()
                        .padding(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 80.dp)
                    ) {
                        items(years) { year ->
                            Text(
                                text = year.toString(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (year == selectedYear) Color(0xFF8FAEF5) else Color(0xFFB8C9E8),
                                fontWeight = if (year == selectedYear) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .clickable { selectedYear = year }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .glassButton()
                    .clickable { onConfirm(selectedYear, selectedMonth) }
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Confirm",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            Box(
                modifier = Modifier
                    .glassCardLight()
                    .clickable { onDismiss() }
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Cancel",
                    color = Color(0xFFE8F0FF),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
fun MonthCalendarView(
    selectedDate: LocalDate,
    currentYearMonth: YearMonth,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val yearMonth = currentYearMonth
    val firstDayOfMonth = yearMonth.atDay(1)
    val lastDayOfMonth = yearMonth.atEndOfMonth()
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value
    val daysInMonth = yearMonth.lengthOfMonth()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
            .padding(16.dp)
    ) {
        // Month navigation header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .glassCardLight()
                    .clickable { onPreviousMonth() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFE8F0FF),
                    fontWeight = FontWeight.Bold
                )
            }
            
            var showDatePicker by remember { mutableStateOf(false) }
            
            Text(
                text = yearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE8F0FF),
                modifier = Modifier.clickable { showDatePicker = true }
            )
            
            if (showDatePicker) {
                MonthYearPickerDialog(
                    initialYearMonth = yearMonth,
                    onDismiss = { showDatePicker = false },
                    onConfirm = { year, month ->
                        val newYearMonth = YearMonth.of(year, month)
                        val newDate = selectedDate.withYear(year).withMonth(month)
                        onDateSelected(newDate)
                        showDatePicker = false
                    }
                )
            }
            
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .glassCardLight()
                    .clickable { onNextMonth() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "›",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFE8F0FF),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Days of week header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            daysOfWeek.forEach {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFB3C7FF),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Calendar grid
        repeat((daysInMonth + firstDayOfWeek - 1 + 6) / 7) { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(7) { dayOfWeek ->
                    val dayIndex = week * 7 + dayOfWeek - firstDayOfWeek + 1
                    val isCurrentMonth = dayIndex in 1..daysInMonth
                    val day = if (isCurrentMonth) dayIndex else 0

                    if (isCurrentMonth) {
                        val date = firstDayOfMonth.plusDays((dayIndex - 1).toLong())
                        val isSelected = date == selectedDate
                        val dateInteraction = remember { MutableInteractionSource() }
                        val isDatePressed by dateInteraction.collectIsPressedAsState()
                        val dateScale by animateFloatAsState(
                            targetValue = if (isDatePressed) 0.85f else 1f,
                            animationSpec = spring(),
                            label = "dateScale"
                        )
                        
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) Color(0xFF6B8FCD) else Color(0xFF1A1F4A).copy(alpha = 0.4f),
                            animationSpec = tween(300),
                            label = "dateColor"
                        )
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(3.dp)
                                .scale(dateScale)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF6B8FCD),
                                                Color(0xFF4A6FA5)
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF1A1F4A).copy(alpha = 0.4f),
                                                Color(0xFF0F1538).copy(alpha = 0.3f)
                                            )
                                        )
                                    }
                                )
                                .clickable(
                                    interactionSource = dateInteraction,
                                    indication = null
                                ) { onDateSelected(date) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color(0xFFE8F0FF)
                            )
                        }
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun EventsList(
    key: Any? = null,
    events: List<CalendarEvent>,
    isLoading: Boolean = false,
    onEventClick: (CalendarEvent) -> Unit
) {
    val glowAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isLoading) 0.6f else 0.0f,
        animationSpec = tween(800),
        label = "glowAlpha"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .matteContainer()
            .padding(16.dp)
    ) {
        // Animated glow overlay during loading
        if (isLoading) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6B8FCD).copy(alpha = glowAlpha * 0.3f),
                                Color.Transparent,
                                Color(0xFF8FAEF5).copy(alpha = glowAlpha * 0.3f)
                            )
                        )
                    )
            )
        }
        
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF6B8FCD),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            events.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No events for this day",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFB8C9E8)
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = true
                ) {
                    itemsIndexed(
                        items = events,
                        key = { _, event -> event.id }
                    ) { index, event ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(animationSpec = tween(400, delayMillis = index * 50)) +
                                    slideInVertically(
                                        animationSpec = tween(400, delayMillis = index * 50),
                                        initialOffsetY = { it / 4 }
                                    )
                        ) {
                            EventCard(
                                event = event,
                                onClick = { onEventClick(event) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventCard(
    event: CalendarEvent,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(),
        label = "cardScale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .glassCard()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE8F0FF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (event.description != null) {
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB8C9E8),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6B8FCD))
                    )
                    Text(
                        text = event.startTime.toLocalTime().toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFB3C7FF),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF4A6FA5).copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = event.source.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8FAEF5),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
