# MP3 Cut & Join Pro — Changelog

## v1.0.2 (build 3) — 2026-12-19
- **Request:** MP3 APK KA ALL LOGIC AND TOOLS KO ADD KIJIYE AUR STORAGE SETUP SAHI KIJIYE LOCAL STORAGE FILE PICKER ALLOW KIJIYE
- **Summary:** MP3 Cut & Join Pro mein complete MP3 cutting/joining logic aur tools add kiye gaye, Scoped Storage + MediaStore + legacy fallback setup ko sahi kiya gaya, aur naya Local Storage File Picker (MediaStore Audio Browser + SAF Multi-Pick + Runtime Permissions) screen joda gaya hai.
- **Areas:** Screens, Code, Manifest

## v1.0.1 (build 2) — 2026-12-19
- **Request:** fix issue failed log
- **Summary:** Fixed failed export logging crashes and silent error drops by making ExportHistory.externalUri nullable, adding structured errorCode/diagnosticLog/retryCount columns, wrapping WorkManager MediaStore rollback logging in a NonCancellable transaction, and adding a dedicated Export Logs screen to inspect, filter, share, and retry failed logs.
- **Areas:** Screens, Code, Manifest

## v1.0.0 (build 1) — 2026-12-19
- **Request:** check and fix issue
- **Summary:** Audited the MP3 Cut & Join Pro spec and fixed missing SDK config, incorrect Room column types, missing architectureNotes, notification permission handling, MediaStore IS_PENDING export safety, SAF timestamp/fade validation, and ExoPlayer lifecycle issues while keeping all 5 screens, 3 tables, and plugins intact.
- **Areas:** Screens, Code, Manifest

## v1.0.0 (build 1) — 2026-12-19
- **Request:** ek mp3 cutter and joinner apk banaoa jo big file par bhi smooth working kre aur file picker and file ko external storage me save kre
- **Summary:** MP3 Cut & Join Pro standalone Android Kotlin app design aur generate kiya gaya hai, jo large MP3 files ko smooth chunked streaming ke saath cut/join karta hai, SAF file picker support karta hai, aur output ko external storage (Music/MP3CutPro) me save karta hai.
- **Areas:** Screens, Code, Gradle, Manifest
