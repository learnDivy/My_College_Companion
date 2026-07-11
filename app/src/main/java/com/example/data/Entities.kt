package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1, // Single profile row
    val name: String = "",
    val rollNo: String = "",
    val course: String = "",
    val section: String = "",
    val attendance: Float = 0f,
    val lastSynced: Long = 0L
)

@Entity(tableName = "todo_items")
data class TodoItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val dueDate: Long = 0L, // Timestamp in ms
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val category: String = "General" // Assignment, Exam, Personal, General
)

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val eventDate: Long, // Midnight timestamp of the date
    val category: String = "Academic", // Academic, Holiday, Personal, Exam
    val timeLabel: String = "" // e.g. "10:00 AM" or "All Day"
)
