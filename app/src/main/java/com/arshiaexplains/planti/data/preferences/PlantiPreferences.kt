package com.arshiaexplains.planti.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.plantiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "planti_user_preferences"
)

data class UserSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val autoLockTimeoutMinutes: Int = 1,
    val remindersGloballyEnabled: Boolean = true,
    val defaultPriority: TaskPriority = TaskPriority.MEDIUM,
    val lastBackgroundEpochMillis: Long = 0L,
    val reducedGlassEffects: Boolean = false
)

class PlantiPreferences(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.plantiDataStore)

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val BIOMETRIC_LOCK_ENABLED = booleanPreferencesKey("biometric_lock_enabled")
        val AUTO_LOCK_TIMEOUT_MINUTES = intPreferencesKey("auto_lock_timeout_minutes")
        val REMINDERS_GLOBALLY_ENABLED = booleanPreferencesKey("reminders_globally_enabled")
        val DEFAULT_PRIORITY = stringPreferencesKey("default_priority")
        val LAST_BACKGROUND_EPOCH_MILLIS = longPreferencesKey("last_background_epoch_millis")
        val REDUCED_GLASS_EFFECTS = booleanPreferencesKey("reduced_glass_effects")
    }

    val settingsFlow: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserSettings(
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
                themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE]),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK_ENABLED] ?: false,
                autoLockTimeoutMinutes = (prefs[Keys.AUTO_LOCK_TIMEOUT_MINUTES] ?: 1).coerceIn(0, 60),
                remindersGloballyEnabled = prefs[Keys.REMINDERS_GLOBALLY_ENABLED] ?: true,
                defaultPriority = TaskPriority.fromNameOrDefault(prefs[Keys.DEFAULT_PRIORITY]),
                lastBackgroundEpochMillis = prefs[Keys.LAST_BACKGROUND_EPOCH_MILLIS] ?: 0L,
                reducedGlassEffects = prefs[Keys.REDUCED_GLASS_EFFECTS] ?: false
            )
        }

    suspend fun getSettingsSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.BIOMETRIC_LOCK_ENABLED] = enabled }
    }

    suspend fun setAutoLockTimeoutMinutes(minutes: Int) {
        dataStore.edit { it[Keys.AUTO_LOCK_TIMEOUT_MINUTES] = minutes.coerceIn(0, 60) }
    }

    suspend fun setRemindersGloballyEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.REMINDERS_GLOBALLY_ENABLED] = enabled }
    }

    suspend fun setDefaultPriority(priority: TaskPriority) {
        dataStore.edit { it[Keys.DEFAULT_PRIORITY] = priority.name }
    }

    suspend fun setLastBackgroundEpochMillis(timestamp: Long) {
        dataStore.edit { it[Keys.LAST_BACKGROUND_EPOCH_MILLIS] = timestamp }
    }

    suspend fun setReducedGlassEffects(reduced: Boolean) {
        dataStore.edit { it[Keys.REDUCED_GLASS_EFFECTS] = reduced }
    }
}
