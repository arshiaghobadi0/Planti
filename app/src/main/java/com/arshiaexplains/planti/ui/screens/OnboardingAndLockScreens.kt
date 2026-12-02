package com.arshiaexplains.planti.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.security.BiometricAvailability
import com.arshiaexplains.planti.ui.components.LiquidGlassInteractiveCard
import com.arshiaexplains.planti.ui.components.LiquidGlassPillBadge
import com.arshiaexplains.planti.ui.components.LiquidGlassSurface
import com.arshiaexplains.planti.ui.components.PlantiAmbientGlassBackground
import com.arshiaexplains.planti.ui.components.PlantiLogoBadge
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.theme.SemanticSuccess

@Composable
fun OnboardingScreen(
    selectedLanguage: AppLanguage,
    selectedTheme: AppThemeMode,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onPermissionResult: () -> Unit,
    onFinish: () -> Unit
) {
    val glass = LocalLiquidGlassTokens.current
    var step by remember { mutableIntStateOf(0) }
    var notifGrantedLocal by remember(hasNotificationPermission) { mutableStateOf(hasNotificationPermission) }
    val isPersian = selectedLanguage.isPersian

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGrantedLocal = granted
        onPermissionResult()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    PlantiLogoBadge(
                        size = 42.dp,
                        contentDescriptionText = stringResource(R.string.cd_app_logo)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("onboarding_tagline")
                        )
                    }
                }

                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(stringResource(R.string.action_skip))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated Liquid Glass step indicator pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { idx ->
                    val pillWidth by animateDpAsState(
                        targetValue = if (idx == step) 30.dp else 10.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "onboardingStepPill"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(pillWidth)
                            .clip(CircleShape)
                            .background(
                                if (idx <= step) MaterialTheme.colorScheme.primary
                                else glass.borderMid
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.onboarding_step_format,
                    PlantiCalendarEngine.formatNumber(step + 1, isPersian),
                    PlantiCalendarEngine.formatNumber(3, isPersian)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "onboardingStep"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentStep) {
                        0 -> {
                            StepHeader(
                                icon = Icons.Rounded.Language,
                                title = stringResource(R.string.onboarding_lang_title),
                                description = stringResource(R.string.onboarding_lang_desc)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            SelectableOptionCard(
                                title = "English",
                                subtitle = stringResource(R.string.settings_language_english),
                                selected = selectedLanguage == AppLanguage.ENGLISH,
                                onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                                modifier = Modifier.testTag("onboarding_lang_en")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            SelectableOptionCard(
                                title = "فارسی",
                                subtitle = stringResource(R.string.settings_language_persian),
                                selected = selectedLanguage == AppLanguage.PERSIAN,
                                onClick = { onSelectLanguage(AppLanguage.PERSIAN) },
                                modifier = Modifier.testTag("onboarding_lang_fa")
                            )
                        }

                        1 -> {
                            StepHeader(
                                icon = Icons.Rounded.SettingsBrightness,
                                title = stringResource(R.string.onboarding_theme_title),
                                description = stringResource(R.string.onboarding_theme_desc)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            SelectableOptionCard(
                                title = stringResource(R.string.settings_theme_light),
                                subtitle = "#FAF7F2 · #E68A42",
                                icon = Icons.Rounded.LightMode,
                                selected = selectedTheme == AppThemeMode.LIGHT,
                                onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                                modifier = Modifier.testTag("onboarding_theme_light")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            SelectableOptionCard(
                                title = stringResource(R.string.settings_theme_dark),
                                subtitle = "#121214 · #E68A42",
                                icon = Icons.Rounded.DarkMode,
                                selected = selectedTheme == AppThemeMode.DARK,
                                onClick = { onSelectTheme(AppThemeMode.DARK) },
                                modifier = Modifier.testTag("onboarding_theme_dark")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            SelectableOptionCard(
                                title = stringResource(R.string.settings_theme_system),
                                subtitle = stringResource(R.string.app_tagline),
                                icon = Icons.Rounded.SettingsBrightness,
                                selected = selectedTheme == AppThemeMode.SYSTEM,
                                onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
                                modifier = Modifier.testTag("onboarding_theme_system")
                            )
                        }

                        else -> {
                            StepHeader(
                                icon = Icons.Rounded.NotificationsActive,
                                title = stringResource(R.string.onboarding_reminder_title),
                                description = stringResource(R.string.onboarding_reminder_desc)
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            LiquidGlassSurface(
                                shape = RoundedCornerShape(26.dp),
                                elevated = true
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        enabled = !notifGrantedLocal,
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary.copy(
                                                alpha = if (glass.isDark) 0.24f else 0.16f
                                            ),
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (notifGrantedLocal) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            if (notifGrantedLocal) {
                                                stringResource(R.string.onboarding_notifications_granted)
                                            } else {
                                                stringResource(R.string.onboarding_grant_notifications)
                                            }
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onOpenExactAlarmSettings,
                                        border = BorderStroke(1.dp, glass.borderMid),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (canScheduleExactAlarms) Icons.Rounded.CheckCircle else Icons.Rounded.Alarm,
                                            contentDescription = null,
                                            tint = if (canScheduleExactAlarms) SemanticSuccess else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            if (canScheduleExactAlarms) {
                                                stringResource(R.string.onboarding_exact_alarm_granted)
                                            } else {
                                                stringResource(R.string.onboarding_exact_alarm_settings)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        border = BorderStroke(1.dp, glass.borderMid),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = glass.surfaceChipUnselected
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(stringResource(R.string.action_back))
                    }
                }
                Button(
                    onClick = {
                        if (step < 2) step++ else onFinish()
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(54.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        if (step < 2) {
                            stringResource(R.string.action_continue)
                        } else {
                            stringResource(R.string.action_get_started)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHeader(
    icon: ImageVector,
    title: String,
    description: String
) {
    val glass = LocalLiquidGlassTokens.current
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .size(74.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.14f))
            .border(
                width = 1.dp,
                brush = glass.glossyBorderBrush(accent = MaterialTheme.colorScheme.primary),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
        )
    }
    Spacer(modifier = Modifier.height(18.dp))
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    LiquidGlassInteractiveCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        selected = selected,
        elevated = selected,
        accentBorderColor = if (selected) MaterialTheme.colorScheme.primary else null,
        tintOverlay = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.16f else 0.10f)
        } else {
            Color.Transparent
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun BiometricLockScreen(
    availability: BiometricAvailability,
    errorText: String?,
    onAuthenticateClick: () -> Unit,
    onContinueWhenUnavailable: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(30.dp),
            elevated = true,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp, vertical = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlantiLogoBadge(
                    size = 80.dp,
                    contentDescriptionText = stringResource(R.string.cd_app_logo)
                )
                Spacer(modifier = Modifier.height(14.dp))
                LiquidGlassPillBadge(
                    text = stringResource(R.string.app_tagline),
                    modifier = Modifier.testTag("lock_tagline")
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.lock_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.lock_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (!errorText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                if (availability == BiometricAvailability.AVAILABLE) {
                    Button(
                        onClick = onAuthenticateClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("biometric_unlock_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(stringResource(R.string.lock_unlock_button))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.lock_unavailable_fallback),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onContinueWhenUnavailable,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(stringResource(R.string.lock_continue_unprotected))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreview() {
    PlantiTheme(themeMode = AppThemeMode.DARK, language = AppLanguage.ENGLISH) {
        PlantiAmbientGlassBackground {
            OnboardingScreen(
                selectedLanguage = AppLanguage.ENGLISH,
                selectedTheme = AppThemeMode.DARK,
                hasNotificationPermission = false,
                canScheduleExactAlarms = true,
                onSelectLanguage = {},
                onSelectTheme = {},
                onOpenExactAlarmSettings = {},
                onPermissionResult = {},
                onFinish = {}
            )
        }
    }
}
