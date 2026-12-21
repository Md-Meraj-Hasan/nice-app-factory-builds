# Nice Expense Manager Pro — Delivery & Quality Report

- **Package:** `com.niceapp.expensemanagerpro`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Dashboard, Transactions, Add / Edit Transaction, Budgets & Categories, Reports & Analytics, Settings & Backup

## Storage Strategy
100% offline-first Room SQLite database for transactions, default/custom categories, monthly/category budgets, and user preferences. Encrypted key material via Android Keystore (SecureStorageHelper.kt). All CSV exports, PDF reports, and backup/restore archives use Android Storage Access Framework (SAF) with explicit android.net.Uri? ActivityResultContracts supporting internal storage and SD cards without MANAGE_EXTERNAL_STORAGE and never silently overwriting existing files.

## Permissions & Rationale
- `android.permission.POST_NOTIFICATIONS` (maxSdk 35): Optional runtime notification permission on Android 13+ for 80% warning and 100% exceeded budget threshold alerts; falls back to an in-app Snackbar when denied.
- `android.permission.USE_BIOMETRIC` (maxSdk 35): Required only when the user opts in to Biometric App Lock; guarded by BiometricManager.canAuthenticate() before invoking BiometricPrompt.

## Known Limitations (Honest Scope)
- Spec-only modification environment: cannot inspect or edit live files in Md-Meraj-Hasan/nice-app-factory-builds, run ./gradlew compileDebugKotlin / testDebugUnitTest / assembleDebug, verify the built APK package ID, commit fixes, or trigger GitHub Actions runs.
- Build #9 and Build #10 failures must be verified and patched directly in the repository: MainActivity.kt (add import android.net.Uri for lines 15:39, 82:34, 83:36), ReportsAnalyticsActivity.kt (replace kotlin.Any with android.net.Uri at line 25:64), and SettingsBackupActivity.kt (replace kotlin.Any with android.net.Uri at line 44:64) without unsafe casts.
- Verification status: Kotlin compilation, unit tests, debug APK assembly, APK verification, and new GitHub Actions run have NOT been executed in this step and must not be marked PASS until run in CI/local Gradle.
- 100% offline-first: no automatic cloud sync or live foreign-exchange currency conversion (currency selector changes formatting symbol only).
- Offline PDF generation uses Android PdfDocument without heavy third-party PDF libraries or bundled complex script fonts.
- No automatic SMS or bank statement scraping, avoiding broad READ_SMS or storage permissions.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
