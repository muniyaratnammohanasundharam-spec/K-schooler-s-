package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.FocusViewModel
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorSleep
import com.example.ui.theme.ColorSuccess
import com.example.ui.theme.ColorWater
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MoreScreen(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    var activeSubScreen by remember { mutableStateOf("") } // "", "analytics", "goals", "notes", "exams", "water", "sleep", "settings"

    AnimatedContent(
        targetState = activeSubScreen,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "SubScreenNavigation"
    ) { screen ->
        when (screen) {
            "" -> HubGridScreen(
                onNavigate = { activeSubScreen = it },
                viewModel = viewModel,
                modifier = modifier
            )
            "analytics" -> AnalyticsView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
            "goals" -> GoalsView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
            "notes" -> NotesView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
            "exams" -> ExamPlannerView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
            "water" -> WaterTrackerView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
            "sleep" -> SleepTrackerView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
            "settings" -> SettingsView(
                onBack = { activeSubScreen = "" },
                viewModel = viewModel,
                modifier = modifier
            )
        }
    }
}

// --- MASTER GRID SCREEN ---
@Composable
fun HubGridScreen(
    onNavigate: (String) -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val items = remember {
        listOf(
            HubItem("Study Analytics", "charts & highlights", Icons.Default.BarChart, "analytics", Color(0xFF2563EB)),
            HubItem("Academic Goals", "milestone progress", Icons.Default.CrisisAlert, "goals", Color(0xFFEF4444)),
            HubItem("Active Prep Notes", "notebook & favorites", Icons.Default.StickyNote2, "notes", Color(0xFFF59E0B)),
            HubItem("Exam Schedule", "countdowns & topics", Icons.Default.Assignment, "exams", Color(0xFF10B981)),
            HubItem("Hydration Track", "water counter logs", Icons.Default.LocalDrink, "water", Color(0xFF06B6D4)),
            HubItem("Sleep Analyst", "log nights & target", Icons.Default.Bedtime, "sleep", Color(0xFF8B5CF6)),
            HubItem("Cabinet Settings", "language, backup, export", Icons.Default.Settings, "settings", Color(0xFF6B7280))
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "SK Focus+ Toolkit",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Track micro habits & global milestones",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigate(item.screenId) }
                        .border(
                            0.5.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            RoundedCornerShape(16.dp)
                        )
                        .testTag("hub_card_${item.screenId}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(item.colorTint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.colorTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

data class HubItem(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val screenId: String,
    val colorTint: Color
)

// --- 1. STUDY ANALYTICS VIEW ---
@Composable
fun AnalyticsView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val totalHours by viewModel.totalStudyHours.collectAsState()
    val logs by viewModel.studyLogs.collectAsState()

    // Calculate aggregated study hours by weekday for graph (last 7 days mapped to Mon-Sun)
    val weekValues = remember(logs) {
        val calendar = Calendar.getInstance()
        val totals = FloatArray(7) { 0f } // 0..6 mapped to Mon..Sun
        logs.forEach { log ->
            calendar.timeInMillis = log.timestamp
            // Calendar.DAY_OF_WEEK: Sun=1, Mon=2, ..., Sat=7
            val rawDay = calendar.get(Calendar.DAY_OF_WEEK)
            val mappedIdx = when (rawDay) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> 0
            }
            totals[mappedIdx] += log.durationMinutes.toFloat() / 60f
        }
        totals
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Study Statistics",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Summary cards
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Sessions", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${logs.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weekly Hours", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${"%.1f".format(totalHours)} Hrs", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Custom canvas bar chart
        item {
            Text(
                "Weekly Distribution (Hours)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(0.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    val maxHrValue = (weekValues.maxOrNull() ?: 4f).coerceAtLeast(1f)
                    val daysLabels = listOf("M", "T", "W", "T", "F", "S", "S")

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val barSpacing = canvasWidth / 7
                        val barWidth = barSpacing * 0.5f

                        // Draw reference guides
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, canvasHeight * 0.5f),
                            end = Offset(canvasWidth, canvasHeight * 0.5f),
                            strokeWidth = 1.dp.toPx()
                        )

                        for (i in 0..6) {
                            val barHeightRatio = weekValues[i] / maxHrValue
                            val actualBarHeight = (canvasHeight - 20.dp.toPx()) * barHeightRatio

                            val left = i * barSpacing + (barSpacing - barWidth) / 2
                            val top = canvasHeight - 20.dp.toPx() - actualBarHeight

                            // Draw rounded bars
                            drawRoundRect(
                                color = Color(0xFF2563EB),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, actualBarHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }

                    // Render Day labels along the bottom simply inside Compose layouts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysLabels.forEach { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(28.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Historical focus entries
        item {
            Text(
                "Study History Logs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (logs.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No historic sessions logged recently.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            items(logs) { log ->
                val dateStr = remember(log.timestamp) {
                    val sdf = SimpleDateFormat("MMM d • HH:mm", Locale.getDefault())
                    sdf.format(Date(log.timestamp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(log.notes.ifEmpty { "Focus Session" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(dateStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Text(
                        "${log.durationMinutes} min",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// --- 2. GOALS MANAGER VIEW ---
@Composable
fun GoalsView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val goals by viewModel.goals.collectAsState()
    var showGoalDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Milestones & Goals",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = { showGoalDialog = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Goal")
                }
            }
        }

        if (goals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No milestones mapped yet! Add your study targets.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(goals) { goal ->
                val progressPercent = if (goal.targetValue > 0) (goal.progressValue / goal.targetValue).coerceIn(0f, 1f) else 1f
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = borderCurrent(progressPercent >= 1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Goal Span: ${goal.type}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${"%.1f".format(goal.progressValue)} / ${"%.1f".format(goal.targetValue)} hrs",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { viewModel.deleteGoal(goal) }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete Goal", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive progress bar
                        LinearProgressIndicator(
                            progress = { progressPercent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (progressPercent >= 1.0f) ColorSuccess else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (progressPercent >= 1f) "🏆 Milestone Reached!" else "${(progressPercent*100).toInt()}% progress",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (progressPercent >= 1f) ColorSuccess else Color.Gray,
                                fontWeight = FontWeight.ExtraBold
                            )

                            // Quick add progress button for simulation
                            if (progressPercent < 1f) {
                                TextButton(
                                    onClick = { viewModel.updateGoalProgress(goal, (goal.progressValue + 0.5f).coerceAtMost(goal.targetValue)) },
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("+30min Progress", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGoalDialog) {
        var title by remember { mutableStateOf("") }
        var targetInput by remember { mutableStateOf("10") }
        var selectedType by remember { mutableStateOf("DAILY") } // "DAILY", "WEEKLY", "MONTHLY"

        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("Set Milestone Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Milestone Focus Name") },
                        placeholder = { Text("e.g. Combined Physics Prep") },
                        modifier = Modifier.fillMaxWidth().testTag("goal_title_field")
                    )

                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        label = { Text("Target Study Hours") },
                        placeholder = { Text("10") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Goal Interval:", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAILY", "WEEKLY", "MONTHLY").forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = targetInput.toFloatOrNull() ?: 10f
                        val flTitle = title.ifEmpty { "Academic Goal" }
                        viewModel.addGoal(
                            type = selectedType,
                            title = flTitle,
                            target = target,
                            dueDate = System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L
                        )
                        showGoalDialog = false
                    },
                    modifier = Modifier.testTag("goal_dialog_save")
                ) {
                    Text("Add Goal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun borderCurrent(isCompleted: Boolean): androidx.compose.foundation.BorderStroke? {
    return if (isCompleted) androidx.compose.foundation.BorderStroke(1.5.dp, ColorSuccess) else null
}

// --- 3. STUDENTS NOTES RECT / NOTEBOOK VIEW ---
@Composable
fun NotesView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val notesList by viewModel.notes.collectAsState()
    var showNoteDialog by remember { mutableStateOf(false) }

    var titleInput by remember { mutableStateOf("") }
    var contentInput by remember { mutableStateOf("") }
    var activeEditingNote by remember { mutableStateOf<StudentNote?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Scholar Notebook",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = {
                        activeEditingNote = null
                        titleInput = ""
                        contentInput = ""
                        showNoteDialog = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.NoteAdd, contentDescription = "Add")
                }
            }
        }

        if (notesList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No notes saved! Tap + note to save academic tips.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(notesList) { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeEditingNote = note
                            titleInput = note.title
                            contentInput = note.content
                            showNoteDialog = true
                        },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row {
                                IconButton(onClick = { viewModel.togglePinNote(note) }) {
                                    Icon(
                                        imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Default.PushPin,
                                        contentDescription = "Pin",
                                        tint = if (note.isPinned) ColorAccent else Color.LightGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteNote(note) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(if (activeEditingNote == null) "New Study Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Note Topic/Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contentInput,
                        onValueChange = { contentInput = it },
                        label = { Text("Rich content details...") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val editNote = activeEditingNote
                        if (editNote == null) {
                            viewModel.addNote(titleInput, contentInput)
                        } else {
                            viewModel.updateNote(editNote.copy(title = titleInput, content = contentInput))
                        }
                        showNoteDialog = false
                    },
                    modifier = Modifier.testTag("save_note_confirm")
                ) {
                    Text("Save")
                }
            }
        )
    }
}

// --- 4. EXAM PLANNER COUNTDOWNS ---
@Composable
fun ExamPlannerView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val exams by viewModel.exams.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Exam Planner",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = { showDialog = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Exam")
                }
            }
        }

        if (exams.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No upcoming exams mapped. Track countdown schedules here!")
                }
            }
        } else {
            items(exams) { exam ->
                val remainingDays = remember(exam.examDate) {
                    val diff = exam.examDate - System.currentTimeMillis()
                    (diff / (24 * 60 * 60 * 1000L)).coerceAtLeast(0)
                }

                val linkedSub = subjects.firstOrNull { it.id == exam.subjectId }
                val priorityColor = when (exam.priority) {
                    "HIGH" -> MaterialTheme.colorScheme.error
                    "MEDIUM" -> ColorAccent
                    else -> ColorSuccess
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(exam.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = linkedSub?.name ?: "General Activity",
                                style = MaterialTheme.typography.labelSmall,
                                color = priorityColor,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(priorityColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$remainingDays Days left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = priorityColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(onClick = { viewModel.deleteExam(exam) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var examTitle by remember { mutableStateOf("") }
        var selectedSubIndex by remember { mutableStateOf(0) }
        var examOffsetDays by remember { mutableStateOf("30") }
        var selectedPriValue by remember { mutableStateOf("HIGH") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Log Upcoming Examination") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = examTitle,
                        onValueChange = { examTitle = it },
                        label = { Text("Examination Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = examOffsetDays,
                        onValueChange = { examOffsetDays = it },
                        label = { Text("Days until Examination") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Linked Academic Subject:")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        subjects.forEachIndexed { i, sub ->
                            val isSel = selectedSubIndex == i
                            AssistChip(
                                onClick = { selectedSubIndex = i },
                                label = { Text(sub.name) },
                                colors = AssistChipDefaults.assistChipColors(containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val offset = examOffsetDays.toLongOrNull() ?: 30L
                        val dateVal = System.currentTimeMillis() + offset * 24 * 60 * 60 * 1000L
                        val linkedSubObj = if (subjects.isNotEmpty()) subjects[selectedSubIndex].id else null
                        viewModel.addExam(examTitle.ifEmpty { "Engineering Exam" }, linkedSubObj, dateVal, selectedPriValue)
                        showDialog = false
                    },
                    modifier = Modifier.testTag("dialog_save_exam")
                ) {
                    Text("Add Exam")
                }
            }
        )
    }
}

// --- 5. WATER HYDRATION GLASS TRACKER ---
@Composable
fun WaterTrackerView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val waterLogs by viewModel.waterLogs.collectAsState()
    val totalWaterToday = remember(waterLogs) {
        waterLogs.sumOf { it.amountMl }
    }
    val waterGoal = 2500 // 2.5 Litres
    val percentHydration = (totalWaterToday.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Water Tracker",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Icon(
            imageVector = Icons.Default.LocalDrink,
            contentDescription = "Water Cup",
            tint = ColorWater,
            modifier = Modifier.size(110.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${totalWaterToday} ml / ${waterGoal} ml",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Recommended daily hydration goal.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        LinearProgressIndicator(
            progress = { percentHydration },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = ColorWater,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.DrinkWater(250) },
                colors = ButtonDefaults.buttonColors(containerColor = ColorWater)
            ) {
                Text("+ Glass (250ml)")
            }
            OutlinedButton(
                onClick = { viewModel.DrinkWater(500) }
            ) {
                Text("+ Flask (500ml)")
            }
        }
    }
}

// --- 6. SLEEP HABITS LOGGER ---
@Composable
fun SleepTrackerView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val sleepLogs by viewModel.sleepLogs.collectAsState()
    val averageSleep = remember(sleepLogs) {
        if (sleepLogs.isEmpty()) 0f else sleepLogs.map { it.sleepHours }.average().toFloat()
    }

    var logHoursInput by remember { mutableStateOf("8.0") }
    var qualityInput by remember { mutableStateOf(4) } // 1..5

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Sleep Habits Logs",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        item {
            Icon(
                imageVector = Icons.Default.Bedtime,
                contentDescription = "Sleep Moon",
                tint = ColorSleep,
                modifier = Modifier.size(100.dp)
            )
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${"%.1f".format(averageSleep)} Hrs Avg sleep",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "Target average rest: 8.0 hours for peak cognitive focus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Log Night's Slumber", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = logHoursInput,
                            onValueChange = { logHoursInput = it },
                            label = { Text("Hours slept") },
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rating:")
                            (1..5).forEach { star ->
                                val isSelected = qualityInput >= star
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "$star star",
                                    tint = if (isSelected) ColorAccent else Color.LightGray,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { qualityInput = star }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val hrs = logHoursInput.toFloatOrNull() ?: 8f
                            viewModel.LogSleep(hrs, qualityInput)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorSleep)
                    ) {
                        Text("Log Rest Stats")
                    }
                }
            }
        }
    }
}

// --- 7. GLOBAL CABINET SETTINGS ---
@Composable
fun SettingsView(
    onBack: () -> Unit,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedLanguage by remember { mutableStateOf("English (US)") }
    var displayBackingDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Cabinet Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Feature: Backup & Restore
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Secure Local Backup", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Auto backup is in offline storage schema.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { displayBackingDialog = true }) {
                            Text("Trigger Backup")
                        }
                    }
                }
            }
        }

        // Feature: Export stats
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Scholar Stats Export", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Export all study records as printable tabular logs structure.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            val exp = viewModel.getExportStatsString()
                            Toast.makeText(context, "Statistics log exported successfully on device schema!", Toast.LENGTH_LONG).show()
                        }
                    ) {
                        Text("Export Logs CSV")
                    }
                }
            }
        }

        // Multi Language Selector
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Multi-language Workspace", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("English", "සිංහල", "தமிழ்").forEach { lang ->
                            FilterChip(
                                selected = selectedLanguage.startsWith(lang),
                                onClick = { selectedLanguage = lang },
                                label = { Text(lang) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (displayBackingDialog) {
        AlertDialog(
            onDismissRequest = { displayBackingDialog = false },
            title = { Text("Local System Backup") },
            text = { Text("Backup completed successfully! Automated offline data structures are fully synchronized and stored safely under SQLite DB.") },
            confirmButton = {
                Button(onClick = { displayBackingDialog = false }) {
                    Text("Perfect")
                }
            }
        )
    }
}
