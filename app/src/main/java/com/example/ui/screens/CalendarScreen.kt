package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CalendarEvent
import com.example.ui.components.ChessCheckeredDivider
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.ElegantDarkBg
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkPrimary
import com.example.ui.theme.ElegantDarkPrimaryContainer
import com.example.ui.theme.ElegantDarkOnPrimaryContainer
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.ui.theme.ElegantDarkTextSecondary
import com.example.ui.theme.ElegantDarkError
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    events: List<CalendarEvent>,
    onAddEvent: (String, String, Long, String, String) -> Unit,
    onDeleteEvent: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var calendarInstance by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDateInstance by remember { mutableStateOf(Calendar.getInstance().apply {
        // Normalize time to midnight
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }) }

    var showAddEventDialog by remember { mutableStateOf(false) }

    // Recompute calendar cells whenever month changes
    val monthName = remember(calendarInstance) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendarInstance.time)
    }

    val daysInMonth = remember(calendarInstance) {
        val temp = calendarInstance.clone() as Calendar
        temp.set(Calendar.DAY_OF_MONTH, 1)
        val startDayOfWeek = temp.get(Calendar.DAY_OF_WEEK) - 1 // 0-indexed (Sunday = 0)
        val maxDays = temp.getActualMaximum(Calendar.DAY_OF_MONTH)
        startDayOfWeek to maxDays
    }

    val startOffset = daysInMonth.first
    val totalDays = daysInMonth.second

    // Normalize active calendar view date
    val currentYear = calendarInstance.get(Calendar.YEAR)
    val currentMonth = calendarInstance.get(Calendar.MONTH)

    // Events happening on the selected day
    val selectedDayEvents = remember(events, selectedDateInstance) {
        events.filter { event ->
            val eventCal = Calendar.getInstance().apply { timeInMillis = event.eventDate }
            eventCal.get(Calendar.YEAR) == selectedDateInstance.get(Calendar.YEAR) &&
                    eventCal.get(Calendar.MONTH) == selectedDateInstance.get(Calendar.MONTH) &&
                    eventCal.get(Calendar.DAY_OF_MONTH) == selectedDateInstance.get(Calendar.DAY_OF_MONTH)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantDarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Page Title in Chess Theme
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Academic Calendar  ♝",
                color = ElegantDarkTextPrimary,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            )
        }

        ChessCheckeredDivider()

        // Month Selector Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val next = calendarInstance.clone() as Calendar
                    next.add(Calendar.MONTH, -1)
                    calendarInstance = next
                },
                modifier = Modifier.testTag("prev_month_button")
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = ElegantDarkTextPrimary)
            }

            Text(
                text = monthName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ElegantDarkTextPrimary
            )

            IconButton(
                onClick = {
                    val next = calendarInstance.clone() as Calendar
                    next.add(Calendar.MONTH, 1)
                    calendarInstance = next
                },
                modifier = Modifier.testTag("next_month_button")
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = ElegantDarkTextPrimary)
            }
        }

        // Days of Week labels (S, M, T, W, T, F, S)
        Row(modifier = Modifier.fillMaxWidth()) {
            val weekDays = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
            weekDays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ElegantDarkTextSecondary.copy(alpha = 0.6f)
                )
            }
        }

        // Calendar Grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val totalCells = startOffset + totalDays
            val rows = (totalCells + 6) / 7

            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (c in 0..6) {
                        val cellIndex = r * 7 + c
                        val dayNum = cellIndex - startOffset + 1

                        if (cellIndex < startOffset || dayNum > totalDays) {
                            // Empty cell
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val isSelected = selectedDateInstance.get(Calendar.YEAR) == currentYear &&
                                    selectedDateInstance.get(Calendar.MONTH) == currentMonth &&
                                    selectedDateInstance.get(Calendar.DAY_OF_MONTH) == dayNum

                            // Check if this date has any events
                            val hasEvent = remember(events, currentYear, currentMonth, dayNum) {
                                events.any { event ->
                                    val eventCal = Calendar.getInstance().apply { timeInMillis = event.eventDate }
                                    eventCal.get(Calendar.YEAR) == currentYear &&
                                            eventCal.get(Calendar.MONTH) == currentMonth &&
                                            eventCal.get(Calendar.DAY_OF_MONTH) == dayNum
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) ElegantDarkPrimaryContainer else if (hasEvent) ElegantDarkPrimary.copy(alpha = 0.12f) else Color.Transparent
                                    )
                                    .border(
                                        if (isSelected) BorderStroke(0.dp, Color.Transparent) else if (hasEvent) BorderStroke(1.dp, ElegantDarkPrimary.copy(alpha = 0.4f)) else BorderStroke(0.dp, Color.Transparent),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        val selected = Calendar.getInstance().apply {
                                            set(Calendar.YEAR, currentYear)
                                            set(Calendar.MONTH, currentMonth)
                                            set(Calendar.DAY_OF_MONTH, dayNum)
                                            set(Calendar.HOUR_OF_DAY, 0)
                                            set(Calendar.MINUTE, 0)
                                            set(Calendar.SECOND, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        selectedDateInstance = selected
                                    }
                                    .testTag("calendar_day_$dayNum"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) ElegantDarkOnPrimaryContainer else ElegantDarkTextPrimary
                                    )
                                    if (hasEvent && !isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(ElegantDarkPrimary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Divider(color = ElegantDarkBorder)

        // Selected Day Header & Add Event Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dateLabel = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(selectedDateInstance.time)
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ElegantDarkTextPrimary
            )

            Button(
                onClick = { showAddEventDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElegantDarkPrimaryContainer,
                    contentColor = ElegantDarkOnPrimaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_event_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Event", fontSize = 13.sp)
            }
        }

        // List of Events on Selected Day
        if (selectedDayEvents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = null,
                        tint = ElegantDarkTextSecondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No academic events scheduled for this day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElegantDarkTextSecondary.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(selectedDayEvents, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        onDelete = { onDeleteEvent(event) }
                    )
                }
            }
        }
    }

    if (showAddEventDialog) {
        AddEventDialog(
            selectedDate = selectedDateInstance.timeInMillis,
            onDismiss = { showAddEventDialog = false },
            onAdd = onAddEvent
        )
    }
}

@Composable
fun EventCard(
    event: CalendarEvent,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (event.category) {
        "Exam" -> ElegantDarkError
        "Holiday" -> Color(0xFF81C784)
        "Academic" -> ElegantDarkPrimary
        else -> ElegantDarkPrimary
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ElegantDarkBorder),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Category Color Bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(45.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )

            // Info Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElegantDarkTextPrimary,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1
                    )

                    Surface(
                        color = accentColor.copy(alpha = 0.12f),
                        contentColor = accentColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = event.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (event.description.isNotEmpty()) {
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElegantDarkTextSecondary,
                        maxLines = 2
                    )
                }

                if (event.timeLabel.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = ElegantDarkTextSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = event.timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkTextSecondary.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Event",
                    tint = ElegantDarkError.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AddEventDialog(
    selectedDate: Long,
    onDismiss: () -> Unit,
    onAdd: (String, String, Long, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Academic") }
    var timeLabel by remember { mutableStateOf("09:00 AM") }

    val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(selectedDate))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ElegantDarkBorder),
            colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Schedule Event ($formattedDate)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ElegantDarkTextPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title *") },
                    modifier = Modifier.fillMaxWidth().testTag("add_event_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElegantDarkPrimary,
                        unfocusedBorderColor = ElegantDarkBorder,
                        focusedLabelColor = ElegantDarkPrimary,
                        unfocusedLabelColor = ElegantDarkTextSecondary,
                        focusedTextColor = ElegantDarkTextPrimary,
                        unfocusedTextColor = ElegantDarkTextPrimary
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Event Details") },
                    modifier = Modifier.fillMaxWidth().testTag("add_event_desc_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElegantDarkPrimary,
                        unfocusedBorderColor = ElegantDarkBorder,
                        focusedLabelColor = ElegantDarkPrimary,
                        unfocusedLabelColor = ElegantDarkTextSecondary,
                        focusedTextColor = ElegantDarkTextPrimary,
                        unfocusedTextColor = ElegantDarkTextPrimary
                    )
                )

                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Scheduled Time (e.g. 10:00 AM, All Day)") },
                    modifier = Modifier.fillMaxWidth().testTag("add_event_time_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElegantDarkPrimary,
                        unfocusedBorderColor = ElegantDarkBorder,
                        focusedLabelColor = ElegantDarkPrimary,
                        unfocusedLabelColor = ElegantDarkTextSecondary,
                        focusedTextColor = ElegantDarkTextPrimary,
                        unfocusedTextColor = ElegantDarkTextPrimary
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ElegantDarkTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val categories = listOf("Academic", "Exam", "Holiday")
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                modifier = Modifier.testTag("event_category_chip_$cat"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElegantDarkPrimaryContainer,
                                    selectedLabelColor = ElegantDarkOnPrimaryContainer,
                                    containerColor = Color.Transparent,
                                    labelColor = ElegantDarkTextSecondary
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = ElegantDarkPrimary)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.trim().isNotEmpty()) {
                                onAdd(
                                    title.trim(),
                                    description.trim(),
                                    selectedDate,
                                    category,
                                    timeLabel.trim()
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElegantDarkPrimaryContainer,
                            contentColor = ElegantDarkOnPrimaryContainer
                        ),
                        enabled = title.trim().isNotEmpty()
                    ) {
                        Text("Add Event")
                    }
                }
            }
        }
    }
}
