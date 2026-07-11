package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.TodoItem
import com.example.ui.components.ChessCheckeredDivider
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    todos: List<TodoItem>,
    onToggleTodo: (TodoItem) -> Unit,
    onDeleteTodo: (TodoItem) -> Unit,
    onAddTodo: (String, String, String, String, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("Pending") } // Pending, Completed, All

    val filteredTodos = when (selectedFilter) {
        "Pending" -> todos.filter { !it.isCompleted }
        "Completed" -> todos.filter { it.isCompleted }
        else -> todos
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElegantDarkPrimaryContainer,
                contentColor = ElegantDarkOnPrimaryContainer,
                shape = CircleShape,
                modifier = Modifier.testTag("add_todo_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Todo Item")
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ElegantDarkBg)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Page Title in Chess Theme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Student Task Board  ♛",
                    color = ElegantDarkTextPrimary,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                )
            }

            ChessCheckeredDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // Filters Tab Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(ElegantDarkSurface, RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, ElegantDarkBorder), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filters = listOf("Pending", "Completed", "All")
                filters.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    val buttonColor = if (isSelected) ElegantDarkPrimaryContainer else Color.Transparent
                    val textColor = if (isSelected) ElegantDarkOnPrimaryContainer else ElegantDarkTextSecondary.copy(alpha = 0.6f)
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(buttonColor)
                            .clickable { selectedFilter = filter }
                            .padding(vertical = 10.dp)
                            .testTag("todo_filter_${filter.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = textColor
                        )
                    }
                }
            }

            if (filteredTodos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.0f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedFilter == "Completed") Icons.Default.FactCheck else Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = ElegantDarkTextSecondary.copy(alpha = 0.3f),
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = if (selectedFilter == "Completed") "No completed tasks yet!" else "All caught up! No pending tasks.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = ElegantDarkTextSecondary.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredTodos, key = { it.id }) { item ->
                        TodoCard(
                            item = item,
                            onToggle = { onToggleTodo(item) },
                            onDelete = { onDeleteTodo(item) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTodoDialog(
            onDismiss = { showAddDialog = false },
            onAdd = onAddTodo
        )
    }
}

@Composable
fun TodoCard(
    item: TodoItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateString = if (item.dueDate > 0) {
        SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(item.dueDate))
    } else {
        "No Deadline"
    }

    val priorityColor = when (item.priority) {
        "HIGH" -> Color(0xFFE53935)
        "MEDIUM" -> Color(0xFFFB8C00)
        else -> Color(0xFF43A047)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("todo_item_${item.id}"),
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
            // Checkbox Container
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(24.dp)
                    .testTag("todo_check_${item.id}")
            ) {
                Icon(
                    imageVector = if (item.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle Complete",
                    tint = if (item.isCompleted) ElegantDarkPrimary else ElegantDarkTextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Core Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (item.isCompleted) ElegantDarkTextSecondary.copy(alpha = 0.4f) else ElegantDarkTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    // Priority Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(priorityColor.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.priority,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = priorityColor
                        )
                    }
                }

                if (item.description.isNotEmpty()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElegantDarkTextSecondary.copy(alpha = if (item.isCompleted) 0.4f else 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Date and Category line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    // Due Date
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = ElegantDarkTextSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkTextSecondary.copy(alpha = 0.6f)
                        )
                    }

                    // Category
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Label,
                            contentDescription = null,
                            tint = ElegantDarkTextSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkTextSecondary.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // Delete Action Button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(32.dp)
                    .testTag("todo_delete_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = ElegantDarkError.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AddTodoDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("MEDIUM") }
    var selectedCategory by remember { mutableStateOf("Assignment") }
    var selectedDaysOffset by remember { mutableStateOf(1) } // Default 1 day from now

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
                    text = "Add Academic Task",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ElegantDarkTextPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title *") },
                    modifier = Modifier.fillMaxWidth().testTag("add_todo_title_input"),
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
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth().testTag("add_todo_desc_input"),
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

                // Category selection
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
                        val categories = listOf("Assignment", "Exam", "Lab", "General")
                        categories.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                modifier = Modifier.testTag("category_chip_$cat"),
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

                // Priority selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Priority",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ElegantDarkTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val priorities = listOf("HIGH", "MEDIUM", "LOW")
                        priorities.forEach { prio ->
                            val isSelected = selectedPriority == prio
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedPriority = prio },
                                label = { Text(prio) },
                                modifier = Modifier.testTag("priority_chip_$prio"),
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

                // Date offset selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Deadline",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ElegantDarkTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val offsets = listOf(0 to "Today", 1 to "Tomorrow", 3 to "3 Days", 7 to "1 Week")
                        offsets.forEach { (days, label) ->
                            val isSelected = selectedDaysOffset == days
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedDaysOffset = days },
                                label = { Text(label) },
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
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.DAY_OF_YEAR, selectedDaysOffset)
                                onAdd(
                                    title.trim(),
                                    description.trim(),
                                    selectedPriority,
                                    selectedCategory,
                                    cal.timeInMillis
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
                        Text("Save Task")
                    }
                }
            }
        }
    }
}
