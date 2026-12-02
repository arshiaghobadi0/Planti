# Planti – Signed Release APK Checklist (GitHub Releases Only)

- **App Name:** Planti
- **Tagline:** Plan better. Grow daily. (`بهتر برنامه‌ریزی کن. هر روز رشد کن.`)
- **Package / Namespace / Application ID:** `com.arshiaexplains.planti`
- **Developer:** Arshia Explains
- **Support Email:** `arshiaghobadi0@gmail.com`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Min / Target SDK:** `24` (Android 7.0) / `36`
- **Distribution Channel:** **GitHub Releases only** (verified Signed Release APK)
- **Other Formats:** Debug APK distribution and AAB generation are disabled; Desktop builds (Windows EXE/MSI, macOS DMG/PKG, Debian DEB, Linux AppImage) are deferred until explicitly requested.

---

## 1. Real Release Keystore & GitHub Secrets

Never commit `.jks` / `.keystore` files or passwords to Git, and never use `debug.keystore` or `androiddebugkey` to sign a release.

### Required GitHub Actions Secrets
Configure these under **Repository → Settings → Secrets and variables → Actions**:

| Secret | Purpose |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded real release keystore (`.jks` / `.p12`) |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias (`upload`) |
| `ANDROID_KEY_PASSWORD` | Private key password |

### Generate a Genuine Release Keystore Locally (One Time)
```bash
keytool -genkeypair -v \
  -keystore planti-release.jks \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -alias upload
```
Encode for `ANDROID_KEYSTORE_BASE64`:
```bash
base64 -w 0 planti-release.jks
```

---

## 2. Build Signed Release APK

### Via GitHub Actions (Recommended)
Push a version tag (e.g. `v1.0.0`) or run the **Android Signed Release APK** workflow manually in the **Actions** tab.
- Tag pushes (`v*.*.*`) automatically build `:app:assembleRelease`, verify the signature and `debuggable=false`, and attach the verified signed Release APK to the corresponding **GitHub Release**.

### Locally
```bash
export KEYSTORE_PATH="/secure/path/to/planti-release.jks"
export STORE_PASSWORD="<your-keystore-password>"
export KEY_PASSWORD="<your-key-password>"

gradle :app:assembleRelease
```

Signed Release APK output path:
- `app/build/outputs/apk/release/app-release.apk`

---

## 3. Mandatory Release APK Verification

```bash
# 1. Verify APK signature and confirm certificate is NOT Android Debug
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk

# 2. Verify package ID = com.arshiaexplains.planti and application-debuggable is ABSENT
aapt2 dump badging app/build/outputs/apk/release/app-release.apk | grep -E "package:|application-debuggable"
```
