# MP3 Cut & Join Pro (v1.0.4)

Generated from scratch by **Nice App Factory AI Agent** (`com.mp3studio.cutjoinpro`).

## Summary
Fast, stable standalone Kotlin MP3 Cutter and Joiner (v1.2.0 bug-fix release) engineered for large audio files using 64KB chunked streaming buffers, dual Local Storage File Picker (OEM null-safe MediaStore Audio Browser + SAF persistable URIs), lossless MP3 frame-sync cutting with ID3v2/VBR Xing repair, honest native MediaCodec AAC/M4A re-encoding for fades/crossfades/mismatched joins, Media3 preview playback, valid Scoped Storage MediaStore atomic writes, Android 14/15-safe WorkManager exports, and resilient Room diagnostics.

## Features
- Fixed 5-tab Material 3 Bottom Navigation (Audio Studio, Cut Audio, Join Audio, Saved Library, Settings) with Local File Picker and Export Logs as proper back-stack screens to eliminate tab overflow
- Fixed Scoped Storage RELATIVE_PATH crash by replacing invalid Audio/MP3CutPro with valid Music/MP3CutPro, Podcasts/MP3CutPro (MediaStore.Audio.Media) and Download/MP3CutPro (MediaStore.Downloads on API 29+)
- Dual Local Storage File Picker with OEM null-safe folder parsing and expanded MIME filter (audio/mpeg, audio/mp3, audio/x-mpeg, plus .mp3 suffix check) alongside SAF ACTION_OPEN_DOCUMENT persistable URIs
- Honest audio export engine eliminating fake MP3 encoder crashes: Lossless 64KB chunked MP3 Stream Copy for cuts/compatible joins, and native MediaCodec/MediaMuxer AAC-LC (.m4a) re-encoding for Fade, Crossfade, Volume Match, and mismatched sample rates
- Large-file Cut Audio supporting HH:MM:SS and MM:SS timestamps for 2+ hour tracks, strict validation (0 <= startMs < endMs <= durationMs, min 1000ms), live duration/size/free-space readout, and Media3 clipping preview
- Multi-file Join Audio with sampleRateHz and channelCount compatibility guard that warns before fast concatenating mismatched MP3s and automatically suggests safe AAC/M4A re-encode
- Android 14/15 WorkManager fix declaring foregroundServiceType (dataSync / mediaProcessing) plus POST_NOTIFICATIONS runtime check and in-app progress banner fallback
- Safe sharing architecture: shares MediaStore outputs directly via content:// URI + FLAG_GRANT_READ_URI_PERMISSION and reserves FileProvider strictly for internal diagnostic log files
- One-tap orphaned IS_PENDING=1 MediaStore draft and temp cache cleaner plus MediaStore write self-test and externally deleted file rescan
- Consistent Room v2 dashboard/log counts, smart Export Logs retry routing (Cut Audio vs Join Audio vs Local File Picker on ERR_SAF_PERMISSION), and NonCancellable failure writes with explicit error codes

## Built-in Tools
- Kotlin 2.0
- Material 3 Components
- AndroidX Media3 ExoPlayer
- Local Storage File Picker (Null-Safe MediaStore Browser)
- Storage Access Framework (SAF) Single & Multi File Picker
- Scoped Storage Writer (MediaStore.Audio & Downloads IS_PENDING Safe)
- Runtime Permissions (READ_MEDIA_AUDIO, READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE API<=28, POST_NOTIFICATIONS)
- MP3 Frame-Sync & ID3v2/VBR Xing Header Engine (64KB Streaming)
- Native MediaCodec + MediaMuxer AAC/M4A Fallback (Fade/Crossfade/Mismatch)
- Room SQLite Storage (v2 Explicit Migration)
- WorkManager Background Processing (API 34/35 foregroundServiceType)
- Orphaned IS_PENDING=1 & Temp Cache Cleaner
- Diagnostic Export & Failed Log Viewer
- MediaStore Direct Content URI Share & FileProvider Report Share
- StatFs Free-Space Pre-Check
- Live Search
- Day/Night Theme Switch

## Enabled Plugins
- **Media3 ExoPlayer & Audio Session** (Apache-2.0)
- **Room SQLite Persistence** (Apache-2.0)
- **Notification Controls** (Apache-2.0)

## Build APK on GitHub Actions
Push this folder to a GitHub repository. The included `.github/workflows/build-android-apk.yml` workflow compiles and uploads `MP3-Cut---Join-Pro-v1.0.4-debug-apk` automatically.
