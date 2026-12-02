package com.arshiaexplains.planti.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["dueEpochDay"]),
        Index(value = ["categoryId"]),
        Index(value = ["isCompleted"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val notes: String = "",
    val startEpochDay: Long,
    val dueEpochDay: Long,
    val startTimeMinutes: Int? = null,
    val reminderTimeMinutes: Int? = null,
    val reminderEnabled: Boolean = false,
    val categoryId: Long = CategoryEntity.GENERAL_ID,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long? = null,
    val completedEpochDay: Long? = null,
    val customColorHex: String? = null,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val repeatEndEpochDay: Long? = null,
    val seriesId: String = UUID.randomUUID().toString(),
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)
