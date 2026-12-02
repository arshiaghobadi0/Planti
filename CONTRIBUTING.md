# Contributing to Planti

Thank you for your interest in contributing to **Planti**!

## Guiding Principles

1. **100% Offline & Privacy-First**: Do not add `INTERNET` permissions, analytics SDKs, ad SDKs, or remote tracking.
2. **Bilingual Parity (English LTR & Persian RTL)**: Every user-facing string must be added to both `app/src/main/res/values/strings.xml` and `app/src/main/res/values-fa/strings.xml`. Verify layouts work cleanly in both LTR and RTL directions.
3. **Calendar Accuracy**: All date logic should go through `PlantiCalendarEngine` to maintain exact Jalali (Shamsi) and Gregorian conversions across timezones and API 24+.
4. **Material 3 & Accessibility**: Keep interactive touch targets at least `48.dp`, provide meaningful `contentDescription` values, and use `MaterialTheme.colorScheme` tokens rather than hardcoded colors inside screens.

## Development Workflow

1. Fork the repository and create a feature branch from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Make focused, well-structured commits following Kotlin official code style (`kotlin.code.style=official`).
3. Add or update unit / Robolectric tests for any domain logic, persistence, or UI behavior changes.
4. Verify compilation and tests pass before submitting your pull request:
   ```bash
   gradle :app:testDebugUnitTest
   gradle :app:assembleDebug
   ```

## Security & Secrets

- Never commit `.jks`, `.keystore`, `.env`, `local.properties`, or personal credentials.
- Report security concerns privately to [arshiaghobadi0@gmail.com](mailto:arshiaghobadi0@gmail.com).
