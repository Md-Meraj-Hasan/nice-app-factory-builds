# NICE MP3 EDITOR — Delivery & Quality Report

- **Package:** `com.nice.mp3editor`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Home, Import, Editor, Effects, Preview, Export, Recording, Converter, Projects, Storage, Settings

## Storage Strategy
Strict Scoped Storage with zero broad storage permissions. Uses Android SAF (ACTION_OPEN_DOCUMENT for single/multiple audio, ACTION_OPEN_DOCUMENT_TREE with takePersistableUriPermission for workspace/export/backup folders on Internal, SD Card, or USB storage), MediaStore queries for device audio discovery, MediaStore Music/NiceMP3Editor/ publishing for shared exports, and app-specific internal storage for temporary working buffers and cache. Never hardcodes /storage/emulated/0 paths or deletes original imported files.

## Permissions & Rationale
- `android.permission.READ_MEDIA_AUDIO` (minSdk 33): Scans device audio library via MediaStore on Android 13+ without accessing unrelated photos or videos.
- `android.permission.READ_EXTERNAL_STORAGE` (maxSdk 32): Legacy read access required only on Android 12 and below to scan MediaStore audio files; superseded by READ_MEDIA_AUDIO on API 33+.
- `android.permission.POST_NOTIFICATIONS` (minSdk 33): Displays progress and completion notifications for background audio export, cut, join, and import tasks on Android 13+.
- `android.permission.RECORD_AUDIO` (minSdk 24): Requested strictly on demand when the user starts recording in the Recording Studio; gracefully handles denial with clear feedback.
- `android.permission.FOREGROUND_SERVICE` (minSdk 28): Keeps long-running streaming audio operations reliable when the user switches apps or locks the screen.
- `android.permission.WAKE_LOCK` (minSdk 24): Prevents CPU sleep during active Media3 playback or streaming MP3 cut/join exports.

## Known Limitations (Honest Scope)
- Streaming MP3 Cut (mp3_cut_export) and MP3 Join (mp3_join_export) perform real frame-sync byte streaming on MPEG MP3 files without re-encoding; joining MP3 files with mismatched sample rates or bitrates can cause playback glitches without a transcoding library.
- Advanced DSP effects (Noise Reduction, Noise Gate, Distortion, Chorus, Stereo Width, Reverb, Echo, Compressor, Limiter, Pitch/Speed shift, Reverse, Vocal/Music real-time multi-track sample mixing) require integrating a native C++/DSP engine (e.g., Oboe, TarsosDSP, or Superpowered) beyond stock Android Media3/MediaCodec.
- Cross-format encoding/conversion to MP3, FLAC, OGG, or WMA decoding requires bundling an external codec suite such as LAME or a legally reviewed FFmpegKit build (noting GPL/LGPL licensing and APK size impact per ABI).
- Waveform peak rendering for multi-hour audio files and real-time AudioRecord level metering with pause/resume AAC/WAV capture require background MediaExtractor/MediaCodec streaming buffers tested on physical hardware.
- Full QA verification across SD Card/USB SAF disconnection, low-storage recovery, permission revocation, and APK signing/build logs must be executed on physical Android devices and via Gradle/GitHub Actions CI.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
