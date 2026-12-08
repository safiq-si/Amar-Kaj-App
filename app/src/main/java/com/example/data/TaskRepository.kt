package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun insert(task: TaskEntity): Long = taskDao.insertTask(task)

    suspend fun update(task: TaskEntity) = taskDao.updateTask(task)

    suspend fun delete(task: TaskEntity) = taskDao.deleteTask(task)

    suspend fun deleteCompleted() = taskDao.deleteCompletedTasks()
}
