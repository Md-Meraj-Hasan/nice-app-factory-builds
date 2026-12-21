# Nice Expense Manager Pro — Delivery & Quality Report

- **Package:** `com.niceapp.expensemanagerpro`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Dashboard, Transactions, Add / Edit Transaction, Budgets & Categories, Reports & Analytics, Settings & Backup

## Storage Strategy
100% offline-first Room SQLite database for transactions, default/custom categories, monthly/category budgets, and user preferences. Encrypted key material via Android Keystore (SecureStorageHelper.kt). All CSV exports, PDF reports, and backup/restore archives use Android Storage Access Framework (SAF) supporting internal storage and SD cards without MANAGE_EXTERNAL_STORAGE and never silently overwriting existing files.

## Permissions & Rationale
- `android.permission.POST_NOTIFICATIONS` (maxSdk 35): Required on Android 13+ to display local 80% warning and 100% exceeded budget alerts; app degrades gracefully with in-app banners if denied.
- `android.permission.USE_BIOMETRIC` (maxSdk 35): Required only when user enables optional Biometric App Lock; falls back cleanly to device credential or disables lock if no biometric hardware is enrolled.
- `android.permission.USE_FINGERPRINT` (maxSdk 27): Legacy fallback permission for fingerprint authentication on Android 7.0 to Android 8.1 devices (handled via AndroidX Biometric).

## Known Limitations (Honest Scope)
- No raw Gradle build log or Logcat stack trace was included in the latest prompt, so fixes address static spec gaps and common Android 14 / AGP 8.5.2 / Room / SAF / Biometric failure points rather than a specific line-numbered stack trace.
- Income vs Expense and Category charts use lightweight native Material 3 Canvas/progress views rather than a bundled third-party charting SDK like MPAndroidChart.
- PDF reports are generated with Android native android.graphics.pdf.PdfDocument, which has basic pagination/styling compared to HTML-to-PDF engines and requires explicit page-break checks for large ledgers.
- No cloud sync, bank API linking, or automatic exchange-rate fetching because the app is strictly offline-first with zero INTERNET permission.
- Multi-currency selector changes formatting symbols and decimals for display; it does not auto-convert historical transaction amounts across currencies.
- Biometric App Lock protects in-app visibility only; if exported CSV/PDF/JSON backup files are saved outside private storage via SAF, file encryption depends on user device storage security.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
