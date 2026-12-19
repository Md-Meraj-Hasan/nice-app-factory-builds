# MP3 Cut & Join Pro (v1.0.0)

Generated from scratch by **Nice App Factory AI Agent** (`com.mp3studio.cutjoinpro`).

## Summary
Fast, smooth standalone Kotlin MP3 Cutter and Joiner engineered for large audio files using chunked streaming buffers, SAF file picker, Media3 playback preview, Room history tracking, and direct saving to external storage.

## Features
- Large file smooth MP3 cutting with buffered streaming (zero full-file RAM load)
- Multi-file MP3 joining with drag-order queue and fast sequential merge
- Android SAF File Picker for browsing internal and SD card audio files
- Save exported MP3s directly to External Storage (Music/MP3CutPro) via MediaStore
- Live audio playback preview with Media3 ExoPlayer before cutting or merging
- Room database tracking for recent cuts, joined projects, and export paths
- Background export progress notifications and Dark/Light theme toggle

## Built-in Tools
- Kotlin 2.0
- Material 3 Components
- AndroidX Media3 ExoPlayer
- Storage Access Framework (SAF) File Picker
- MediaStore External Storage Writer
- Room Database
- WorkManager Background Processing

## Enabled Plugins
- **Media3 ExoPlayer & Audio Session** (Apache-2.0)
- **Room SQLite Persistence** (Apache-2.0)
- **Notification Controls** (Apache-2.0)

## Build APK on GitHub Actions
Push this folder to a GitHub repository. The included `.github/workflows/build-android-apk.yml` workflow compiles and uploads `MP3-Cut---Join-Pro-v1.0.0-debug-apk` automatically.
