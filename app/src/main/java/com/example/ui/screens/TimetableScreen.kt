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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Subject
import com.example.data.TimetableSession
import com.example.ui.FocusViewModel
import com.example.ui.theme.ColorAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    var selectedDay by remember { mutableStateOf(1) } // 1 = Mon, ..., 7 = Sun
    val daysList = remember {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    val timetableSessions by viewModel.timetable.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    val currentDaySessions = timetableSessions
        .filter { it.dayOfWeek == selectedDay }
        .sortedBy { it.startTimeMinutes }

    var showAddDialog by remember { mutableStateOf(false) }
    var showCopyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Weekly Timetable",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Plan 5:00 AM – 11:00 PM study slots",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { showCopyDialog = true },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Schedule",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Session")
                }
            }
        }

        // --- WEEKDAYS SELECTOR ROW (Mon -> Sun) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            daysList.forEachIndexed { index, day ->
                val dayNum = index + 1
                val isSelected = selectedDay == dayNum
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                        .clickable { selectedDay = dayNum }
                        .padding(vertical = 10.dp)
                        .testTag("day_chip_$dayNum"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // --- TIMETABLE SESSION LISTING ---
        if (currentDaySessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = "Calendar Empty",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No study sessions planned for ${daysList[selectedDay - 1]}!",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Plan a Study Session")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(currentDaySessions) { session ->
                    val startHour = session.startTimeMinutes / 60
                    val startMin = session.startTimeMinutes % 60
                    val endHour = session.endTimeMinutes / 60
                    val endMin = session.endTimeMinutes % 60
                    val timeText = String.format("%02d:%02d - %02d:%02d", startHour, startMin, endHour, endMin)

                    val associatedSubject = subjects.firstOrNull { it.id == session.subjectId }
                    val colorHex = session.colorHex.ifEmpty { associatedSubject?.colorHex ?: "#2563EB" }
                    val borderAccent = try {
                        Color(android.graphics.Color.parseColor(colorHex))
                    } catch (e: Exception) {
                        MaterialTheme.colorScheme.primary
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Accent bar based on custom subject color
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(borderAccent)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = associatedSubject?.name ?: "General Activity",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = borderAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Hours",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = timeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { viewModel.removeTimetableSession(session) },
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Session",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: ADD TIMETABLE SESSION ---
    if (showAddDialog) {
        var eventTitle by remember { mutableStateOf("") }
        var selectedSubjectIndex by remember { mutableStateOf(0) }
        var startHourInput by remember { mutableStateOf("08") }
        var startMinInput by remember { mutableStateOf("00") }
        var durationInput by remember { mutableStateOf("120") } // Default 2 hours

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Plan Study Session") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        OutlinedTextField(
                            value = eventTitle,
                            onValueChange = { eventTitle = it },
                            label = { Text("Activity/Topic Name") },
                            placeholder = { Text("e.g., Electrostatics theory revision") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("session_title_field")
                        )
                    }

                    item {
                        Text(
                            text = "Link to Subject",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (subjects.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                subjects.forEachIndexed { idx, sub ->
                                    val isSelected = selectedSubjectIndex == idx
                                    AssistChip(
                                        onClick = { selectedSubjectIndex = idx },
                                        label = { Text(sub.name) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                        )
                                    )
                                }
                            }
                        } else {
                            Text(
                                "No custom subjects logged. Create one in Subject Manager or use General.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = startHourInput,
                                onValueChange = { startHourInput = it.take(2) },
                                label = { Text("Start Hour (24h)") },
                                placeholder = { Text("08") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = startMinInput,
                                onValueChange = { startMinInput = it.take(2) },
                                label = { Text("Minutes") },
                                placeholder = { Text("00") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = durationInput,
                            onValueChange = { durationInput = it },
                            label = { Text("Duration (Minutes)") },
                            placeholder = { Text("120") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hr = startHourInput.toIntOrNull() ?: 8
                        val mn = startMinInput.toIntOrNull() ?: 0
                        val dur = durationInput.toIntOrNull() ?: 60
                        val subId = if (subjects.isNotEmpty()) subjects[selectedSubjectIndex].id else null
                        val colHex = if (subjects.isNotEmpty()) subjects[selectedSubjectIndex].colorHex else "#2563EB"
                        val finalTitle = eventTitle.ifEmpty { "Study Session" }

                        viewModel.addTimetableSession(
                            day = selectedDay,
                            subjectId = subId,
                            title = finalTitle,
                            startHour = hr,
                            startMin = mn,
                            durationMin = dur,
                            colorHex = colHex
                        )
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("dialog_save_session")
                ) {
                    Text("Add Slot")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DIALOG: COPY TIMETABLE ---
    if (showCopyDialog) {
        var targetDay by remember { mutableStateOf(2) } // default Mon -> Tue (2)

        AlertDialog(
            onDismissRequest = { showCopyDialog = false },
            title = { Text("Copy Day Schedule") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Copy all scheduled sessions from ${daysList[selectedDay - 1]} to another day:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        daysList.forEachIndexed { index, day ->
                            val dayNum = index + 1
                            if (dayNum != selectedDay) {
                                val isSelected = targetDay == dayNum
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { targetDay = dayNum }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.copyTimetableToDay(selectedDay, targetDay)
                        showCopyDialog = false
                    }
                ) {
                    Text("Copy Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCopyDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
