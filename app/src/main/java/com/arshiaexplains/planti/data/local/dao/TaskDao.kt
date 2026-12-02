package com.arshiaexplains.planti.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueEpochDay ASC, createdAtEpochMillis DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueEpochDay ASC, createdAtEpochMillis DESC")
    suspend fun getAllTasksSnapshot(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE dueEpochDay = :epochDay ORDER BY isCompleted ASC, priority DESC, reminderTimeMinutes ASC")
    suspend fun getTasksForDaySnapshot(epochDay: Long): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND reminderEnabled = 1 AND reminderTimeMinutes IS NOT NULL")
    suspend fun getPendingTasksWithReminders(): List<TaskEntity>

    @Query("SELECT COUNT(*) FROM tasks WHERE seriesId = :seriesId AND dueEpochDay = :dueEpochDay")
    suspend fun countBySeriesAndDueDay(seriesId: String, dueEpochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("UPDATE tasks SET categoryId = :fallbackCategoryId WHERE categoryId = :oldCategoryId")
    suspend fun reassignCategory(oldCategoryId: Long, fallbackCategoryId: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}
