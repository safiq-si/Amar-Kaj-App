package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao
) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val customCategories: Flow<List<CustomCategoryEntity>> = categoryDao.getAllCategories()

    suspend fun insert(task: TaskEntity): Long = taskDao.insertTask(task)

    suspend fun update(task: TaskEntity) = taskDao.updateTask(task)

    suspend fun delete(task: TaskEntity) = taskDao.deleteTask(task)

    suspend fun deleteCompleted() = taskDao.deleteCompletedTasks()

    suspend fun getUpcomingReminders(nowMillis: Long): List<TaskEntity> =
        taskDao.getUpcomingReminderTasks(nowMillis)

    suspend fun markCompletedById(id: Long) =
        taskDao.markTaskCompletedById(id, System.currentTimeMillis())

    suspend fun insertCategory(category: CustomCategoryEntity): Long =
        categoryDao.insertCategory(category)

    suspend fun deleteCategory(category: CustomCategoryEntity) {
        taskDao.reassignCategory(
            oldCategoryKey = category.categoryKey,
            newCategoryKey = TaskCategory.PERSONAL.name
        )
        categoryDao.deleteCategory(category)
    }
}
