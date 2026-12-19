# MP3 Cut & Join Pro (v1.0.5)

Generated from scratch by **Nice App Factory AI Agent** (`com.mp3studio.cutjoinpro`).

## Summary
Fast, stable standalone Kotlin MP3 Cutter and Joiner (v1.3.0 storage-open & share bug-fix release) engineered for large audio files using 64KB chunked streaming buffers, resilient Local Storage File Picker (OEM null-safe MediaStore + 3-tier SAF/GET_CONTENT/Tree fallback + <queries> visibility), safe content:// & FileProvider sharing with ClipData read grants, lossless MP3 frame-sync cutting with ID3v2/VBR Xing repair, honest native MediaCodec AAC/M4A re-encoding, Media3 preview playback, Scoped Storage atomic writes, Android 14/15-safe WorkManager exports, and Room v3 diagnostics.

## Features
- Fixed Local Storage Not Opening bug across Android 10-15 and OEM ROMs (MIUI/HyperOS/ColorOS/OneUI) via AndroidManifest <queries> declarations and ActivityNotFoundException-safe 3-tier picker fallback (ACTION_OPEN_DOCUMENT -> ACTION_GET_CONTENT audio/* -> ACTION_GET_CONTENT */* + ACTION_OPEN_DOCUMENT_TREE)
- Added explicit Grant Storage Permission / Open App Settings button for permanently denied READ_MEDIA_AUDIO (API 33+) and READ_EXTERNAL_STORAGE (API 26-32), plus direct Open Saved Folder in Files App shortcut
- Fixed Local Storage Share Not Working bug by eliminating raw file:// paths (no FileUriExposedException), attaching ClipData.newRawUri + FLAG_GRANT_READ_URI_PERMISSION on both Intent and Intent.createChooser, matching exact MIME types (audio/mpeg for .mp3, audio/mp4 for .m4a), and adding safe FileProvider cache-copy fallback for transient OEM/SAF URIs
- Added direct Share Selected Local Audio button inside Local File Picker and Multi-File Share (ACTION_SEND_MULTIPLE) inside Saved Library
- Fixed 5-tab Material 3 Bottom Navigation (Audio Studio, Cut Audio, Join Audio, Saved Library, Settings) with Local File Picker and Export Logs as proper back-stack screens
- Valid Scoped Storage RELATIVE_PATH mapping: Music/MP3CutPro, Podcasts/MP3CutPro (MediaStore.Audio.Media) and Download/MP3CutPro (MediaStore.Downloads on API 29+) with atomic IS_PENDING=1 commits
- Honest audio export engine: Lossless 64KB chunked MP3 Stream Copy for cuts/compatible joins, and native MediaCodec/MediaMuxer AAC-LC (.m4a) re-encoding for Fade, Crossfade, Volume Match, and mismatched sample rates
- Large-file Cut Audio supporting HH:MM:SS and MM:SS timestamps, strict validation, live duration/size/free-space readout, and Media3 clipping preview
- Multi-file Join Audio with sampleRateHz and channelCount compatibility guard preventing distorted fast-concat outputs
- Android 14/15 WorkManager fix with foregroundServiceType, POST_NOTIFICATIONS runtime check, orphaned IS_PENDING=1 cleaner, Room v3 diagnostics, and Storage Open/Write/Share self-test

## Built-in Tools
- Kotlin 2.0
- Material 3 Components
- AndroidX Media3 ExoPlayer
- Android 11-15 <queries> Package Visibility (Picker & Share)
- Resilient Local Storage Picker (SAF + GET_CONTENT + Folder Tree Fallback)
- Safe Audio Share Engine (Content URI + ClipData + FileProvider Fallback)
- FileProvider Multi-Root XML (cache, files, external, external-files)
- Scoped Storage Writer (MediaStore.Audio & Downloads IS_PENDING Safe)
- Runtime Permissions + App Info Settings Redirect
- MP3 Frame-Sync & ID3v2/VBR Xing Header Engine (64KB Streaming)
- Native MediaCodec + MediaMuxer AAC/M4A Fallback (Fade/Crossfade/Mismatch)
- Room SQLite Storage (v3 Explicit Migration)
- WorkManager Background Processing (API 34/35 foregroundServiceType)
- Orphaned IS_PENDING=1 & Temp Cache Cleaner
- Diagnostic Export & Failed Log Viewer
- StatFs Free-Space Pre-Check
- Live Search
- Day/Night Theme Switch

## Enabled Plugins
- **Media3 ExoPlayer & Audio Session** (Apache-2.0)
- **Room SQLite Persistence** (Apache-2.0)
- **Notification Controls** (Apache-2.0)

## Build APK on GitHub Actions
Push this folder to a GitHub repository. The included `.github/workflows/build-android-apk.yml` workflow compiles and uploads `MP3-Cut---Join-Pro-v1.0.5-debug-apk` automatically.
