package com.arshiaexplains.planti.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.BuildConfig
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.backup.PlantiBackupPayload
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.security.BiometricAvailability
import com.arshiaexplains.planti.ui.components.LiquidGlassDialog
import com.arshiaexplains.planti.ui.components.LiquidGlassDivider
import com.arshiaexplains.planti.ui.components.LiquidGlassInteractiveCard
import com.arshiaexplains.planti.ui.components.PlantiAmbientGlassBackground
import com.arshiaexplains.planti.ui.components.PlantiLogoBadge
import com.arshiaexplains.planti.ui.components.SectionSurfaceCard
import com.arshiaexplains.planti.ui.components.liquidGlassFilterChipBorder
import com.arshiaexplains.planti.ui.components.liquidGlassFilterChipColors
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.theme.SemanticSuccess
import com.arshiaexplains.planti.ui.viewmodel.PlantiUiState

@Composable
fun SettingsScreen(
    state: PlantiUiState,
    biometricAvailability: BiometricAvailability,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleReducedGlass: (Boolean) -> Unit,
    onToggleBiometricLock: (Boolean) -> Unit,
    onSelectAutoLockTimeout: (Int) -> Unit,
    onToggleRemindersGlobal: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onPermissionRefresh: () -> Unit,
    onSelectDefaultPriority: (TaskPriority) -> Unit,
    onManageCategories: () -> Unit,
    onExportBackupClick: () -> Unit,
    onImportBackupClick: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val isPersian = settings.language.isPersian
    val glass = LocalLiquidGlassTokens.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onPermissionRefresh()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 112.dp + navBottom
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "settings_title") {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Section 1: Appearance & Language
        item(key = "sec_general") {
            SectionSurfaceCard(elevated = true) {
                SectionHeaderLabel(stringResource(R.string.settings_section_general))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.settings_language),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val enSelected = settings.language == AppLanguage.ENGLISH
                    val faSelected = settings.language == AppLanguage.PERSIAN
                    FilterChip(
                        selected = enSelected,
                        onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                        label = { Text("English") },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(enSelected),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_en")
                    )
                    FilterChip(
                        selected = faSelected,
                        onClick = { onSelectLanguage(AppLanguage.PERSIAN) },
                        label = { Text("فارسی") },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(faSelected),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_fa")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                LiquidGlassDivider()
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.settings_theme),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sysSel = settings.themeMode == AppThemeMode.SYSTEM
                    val lightSel = settings.themeMode == AppThemeMode.LIGHT
                    val darkSel = settings.themeMode == AppThemeMode.DARK
                    FilterChip(
                        selected = sysSel,
                        onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
                        label = { Text(stringResource(R.string.settings_theme_system)) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(sysSel),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_theme_system")
                    )
                    FilterChip(
                        selected = lightSel,
                        onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                        label = { Text(stringResource(R.string.settings_theme_light)) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(lightSel),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_theme_light")
                    )
                    FilterChip(
                        selected = darkSel,
                        onClick = { onSelectTheme(AppThemeMode.DARK) },
                        label = { Text(stringResource(R.string.settings_theme_dark)) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(darkSel),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_theme_dark")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                LiquidGlassDivider()
                Spacer(modifier = Modifier.height(14.dp))

                // Reduced Glass Effects Toggle for older devices & battery saving
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_glass_effects),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.settings_glass_effects_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = settings.reducedGlassEffects,
                        onCheckedChange = onToggleReducedGlass,
                        modifier = Modifier.testTag("settings_reduced_glass_switch")
                    )
                }
            }
        }

        // Section 2: Security & Privacy
        item(key = "sec_security") {
            SectionSurfaceCard {
                SectionHeaderLabel(stringResource(R.string.settings_section_security))
                Spacer(modifier = Modifier.height(12.dp))

                val canUseBiometric = biometricAvailability == BiometricAvailability.AVAILABLE
                val bioSubtitle = when (biometricAvailability) {
                    BiometricAvailability.AVAILABLE -> stringResource(R.string.settings_biometric_subtitle)
                    BiometricAvailability.NOT_ENROLLED -> stringResource(R.string.settings_biometric_not_enrolled)
                    BiometricAvailability.NO_HARDWARE,
                    BiometricAvailability.UNAVAILABLE -> stringResource(R.string.settings_biometric_no_hardware)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_biometric_lock),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = bioSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = settings.biometricLockEnabled,
                        enabled = canUseBiometric || settings.biometricLockEnabled,
                        onCheckedChange = onToggleBiometricLock,
                        modifier = Modifier.testTag("settings_biometric_switch")
                    )
                }

                if (settings.biometricLockEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.settings_auto_lock),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0, 1, 5, 15).forEach { mins ->
                            val label = if (mins == 0) {
                                stringResource(R.string.settings_auto_lock_immediate)
                            } else {
                                stringResource(
                                    R.string.settings_auto_lock_minutes_format,
                                    PlantiCalendarEngine.formatNumber(mins, isPersian)
                                )
                            }
                            val selected = settings.autoLockTimeoutMinutes == mins
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectAutoLockTimeout(mins) },
                                label = { Text(label, maxLines = 1) },
                                colors = liquidGlassFilterChipColors(),
                                border = liquidGlassFilterChipBorder(selected)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.Policy,
                    title = stringResource(R.string.settings_privacy_policy),
                    subtitle = stringResource(R.string.settings_about_offline_badge),
                    onClick = { showPrivacyDialog = true },
                    modifier = Modifier.testTag("settings_privacy_row")
                )
            }
        }

        // Section 3: Reminders & Workflow
        item(key = "sec_reminders") {
            SectionSurfaceCard {
                SectionHeaderLabel(stringResource(R.string.settings_section_reminders))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_reminders_enable),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.settings_reminders_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.remindersGloballyEnabled,
                        onCheckedChange = onToggleRemindersGlobal
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassDivider()

                SettingsActionRow(
                    icon = Icons.Rounded.Notifications,
                    title = stringResource(R.string.settings_notification_status),
                    subtitle = if (hasNotificationPermission) {
                        stringResource(R.string.settings_status_granted)
                    } else {
                        stringResource(R.string.settings_status_missing)
                    },
                    subtitleColor = if (hasNotificationPermission) SemanticSuccess else MaterialTheme.colorScheme.error,
                    onClick = {
                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onOpenNotificationSettings()
                        }
                    }
                )

                LiquidGlassDivider()

                SettingsActionRow(
                    icon = Icons.Rounded.Alarm,
                    title = stringResource(R.string.settings_exact_alarm_status),
                    subtitle = if (canScheduleExactAlarms) {
                        stringResource(R.string.settings_status_granted)
                    } else {
                        stringResource(R.string.settings_status_missing)
                    },
                    subtitleColor = if (canScheduleExactAlarms) SemanticSuccess else MaterialTheme.colorScheme.primary,
                    onClick = onOpenExactAlarmSettings
                )

                LiquidGlassDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.settings_default_priority),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        TaskPriority.LOW to R.string.priority_low,
                        TaskPriority.MEDIUM to R.string.priority_medium,
                        TaskPriority.HIGH to R.string.priority_high
                    ).forEach { (priority, labelRes) ->
                        val selected = settings.defaultPriority == priority
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDefaultPriority(priority) },
                            label = { Text(stringResource(labelRes)) },
                            colors = liquidGlassFilterChipColors(),
                            border = liquidGlassFilterChipBorder(selected),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.Category,
                    title = stringResource(R.string.settings_manage_categories),
                    subtitle = PlantiCalendarEngine.formatNumber(state.categories.size, isPersian),
                    onClick = onManageCategories
                )
            }
        }

        // Section 4: Backup & Data
        item(key = "sec_backup") {
            SectionSurfaceCard {
                SectionHeaderLabel(stringResource(R.string.settings_section_data))
                Spacer(modifier = Modifier.height(8.dp))

                SettingsActionRow(
                    icon = Icons.Rounded.Upload,
                    title = stringResource(R.string.settings_export_backup),
                    subtitle = stringResource(R.string.settings_export_subtitle),
                    onClick = onExportBackupClick,
                    modifier = Modifier.testTag("settings_export_backup")
                )

                LiquidGlassDivider()

                SettingsActionRow(
                    icon = Icons.Rounded.Download,
                    title = stringResource(R.string.settings_import_backup),
                    subtitle = stringResource(R.string.settings_import_subtitle),
                    onClick = onImportBackupClick,
                    modifier = Modifier.testTag("settings_import_backup")
                )

                LiquidGlassDivider()

                SettingsActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    iconTint = MaterialTheme.colorScheme.error,
                    title = stringResource(R.string.settings_delete_all_data),
                    titleColor = MaterialTheme.colorScheme.error,
                    subtitle = stringResource(R.string.settings_delete_all_subtitle),
                    onClick = { showDeleteAllConfirm = true },
                    modifier = Modifier.testTag("settings_delete_all_data")
                )
            }
        }

        // Section 5: About Planti
        item(key = "sec_about") {
            SectionSurfaceCard {
                SectionHeaderLabel(stringResource(R.string.settings_section_about))
                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlantiLogoBadge(
                        size = 52.dp,
                        contentDescriptionText = stringResource(R.string.cd_app_logo)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("settings_about_tagline")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val badgeShape = RoundedCornerShape(10.dp)
                        Row(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.14f))
                                .border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), badgeShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.settings_about_offline_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                AboutKeyValueRow(
                    label = stringResource(R.string.settings_about_developer),
                    value = stringResource(R.string.settings_about_developer_value)
                )
                AboutKeyValueRow(
                    label = stringResource(R.string.settings_about_support),
                    value = stringResource(R.string.settings_about_support_value)
                )
                AboutKeyValueRow(
                    label = stringResource(R.string.settings_about_version),
                    value = PlantiCalendarEngine.localizeDigits(BuildConfig.VERSION_NAME, isPersian)
                )

                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.Gavel,
                    title = stringResource(R.string.settings_open_source_licenses),
                    subtitle = "Apache 2.0 · SIL OFL 1.1",
                    onClick = { showLicensesDialog = true }
                )
            }
        }
    }

    if (showPrivacyDialog) {
        LegalTextDialog(
            icon = Icons.Rounded.Policy,
            title = stringResource(R.string.privacy_policy_title),
            body = stringResource(R.string.privacy_policy_body),
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showLicensesDialog) {
        LegalTextDialog(
            icon = Icons.Rounded.Description,
            title = stringResource(R.string.licenses_title),
            body = stringResource(R.string.licenses_body),
            onDismiss = { showLicensesDialog = false }
        )
    }

    if (showDeleteAllConfirm) {
        LiquidGlassDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text(stringResource(R.string.settings_delete_all_confirm_title)) },
            text = { Text(stringResource(R.string.settings_delete_all_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteAllConfirm = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun RestoreBackupConfirmDialog(
    payload: PlantiBackupPayload,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onConfirmRestore: (replaceExisting: Boolean) -> Unit
) {
    var replaceExisting by remember { mutableStateOf(false) }

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_restore_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(
                        R.string.backup_restore_summary_format,
                        PlantiCalendarEngine.formatNumber(payload.tasks.size, isPersian),
                        PlantiCalendarEngine.formatNumber(payload.categories.size, isPersian),
                        PlantiCalendarEngine.formatNumber(payload.formatVersion, isPersian)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )

                RestoreModeOption(
                    selected = !replaceExisting,
                    title = stringResource(R.string.backup_mode_merge),
                    description = stringResource(R.string.backup_mode_merge_desc),
                    onClick = { replaceExisting = false }
                )

                RestoreModeOption(
                    selected = replaceExisting,
                    title = stringResource(R.string.backup_mode_replace),
                    description = stringResource(R.string.backup_mode_replace_desc),
                    onClick = { replaceExisting = true }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmRestore(replaceExisting) },
                shape = RoundedCornerShape(14.dp),
                colors = if (replaceExisting) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun RestoreModeOption(
    selected: Boolean,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    val glass = LocalLiquidGlassTokens.current
    LiquidGlassInteractiveCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        selected = selected,
        shadowElevation = if (selected) 6.dp else 2.dp,
        accentBorderColor = if (selected) MaterialTheme.colorScheme.primary else null,
        tintOverlay = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.14f else 0.08f)
        } else {
            Color.Transparent
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = subtitleColor)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AboutKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LegalTextDialog(
    icon: ImageVector,
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    PlantiTheme(themeMode = AppThemeMode.DARK, language = AppLanguage.ENGLISH) {
        PlantiAmbientGlassBackground {
            SettingsScreen(
                state = PlantiUiState(isLoading = false),
                biometricAvailability = BiometricAvailability.AVAILABLE,
                hasNotificationPermission = true,
                canScheduleExactAlarms = false,
                onSelectLanguage = {},
                onSelectTheme = {},
                onToggleReducedGlass = {},
                onToggleBiometricLock = {},
                onSelectAutoLockTimeout = {},
                onToggleRemindersGlobal = {},
                onOpenNotificationSettings = {},
                onOpenExactAlarmSettings = {},
                onPermissionRefresh = {},
                onSelectDefaultPriority = {},
                onManageCategories = {},
                onExportBackupClick = {},
                onImportBackupClick = {},
                onDeleteAllData = {}
            )
        }
    }
}
