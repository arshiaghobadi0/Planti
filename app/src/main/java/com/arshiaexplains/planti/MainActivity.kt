package com.arshiaexplains.planti

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arshiaexplains.planti.security.BiometricAvailability
import com.arshiaexplains.planti.security.BiometricLockHelper
import com.arshiaexplains.planti.ui.PlantiApp
import com.arshiaexplains.planti.ui.viewmodel.PlantiViewModel
import com.arshiaexplains.planti.util.LocaleContextHelper

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_OPEN_QUICK_ADD = "extra_open_quick_add"
        const val EXTRA_OPEN_TASK_ID = "extra_open_task_id"
    }

    private val plantiApp: PlantiApplication
        get() = application as PlantiApplication

    private val viewModel: PlantiViewModel by viewModels {
        PlantiViewModel.Factory(
            repository = plantiApp.repository,
            preferences = plantiApp.preferences,
            reminderScheduler = plantiApp.reminderScheduler
        )
    }

    private var hasNotificationPermission by mutableStateOf(false)
    private var canScheduleExactAlarms by mutableStateOf(false)
    private var biometricAvailability by mutableStateOf(BiometricAvailability.UNAVAILABLE)
    private var biometricErrorText by mutableStateOf<String?>(null)
    private var quickAddTrigger by mutableIntStateOf(0)
    private var openTaskId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshSystemStates()
        handleIncomingIntent(intent)

        setContent {
            PlantiApp(
                viewModel = viewModel,
                biometricAvailability = biometricAvailability,
                hasNotificationPermission = hasNotificationPermission,
                canScheduleExactAlarms = canScheduleExactAlarms,
                biometricErrorText = biometricErrorText,
                externalQuickAddTrigger = quickAddTrigger,
                externalOpenTaskId = openTaskId,
                onConsumeExternalTaskId = { openTaskId = null },
                onTriggerBiometricPrompt = { launchBiometricPrompt() },
                onOpenNotificationSettings = {
                    runCatching { startActivity(plantiApp.reminderScheduler.createNotificationSettingsIntent()) }
                },
                onOpenExactAlarmSettings = {
                    runCatching { startActivity(plantiApp.reminderScheduler.createExactAlarmSettingsIntent()) }
                },
                onPermissionRefresh = {
                    refreshSystemStates()
                    viewModel.resyncReminders()
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        refreshSystemStates()
        viewModel.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackgrounded()
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        if (incoming.getBooleanExtra(EXTRA_OPEN_QUICK_ADD, false)) {
            quickAddTrigger++
            incoming.removeExtra(EXTRA_OPEN_QUICK_ADD)
        }
        val taskId = incoming.getLongExtra(EXTRA_OPEN_TASK_ID, -1L)
        if (taskId > 0L) {
            openTaskId = taskId
            incoming.removeExtra(EXTRA_OPEN_TASK_ID)
        }
    }

    private fun refreshSystemStates() {
        hasNotificationPermission = plantiApp.reminderScheduler.hasNotificationPermission()
        canScheduleExactAlarms = plantiApp.reminderScheduler.canScheduleExactAlarms()
        biometricAvailability = BiometricLockHelper.checkAvailability(this)
    }

    private fun launchBiometricPrompt() {
        biometricErrorText = null
        val language = viewModel.uiState.value.settings.language
        val localized = LocaleContextHelper.wrapContext(this, language)
        BiometricLockHelper.authenticate(
            activity = this,
            title = localized.getString(R.string.lock_prompt_title),
            subtitle = localized.getString(R.string.lock_prompt_subtitle),
            onSuccess = {
                biometricErrorText = null
                viewModel.unlockApp()
            },
            onError = { error ->
                biometricErrorText = error
            }
        )
    }
}
