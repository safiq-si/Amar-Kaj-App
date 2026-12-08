package com.example.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CategoryIconKey
import com.example.data.CustomCategoryEntity
import com.example.data.TaskEntity
import com.example.data.TaskFilter
import com.example.data.TaskPriority
import com.example.data.TaskRepository
import com.example.reminder.TaskReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskUiState(
    val allTasks: List<TaskEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val customCategories: List<CustomCategoryEntity> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: TaskFilter = TaskFilter.ALL,
    val selectedCategoryKey: String? = null,
    val isSheetOpen: Boolean = false,
    val editingTask: TaskEntity? = null,
    val showClearCompletedDialog: Boolean = false,
    val darkModeOverride: Boolean? = null
) {
    val totalCount: Int get() = allTasks.size
    val completedCount: Int get() = allTasks.count { it.isCompleted }
    val pendingCount: Int get() = allTasks.count { !it.isCompleted }
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || statusFilter != TaskFilter.ALL || selectedCategoryKey != null
}

sealed interface TaskUiEvent {
    data object TaskAdded : TaskUiEvent
    data object TaskAddedWithReminder : TaskUiEvent
    data object TaskUpdated : TaskUiEvent
    data class TaskDeleted(val task: TaskEntity) : TaskUiEvent
    data object TaskRestored : TaskUiEvent
    data object CompletedCleared : TaskUiEvent
    data class CategoryAdded(val name: String) : TaskUiEvent
    data class CategoryDeleted(val name: String) : TaskUiEvent
}

private data class LocalControlState(
    val searchQuery: String = "",
    val statusFilter: TaskFilter = TaskFilter.ALL,
    val selectedCategoryKey: String? = null,
    val isSheetOpen: Boolean = false,
    val editingTask: TaskEntity? = null,
    val showClearCompletedDialog: Boolean = false,
    val darkModeOverride: Boolean? = null
)

class TaskViewModel(
    private val appContext: Context,
    private val repository: TaskRepository,
    private val prefs: SharedPreferences
) : ViewModel() {

    private val controlState = MutableStateFlow(
        LocalControlState(
            darkModeOverride = if (prefs.contains(KEY_DARK_MODE)) {
                prefs.getBoolean(KEY_DARK_MODE, false)
            } else {
                null
            }
        )
    )

    private val _events = MutableSharedFlow<TaskUiEvent>()
    val events: SharedFlow<TaskUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<TaskUiState> = combine(
        repository.allTasks,
        repository.customCategories,
        controlState
    ) { tasks, categories, controls ->
        val query = controls.searchQuery.trim()
        val filtered = tasks.filter { task ->
            val matchesStatus = when (controls.statusFilter) {
                TaskFilter.ALL -> true
                TaskFilter.PENDING -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
            }
            val matchesCategory = controls.selectedCategoryKey == null ||
                task.categoryName == controls.selectedCategoryKey
            val matchesQuery = query.isEmpty() ||
                task.title.contains(query, ignoreCase = true) ||
                task.notes.contains(query, ignoreCase = true)
            matchesStatus && matchesCategory && matchesQuery
        }.sortedWith(
            compareBy<TaskEntity> { it.isCompleted }
                .thenBy { it.dueDateTimeMillis == null }
                .thenBy { it.dueDateTimeMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.priority.sortWeight }
                .thenByDescending { it.createdAt }
        )

        TaskUiState(
            allTasks = tasks,
            filteredTasks = filtered,
            customCategories = categories,
            searchQuery = controls.searchQuery,
            statusFilter = controls.statusFilter,
            selectedCategoryKey = controls.selectedCategoryKey,
            isSheetOpen = controls.isSheetOpen,
            editingTask = controls.editingTask,
            showClearCompletedDialog = controls.showClearCompletedDialog,
            darkModeOverride = controls.darkModeOverride
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskUiState(
            darkModeOverride = controlState.value.darkModeOverride
        )
    )

    fun setSearchQuery(query: String) {
        controlState.update { it.copy(searchQuery = query) }
    }

    fun setStatusFilter(filter: TaskFilter) {
        controlState.update { it.copy(statusFilter = filter) }
    }

    fun setCategoryFilter(categoryKey: String?) {
        controlState.update { current ->
            val next = if (current.selectedCategoryKey == categoryKey) null else categoryKey
            current.copy(selectedCategoryKey = next)
        }
    }

    fun resetFilters() {
        controlState.update {
            it.copy(
                searchQuery = "",
                statusFilter = TaskFilter.ALL,
                selectedCategoryKey = null
            )
        }
    }

    fun openAddSheet() {
        controlState.update { it.copy(isSheetOpen = true, editingTask = null) }
    }

    fun openEditSheet(task: TaskEntity) {
        controlState.update { it.copy(isSheetOpen = true, editingTask = task) }
    }

    fun closeSheet() {
        controlState.update { it.copy(isSheetOpen = false, editingTask = null) }
    }

    fun requestClearCompleted() {
        controlState.update { it.copy(showClearCompletedDialog = true) }
    }

    fun dismissClearCompleted() {
        controlState.update { it.copy(showClearCompletedDialog = false) }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        val next = !currentlyDark
        prefs.edit().putBoolean(KEY_DARK_MODE, next).apply()
        controlState.update { it.copy(darkModeOverride = next) }
    }

    fun createCustomCategory(name: String, iconKey: CategoryIconKey) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.insertCategory(
                CustomCategoryEntity(
                    name = trimmed,
                    iconKey = iconKey.name
                )
            )
            _events.emit(TaskUiEvent.CategoryAdded(trimmed))
        }
    }

    fun deleteCustomCategory(category: CustomCategoryEntity) {
        viewModelScope.launch {
            if (controlState.value.selectedCategoryKey == category.categoryKey) {
                controlState.update { it.copy(selectedCategoryKey = null) }
            }
            repository.deleteCategory(category)
            _events.emit(TaskUiEvent.CategoryDeleted(category.name))
        }
    }

    fun saveTask(
        title: String,
        notes: String,
        categoryKey: String,
        priority: TaskPriority,
        dueDateTimeMillis: Long?,
        reminderEnabled: Boolean
    ) {
        val editing = controlState.value.editingTask
        closeSheet()
        viewModelScope.launch {
            if (editing == null) {
                val newTask = TaskEntity(
                    title = title,
                    notes = notes,
                    categoryName = categoryKey,
                    priorityName = priority.name,
                    dueDateTimeMillis = dueDateTimeMillis,
                    reminderEnabled = reminderEnabled
                )
                val insertedId = repository.insert(newTask)
                val savedTask = newTask.copy(id = insertedId)
                syncAlarmForTask(savedTask)
                _events.emit(
                    if (reminderEnabled && dueDateTimeMillis != null) {
                        TaskUiEvent.TaskAddedWithReminder
                    } else {
                        TaskUiEvent.TaskAdded
                    }
                )
            } else {
                val updatedTask = editing.copy(
                    title = title,
                    notes = notes,
                    categoryName = categoryKey,
                    priorityName = priority.name,
                    dueDateTimeMillis = dueDateTimeMillis,
                    reminderEnabled = reminderEnabled
                )
                repository.update(updatedTask)
                syncAlarmForTask(updatedTask)
                _events.emit(TaskUiEvent.TaskUpdated)
            }
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val nowCompleted = !task.isCompleted
            val updated = task.copy(
                isCompleted = nowCompleted,
                completedAt = if (nowCompleted) System.currentTimeMillis() else null
            )
            repository.update(updated)
            syncAlarmForTask(updated)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            TaskReminderScheduler.cancelReminder(appContext, task.id)
            repository.delete(task)
            _events.emit(TaskUiEvent.TaskDeleted(task))
        }
    }

    fun undoDelete(task: TaskEntity) {
        viewModelScope.launch {
            val restoredId = repository.insert(task)
            syncAlarmForTask(task.copy(id = restoredId))
            _events.emit(TaskUiEvent.TaskRestored)
        }
    }

    fun confirmClearCompleted() {
        dismissClearCompleted()
        viewModelScope.launch {
            uiState.value.allTasks
                .filter { it.isCompleted }
                .forEach { TaskReminderScheduler.cancelReminder(appContext, it.id) }
            repository.deleteCompleted()
            _events.emit(TaskUiEvent.CompletedCleared)
        }
    }

    private fun syncAlarmForTask(task: TaskEntity) {
        TaskReminderScheduler.cancelReminder(appContext, task.id)
        val dueAt = task.dueDateTimeMillis
        if (!task.isCompleted && task.reminderEnabled && dueAt != null && dueAt > System.currentTimeMillis()) {
            TaskReminderScheduler.scheduleReminder(
                context = appContext,
                taskId = task.id,
                title = task.title,
                notes = task.notes,
                triggerAtMillis = dueAt
            )
        }
    }

    companion object {
        private const val PREFS_NAME = "amar_kaj_prefs"
        private const val KEY_DARK_MODE = "dark_mode_enabled"

        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val database = AppDatabase.getInstance(appContext)
                    val repository = TaskRepository(database.taskDao(), database.categoryDao())
                    val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    return TaskViewModel(appContext, repository, prefs) as T
                }
            }
    }
}
