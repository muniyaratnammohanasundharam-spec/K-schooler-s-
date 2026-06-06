package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Subject
import com.example.data.Task
import com.example.ui.FocusViewModel
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorSuccess
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasksScreen(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf("tasks") } // "tasks", "subjects"

    val tasks by viewModel.tasks.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- SCREEN TITLE ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (activeSubTab == "tasks") "Student Task Board" else "Academic Subjects",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (activeSubTab == "tasks") "Organized by priorities & due dates" else "Manage targets for A/L & custom subjects",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Button(
                onClick = {
                    if (activeSubTab == "tasks") showAddTaskDialog = true
                    else showAddSubjectDialog = true
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = if (activeSubTab == "tasks") "Task" else "Subject")
            }
        }

        // --- SUB SECTION SELECTOR TABS ---
        TabRow(
            selectedTabIndex = if (activeSubTab == "tasks") 0 else 1,
            containerColor = Color.Transparent,
            divider = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = activeSubTab == "tasks",
                onClick = { activeSubTab = "tasks" },
                text = { Text("Daily To-Dos", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.TaskAlt, contentDescription = "Tasks") }
            )
            Tab(
                selected = activeSubTab == "subjects",
                onClick = { activeSubTab = "subjects" },
                text = { Text("Subject Manager", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Book, contentDescription = "Subjects") }
            )
        }

        if (activeSubTab == "tasks") {
            // --- TASKS TAB CONTENT WITH SEARCH AND PRIORITY FILTERS ---
            var searchQuery by remember { mutableStateOf("") }
            var selectedPriorityFilter by remember { mutableStateOf("ALL") } // "ALL", "HIGH", "MEDIUM", "LOW"

            val filteredTasks = tasks.filter {
                val matchesSearch = it.title.contains(searchQuery, ignoreCase = true)
                val matchesPriority = selectedPriorityFilter == "ALL" || it.priority == selectedPriorityFilter
                matchesSearch && matchesPriority
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search tasks...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Priority filter chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("ALL", "HIGH", "MEDIUM", "LOW").forEach { priority ->
                    val isSelected = selectedPriorityFilter == priority
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedPriorityFilter = priority },
                        label = { Text(priority) }
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tasks found matching filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks) { task ->
                        val isHigh = task.priority == "HIGH"
                        val isMedium = task.priority == "MEDIUM"
                        val priorityColor = when (task.priority) {
                            "HIGH" -> MaterialTheme.colorScheme.error
                            "MEDIUM" -> ColorAccent
                            else -> MaterialTheme.colorScheme.primary
                        }

                        val linkSub = subjects.firstOrNull { it.id == task.subjectId }
                        val formattedDate = remember(task.dueDate) {
                            val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                            sdf.format(Date(task.dueDate))
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.5.dp,
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskComplete(task) },
                                    modifier = Modifier.testTag("task_complete_${task.id}")
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (linkSub != null) {
                                            Text(
                                                text = linkSub.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(android.graphics.Color.parseColor(linkSub.colorHex)),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text("•", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }

                                        Text(
                                            text = "Due: $formattedDate",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Priority pill
                                    Box(
                                        modifier = Modifier
                                            .background(priorityColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = task.priority,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = priorityColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteTask(task) },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Task",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // --- SUBJECTS TAB CONTENT ---
            if (subjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No subjects logged yet! Create one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(subjects) { subject ->
                        val subColor = try {
                            Color(android.graphics.Color.parseColor(subject.colorHex))
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.5.dp,
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(subColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (subject.iconName) {
                                            "Science" -> Icons.Default.Science
                                            "Engineering" -> Icons.Default.Construction
                                            "Computer" -> Icons.Default.LaptopMac
                                            "Translate" -> Icons.Default.Translate
                                            else -> Icons.Default.MenuBook
                                        },
                                        contentDescription = "Subject Icon",
                                        tint = subColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = subject.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Target Study Hours: ${subject.targetStudyHours.toInt()}h",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteSubject(subject) },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Subject",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: ADD NEW TASK ---
    if (showAddTaskDialog) {
        var taskTitle by remember { mutableStateOf("") }
        var selectedSubIndex by remember { mutableStateOf(-1) } // Default unmatched
        var selectedPriority by remember { mutableStateOf("MEDIUM") } // "HIGH", "MEDIUM", "LOW"
        var daysOffset by remember { mutableStateOf("0") } // Days from now

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Create Study Task") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text("Task Title") },
                        placeholder = { Text("Read Chapter 3 textbook") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_title_input")
                    )

                    Text(
                        text = "Related Subject:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        subjects.forEachIndexed { i, sub ->
                            val isSelected = selectedSubIndex == i
                            AssistChip(
                                onClick = { selectedSubIndex = i },
                                label = { Text(sub.name) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                            )
                        }
                    }

                    Text(
                        text = "Task Priority:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("HIGH", "MEDIUM", "LOW").forEach { pri ->
                            val isSelected = selectedPriority == pri
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedPriority = pri },
                                label = { Text(pri) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = daysOffset,
                        onValueChange = { daysOffset = it },
                        label = { Text("Due (Days from now)") },
                        placeholder = { Text("e.g. 0 for today, 1 for tomorrow") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val offset = daysOffset.toIntOrNull() ?: 0
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.DAY_OF_YEAR, offset)
                        val due = calendar.timeInMillis

                        val subId = if (selectedSubIndex in subjects.indices) subjects[selectedSubIndex].id else null
                        val titleValue = taskTitle.ifEmpty { "New Task" }

                        viewModel.addTask(
                            title = titleValue,
                            subjectId = subId,
                            priority = selectedPriority,
                            dueDate = due
                        )
                        showAddTaskDialog = false
                    },
                    modifier = Modifier.testTag("dialog_save_task")
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DIALOG: ADD NEW SUBJECT ---
    if (showAddSubjectDialog) {
        var subName by remember { mutableStateOf("") }
        var targetHrsInput by remember { mutableStateOf("10") }
        var selectedColor by remember { mutableStateOf("#2563EB") }
        var selectedIconName by remember { mutableStateOf("Science") }

        val hexColors = listOf("#2563EB", "#22C55E", "#F59E0B", "#8B5CF6", "#EF4444", "#06B6D4")
        val iconsList = listOf("Science", "Engineering", "Computer", "Translate", "General")

        AlertDialog(
            onDismissRequest = { showAddSubjectDialog = false },
            title = { Text("Add Subject Profile") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = subName,
                        onValueChange = { subName = it },
                        label = { Text("Subject Name") },
                        placeholder = { Text("Physics / Combined Math") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = targetHrsInput,
                        onValueChange = { targetHrsInput = it },
                        label = { Text("Target Weekly Study Hours") },
                        placeholder = { Text("15") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Color picker
                    Text(
                        text = "Pick Subject Color Accent:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        hexColors.forEach { col ->
                            val isSelected = selectedColor == col
                            val actualColor = Color(android.graphics.Color.parseColor(col))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(actualColor)
                                    .border(
                                        if (isSelected) 3.dp else 0.dp,
                                        MaterialTheme.colorScheme.onBackground,
                                        CircleShape
                                    )
                                    .clickable { selectedColor = col }
                            )
                        }
                    }

                    // Icon selector
                    Text(
                        text = "Icon Style:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        iconsList.forEach { icName ->
                            val isSelected = selectedIconName == icName
                            AssistChip(
                                onClick = { selectedIconName = icName },
                                label = { Text(icName) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hrs = targetHrsInput.toFloatOrNull() ?: 10f
                        val finalSubName = subName.ifEmpty { "New Subject" }

                        viewModel.addSubject(
                            name = finalSubName,
                            colorHex = selectedColor,
                            iconName = selectedIconName,
                            targetHours = hrs
                        )
                        showAddSubjectDialog = false
                    },
                    modifier = Modifier.testTag("dialog_save_subject")
                ) {
                    Text("Create Profile")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubjectDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
