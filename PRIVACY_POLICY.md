# Privacy Policy for Planti

**Effective Date:** December 1, 2026  
**Developer:** Arshia Explains  
**Application ID:** `com.arshiaexplains.planti`  
**Contact Email:** [arshiaghobadi0@gmail.com](mailto:arshiaghobadi0@gmail.com)

---

## 1. Our Privacy Commitment

Planti is designed from the ground up as a **100% offline** Android application. We do not operate servers for Planti, we do not require user accounts, and we **do not collect, transmit, sell, or share any personal data**.

## 2. Data Stored Locally on Your Device

All information you create in Planti remains strictly on your device in private app storage:

- **Tasks & Categories:** Stored locally in an on-device Room (SQLite) database.
- **App Preferences:** Language, theme mode, reminder preferences, onboarding completion, and app-lock settings are stored locally via Jetpack DataStore.
- **Local Backups:** When you explicitly choose to export or restore a backup, Planti reads or writes a JSON file only to the location you pick through Android's system Storage Access Framework (SAF).

## 3. Zero Network Access & Zero Third-Party Trackers

- Planti does **not** request the `INTERNET` permission in `AndroidManifest.xml`.
- Planti contains **no** third-party analytics SDKs, advertising SDKs, crash-reporting trackers, or remote telemetry.

## 4. Permissions Used & Why

Planti requests only the minimum Android permissions needed for its offline features:

- **`POST_NOTIFICATIONS`:** Used solely to display local task reminder notifications that you schedule.
- **`SCHEDULE_EXACT_ALARM`:** Used solely to trigger local task reminders at the exact time you choose (when granted in Android settings).
- **`RECEIVE_BOOT_COMPLETED`:** Used solely to restore your local reminder alarms after your device restarts.
- **`USE_BIOMETRIC`:** Used solely to lock and unlock Planti through the Android system `BiometricPrompt` when you enable App Lock. Planti never accesses, reads, or stores biometric templates or credentials.

## 5. Data Deletion & Control

Because all data lives exclusively on your device:

- You can edit or delete any task or category inside Planti at any time.
- You can export your data as a local JSON file or clear all app data via Android Settings → Apps → Planti → Storage, or by uninstalling the app.

## 6. Children's Privacy

Planti does not knowingly collect personal information from anyone, including children under 13, because no personal data is collected or transmitted off-device.

## 7. Changes to This Policy

If Planti's features or privacy practices change in a future release, this Privacy Policy will be updated alongside the release with a new effective date.

## 8. Contact

If you have any questions about this Privacy Policy, please contact:

- **Developer:** Arshia Explains  
- **Email:** [arshiaghobadi0@gmail.com](mailto:arshiaghobadi0@gmail.com)
