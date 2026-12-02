package com.arshiaexplains.planti.backup

import android.content.Context
import android.net.Uri
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.data.preferences.UserSettings
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class BackupSettingsPayload(
    val language: AppLanguage,
    val themeMode: AppThemeMode,
    val defaultPriority: TaskPriority,
    val autoLockTimeoutMinutes: Int,
    val remindersGloballyEnabled: Boolean,
    val reducedGlassEffects: Boolean = false
)

data class PlantiBackupPayload(
    val formatVersion: Int,
    val exportedAtEpochMillis: Long,
    val categories: List<CategoryEntity>,
    val tasks: List<TaskEntity>,
    val settings: BackupSettingsPayload?
)

enum class BackupErrorReason {
    EMPTY_FILE,
    MALFORMED_JSON,
    WRONG_APPLICATION,
    UNSUPPORTED_VERSION,
    INVALID_DATA_SCHEMA,
    IO_FAILURE
}

sealed class BackupParseResult {
    data class Valid(val payload: PlantiBackupPayload) : BackupParseResult()
    data class Error(val reason: BackupErrorReason, val detail: String = "") : BackupParseResult()
}

object PlantiBackupManager {

    const val CURRENT_FORMAT_VERSION = 1
    const val EXPECTED_APP_ID = "com.arshiaexplains.planti"
    const val MAX_BACKUP_CHARS = 10 * 1024 * 1024

    fun serializeToJson(
        categories: List<CategoryEntity>,
        tasks: List<TaskEntity>,
        settings: UserSettings,
        exportedAtEpochMillis: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject().apply {
            put("appId", EXPECTED_APP_ID)
            put("appName", "Planti")
            put("formatVersion", CURRENT_FORMAT_VERSION)
            put("exportedAtEpochMillis", exportedAtEpochMillis)

            put(
                "settings",
                JSONObject().apply {
                    put("language", settings.language.code)
                    put("themeMode", settings.themeMode.name)
                    put("defaultPriority", settings.defaultPriority.name)
                    put("autoLockTimeoutMinutes", settings.autoLockTimeoutMinutes)
                    put("remindersGloballyEnabled", settings.remindersGloballyEnabled)
                    put("reducedGlassEffects", settings.reducedGlassEffects)
                }
            )

            val categoriesArray = JSONArray()
            categories.forEach { cat ->
                categoriesArray.put(
                    JSONObject().apply {
                        put("id", cat.id)
                        put("nameKey", cat.nameKey ?: JSONObject.NULL)
                        put("customName", cat.customName)
                        put("colorHex", cat.colorHex)
                        put("iconKey", cat.iconKey)
                        put("isBuiltIn", cat.isBuiltIn)
                        put("createdAtEpochMillis", cat.createdAtEpochMillis)
                    }
                )
            }
            put("categories", categoriesArray)

            val tasksArray = JSONArray()
            tasks.forEach { task ->
                tasksArray.put(
                    JSONObject().apply {
                        put("id", task.id)
                        put("title", task.title)
                        put("description", task.description)
                        put("notes", task.notes)
                        put("startEpochDay", task.startEpochDay)
                        put("dueEpochDay", task.dueEpochDay)
                        put("startTimeMinutes", task.startTimeMinutes ?: JSONObject.NULL)
                        put("reminderTimeMinutes", task.reminderTimeMinutes ?: JSONObject.NULL)
                        put("reminderEnabled", task.reminderEnabled)
                        put("categoryId", task.categoryId)
                        put("priority", task.priority.name)
                        put("isCompleted", task.isCompleted)
                        put("completedAtEpochMillis", task.completedAtEpochMillis ?: JSONObject.NULL)
                        put("completedEpochDay", task.completedEpochDay ?: JSONObject.NULL)
                        put("customColorHex", task.customColorHex ?: JSONObject.NULL)
                        put("recurrenceType", task.recurrenceType.name)
                        put("repeatEndEpochDay", task.repeatEndEpochDay ?: JSONObject.NULL)
                        put("seriesId", task.seriesId)
                        put("createdAtEpochMillis", task.createdAtEpochMillis)
                        put("updatedAtEpochMillis", task.updatedAtEpochMillis)
                    }
                )
            }
            put("tasks", tasksArray)
        }
        return root.toString(2)
    }

    fun parseAndValidate(rawJson: String): BackupParseResult {
        if (rawJson.isBlank()) {
            return BackupParseResult.Error(BackupErrorReason.EMPTY_FILE)
        }
        if (rawJson.length > MAX_BACKUP_CHARS) {
            return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Backup file exceeds size limit")
        }

        val root = try {
            JSONObject(rawJson)
        } catch (ex: JSONException) {
            return BackupParseResult.Error(BackupErrorReason.MALFORMED_JSON, ex.message.orEmpty())
        }

        val appId = root.optString("appId", "")
        if (appId != EXPECTED_APP_ID) {
            return BackupParseResult.Error(BackupErrorReason.WRONG_APPLICATION, appId)
        }

        val version = root.optStrictInt("formatVersion") ?: -1
        if (version < 1 || version > CURRENT_FORMAT_VERSION) {
            return BackupParseResult.Error(BackupErrorReason.UNSUPPORTED_VERSION, version.toString())
        }

        if (!root.has("categories") || !root.has("tasks")) {
            return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Missing categories or tasks")
        }

        val categoriesJson = root.optJSONArray("categories")
            ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid categories array")
        val tasksJson = root.optJSONArray("tasks")
            ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid tasks array")

        val categories = mutableListOf<CategoryEntity>()
        val seenCategoryIds = HashSet<Long>()
        for (i in 0 until categoriesJson.length()) {
            val obj = categoriesJson.optJSONObject(i)
                ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid category at $i")
            val id = obj.optStrictLong("id")
                ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid category id at $i")
            if (id <= 0L || !seenCategoryIds.add(id)) {
                return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Duplicate or non-positive category id at $i")
            }
            val nameKey = if (obj.isNull("nameKey")) null else obj.optString("nameKey").takeIf { it.isNotBlank() }
            val customName = obj.optString("customName", "").trim()
            if (nameKey == null && customName.isBlank()) {
                return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Empty category name at $i")
            }
            categories.add(
                CategoryEntity(
                    id = id,
                    nameKey = nameKey,
                    customName = customName,
                    colorHex = sanitizeColorHex(obj.optString("colorHex", "#E68A42")),
                    iconKey = obj.optString("iconKey", "inbox").ifBlank { "inbox" },
                    isBuiltIn = obj.optBoolean("isBuiltIn", false),
                    createdAtEpochMillis = obj.optLong("createdAtEpochMillis", System.currentTimeMillis())
                )
            )
        }

        val tasks = mutableListOf<TaskEntity>()
        for (i in 0 until tasksJson.length()) {
            val obj = tasksJson.optJSONObject(i)
                ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid task at $i")
            val title = obj.optString("title", "").trim()
            if (title.isEmpty()) {
                return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Empty task title at $i")
            }
            val startDay = obj.optStrictLong("startEpochDay")
                ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid startEpochDay at $i")
            val dueDay = obj.optStrictLong("dueEpochDay")
                ?: return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Invalid dueEpochDay at $i")
            if (dueDay < startDay) {
                return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Due date precedes start date at $i")
            }

            val startMinutes = obj.optNullableInt("startTimeMinutes")?.coerceIn(0, 1439)
            val reminderMinutes = obj.optNullableInt("reminderTimeMinutes")?.coerceIn(0, 1439)
            val repeatEnd = obj.optNullableLong("repeatEndEpochDay")
            if (repeatEnd != null && repeatEnd < dueDay) {
                return BackupParseResult.Error(BackupErrorReason.INVALID_DATA_SCHEMA, "Repeat end date precedes due date at $i")
            }
            val customColor = if (obj.isNull("customColorHex")) null else {
                obj.optString("customColorHex").takeIf { it.isNotBlank() }?.let { sanitizeColorHex(it) }
            }

            tasks.add(
                TaskEntity(
                    id = obj.optLong("id", 0L),
                    title = title,
                    description = obj.optString("description", "").trim(),
                    notes = obj.optString("notes", "").trim(),
                    startEpochDay = startDay,
                    dueEpochDay = dueDay,
                    startTimeMinutes = startMinutes,
                    reminderTimeMinutes = reminderMinutes,
                    reminderEnabled = obj.optBoolean("reminderEnabled", false),
                    categoryId = obj.optLong("categoryId", CategoryEntity.GENERAL_ID),
                    priority = TaskPriority.fromNameOrDefault(obj.optString("priority", "")),
                    isCompleted = obj.optBoolean("isCompleted", false),
                    completedAtEpochMillis = obj.optNullableLong("completedAtEpochMillis"),
                    completedEpochDay = obj.optNullableLong("completedEpochDay"),
                    customColorHex = customColor,
                    recurrenceType = RecurrenceType.fromNameOrDefault(obj.optString("recurrenceType", "")),
                    repeatEndEpochDay = repeatEnd,
                    seriesId = obj.optString("seriesId", "").ifBlank { UUID.randomUUID().toString() },
                    createdAtEpochMillis = obj.optLong("createdAtEpochMillis", System.currentTimeMillis()),
                    updatedAtEpochMillis = obj.optLong("updatedAtEpochMillis", System.currentTimeMillis())
                )
            )
        }

        val settingsObj = root.optJSONObject("settings")
        val settingsPayload = settingsObj?.let { s ->
            BackupSettingsPayload(
                language = AppLanguage.fromCode(s.optString("language", "en")),
                themeMode = AppThemeMode.fromName(s.optString("themeMode", "SYSTEM")),
                defaultPriority = TaskPriority.fromNameOrDefault(s.optString("defaultPriority", "MEDIUM")),
                autoLockTimeoutMinutes = s.optInt("autoLockTimeoutMinutes", 1).coerceIn(0, 60),
                remindersGloballyEnabled = s.optBoolean("remindersGloballyEnabled", true),
                reducedGlassEffects = s.optBoolean("reducedGlassEffects", false)
            )
        }

        return BackupParseResult.Valid(
            PlantiBackupPayload(
                formatVersion = version,
                exportedAtEpochMillis = root.optLong("exportedAtEpochMillis", System.currentTimeMillis()),
                categories = categories,
                tasks = tasks,
                settings = settingsPayload
            )
        )
    }

    fun writeJsonToUri(context: Context, uri: Uri, jsonContent: String): Result<Unit> {
        return runCatching {
            val outputStream = context.contentResolver.openOutputStream(uri, "wt")
                ?: throw IllegalStateException("Cannot open backup destination")
            outputStream.use { stream ->
                stream.write(jsonContent.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
        }
    }

    fun readJsonFromUri(context: Context, uri: Uri): Result<String> {
        return runCatching {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Cannot open backup file")
            inputStream.use { stream ->
                val reader = BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
                val builder = StringBuilder()
                val buffer = CharArray(8192)
                var totalRead = 0
                while (true) {
                    val count = reader.read(buffer)
                    if (count == -1) break
                    totalRead += count
                    if (totalRead > MAX_BACKUP_CHARS) {
                        throw IllegalStateException("Backup file exceeds maximum supported size")
                    }
                    builder.append(buffer, 0, count)
                }
                builder.toString()
            }
        }
    }

    private fun sanitizeColorHex(raw: String): String {
        val cleaned = raw.trim()
        return if (Regex("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$").matches(cleaned)) {
            cleaned
        } else {
            "#E68A42"
        }
    }

    private fun JSONObject.optStrictInt(key: String): Int? {
        if (!has(key) || isNull(key)) return null
        val raw = opt(key) ?: return null
        return when (raw) {
            is Int -> raw
            is Long -> raw.toInt()
            is Number -> raw.toInt()
            else -> null
        }
    }

    private fun JSONObject.optStrictLong(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        val raw = opt(key) ?: return null
        return when (raw) {
            is Long -> raw
            is Int -> raw.toLong()
            is Number -> raw.toLong()
            else -> null
        }
    }

    private fun JSONObject.optNullableInt(key: String): Int? {
        return if (!has(key) || isNull(key)) null else optStrictInt(key)
    }

    private fun JSONObject.optNullableLong(key: String): Long? {
        return if (!has(key) || isNull(key)) null else optStrictLong(key)
    }
}
