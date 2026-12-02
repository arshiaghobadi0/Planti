# Changelog

All notable changes to **Planti** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-01

### Added
- **Home Dashboard**: Personalized greeting, localized date, animated completion ring, daily KPIs, today's tasks, upcoming reminders, and quick-add task flow.
- **Task Management**: Full Room-backed CRUD with title, description, start/due dates, start/reminder times, priorities, custom colors, notes, categories, and recurring schedules (`Daily`, `Weekly`, `Monthly` with optional repeat end date).
- **Categories**: Built-in and custom categories with safe deletion that preserves tasks by reassigning them to General.
- **Calendar**: Monthly and daily task views supporting both **Jalali (Shamsi)** in Persian and **Gregorian** in English.
- **Statistics**: Real-time daily, weekly, monthly, category, priority, and productivity history analytics computed directly from local Room records.
- **Search, Filter & Sort**: Full-text filtering by title/description, category, priority, status, date scope, and customizable sorting.
- **Offline Reminders**: Exact `AlarmManager` scheduling (with permission & special-access guidance), `WorkManager` periodic checks, reboot/timezone rescheduling, and notification actions.
- **Biometric Security**: Android `BiometricPrompt` lock with device credential fallback and configurable auto-lock timeout.
- **Home Screen Widget**: Native Android widget displaying today's progress and tasks with automatic updates.
- **Local Backup & Restore**: Versioned JSON export/import via SAF with validation and **Merge** or **Replace** restore modes.
- **Localization & Theming**: Complete English (LTR, `Plus Jakarta Sans`) and Persian (RTL, `Vazirmatn`) support with instant switching, plus Light, Dark, and System Material 3 Expressive themes.
- **Automated Tests**: Unit and Robolectric Compose UI test suite covering calendar math, recurrence, persistence, backup/restore, navigation, and localization.
