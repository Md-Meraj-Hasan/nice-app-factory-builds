# MP3 Editor Studio — Delivery & Quality Report

- **Package:** `com.nicefactory.mp3editorstudio`
- **Supported Android Versions:** API 24–35
- **Sections Generated:** Home, Import, Editor, Effects, Preview, Export, Settings

## Storage Strategy
Uses Android Storage Access Framework (OpenDocument, OpenMultipleDocuments, OpenDocumentTree, CreateDocument) with persistable URI grants plus MediaStore.Audio.Media scanning for real device audio listing — no broad MANAGE_EXTERNAL_STORAGE.

## Permissions & Rationale
- `android.permission.READ_MEDIA_AUDIO` (minSdk 33): Allows browsing real local MP3/WAV/M4A files via MediaStore on Android 13+.
- `android.permission.READ_EXTERNAL_STORAGE` (maxSdk 32): Legacy audio read access for Android 7–12 only (maxSdkVersion=32).
- `android.permission.POST_NOTIFICATIONS` (minSdk 33): Shows playback/export status notifications on Android 13+.
- `android.permission.FOREGROUND_SERVICE`: Supports continuous audio playback when app is minimized.
- `android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK` (minSdk 34): Required on Android 14+ for Media3 PlaybackService.

## Known Limitations (Honest Scope)
- Mp3FrameProcessor handles lossless frame-sync cutting & joining for MP3 files only — WAV/M4A/AAC transcoding, fade-in/out DSP rendering, and bitrate re-encoding require adding Media3 Transformer or FFmpegKit.
- Real-time zoomed PCM waveform visualization requires a native amplitude decoder hooked to waveformCanvasSlot.
- Physical SD card writes, background notification controls, and real 500 MB+ device latency MUST be verified on an actual Android phone before production release.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
