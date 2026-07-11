package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PortalScreen
import com.example.ui.screens.TodoScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PsitNavy
import com.example.ui.theme.PsitGold
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.AppViewModelFactory

import androidx.compose.material3.HorizontalDivider
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkPrimary
import com.example.ui.theme.ElegantDarkPrimaryContainer
import com.example.ui.theme.ElegantDarkOnPrimaryContainer
import com.example.ui.theme.ElegantDarkTextSecondary

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup local Room Database and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(database)
        
        // Instantiate the ViewModel using Constructor Injection Factory
        val viewModel: AppViewModel by viewModels {
            AppViewModelFactory(repository)
        }

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf(Tab.DASHBOARD) }
                
                // Reactive observations of local Room states
                val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
                val todos by viewModel.allTodos.collectAsStateWithLifecycle()
                val events by viewModel.allEvents.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Column {
                            HorizontalDivider(color = ElegantDarkBorder, thickness = 1.dp)
                            NavigationBar(
                                containerColor = ElegantDarkSurface,
                                tonalElevation = 0.dp,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                val tabs = listOf(
                                    Tab.DASHBOARD to "Dashboard",
                                    Tab.TODOS to "Todo List",
                                    Tab.CALENDAR to "Calendar",
                                    Tab.PORTAL to "ERP Portal"
                                )

                                tabs.forEach { (tab, label) ->
                                    val isSelected = currentTab == tab
                                    val activeIcon = when (tab) {
                                        Tab.DASHBOARD -> Icons.Default.Dashboard
                                        Tab.TODOS -> Icons.Default.TaskAlt
                                        Tab.CALENDAR -> Icons.Default.CalendarToday
                                        Tab.PORTAL -> Icons.Default.Language
                                    }
                                    val inactiveIcon = when (tab) {
                                        Tab.DASHBOARD -> Icons.Outlined.Dashboard
                                        Tab.TODOS -> Icons.Outlined.TaskAlt
                                        Tab.CALENDAR -> Icons.Outlined.CalendarToday
                                        Tab.PORTAL -> Icons.Outlined.Language
                                    }

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) activeIcon else inactiveIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ElegantDarkOnPrimaryContainer,
                                            selectedTextColor = ElegantDarkPrimary,
                                            indicatorColor = ElegantDarkPrimaryContainer,
                                            unselectedIconColor = ElegantDarkTextSecondary.copy(alpha = 0.6f),
                                            unselectedTextColor = ElegantDarkTextSecondary.copy(alpha = 0.6f)
                                        ),
                                        modifier = Modifier.testTag("nav_item_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            Tab.DASHBOARD -> {
                                DashboardScreen(
                                    profile = profile,
                                    todos = todos,
                                    events = events,
                                    onSaveProfile = { name, rollNo, course, section, attendance ->
                                        viewModel.saveStudentProfile(name, rollNo, course, section, attendance)
                                    },
                                    onNavigateToPortal = { currentTab = Tab.PORTAL },
                                    onNavigateToTodos = { currentTab = Tab.TODOS },
                                    onNavigateToCalendar = { currentTab = Tab.CALENDAR }
                                )
                            }
                            Tab.TODOS -> {
                                TodoScreen(
                                    todos = todos,
                                    onToggleTodo = { item -> viewModel.toggleTodo(item) },
                                    onDeleteTodo = { item -> viewModel.deleteTodo(item) },
                                    onAddTodo = { title, desc, prio, cat, due ->
                                        viewModel.addTodo(title, desc, prio, cat, due)
                                    }
                                )
                            }
                            Tab.CALENDAR -> {
                                CalendarScreen(
                                    events = events,
                                    onAddEvent = { title, desc, date, cat, time ->
                                        viewModel.addEvent(title, desc, date, cat, time)
                                    },
                                    onDeleteEvent = { event -> viewModel.deleteEvent(event) }
                                )
                            }
                            Tab.PORTAL -> {
                                PortalScreen(
                                    onProfileScraped = { profile ->
                                        viewModel.saveStudentProfile(
                                            profile.name,
                                            profile.rollNo,
                                            profile.course,
                                            profile.section,
                                            profile.attendance
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    enum class Tab {
        DASHBOARD, TODOS, CALENDAR, PORTAL
    }
}
