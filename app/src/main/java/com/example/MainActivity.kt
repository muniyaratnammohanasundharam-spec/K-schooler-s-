package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.FocusViewModel
import com.example.ui.FocusViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core single Application context hook
        val mainApp = application as MainApplication
        val repository = mainApp.repository

        setContent {
            val viewModel: FocusViewModel by viewModels {
                FocusViewModelFactory(repository)
            }

            MyApplicationTheme(darkTheme = viewModel.isDarkMode) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        AppBottomNavigationBar(
                            selectedTab = viewModel.selectedTab,
                            onTabSelected = { viewModel.selectedTab = it }
                        )
                    }
                ) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding)
                    when (viewModel.selectedTab) {
                        "home" -> HomeScreen(viewModel, modifier = screenModifier)
                        "timetable" -> TimetableScreen(viewModel, modifier = screenModifier)
                        "tasks" -> TasksScreen(viewModel, modifier = screenModifier)
                        "focus" -> FocusScreen(viewModel, modifier = screenModifier)
                        "more" -> MoreScreen(viewModel, modifier = screenModifier)
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        modifier = Modifier.testTag("primary_bottom_navigation")
    ) {
        NavigationBarItem(
            selected = selectedTab == "home",
            onClick = { onTabSelected("home") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            modifier = Modifier.testTag("nav_home")
        )
        NavigationBarItem(
            selected = selectedTab == "timetable",
            onClick = { onTabSelected("timetable") },
            icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Timetable") },
            label = { Text("Timetable") },
            modifier = Modifier.testTag("nav_timetable")
        )
        NavigationBarItem(
            selected = selectedTab == "tasks",
            onClick = { onTabSelected("tasks") },
            icon = { Icon(Icons.Default.AddTask, contentDescription = "Tasks") },
            label = { Text("Tasks") },
            modifier = Modifier.testTag("nav_tasks")
        )
        NavigationBarItem(
            selected = selectedTab == "focus",
            onClick = { onTabSelected("focus") },
            icon = { Icon(Icons.Default.Timer, contentDescription = "Focus") },
            label = { Text("Focus") },
            modifier = Modifier.testTag("nav_focus")
        )
        NavigationBarItem(
            selected = selectedTab == "more",
            onClick = { onTabSelected("more") },
            icon = { Icon(Icons.Default.Widgets, contentDescription = "Toolkit") },
            label = { Text("Toolkit") },
            modifier = Modifier.testTag("nav_more")
        )
    }
}
