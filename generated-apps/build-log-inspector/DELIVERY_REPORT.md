# Build Log Inspector — Delivery & Quality Report

- **Package:** `com.niceappfactory.buildloginspector`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Home, Import, Inspector, History, Settings

## Storage Strategy
App-private Room SQLite database for saved build runs and parsed diagnostics, SharedPreferences (MODE_PRIVATE) for Day/Night theme and UI preferences, and Android Storage Access Framework (ACTION_OPEN_DOCUMENT and ACTION_CREATE_DOCUMENT) for importing .log/.txt files and exporting diagnostic reports with zero broad storage permissions and atomic temp file handling in filesDir.

## Permissions & Rationale
- `android.permission.POST_NOTIFICATIONS` (minSdk 33): Optional runtime notification on Android 13+ to report completion of large SAF diagnostic report exports.

## Known Limitations (Honest Scope)
- This assistant cannot directly access or download GitHub Actions run 52542131016; you must paste the failing error log text or upload a screenshot to receive a targeted bug fix.
- The generated APK spec works strictly offline and does not include INTERNET permission, GitHub OAuth, or live CI API polling.
- No CI Gradle build or physical Android device verification has been executed yet; build compilation and runtime behavior must be verified via GitHub Actions assembleDebug and device testing.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
