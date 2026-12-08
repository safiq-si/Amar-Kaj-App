package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskEntity?

    @Query(
        "SELECT * FROM tasks WHERE isCompleted = 0 AND reminderEnabled = 1 " +
            "AND dueDateTimeMillis IS NOT NULL AND dueDateTimeMillis > :nowMillis"
    )
    suspend fun getUpcomingReminderTasks(nowMillis: Long): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE isCompleted = 1")
    suspend fun deleteCompletedTasks()

    @Query("UPDATE tasks SET isCompleted = 1, completedAt = :completedAt WHERE id = :id")
    suspend fun markTaskCompletedById(id: Long, completedAt: Long)

    @Query("UPDATE tasks SET categoryName = :newCategoryKey WHERE categoryName = :oldCategoryKey")
    suspend fun reassignCategory(oldCategoryKey: String, newCategoryKey: String)
}
