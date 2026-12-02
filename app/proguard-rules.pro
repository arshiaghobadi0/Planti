# Planti Release R8 / ProGuard Rules
# ------------------------------------------------------------------
# Keep stack trace line numbers and source file names for diagnostics
-keepattributes SourceFile,LineNumberTable

# Room entities, DAOs, and database classes
-keep class com.arshiaexplains.planti.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# App Widget provider, BroadcastReceivers, and WorkManager Workers
-keep class com.arshiaexplains.planti.widget.PlantiWidgetProvider { *; }
-keep class com.arshiaexplains.planti.reminder.ReminderReceiver { *; }
-keep class com.arshiaexplains.planti.reminder.BootAndTimeChangeReceiver { *; }
-keep class com.arshiaexplains.planti.reminder.PlantiMaintenanceWorker { *; }
-keep class com.arshiaexplains.planti.reminder.ReminderFallbackWorker { *; }
-keep class com.arshiaexplains.planti.reminder.PlantiNotificationPublisher { *; }

# Keep enum names used by Room TypeConverters and local JSON backups
-keepclassmembers enum com.arshiaexplains.planti.data.local.entity.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# AndroidX BiometricPrompt compatibility
-keep class androidx.biometric.** { *; }
