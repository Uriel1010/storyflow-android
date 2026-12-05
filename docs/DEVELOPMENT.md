# Development

## Requirements

- JDK 21 (the Android Studio bundled JDK is suitable).
- Android SDK Platform 37 and Build Tools 37.0.0.
- Android SDK command-line tools/platform tools for local builds and device checks.
- Android 10/API 29 or newer for running the app.

The checked-in wrapper selects Gradle 9.4.1 with an official distribution checksum. Plugin/library versions are pinned in the Gradle scripts. Do not replace the wrapper with a globally installed Gradle version without testing the upgrade.

Set `ANDROID_HOME` to your SDK directory, or create an **untracked** `local.properties`:

```properties
sdk.dir=/absolute/path/to/Android/Sdk
```

Android Studio can create this file. On Windows, escape the drive colon in a Java property (`C\:/...`). Never commit a machine-specific SDK path.

## Build and check

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./gradlew :app:assembleRelease
python3 scripts/check-public-tree.py
```

Use `gradlew.bat` on Windows. On Unix, `chmod +x gradlew` if your checkout lost its executable bit. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. Debug uses application ID `com.uriel.storyflow.debug`; release uses `com.uriel.storyflow`.

Without signing environment variables, a local release build is **unsigned**. A public installable APK requires the [release signing steps](RELEASING.md). Signing secrets are not needed for tests, lint, or debug builds.

Reports are under `app/build/reports/`; they are not source files and must not be committed. The CI workflow runs debug/release assembly, the 13 local tests, and lint; it uploads the debug APK and test/lint reports as short-lived workflow artifacts.

## Source map

| Area | Responsibility |
| --- | --- |
| `MainActivity.kt` | Android picker, incoming shares, URI grants and top-level UI state observation. |
| `EditorViewModel.kt` | Metadata loading, cut settings, export orchestration, queued shared input. |
| `export/SegmentPlanner.kt` | Pure, chronological segment planning and start/end offset validation. |
| `StoryReviewScreen.kt` | Media3 preview, per-clip playback, lifecycle and video-surface ownership. |
| `CutSettingsSheet.kt` | Direction, offset and clip-length controls with exact boundary feedback. |
| `EditorScreen.kt` | Primary story flow, optional list, selection and success routing. |
| `export/VideoExporter.kt` | Sequential Media3 export, pending MediaStore writes and rollback. |
| `StoryControls.kt`, `AppIcons.kt`, `StoryFlowTheme.kt` | Reusable native controls, original vectors and semantic colors. |

State flows from the ViewModel into Compose. Exports use app context and scoped coroutines; Transformer operations stay on its main looper, and file copies run on IO.

## Playback invariants

- A new player must receive a **new/bound TextureView**. Retaining AndroidView's old factory binding when an offset changes caused the reported frozen image.
- Applying settings advances a preview revision even if the values are unchanged. Preview from here is an explicit restart request.
- Dismissing settings resumes only a previously playing preview. Backgrounding pauses it.
- End-based review begins at the tail and moves backward between clips. Export order remains chronological.
- Selection indices must be cleared when the cut plan changes.

## Manual device regression checklist

Use non-private test media. This checklist is required before promoting the beta to a stable release; it is not a claim that all checks have passed.

1. Import a local video and share one into a cold and warm app instance, including a generic-file MIME type.
2. Change offset repeatedly from both edges; confirm **visible moving frames**, not only progress bars.
3. Apply identical settings; cancel the settings sheet while playing and while paused.
4. Cross multiple clip boundaries in each review direction, then navigate manually.
5. Keep non-adjacent clips, export, and verify content identity, source boundaries, audio sync and order.
6. Cancel export; check partial-output cleanup. Exercise low storage and unsupported codecs.
7. Rotate, background/return, reopen from a share, increase text size and enable TalkBack.
8. Check light/dark themes, a small phone, a tablet, and landscape.

Do not post device serials, pairing codes, personal paths, private videos or unredacted logs in issues.
