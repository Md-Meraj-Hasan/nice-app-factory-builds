# MP3 Cut & Join Pro — Changelog

## v1.0.4 (build 5) — 2026-12-19
- **Request:** locat storage opne nhi ho rha hai , local staorage share nhi ho rha hai iss apk se
- **Summary:** MP3 Cut & Join Pro ko v1.3.0 mein update kiya gaya hai: Local Storage picker open na hone (Android 11-15 package visibility, OEM SAF crash, permission flow) aur local audio files share na hone (FileUriExposedException, missing ClipData/FLAG_GRANT_READ_URI_PERMISSION, FileProvider paths) ki dono bugs fix kar di gayi hain.
- **Areas:** Screens, Code, Manifest

## v1.0.3 (build 4) — 2026-12-19
- **Request:** iss apk me problem ko dekh kar isko theek kijiye
- **Summary:** MP3 Cut & Join Pro APK me 8 critical bugs/issues identify karke fix kiye gaye: (1) Bottom navigation 7-tab overflow ko 5 primary tabs + 2 secondary screens me fix kiya, (2) Invalid Scoped Storage path 'Audio/MP3CutPro' ko valid 'Podcasts/MP3CutPro' + proper MediaStore collection mapping se replace kiya, (3) Fake MP3 re-encode crash risk hata kar Lossless MP3 Stream Copy vs Native MediaCodec AAC/M4A encoding clear kiya, (4) Audio Studio aur Export Logs ke mismatched stats fix kiye (Saved: 15, Failed: 3), (5) Cut Audio me 2+ hour files ke liye HH:MM:SS format aur strict range validation add kiya, (6) Join Audio me sample-rate/channel mismatch check card add kiya, (7) Android 14/15 WorkManager foregroundServiceType & stuck IS_PENDING=1 cleanup tool add kiya, (8) Export Logs smart retry routing + MediaStore content:// share vs FileProvider crash fix kiya.
- **Areas:** Screens, Code, Manifest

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
