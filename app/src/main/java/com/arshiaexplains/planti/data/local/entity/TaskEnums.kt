package com.arshiaexplains.planti.data.local.entity

enum class TaskPriority(val weight: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3);

    companion object {
        fun fromNameOrDefault(name: String?, default: TaskPriority = MEDIUM): TaskPriority {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: default
        }
    }
}

enum class RecurrenceType {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY;

    companion object {
        fun fromNameOrDefault(name: String?): RecurrenceType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NONE
        }
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    PERSIAN("fa");

    val isPersian: Boolean get() = this == PERSIAN

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromName(name: String?): AppThemeMode {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SYSTEM
        }
    }
}
