package com.arshiaexplains.planti.data.local

import androidx.room.TypeConverter
import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskPriority

class PlantiConverters {
    @TypeConverter
    fun fromPriority(value: TaskPriority): String = value.name

    @TypeConverter
    fun toPriority(value: String): TaskPriority = TaskPriority.fromNameOrDefault(value)

    @TypeConverter
    fun fromRecurrence(value: RecurrenceType): String = value.name

    @TypeConverter
    fun toRecurrence(value: String): RecurrenceType = RecurrenceType.fromNameOrDefault(value)
}
