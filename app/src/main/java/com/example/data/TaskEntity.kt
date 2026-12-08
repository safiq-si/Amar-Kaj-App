package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val categoryName: String = TaskCategory.PERSONAL.name,
    val priorityName: String = TaskPriority.MEDIUM.name,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val dueDateTimeMillis: Long? = null,
    val reminderEnabled: Boolean = false
) {
    val builtInCategory: TaskCategory?
        get() = TaskCategory.fromNameOrNull(categoryName)

    val customCategoryDisplayName: String?
        get() = TaskCategory.extractCustomName(categoryName)

    val priority: TaskPriority
        get() = TaskPriority.fromName(priorityName)
}
