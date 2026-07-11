package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {
    private val studentProfileDao = database.studentProfileDao()
    private val todoItemDao = database.todoItemDao()
    private val calendarEventDao = database.calendarEventDao()

    // Student Profile
    val studentProfile: Flow<StudentProfile?> = studentProfileDao.getProfile()

    suspend fun saveStudentProfile(profile: StudentProfile) {
        studentProfileDao.insertProfile(profile)
    }

    suspend fun clearStudentProfile() {
        studentProfileDao.deleteProfile()
    }

    // Todos
    val allTodos: Flow<List<TodoItem>> = todoItemDao.getAllTodos()

    suspend fun saveTodo(item: TodoItem) {
        todoItemDao.insertTodo(item)
    }

    suspend fun updateTodo(item: TodoItem) {
        todoItemDao.updateTodo(item)
    }

    suspend fun deleteTodo(item: TodoItem) {
        todoItemDao.deleteTodo(item)
    }

    suspend fun deleteTodoById(id: Int) {
        todoItemDao.deleteTodoById(id)
    }

    // Calendar Events
    val allEvents: Flow<List<CalendarEvent>> = calendarEventDao.getAllEvents()

    fun getEventsForDate(date: Long): Flow<List<CalendarEvent>> {
        return calendarEventDao.getEventsForDate(date)
    }

    suspend fun saveEvent(event: CalendarEvent) {
        calendarEventDao.insertEvent(event)
    }

    suspend fun updateEvent(event: CalendarEvent) {
        calendarEventDao.updateEvent(event)
    }

    suspend fun deleteEvent(event: CalendarEvent) {
        calendarEventDao.deleteEvent(event)
    }

    suspend fun deleteEventById(id: Int) {
        calendarEventDao.deleteEventById(id)
    }
}
