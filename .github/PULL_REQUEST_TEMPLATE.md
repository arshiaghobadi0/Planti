## Summary
Describe the changes introduced by this pull request.

## Checklist
- [ ] Keeps Planti 100% offline (no `INTERNET` permission, trackers, or remote SDKs added)
- [ ] Updated both `values/strings.xml` (English) and `values-fa/strings.xml` (Persian) for all user-facing strings
- [ ] Verified LTR (English) and RTL (Persian) layout appearance
- [ ] Added or updated unit / Robolectric tests where applicable
- [ ] `gradle :app:testDebugUnitTest` passes locally
- [ ] `gradle :app:assembleDebug` succeeds locally
- [ ] No secrets, keystores, or `local.properties` files are committed
