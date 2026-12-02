# Planti Production Release & Store Submission Checklist

- **App Name:** Planti
- **Tagline:** Plan better. Grow daily. (`بهتر برنامه‌ریزی کن. هر روز رشد کن.`)
- **Package / Namespace / Application ID:** `com.arshiaexplains.planti`
- **Developer:** Arshia Explains
- **Support Email:** `arshiaghobadi0@gmail.com`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Min / Target SDK:** `24` (Android 7.0) / `36`
- **Network / Privacy:** 100% offline — no `INTERNET` permission, no ads, no analytics, no accounts

---

## 1. Release Keystore & Signing Credentials

Never commit `.jks` / `.keystore` files or passwords to Git, and never substitute `debug.keystore` or `androiddebugkey` for a production release.

### Required CI / Environment Secrets
| Variable | Purpose |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded real release keystore (`.jks` / `.p12`) |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password (mapped to `STORE_PASSWORD` in Gradle) |
| `ANDROID_KEY_ALIAS` | Key alias (must match `upload` in `app/build.gradle.kts`, or your configured release alias) |
| `ANDROID_KEY_PASSWORD` | Private key password (mapped to `KEY_PASSWORD` in Gradle) |

### Generate a Genuine Release Keystore (Local Machine Only)
```bash
keytool -genkeypair -v \
  -keystore planti-release.jks \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -alias upload
```
Encode for GitHub Actions Secrets:
```bash
base64 -w 0 planti-release.jks
```

### Build Signed Release Artifacts Locally
```bash
export KEYSTORE_PATH="/secure/path/to/planti-release.jks"
export STORE_PASSWORD="<your-keystore-password>"
export KEY_PASSWORD="<your-key-password>"

gradle :app:assembleRelease
gradle :app:bundleRelease
```

Expected signed outputs:
- Signed APK: `app/build/outputs/apk/release/app-release.apk`
- Signed AAB: `app/build/outputs/bundle/release/app-release.aab`

---

## 2. Artifact Verification Commands

Run these checks before uploading to any store:

```bash
# 1. Verify APK signature and confirm certificate is NOT Android Debug
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk

# 2. Verify package ID = com.arshiaexplains.planti and application-debuggable is ABSENT
aapt2 dump badging app/build/outputs/apk/release/app-release.apk | grep -E "package:|application-debuggable"

# 3. Verify AAB JAR signature
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
```

---

## 3. Store Readiness Checklist

### Google Play Console
- Upload **Signed AAB** (`app/build/outputs/bundle/release/app-release.aab`).
- Enable **Play App Signing** with your real upload key.
- Use listings from `store/google-play/listing-en.md` and `store/google-play/listing-fa.md`.
- Complete **Data Safety** declaration: No data collected, no data shared, 100% on-device storage.
- Link hosted `PRIVACY_POLICY.md` URL and support email `arshiaghobadi0@gmail.com`.
- Provide Exact Alarm (`SCHEDULE_EXACT_ALARM`) justification: core user-scheduled task reminder functionality.

### Cafe Bazaar (کافه‌بازار)
- Upload **Signed APK** (`app-release.apk`) or **Signed AAB** (`app-release.aab`) signed with your release keystore.
- Use Persian store listing in `store/google-play/listing-fa.md`.
- Confirm package ID `com.arshiaexplains.planti`, developer **Arshia Explains**, and support `arshiaghobadi0@gmail.com`.

### Myket (مایکت)
- Upload **Signed APK** (`app-release.apk`) or **Signed AAB** (`app-release.aab`) signed with the same release keystore.
- Use Persian store listing in `store/google-play/listing-fa.md`.
- Confirm package ID `com.arshiaexplains.planti`, developer **Arshia Explains**, and support `arshiaghobadi0@gmail.com`.
