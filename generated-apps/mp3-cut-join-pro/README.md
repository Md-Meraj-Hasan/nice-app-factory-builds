# MP3 Cut & Join Pro (v1.0.2)

Generated from scratch by **Nice App Factory AI Agent** (`com.mp3studio.cutjoinpro`).

## Summary
Fast, smooth standalone Kotlin MP3 Cutter and Joiner engineered for large audio files using chunked 64KB streaming buffers, SAF file picker, Media3 playback preview, resilient Room export/failed-log diagnostics, atomic MediaStore saving to external storage, and safe WorkManager background exports.

## Features
- Large file smooth MP3 cutting with 64KB buffered streaming (zero full-file RAM load) and atomic MediaStore IS_PENDING commit
- Multi-file MP3 joining with drag-order queue, ID3v2/VBR header stripping, and fast sequential merge
- Android SAF File Picker with persistable URI permissions and strict audio/mpeg validation
- Save exported MP3s directly to External Storage (Music/MP3CutPro) via MediaStore with automatic duplicate filename handling
- Live audio playback preview with Media3 ExoPlayer and automatic lifecycle release on background/destroy
- Resilient Room export logging with nullable externalUri, errorCode, diagnosticLog, retryCount, and NonCancellable failure writes
- Dedicated Export & Failed Logs viewer to search, filter, share diagnostic reports, clear resolved errors, and retry failed jobs
- StatFs free-space pre-check before export and structured error mapping for SAF revoked permission, disk full, and invalid frame errors
- WorkManager background export notifications with Android 13+ POST_NOTIFICATIONS permission check and Dark/Light theme toggle

## Built-in Tools
- Kotlin 2.0
- Material 3 Components
- AndroidX Media3 ExoPlayer
- Storage Access Framework (SAF) File Picker
- MediaStore External Storage Writer (IS_PENDING safe writes)
- Room SQLite Storage
- WorkManager Background Processing
- Diagnostic Export & Failed Log Viewer
- Live Search
- Day/Night Theme Switch
- Share/Export
- Runtime Permissions (POST_NOTIFICATIONS)

## Enabled Plugins
- **Media3 ExoPlayer & Audio Session** (Apache-2.0)
- **Room SQLite Persistence** (Apache-2.0)
- **Notification Controls** (Apache-2.0)

## Build APK on GitHub Actions
Push this folder to a GitHub repository. The included `.github/workflows/build-android-apk.yml` workflow compiles and uploads `MP3-Cut---Join-Pro-v1.0.2-debug-apk` automatically.
