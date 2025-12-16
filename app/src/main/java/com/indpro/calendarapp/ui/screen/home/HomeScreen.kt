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
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.TextButton
import androidx.navigation.NavController
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.ui.component.WheelPicker
import com.indpro.calendarapp.ui.component.StaticFAB
import com.indpro.calendarapp.ui.component.MonthCalendarTile
import com.indpro.calendarapp.ui.component.CalendarViewMode
import com.indpro.calendarapp.ui.navigation.Screen
import com.indpro.calendarapp.ui.theme.*
import com.indpro.calendarapp.ui.viewmodel.HomeViewModel
import com.indpro.calendarapp.ui.viewmodel.EventListMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.WeekFields

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsState().value

    // Shimmer animation for ambient orbs
    val infiniteTransition = rememberInfiniteTransition(label = "orb_transition")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {

        // Ambient floating orbs
        Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(shimmerAlpha * 0.3f)
            ) {
                AmbientOrb((-50).dp, (100 + shimmerAlpha * 30).dp, 300.dp, 0.15f)
                AmbientOrb(250.dp, (400 - shimmerAlpha * 20).dp, 250.dp, 0.12f)
                AmbientOrb(150.dp, (600 + shimmerAlpha * 40).dp, 180.dp, 0.08f)
            }

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                "Calendar",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { navController.navigate(Screen.Settings.route) }
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                floatingActionButton = {
                    StaticFAB(
                        onClick = {
                            navController.navigate(
                                Screen.CreateEvent.createRoute(
                                    uiState.selectedDate.toString()
                                )
                            )
                        }
                    )
                }
            ) { padding ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {

                    MonthCalendarTile(
                        selectedDate = uiState.selectedDate,
                        currentYearMonth = uiState.currentYearMonth,
                        onDateSelected = viewModel::onDateSelected,
                        onMonthYearSelected = viewModel::onMonthYearSelected,
                        onPreviousMonth = viewModel::onPreviousMonth,
                        onNextMonth = viewModel::onNextMonth,
                        onCalendarViewModeChanged = { /* TODO: implement week view */ }
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Events",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Event List Mode Toggle Button
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.height(32.dp)
                        ) {
                            SegmentedButton(
                                selected = uiState.eventListMode == EventListMode.DAY,
                                onClick = {
                                    if (uiState.eventListMode != EventListMode.DAY) {
                                        viewModel.toggleEventListMode()
                                    }
                                },
                                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp),
                                modifier = Modifier.size(width = 50.dp, height = 32.dp)
                            ) {
                                Text("Day", fontSize = MaterialTheme.typography.labelSmall.fontSize)
                            }
                            SegmentedButton(
                                selected = uiState.eventListMode == EventListMode.WEEK,
                                onClick = {
                                    if (uiState.eventListMode != EventListMode.WEEK) {
                                        viewModel.toggleEventListMode()
                                    }
                                },
                                shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp),
                                modifier = Modifier.size(width = 50.dp, height = 32.dp)
                            ) {
                                Text("Week", fontSize = MaterialTheme.typography.labelSmall.fontSize)
                            }
                        }
                    }

                    EventsList(
                        events = uiState.events,
                        isLoading = uiState.isLoadingEvents,
                        selectedDate = uiState.selectedDate,
                        eventListMode = uiState.eventListMode,
                        onEventClick = {
                            navController.navigate(
                                Screen.EventDetail.createRoute(it.id)
                            )
                        }
                    )
                }
            }
    }
}

/* ───────────────────────────── HELPERS ───────────────────────────── */

@Composable
private fun AmbientOrb(
    x: androidx.compose.ui.unit.Dp,
    y: androidx.compose.ui.unit.Dp,
    size: androidx.compose.ui.unit.Dp,
    alpha: Float
) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .offset(x, y)
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = alpha),
                        Color.Transparent
                    )
                )
            )
    )
}

/* ───────────────────────────── EVENTS LIST ───────────────────────────── */

@Composable
fun EventsList(
    events: List<CalendarEvent>,
    isLoading: Boolean,
    selectedDate: LocalDate,
    eventListMode: EventListMode,
    onEventClick: (CalendarEvent) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .matteContainer()
            .padding(16.dp)
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            events.isEmpty() -> {
                Text(
                    "No events",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            eventListMode == EventListMode.DAY -> {
                // DAY MODE: Show all events for selected date
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(events, key = { _, e -> e.id }) { i, event ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(400, i * 50)) +
                                    slideInVertically(
                                        tween(400, i * 50),
                                        initialOffsetY = { it / 4 }
                                    )
                        ) {
                            EventCard(event, onClick = { onEventClick(event) })
                        }
                    }
                }
            }

            else -> {
                // WEEK MODE: Group events by date for the week
                val weekStart = selectedDate.with(WeekFields.ISO.dayOfWeek(), 1)
                val weekEnd = weekStart.plusDays(6)
                val eventsByDate = events
                    .filter { event ->
                        val eventDate = event.startTime.toLocalDate()
                        eventDate >= weekStart && eventDate <= weekEnd
                    }
                    .groupBy { it.startTime.toLocalDate() }
                    .toSortedMap()

                if (eventsByDate.isEmpty()) {
                    Text(
                        "No events this week",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        eventsByDate.forEach { (eventDate, dateEvents) ->
                            item(key = eventDate) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Date header
                                    Text(
                                        text = java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d").format(eventDate),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                                    )

                                    // Events for this date
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        dateEvents.forEachIndexed { i, event ->
                                            EventCard(event, onClick = { onEventClick(event) })
                                        }
                                    }
                                }
                            }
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
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.95f else 1f,
        animationSpec = spring(),
        label = "cardScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .glassCard()
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(16.dp)
    ) {
        Column {
            Text(
                event.title,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            event.description?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
/* ───────────────────────────── CALENDAR ───────────────────────────── */
