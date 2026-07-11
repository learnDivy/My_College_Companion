package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.StudentProfile
import com.example.data.TodoItem
import com.example.data.CalendarEvent
import com.example.ui.components.ChessCheckeredDivider
import com.example.ui.components.ChessSectionHeader
import com.example.ui.theme.PsitNavy
import com.example.ui.theme.PsitGold
import com.example.ui.theme.PsitTeal
import com.example.ui.theme.PsitBlueAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import com.example.ui.theme.ElegantDarkBg
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkPrimary
import com.example.ui.theme.ElegantDarkPrimaryContainer
import com.example.ui.theme.ElegantDarkOnPrimaryContainer
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.ui.theme.ElegantDarkTextSecondary
import com.example.ui.theme.ElegantDarkError

private data class TimetableSlot(
    val subjectCode: String,
    val subjectName: String,
    val timeStart: String,
    val timeEnd: String,
    val room: String,
    val teacher: String,
    val isLab: Boolean = false
)

private val timetableData = mapOf(
    0 to listOf( // Monday
        TimetableSlot("KCS-501", "Database Management Systems", "09:00 AM", "09:50 AM", "Room 302, Block A", "Dr. A. K. Verma"),
        TimetableSlot("KCS-502", "Compiler Design", "09:50 AM", "10:40 AM", "Room 302, Block A", "Prof. S. K. Sinha"),
        TimetableSlot("KCS-503", "Design & Analysis of Algorithms", "11:00 AM", "11:50 AM", "Room 302, Block A", "Mr. Rahul Dev"),
        TimetableSlot("KIT-501", "Web Technology", "11:50 AM", "12:40 PM", "Room 302, Block A", "Ms. Pooja Sharma"),
        TimetableSlot("KCS-551", "DBMS Laboratory", "01:30 PM", "03:10 PM", "DBMS Lab, Block B", "Dr. A. K. Verma", isLab = true),
        TimetableSlot("KNC-501", "Constitution of India", "03:10 PM", "04:00 PM", "Room 302, Block A", "Mr. S. P. Singh")
    ),
    1 to listOf( // Tuesday
        TimetableSlot("KCS-503", "Design & Analysis of Algorithms", "09:00 AM", "09:50 AM", "Room 302, Block A", "Mr. Rahul Dev"),
        TimetableSlot("KIT-501", "Web Technology", "09:50 AM", "10:40 AM", "Room 302, Block A", "Ms. Pooja Sharma"),
        TimetableSlot("KCS-501", "Database Management Systems", "11:00 AM", "11:50 AM", "Room 302, Block A", "Dr. A. K. Verma"),
        TimetableSlot("KCS-054", "Department Elective", "11:50 AM", "12:40 PM", "Room 302, Block A", "Dr. Divya Rani"),
        TimetableSlot("KCS-553", "DAA Laboratory", "01:30 PM", "03:10 PM", "Algorithm Lab, Block B", "Mr. Rahul Dev", isLab = true),
        TimetableSlot("CDP-501", "Career Development Program", "03:10 PM", "04:00 PM", "Seminar Hall 1", "Mrs. Rashmi Dixit")
    ),
    2 to listOf( // Wednesday
        TimetableSlot("KCS-502", "Compiler Design", "09:00 AM", "09:50 AM", "Room 302, Block A", "Prof. S. K. Sinha"),
        TimetableSlot("KCS-501", "Database Management Systems", "09:50 AM", "10:40 AM", "Room 302, Block A", "Dr. A. K. Verma"),
        TimetableSlot("KCS-503", "Design & Analysis of Algorithms", "11:00 AM", "11:50 AM", "Room 302, Block A", "Mr. Rahul Dev"),
        TimetableSlot("KIT-501", "Web Technology", "11:50 AM", "12:40 PM", "Room 302, Block A", "Ms. Pooja Sharma"),
        TimetableSlot("KCS-552", "Compiler Design Lab", "01:30 PM", "03:10 PM", "Compiler Lab, Block B", "Prof. S. K. Sinha", isLab = true),
        TimetableSlot("SEM-501", "Technical Seminar", "03:10 PM", "04:00 PM", "Seminar Hall 2", "Department Panel")
    ),
    3 to listOf( // Thursday
        TimetableSlot("KIT-501", "Web Technology", "09:00 AM", "09:50 AM", "Room 302, Block A", "Ms. Pooja Sharma"),
        TimetableSlot("KCS-502", "Compiler Design", "09:50 AM", "10:40 AM", "Room 302, Block A", "Prof. S. K. Sinha"),
        TimetableSlot("KCS-054", "Department Elective", "11:00 AM", "11:50 AM", "Room 302, Block A", "Dr. Divya Rani"),
        TimetableSlot("KCS-501", "Database Management Systems", "11:50 AM", "12:40 PM", "Room 302, Block A", "Dr. A. K. Verma"),
        TimetableSlot("PROJ-501", "Project Phase-I", "01:30 PM", "03:10 PM", "Project Lab, Block B", "Project Guides", isLab = true),
        TimetableSlot("APT-501", "Quantitative Aptitude Class", "03:10 PM", "04:00 PM", "Room 302, Block A", "Mr. Vikas Pal")
    ),
    4 to listOf( // Friday
        TimetableSlot("KCS-503", "Design & Analysis of Algorithms", "09:00 AM", "09:50 AM", "Room 302, Block A", "Mr. Rahul Dev"),
        TimetableSlot("KCS-054", "Department Elective", "09:50 AM", "10:40 AM", "Room 302, Block A", "Dr. Divya Rani"),
        TimetableSlot("KCS-502", "Compiler Design", "11:00 AM", "11:50 AM", "Room 302, Block A", "Prof. S. K. Sinha"),
        TimetableSlot("KNC-501", "Constitution of India", "11:50 AM", "12:40 PM", "Room 302, Block A", "Mr. S. P. Singh"),
        TimetableSlot("SS-501", "Soft Skills Training", "01:30 PM", "03:10 PM", "Auditorium-2", "Mrs. Rashmi Dixit", isLab = true),
        TimetableSlot("LIB-501", "Library & Self Study", "03:10 PM", "04:00 PM", "Central Library", "Librarian")
    ),
    5 to listOf( // Saturday
        TimetableSlot("GL-501", "Special Guest Lecture", "09:00 AM", "09:50 AM", "Main Auditorium", "Industry Experts"),
        TimetableSlot("MOCK-501", "Placement Preparation Test", "09:50 AM", "11:30 AM", "Lab 1 & Lab 2", "T&P Cell", isLab = true),
        TimetableSlot("DOUBT-501", "Doubt Clearing Session", "11:30 AM", "01:00 PM", "Room 302, Block A", "Core Faculty")
    )
)

private fun isSlotActive(timeStartStr: String, timeEndStr: String, selectedDayIndex: Int): Boolean {
    val now = Calendar.getInstance()
    val currentDayOfWeek = now.get(Calendar.DAY_OF_WEEK)
    val dayMapping = when (currentDayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> -1
    }
    if (dayMapping != selectedDayIndex) return false

    try {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        val startCal = Calendar.getInstance().apply {
            val date = sdf.parse(timeStartStr) ?: return false
            val parsedCal = Calendar.getInstance().apply { time = date }
            set(Calendar.HOUR_OF_DAY, parsedCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, parsedCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            val date = sdf.parse(timeEndStr) ?: return false
            val parsedCal = Calendar.getInstance().apply { time = date }
            set(Calendar.HOUR_OF_DAY, parsedCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, parsedCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
        }
        return now.after(startCal) && now.before(endCal)
    } catch (e: Exception) {
        return false
    }
}

@Composable
fun DashboardScreen(
    profile: StudentProfile?,
    todos: List<TodoItem>,
    events: List<CalendarEvent>,
    onSaveProfile: (String, String, String, String, Float) -> Unit,
    onNavigateToPortal: () -> Unit,
    onNavigateToTodos: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val pendingTodosCount = todos.count { !it.isCompleted }
    val upcomingEventsCount = events.size

    val currentDayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    val defaultDayIndex = when (currentDayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 0 // Default to Monday on Sunday
    }
    var selectedDayIndex by remember { mutableStateOf(defaultDayIndex) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantDarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Elegant Dark Header Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "STUDENT PORTAL  ♚",
                        color = ElegantDarkTextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        text = if (profile != null && profile.name.isNotEmpty()) profile.name else "Rahul Sharma",
                        color = ElegantDarkTextPrimary,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = if (profile != null) {
                            "${profile.course} • Sec ${profile.section} • ${profile.rollNo}"
                        } else {
                            "B.Tech CSE • Sec A • 2100820100045"
                        },
                        color = ElegantDarkPrimary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // Interactive Avatar Bubble
                val displayName = if (profile != null && profile.name.isNotEmpty()) profile.name else "Rahul Sharma"
                val initials = displayName.split(" ")
                    .filter { it.isNotEmpty() }
                    .take(2)
                    .map { it.first().uppercase() }
                    .joinToString("")

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElegantDarkBorder)
                        .border(2.dp, ElegantDarkPrimary, CircleShape)
                        .clickable { showEditDialog = true }
                        .testTag("edit_profile_button")
                ) {
                    Text(
                        text = initials.ifEmpty { "RS" },
                        color = ElegantDarkPrimary,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            ChessCheckeredDivider(modifier = Modifier.padding(vertical = 4.dp))

            // Real Attendance Progress Circular Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ElegantDarkBorder),
                colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "♜ Attendance Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElegantDarkTextPrimary
                    )

                    val targetAttendance = profile?.attendance ?: 74.2f
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetAttendance / 100f,
                        animationSpec = tween(durationMillis = 1000),
                        label = "attendanceProgress"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Custom Canvas Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(120.dp)
                        ) {
                            val ringColor = if (targetAttendance >= 75f) ElegantDarkPrimary else ElegantDarkError
                            androidx.compose.foundation.Canvas(modifier = Modifier.size(100.dp)) {
                                drawArc(
                                    color = ringColor.copy(alpha = 0.15f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = animatedProgress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f%%", targetAttendance),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ringColor
                                )
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElegantDarkTextSecondary
                                )
                            }
                        }

                        // Right Info Column
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            val requirementMet = targetAttendance >= 75f
                            StatusBadge(
                                text = if (requirementMet) "Eligible (>=75%)" else "Critical (<75%)",
                                color = if (requirementMet) ElegantDarkPrimary else ElegantDarkError,
                                icon = if (requirementMet) Icons.Default.CheckCircle else Icons.Default.Warning
                            )

                            Text(
                                text = "Required threshold: 75%",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElegantDarkTextSecondary
                            )

                            if (profile != null && profile.course.isNotEmpty()) {
                                Text(
                                    text = "Branch: ${profile.course}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = ElegantDarkTextPrimary
                                )
                            }
                            if (profile != null && profile.section.isNotEmpty()) {
                                Text(
                                    text = "Section: ${profile.section}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = ElegantDarkTextPrimary
                                )
                            }
                        }
                    }

                    if (profile == null || profile.lastSynced == 0L) {
                        Button(
                            onClick = onNavigateToPortal,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElegantDarkPrimaryContainer,
                                contentColor = ElegantDarkOnPrimaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sync Automatically from ERP Portal")
                        }
                    } else {
                        val syncTime = SimpleDateFormat("dd MMM hh:mm a", Locale.getDefault()).format(Date(profile.lastSynced))
                        Text(
                            text = "Last Synced: $syncTime",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkTextSecondary,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }

            // Quick Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Task Summary Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTodos() },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ElegantDarkBorder),
                    colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = ElegantDarkPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "$pendingTodosCount Pending",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElegantDarkTextPrimary
                        )
                        Text(
                            text = "Todo List Tasks",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElegantDarkTextSecondary
                        )
                    }
                }

                // Calendar Summary Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToCalendar() },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ElegantDarkBorder),
                    colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = ElegantDarkPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "$upcomingEventsCount Academic",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElegantDarkTextPrimary
                        )
                        Text(
                            text = "Scheduled Events",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElegantDarkTextSecondary
                        )
                    }
                }
            }

            ChessCheckeredDivider(modifier = Modifier.padding(vertical = 4.dp))

            // --- Clean Dark Class Timetable Component ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ElegantDarkBorder),
                colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = ElegantDarkPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "♞ Class Timetable",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ElegantDarkTextPrimary
                            )
                        }

                        // Small badge for today's status
                        val calendarNow = Calendar.getInstance()
                        val currentDayOfWeekNum = calendarNow.get(Calendar.DAY_OF_WEEK)
                        val daysMapIndex = when (currentDayOfWeekNum) {
                            Calendar.MONDAY -> 0
                            Calendar.TUESDAY -> 1
                            Calendar.WEDNESDAY -> 2
                            Calendar.THURSDAY -> 3
                            Calendar.FRIDAY -> 4
                            Calendar.SATURDAY -> 5
                            else -> -1
                        }

                        if (selectedDayIndex == daysMapIndex) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElegantDarkPrimary.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "TODAY",
                                    color = ElegantDarkPrimary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    // Day of Week Selector Row
                    val daysOfWeek = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT")
                    val calendarNow = Calendar.getInstance()
                    val currentDayOfWeekNum = calendarNow.get(Calendar.DAY_OF_WEEK)
                    val daysMapIndex = when (currentDayOfWeekNum) {
                        Calendar.MONDAY -> 0
                        Calendar.TUESDAY -> 1
                        Calendar.WEDNESDAY -> 2
                        Calendar.THURSDAY -> 3
                        Calendar.FRIDAY -> 4
                        Calendar.SATURDAY -> 5
                        else -> -1
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        daysOfWeek.forEachIndexed { index, day ->
                            val isSelected = selectedDayIndex == index
                            val isToday = index == daysMapIndex
                            
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) ElegantDarkPrimaryContainer
                                        else if (isToday) ElegantDarkPrimary.copy(alpha = 0.08f)
                                        else Color.Transparent
                                    )
                                    .border(
                                        BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) ElegantDarkPrimary
                                                   else if (isToday) ElegantDarkPrimary.copy(alpha = 0.4f)
                                                   else ElegantDarkBorder
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedDayIndex = index }
                            ) {
                                Text(
                                    text = day,
                                    color = if (isSelected) ElegantDarkOnPrimaryContainer
                                           else if (isToday) ElegantDarkPrimary
                                           else ElegantDarkTextSecondary,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }

                    // Divider
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(ElegantDarkBorder)
                    )

                    // Slots list
                    val slots = timetableData[selectedDayIndex] ?: emptyList()
                    if (slots.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = ElegantDarkTextSecondary.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "No classes scheduled",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElegantDarkTextSecondary
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            slots.forEach { slot ->
                                val isActive = isSlotActive(slot.timeStart, slot.timeEnd, selectedDayIndex)
                                
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            BorderStroke(
                                                width = if (isActive) 1.5.dp else 1.dp,
                                                color = if (isActive) ElegantDarkPrimary else ElegantDarkBorder.copy(alpha = 0.5f)
                                            ),
                                            shape = RoundedCornerShape(16.dp)
                                        ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isActive) ElegantDarkPrimary.copy(alpha = 0.05f) else ElegantDarkBg.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Left Indicator Strip
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .align(Alignment.CenterVertically)
                                                .height(48.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isActive) ElegantDarkPrimary
                                                    else if (slot.isLab) Color(0xFF81C784)
                                                    else if (slot.subjectCode.startsWith("CDP") || slot.subjectCode.startsWith("SS")) Color(0xFFFFB74D)
                                                    else ElegantDarkBorder
                                                )
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            // Top info line: Subject Name & Code
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = slot.subjectName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ElegantDarkTextPrimary,
                                                    maxLines = 1,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                
                                                if (isActive) {
                                                    // Ongoing marker
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(start = 8.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(ElegantDarkPrimary)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "ONGOING",
                                                            color = ElegantDarkOnPrimaryContainer,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Black
                                                            )
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        text = slot.subjectCode,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ElegantDarkTextSecondary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            // Bottom details grid: Time, Room, Faculty
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Time
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AccessTime,
                                                        contentDescription = null,
                                                        tint = ElegantDarkTextSecondary,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = "${slot.timeStart} - ${slot.timeEnd}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ElegantDarkTextSecondary
                                                    )
                                                }

                                                // Room
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Place,
                                                        contentDescription = null,
                                                        tint = ElegantDarkTextSecondary,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = slot.room,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ElegantDarkTextSecondary
                                                    )
                                                }
                                            }

                                            // Faculty line
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = ElegantDarkTextSecondary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = slot.teacher,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ElegantDarkTextSecondary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // PSIT Academic Directives Widget
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ElegantDarkBorder),
                colors = CardDefaults.cardColors(
                    containerColor = ElegantDarkSurface
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ElegantDarkPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = "♟ PSIT Attendance Mandate",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ElegantDarkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "A minimum of 75% attendance in each subject is strictly required to qualify for AKTU end-semester and sessional examinations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElegantDarkTextPrimary.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }

    // Edit/Input Profile Dialog
    if (showEditDialog) {
        var inputName by remember { mutableStateOf(profile?.name ?: "") }
        var inputRollNo by remember { mutableStateOf(profile?.rollNo ?: "") }
        var inputCourse by remember { mutableStateOf(profile?.course ?: "B.Tech CSE") }
        var inputSection by remember { mutableStateOf(profile?.section ?: "CS-1") }
        var inputAttendance by remember { mutableStateOf(profile?.attendance?.toString() ?: "75.0") }

        Dialog(onDismissRequest = { showEditDialog = false }) {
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
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Edit Student Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ElegantDarkTextPrimary
                    )

                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Student Name") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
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
                        value = inputRollNo,
                        onValueChange = { inputRollNo = it },
                        label = { Text("Roll Number") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_roll_input"),
                        leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null) },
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
                        value = inputCourse,
                        onValueChange = { inputCourse = it },
                        label = { Text("Course & Branch") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_course_input"),
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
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
                        value = inputSection,
                        onValueChange = { inputSection = it },
                        label = { Text("Section") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_section_input"),
                        leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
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
                        value = inputAttendance,
                        onValueChange = { inputAttendance = it },
                        label = { Text("Attendance (%)") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_attendance_input"),
                        leadingIcon = { Icon(Icons.Default.Percent, contentDescription = null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElegantDarkPrimary,
                            unfocusedBorderColor = ElegantDarkBorder,
                            focusedLabelColor = ElegantDarkPrimary,
                            unfocusedLabelColor = ElegantDarkTextSecondary,
                            focusedTextColor = ElegantDarkTextPrimary,
                            unfocusedTextColor = ElegantDarkTextPrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showEditDialog = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = ElegantDarkPrimary)
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val attValue = inputAttendance.toFloatOrNull() ?: 0.0f
                                onSaveProfile(
                                    inputName,
                                    inputRollNo,
                                    inputCourse,
                                    inputSection,
                                    attValue
                                )
                                showEditDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElegantDarkPrimaryContainer,
                                contentColor = ElegantDarkOnPrimaryContainer
                            )
                        ) {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.12f),
        contentColor = color,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
