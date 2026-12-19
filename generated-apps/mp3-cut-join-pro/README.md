# MP3 Cut & Join Pro (v1.0.3)

Generated from scratch by **Nice App Factory AI Agent** (`com.mp3studio.cutjoinpro`).

## Summary
Fast, smooth standalone Kotlin MP3 Cutter and Joiner engineered for large audio files using chunked 64KB streaming buffers, dual Local Storage File Picker (MediaStore Audio Browser + SAF document picker with persistable URIs), MP3 frame-sync cutting & ID3v2/VBR Xing header repair, Media3 playback preview, atomic Scoped Storage MediaStore saving, WorkManager background exports, and resilient Room diagnostics.

## Features
- Dual Local Storage File Picker allowing instant browsing of device MP3s via MediaStore folders (Music, Downloads, Recordings, All) plus SAF ACTION_OPEN_DOCUMENT single and multi-file picker with persistable URI permissions
- Complete Android storage setup supporting Scoped Storage (API 29-35) via MediaStore IS_PENDING atomic commits to Music/MP3CutPro, Download/MP3CutPro, or Audio/MP3CutPro plus safe legacy storage fallback for API 26-28
- Large file smooth MP3 cutting with 64KB buffered streaming (zero full-file RAM load), MP3 frame-sync boundary alignment, live duration/size calculator, trim reset, and optional fade re-encode mode
- Multi-file MP3 joining with drag-order queue, queue clear tool, automatic ID3v2 duplicate stripping, VBR Xing/LAME header rebuild toggle, and fast sequential merge or crossfade/volume-match re-encode
- Live audio playback preview with Media3 ExoPlayer, verified ContentResolver URI check, and automatic lifecycle release on background/destroy
- Storage health setup tools: runtime permission status banner, one-tap storage write access self-test, MediaStore library rescan for externally deleted files, and automatic partial/temp cache cleanup
- Resilient Room export logging with nullable externalUri, errorCode, diagnosticLog, retryCount, and NonCancellable failure writes inside export_history
- Dedicated Export & Failed Logs viewer to search, filter, share redacted diagnostic reports via FileProvider/ACTION_SEND, clear resolved errors, and retry failed jobs
- StatFs free-space pre-check before every export with automatic duplicate filename numbering (_1, _2) and structured error mapping for SAF revoked permission, disk full, and invalid MP3 frame errors
- WorkManager background export notifications with Android 13+ POST_NOTIFICATIONS permission check, in-app progress banner fallback, and Dark/Light theme toggle

## Built-in Tools
- Kotlin 2.0
- Material 3 Components
- AndroidX Media3 ExoPlayer
- Local Storage File Picker (MediaStore Audio Browser)
- Storage Access Framework (SAF) Single & Multi File Picker
- Scoped Storage & MediaStore External Writer (IS_PENDING Safe Writes)
- Runtime Permissions (READ_MEDIA_AUDIO, READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE API<=28, POST_NOTIFICATIONS)
- MP3 Frame-Sync & ID3v2/VBR Xing Header Engine (64KB Streaming)
- Room SQLite Storage
- WorkManager Background Processing
- Diagnostic Export & Failed Log Viewer
- FileProvider Safe Share/Export
- StatFs Free-Space Pre-Check
- Live Search
- Day/Night Theme Switch

## Enabled Plugins
- **Media3 ExoPlayer & Audio Session** (Apache-2.0)
- **Room SQLite Persistence** (Apache-2.0)
- **Notification Controls** (Apache-2.0)

## Build APK on GitHub Actions
Push this folder to a GitHub repository. The included `.github/workflows/build-android-apk.yml` workflow compiles and uploads `MP3-Cut---Join-Pro-v1.0.3-debug-apk` automatically.
