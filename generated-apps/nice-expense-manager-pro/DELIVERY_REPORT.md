# Nice Expense Manager Pro — Delivery & Quality Report

- **Package:** `com.niceapp.expensemanagerpro`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Dashboard, Transactions, Add / Edit Transaction, Budgets & Categories, Reports & Analytics, Settings & Backup

## Storage Strategy
100% offline-first Room SQLite database for transactions, default/custom categories, monthly/category budgets, and user preferences. Encrypted key material via Android Keystore (SecureStorageHelper.kt). All CSV exports, PDF reports, and backup/restore archives use Android Storage Access Framework (SAF) supporting internal storage and SD cards without MANAGE_EXTERNAL_STORAGE and never silently overwriting existing files.

## Permissions & Rationale
- `android.permission.POST_NOTIFICATIONS` (minSdk 33): Dispatch optional local budget threshold notifications when monthly or category spending crosses 80% or 100%.
- `android.permission.USE_BIOMETRIC` (minSdk 28): Authenticate the user with Android BiometricPrompt when optional Biometric App Lock is enabled.
- `android.permission.USE_FINGERPRINT` (maxSdk 27): Legacy fingerprint authentication support for optional app lock on Android 7.0 to 8.1 devices.

## Known Limitations (Honest Scope)
- No cloud sync, bank API integration, or automatic SMS parsing; all financial records stay strictly local and offline.
- Multi-currency selector (SAR, INR, USD) changes formatting symbols and currency labels without live online exchange-rate conversion.
- Offline PDF export relies on Android native PdfDocument canvas rendering for structured tabular reports rather than embedded interactive charts or custom font packs.
- Biometric App Lock requires enrolled device biometrics or screen lock credentials; unsupported devices gracefully skip prompt lock.
- CI build template fix required outside spec if the Kotlin generator omits import android.net.Uri in MainActivity.kt or types SAF launcher callbacks as kotlin.Any instead of android.net.Uri in ReportsAnalyticsActivity.kt and SettingsBackupActivity.kt.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
