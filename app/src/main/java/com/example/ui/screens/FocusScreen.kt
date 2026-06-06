package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FocusViewModel
import com.example.ui.theme.ColorAccent
import com.example.ui.theme.ColorSuccess
import kotlin.math.sin

@Composable
fun FocusScreen(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val totalSeconds = viewModel.activeTimerSeconds
    val currentPreset = viewModel.timerPreset
    val isRunning = viewModel.timerIsRunning
    val isBreak = viewModel.timerIsBreak

    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    // Calculate maximum seconds based on active preset
    val targetMinutes = when (currentPreset) {
        "POMODORO" -> if (isBreak) 5 else 25
        "DEEP" -> if (isBreak) 10 else 50
        "CUSTOM" -> if (isBreak) 5 else viewModel.timerMinutesInput
        else -> 25
    }
    val maxSeconds = targetMinutes * 60
    val timerProgress = if (maxSeconds > 0) (totalSeconds.toFloat() / maxSeconds.toFloat()) else 1f

    val ambientSounds = remember {
        listOf("Lofi Beat", "Rain", "Forest", "White Noise", "Nature")
    }

    // Dynamic wave visualizer setup triggered when sound is playing
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * java.lang.Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- HEADER TITLE ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Deep Focus Chamber",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Mute distractions and enter flow state",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // --- PRESET SELECTION ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("POMODORO", "DEEP", "CUSTOM").forEach { preset ->
                val isSelected = currentPreset == preset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                        .clickable { viewModel.setTimerConfiguration(preset) }
                        .padding(vertical = 10.dp)
                        .testTag("preset_$preset"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (preset) {
                            "POMODORO" -> "Pomodoro (25m)"
                            "DEEP" -> "Deep Focus (50m)"
                            else -> "Custom"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Custom timer length input for custom selection
        if (currentPreset == "CUSTOM") {
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Custom Session Minutes:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.setCustomTimerMinutes((viewModel.timerMinutesInput - 5).coerceAtLeast(5)) }
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        text = "${viewModel.timerMinutesInput}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { viewModel.setCustomTimerMinutes((viewModel.timerMinutesInput + 5).coerceAtMost(180)) }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }

        // --- TIMER PROGRESS RING AND SINE WAVE CHAMBER ---
        Box(
            modifier = Modifier
                .weight(1.3f)
                .aspectRatio(1f)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background Canvas reflecting pulse visual/ambient visualizer
            val primaryColor = MaterialTheme.colorScheme.primary
            val pulseColor = if (isBreak) ColorSuccess else MaterialTheme.colorScheme.primary

            if (viewModel.isSoundPlaying) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val points = 60
                    val path = androidx.compose.ui.graphics.Path()

                    for (i in 0..points) {
                        val x = i.toFloat() * (width / points)
                        // Dynamic Sine Wave based on animation state
                        val y = (height / 2) + sin(i.toFloat() * 0.15f + waveOffset) * 20f
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    drawPath(
                        path = path,
                        color = pulseColor.copy(alpha = 0.12f),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Big Progress Ring
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(0.9f),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                strokeWidth = 14.dp,
            )

            CircularProgressIndicator(
                progress = { timerProgress },
                modifier = Modifier.fillMaxSize(0.9f),
                color = pulseColor,
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Break or focus label
                Text(
                    text = if (isBreak) "☕ TAKE BREAK" else "⏳ FOCUSING",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isBreak) ColorSuccess else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Big Countdown Digits
                Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Start/pause/reset control icons layout
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = { if (isRunning) viewModel.pauseTimer() else viewModel.startTimer() },
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("timer_toggle")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Toggle Timer",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.resetTimer() },
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                            .size(46.dp)
                            .testTag("timer_reset")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Timer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // --- FOCUS MODE: AMBIENT ENVIRONMENT ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🎧 Brain Environment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (viewModel.isSoundPlaying) "Playing: ${viewModel.selectedSound}" else "Select study soundscapes",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (viewModel.isSoundPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Switch(
                    checked = viewModel.isSoundPlaying,
                    onCheckedChange = { viewModel.isSoundPlaying = it },
                    modifier = Modifier.testTag("sound_switch")
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ambientSounds) { sound ->
                    val isCurrent = viewModel.selectedSound == sound
                    val soundColor = when (sound) {
                        "Rain" -> Color(0xFF60A5FA)
                        "Forest" -> Color(0xFF34D399)
                        "White Noise" -> Color(0xFF9CA3AF)
                        "Nature" -> Color(0xFFFBBF24)
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCurrent) soundColor.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                1.dp,
                                if (isCurrent) soundColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                viewModel.selectedSound = sound
                                viewModel.isSoundPlaying = true
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (sound) {
                                    "Rain" -> Icons.Default.WaterDrop
                                    "Forest" -> Icons.Default.Forest
                                    "White Noise" -> Icons.Default.Hearing
                                    "Nature" -> Icons.Default.Nature
                                    else -> Icons.Default.MusicNote
                                },
                                contentDescription = sound,
                                tint = if (isCurrent) soundColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = sound,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) soundColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
