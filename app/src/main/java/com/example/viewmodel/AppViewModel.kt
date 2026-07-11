package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class AppViewModel(private val repository: AppRepository) : ViewModel() {

    val studentProfile: StateFlow<StudentProfile?> = repository.studentProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allTodos: StateFlow<List<TodoItem>> = repository.allTodos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allEvents: StateFlow<List<CalendarEvent>> = repository.allEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Seed initial data if DB is empty to make it look full and immersive
        viewModelScope.launch {
            repository.allTodos.collect { todos ->
                if (todos.isEmpty()) {
                    seedInitialData()
                }
            }
        }
    }

    private suspend fun seedInitialData() {
        val cal = Calendar.getInstance()
        
        // Seed academic todos
        cal.add(Calendar.DAY_OF_YEAR, 2)
        repository.saveTodo(
            TodoItem(
                title = "Submit DBMS Assignment 2",
                description = "Submit PDF of SQL Queries on the PSIT ERP assignment portal",
                isCompleted = false,
                dueDate = cal.timeInMillis,
                priority = "HIGH",
                category = "Assignment"
            )
        )

        cal.add(Calendar.DAY_OF_YEAR, 2)
        repository.saveTodo(
            TodoItem(
                title = "Revise Compiler Design Unit 1-2",
                description = "Prepare DFA & NFA conversion for Sessional exams",
                isCompleted = false,
                dueDate = cal.timeInMillis,
                priority = "MEDIUM",
                category = "Exam"
            )
        )

        cal.add(Calendar.DAY_OF_YEAR, 3)
        repository.saveTodo(
            TodoItem(
                title = "Complete Java Lab Record 5",
                description = "Write multi-threading programs in file record and get it checked",
                isCompleted = false,
                dueDate = cal.timeInMillis,
                priority = "LOW",
                category = "General"
            )
        )

        // Seed academic calendar events
        val eventCal = Calendar.getInstance()
        // Ensure midnight timestamp
        eventCal.set(Calendar.HOUR_OF_DAY, 0)
        eventCal.set(Calendar.MINUTE, 0)
        eventCal.set(Calendar.SECOND, 0)
        eventCal.set(Calendar.MILLISECOND, 0)

        // Event 1: Today/Tomorrow
        eventCal.add(Calendar.DAY_OF_YEAR, 1)
        repository.saveEvent(
            CalendarEvent(
                title = "Sessional Exam I - Start",
                description = "PSIT Main Auditorium & Blocks. Carry your Admit Card.",
                eventDate = eventCal.timeInMillis,
                category = "Exam",
                timeLabel = "09:30 AM"
            )
        )

        // Event 2: In 4 days
        eventCal.add(Calendar.DAY_OF_YEAR, 3)
        repository.saveEvent(
            CalendarEvent(
                title = "PSIT Hackathon Registration",
                description = "Register team of 4 on the portal for the annual Smart India Hackathon internal round.",
                eventDate = eventCal.timeInMillis,
                category = "Academic",
                timeLabel = "04:00 PM"
            )
        )

        // Event 3: In 7 days
        eventCal.add(Calendar.DAY_OF_YEAR, 3)
        repository.saveEvent(
            CalendarEvent(
                title = "Pranveer Singh Memorial Sports Fest",
                description = "Annual inter-college athletic meet. Football, Cricket & Badminton finals.",
                eventDate = eventCal.timeInMillis,
                category = "Holiday",
                timeLabel = "All Day"
            )
        )
    }

    // Student Profile Operations
    fun saveStudentProfile(name: String, rollNo: String, course: String, section: String, attendance: Float) {
        viewModelScope.launch {
            val profile = StudentProfile(
                name = name,
                rollNo = rollNo,
                course = course,
                section = section,
                attendance = attendance,
                lastSynced = System.currentTimeMillis()
            )
            repository.saveStudentProfile(profile)
        }
    }

    fun updateAttendance(newAttendance: Float) {
        viewModelScope.launch {
            val current = studentProfile.value ?: StudentProfile()
            repository.saveStudentProfile(current.copy(attendance = newAttendance, lastSynced = System.currentTimeMillis()))
        }
    }

    fun clearStudentProfile() {
        viewModelScope.launch {
            repository.clearStudentProfile()
        }
    }

    // Todo Operations
    fun addTodo(title: String, description: String, priority: String, category: String, dueDate: Long) {
        viewModelScope.launch {
            repository.saveTodo(
                TodoItem(
                    title = title,
                    description = description,
                    isCompleted = false,
                    dueDate = dueDate,
                    priority = priority,
                    category = category
                )
            )
        }
    }

    fun toggleTodo(todo: TodoItem) {
        viewModelScope.launch {
            repository.updateTodo(todo.copy(isCompleted = !todo.isCompleted))
        }
    }

    fun deleteTodo(todo: TodoItem) {
        viewModelScope.launch {
            repository.deleteTodo(todo)
        }
    }

    // Calendar Event Operations
    fun addEvent(title: String, description: String, eventDate: Long, category: String, timeLabel: String) {
        viewModelScope.launch {
            // Normalize eventDate to midnight
            val cal = Calendar.getInstance().apply {
                timeInMillis = eventDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            repository.saveEvent(
                CalendarEvent(
                    title = title,
                    description = description,
                    eventDate = cal.timeInMillis,
                    category = category,
                    timeLabel = timeLabel
                )
            )
        }
    }

    fun deleteEvent(event: CalendarEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }
}

class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
