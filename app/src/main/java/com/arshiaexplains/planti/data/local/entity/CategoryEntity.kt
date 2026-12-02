package com.arshiaexplains.planti.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nameKey: String? = null,
    val customName: String = "",
    val colorHex: String = "#E68A42",
    val iconKey: String = "inbox",
    val isBuiltIn: Boolean = false,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val GENERAL_ID = 1L

        fun builtInDefaults(nowMillis: Long = System.currentTimeMillis()): List<CategoryEntity> = listOf(
            CategoryEntity(
                id = GENERAL_ID,
                nameKey = "general",
                customName = "",
                colorHex = "#E68A42",
                iconKey = "inbox",
                isBuiltIn = true,
                createdAtEpochMillis = nowMillis
            ),
            CategoryEntity(
                id = 2L,
                nameKey = "work",
                customName = "",
                colorHex = "#3E7BFA",
                iconKey = "work",
                isBuiltIn = true,
                createdAtEpochMillis = nowMillis + 1
            ),
            CategoryEntity(
                id = 3L,
                nameKey = "personal",
                customName = "",
                colorHex = "#9B6BFF",
                iconKey = "person",
                isBuiltIn = true,
                createdAtEpochMillis = nowMillis + 2
            ),
            CategoryEntity(
                id = 4L,
                nameKey = "health",
                customName = "",
                colorHex = "#2EA87E",
                iconKey = "favorite",
                isBuiltIn = true,
                createdAtEpochMillis = nowMillis + 3
            ),
            CategoryEntity(
                id = 5L,
                nameKey = "study",
                customName = "",
                colorHex = "#E06377",
                iconKey = "school",
                isBuiltIn = true,
                createdAtEpochMillis = nowMillis + 4
            )
        )
    }
}
