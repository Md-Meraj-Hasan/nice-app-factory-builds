# Nice Expense Manager Pro — Delivery & Quality Report

- **Package:** `com.niceapp.expensemanagerpro`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Dashboard, Transactions, Add / Edit Transaction, Budgets & Categories, Reports & Analytics, Settings & Backup

## Storage Strategy
100% offline-first Room SQLite database for transactions, default/custom categories, monthly/category budgets, and user preferences. Encrypted key material via Android Keystore (SecureStorageHelper.kt). All CSV exports, PDF reports, and backup/restore archives use Android Storage Access Framework (SAF) supporting internal storage and SD cards without MANAGE_EXTERNAL_STORAGE and never silently overwriting existing files.

## Permissions & Rationale
- `android.permission.POST_NOTIFICATIONS` (maxSdk 35): Delivers local budget threshold alerts when spending reaches 80% warning or exceeds 100% of a monthly or category budget.
- `android.permission.USE_BIOMETRIC` (maxSdk 35): Optional local app lock using Android BiometricPrompt to protect private financial records when enabled in Settings.

## Known Limitations (Honest Scope)
- This builder specification defines the complete Android app architecture and Kotlin code scaffold; actual Gradle APK compilation, unit tests, integration tests, Room instrumentation tests, emulator install/launch, and the 15 end-to-end test scenarios are NOT RUN / NOT VERIFIED in this specification-only output and must be executed in Android Studio / CI with a real Android SDK.
- No hardcoded APK download link or fabricated test logs can be produced here; report APK build, installation, and device test statuses honestly as NOT RUN or NOT AVAILABLE until built and executed.
- Rich interactive charts (bar/line/donut animations for Income vs Expense, Category breakdown, and Savings trend) require wiring a charting engine such as MPAndroidChart, Vico, or a custom Canvas chart View directly to Room Flow queries.
- CSV and PDF exports use SAF saf_create_file; multi-page PDF pagination, Devanagari/Hindi font shaping inside PdfDocument, and full SHA-256 backup integrity checks require physical device verification across Android API 24-35.
- Backup restore validates JSON/schema structure and wraps Room imports inside a single database transaction to avoid partial corruption, and must never overwrite user files silently.
- Default categories (Food, Shopping, Transport, Bills, Health, Education, Entertainment, Salary, Business, Other) are seeded once on first DB creation; no fake demo transactions are preloaded.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
