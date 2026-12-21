# Nice Expense Manager Pro — Delivery & Quality Report

- **Package:** `com.niceapp.expensemanagerpro`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Dashboard, Transactions, Add / Edit Transaction, Budgets & Categories, Reports & Analytics, Settings & Backup

## Storage Strategy
100% offline-first Room SQLite database for transactions, default/custom categories, monthly/category budgets, and user preferences. Encrypted key material via Android Keystore (SecureStorageHelper.kt). All CSV exports, PDF reports, and backup/restore archives use Android Storage Access Framework (SAF) supporting internal storage and SD cards without MANAGE_EXTERNAL_STORAGE and never silently overwriting existing files.

## Permissions & Rationale
- `android.permission.POST_NOTIFICATIONS` (maxSdk 35): Required on Android 13+ to display local 80% warning and 100% exceeded budget notifications.
- `android.permission.USE_BIOMETRIC` (maxSdk 35): Required only when the user enables optional Biometric App Lock in Settings.
- `android.permission.USE_FINGERPRINT` (maxSdk 27): Legacy fallback for optional fingerprint unlock on Android 7.0 to Android 8.1 devices via AndroidX BiometricPrompt.

## Known Limitations (Honest Scope)
- The pasted Gradle build log is truncated at org.gradle.workers.internal.AbstractWorker$1.call and omits the root cause compiler/AAPT2/Room error lines above it; share the lines from '> Task :app:... FAILED' through 'Execution failed for task' if the next rebuild still fails.
- PDF export uses built-in android.graphics.pdf.PdfDocument without bundled third-party vector font packs, so complex Devanagari glyph shaping may vary across older OEM ROMs.
- Backup archives use versioned local JSON via SAF without cloud sync or automatic background scheduling.
- No bank SMS parsing, live FX exchange rate conversion, or OCR receipt scanning is bundled; multi-currency changes display formatting cleanly across SAR, INR, and USD.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
