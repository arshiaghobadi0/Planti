<div align="center">

# Planti — پلنتی

**A 100% Offline, Privacy-First Daily Task Manager for Android**

[![Android](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-E68A42?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Offline](https://img.shields.io/badge/Network-100%25%20Offline-2E7D32?style=flat-square)](#privacy--permissions)
[![License: MIT](https://img.shields.io/badge/License-MIT-E68A42?style=flat-square)](LICENSE)

*Developed by **Arshia Explains** · Support: [arshiaghobadi0@gmail.com](mailto:arshiaghobadi0@gmail.com)*

</div>

---

## Overview

**Planti** (`com.arshiaexplains.planti`) is a production-quality, strictly offline native Android task manager crafted with **Jetpack Compose** and **Material 3 Expressive** design. Built with a warm alabaster light theme, deep charcoal dark theme, and signature `#E68A42` tangerine accents, Planti helps you organize daily goals, track real productivity metrics, and stay on schedule without accounts, trackers, ads, or internet access.

> **معرفی به فارسی:** **پلنتی** یک اپلیکیشن بومی و کاملاً آفلاین مدیریت کارهای روزانه برای اندروید است که با **Jetpack Compose** و طراحی **Material 3** ساخته شده است. این برنامه از زبان فارسی (چیدمان راست‌به‌چپ کامل، فونت **وزیرمتن** و تقویم **شمسی/جلالی**) و زبان انگلیسی (چیدمان چپ‌به‌راست و تقویم میلادی) به‌صورت هم‌زمان و بدون نیاز به ری‌استارت پشتیبانی می‌کند و تمام داده‌ها را به‌صورت امن و محلی روی دستگاه شما ذخیره می‌نماید.

---

## Key Features

- **Home Dashboard**: Personalized greeting, localized current date, animated daily completion ring, live total/completed/pending counters, today's tasks, upcoming reminders, and quick-add task action.
- **Complete Task Management**: Create, edit, complete, and delete tasks with descriptions, start & due dates, start & reminder times, custom accent colors, notes, priorities (`Low`, `Medium`, `High`), categories, and recurring schedules (`Daily`, `Weekly`, `Monthly` with optional repeat end date). Completing a recurring task logs the completed instance for statistics and automatically schedules the next occurrence.
- **Built-in & Custom Categories**: Manage categories with custom colors and icons. Deleting a category safely reassigns its tasks to **General** so user tasks are never lost.
- **Bilingual Calendar (Jalali & Gregorian)**: Monthly grid and daily agenda views with exact, timezone-safe Solar Hijri (Jalali / Shamsi) calendar in Persian and Gregorian calendar in English.
- **Real Statistics & Analytics**: Daily completion rate, 7-day weekly trend, monthly progress, completed vs. pending breakdown, category distribution, priority distribution, and recent productivity history — all computed directly from local Room database records.
- **Search, Filter & Sort**: Search across titles and descriptions, filter by category, priority, completion status, and date scope, and sort by due date, priority, or creation date.
- **Reliable Local Reminders**: Uses `AlarmManager` (exact alarms where permitted with clear special-access guidance) and `WorkManager` periodic maintenance, with automatic rescheduling after device reboot, timezone changes, or system clock updates, plus notification actions (`Complete`, `Snooze`).
- **Biometric App Lock**: Protects access using Android `BiometricPrompt` (fingerprint, face, or device credential fallback) with configurable auto-lock timeout. No biometric data is ever accessed or stored by Planti.
- **Home Screen Widget**: Native Android App Widget showing today's progress and upcoming tasks, refreshed automatically whenever tasks change.
- **Local JSON Backup & Restore**: Export and restore versioned JSON backups through Android's Storage Access Framework (SAF) with schema validation and a choice between **Merge** or **Replace** restore modes.
- **Full Persian (RTL) & English (LTR) Localization**: Instant language switching without restarting the app, bundled `Vazirmatn` and `Plus Jakarta Sans` typography, and locale-aware dates and numerals.

---

## Tech Stack & Architecture

Planti follows **MVVM** + **Repository** architecture with unidirectional state flow:

| Layer | Technologies |
| :--- | :--- |
| **Language** | Kotlin |
| **UI & Design** | Jetpack Compose, Material 3, Adaptive `NavigationBar` / `NavigationRail`, Edge-to-Edge |
| **Architecture** | MVVM (`ViewModel`, `StateFlow`), Repository Pattern, Navigation Compose |
| **Local Storage** | Room Database (SQLite + KSP), Jetpack DataStore Preferences |
| **Background & Scheduling** | `AlarmManager`, `BroadcastReceiver`, `WorkManager` |
| **Security** | AndroidX `BiometricPrompt` (`BIOMETRIC_STRONG` / `DEVICE_CREDENTIAL`) |
| **Home Widget** | `AppWidgetProvider` + `RemoteViews` |
| **Calendar Engine** | Custom API-24-compatible Gregorian & Solar Hijri (Jalali) integer calendar engine |
| **Testing** | JUnit 4, Coroutines Test, Robolectric, Jetpack Compose UI Test |

### Project Structure

```text
app/src/main/java/com/arshiaexplains/planti/
├── PlantiApplication.kt        # App container & periodic maintenance bootstrap
├── MainActivity.kt             # Edge-to-edge host, biometric lifecycle, deep intents
├── backup/                     # Versioned JSON backup/restore via SAF
├── data/
│   ├── local/                  # Room database, DAOs, entities, type converters
│   ├── preferences/            # DataStore user settings (language, theme, lock, onboarding)
│   └── repository/             # Single source of truth coordinating DB, alarms & widget
├── domain/
│   ├── date/                   # Jalali & Gregorian calendar math + locale formatting
│   └── logic/                  # Recurrence engine, query/filter/sort, statistics calculator
├── reminder/                   # AlarmManager scheduler, receivers & WorkManager maintenance
├── security/                   # BiometricPrompt wrapper & lock helpers
├── ui/
│   ├── components/             # Reusable M3 cards, date/time pickers, brand visuals
│   ├── screens/                # Onboarding, Lock, Home, Tasks, Calendar, Statistics, Settings
│   ├── theme/                  # Light/Dark ColorSchemes, Vazirmatn/Plus Jakarta Sans typography
│   └── viewmodel/              # PlantiViewModel & reactive UI state
├── util/                       # In-place locale context & layout helpers
└── widget/                     # Android Home Screen AppWidgetProvider
```

---

## Privacy & Permissions

Planti is **100% offline** and does **not** declare `android.permission.INTERNET`. No analytics, crash reporters, advertising SDKs, or cloud trackers are included.

| Permission | Purpose |
| :--- | :--- |
| `POST_NOTIFICATIONS` | Display scheduled task reminder notifications on Android 13+. |
| `SCHEDULE_EXACT_ALARM` | Fire task reminders at the exact chosen minute when granted by the user. |
| `RECEIVE_BOOT_COMPLETED` | Restore scheduled task reminders after device reboot. |
| `USE_BIOMETRIC` | Unlock the app via the Android system `BiometricPrompt` when App Lock is enabled. |

Read the full [Privacy Policy](PRIVACY_POLICY.md) for details.

---

## Getting Started

### Prerequisites

- **Android Studio** Ladybug / Meerkat or newer (with Android SDK **36**)
- **JDK 17** (compile target Java 11 bytecode)
- **Gradle 9.3.1** (configured in `gradle/wrapper/gradle-wrapper.properties`)
- Minimum device SDK: **Android 7.0 (API 24)**

### Clone & Build

```bash
git clone https://github.com/ArshiaExplains/Planti.git
cd Planti
```

Open the project in **Android Studio**, allow Gradle sync to complete, and run the `:app` configuration on an emulator or physical Android device.

Or build from the command line (using Gradle 9.3.1):

```bash
# Run all unit & Robolectric Compose UI tests
gradle :app:testDebugUnitTest

# Build debug APK
gradle :app:assembleDebug
```

> **Note on debug signing:** `app/build.gradle.kts` expects a `debug.keystore` at the project root for debug builds. If you cloned the repo fresh without one, generate a local debug keystore once:
> ```bash
> keytool -genkeypair -v -keystore debug.keystore -storepass android \
>   -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
>   -dname "CN=Android Debug,O=Android,C=US"
> ```

### Building a Signed Release APK / AAB

Release signing credentials are read strictly from environment variables (never committed to git):

```bash
export KEYSTORE_PATH="/path/to/your-release-key.jks"
export STORE_PASSWORD="your-keystore-password"
export KEY_PASSWORD="your-key-password"

# Build signed Android App Bundle (for Google Play)
gradle :app:bundleRelease

# Build signed release APK
gradle :app:assembleRelease
```

---

## Testing

Planti includes automated unit tests and Robolectric Compose UI tests covering:

- Gregorian ↔ Jalali (Shamsi) conversion, leap years, and timezone safety
- Recurring task scheduling and end-date boundaries
- Task search, multi-filter, sorting, and real database statistics
- Room CRUD, safe category deletion, DataStore persistence, and JSON backup/restore (`Merge` & `Replace` + malformed payload rejection)
- 5-tab navigation, live Persian/English switching, Light/Dark theme switching, and task creation/completion flows

Run the full test suite locally:

```bash
gradle :app:testDebugUnitTest
```

---

## Contributing

Contributions, bug reports, and translations are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## Contact

- **Developer:** Arshia Explains
- **Email:** [arshiaghobadi0@gmail.com](mailto:arshiaghobadi0@gmail.com)
