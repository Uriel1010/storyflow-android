# StoryFlow for Android

Turn a long video into the stories you actually want to share. Watch the planned cuts, keep the useful ones, and export them on your device.

**Beta · Android 10 or newer · No account, ads, watermark, or Internet permission**

[Download the signed APK](https://github.com/Uriel1010/storyflow-android/releases/tag/v1.4.1-beta.1) · [User guide](docs/USER_GUIDE.md) · [Build from source](docs/DEVELOPMENT.md) · [Known limitations](docs/KNOWN_LIMITATIONS.md)

## Install

1. Open [Releases](https://github.com/Uriel1010/storyflow-android/releases) and download the `.apk` attachment. GitHub's source-code ZIP is not an installable app.
2. Open the APK on your phone. If Android asks, allow installation from the browser or file manager you used. You can revoke that allowance afterward.
3. Launch **StoryFlow**, or select a video in Gallery/Photos and choose **Share → StoryFlow**.

Release files include `SHA256SUMS.txt`; verify the download as described in the [user guide](docs/USER_GUIDE.md#verify-a-download).

**Coming from an early debug prototype?** The public APK uses a dedicated release signing key. Android will reject an update over an older debug-signed app with the same package ID. Uninstall that prototype first, then install the release. Exported gallery videos remain, but uninstalling removes app-local preferences/cache. New source builds use a separate `.debug` package.

## How it works

**Choose or share a video → review stories → Keep selected clips → Export → Share**

- Videos open directly into a story-style player with next/previous buttons and tap-to-skip regions.
- **Edit** opens one sheet for the cut direction, offset, and clip length.
- **Keep** marks the current clip. The floating **Export N** action saves only the selected clips.
- The list icon opens an optional list with exact source timestamps.
- Main screens do not scroll vertically; a long clip list does.
- Exported MP4 files appear in **Movies/StoryFlow**. Keep the app open during export.

## Offsets, without guesswork

An offset skips material at the chosen edge. For a **65-second** video split into **15-second** clips:

| Setting | Skipped material | Preview starts with |
| --- | --- | --- |
| From start, offset 10s | First 10 seconds | 00:10–00:25 |
| From end, offset 10s | Last 10 seconds | 00:40–00:55, then earlier clips |

The end-based plan keeps its short remainder at the beginning. Exports always follow the original chronological order, even when you review backward. Offsets accept up to three decimal places, such as `10.321` seconds. Changing the cut plan clears the previous selection.

## Privacy

Video processing is local. StoryFlow has no account system, analytics integration, or Internet permission. It reads the video you select/share and writes exports to your gallery. Sharing exported files uses Android's system share sheet; the destination app controls what happens afterward. See the [privacy notes](docs/PRIVACY.md).

## Beta status

Builds, lint, and **13 segment-planning tests** pass. Earlier development-device checks exercised full and selected exports, incoming video shares, and edge offsets. A reported freeze after changing the offset was reproduced and its player/surface binding was fixed. The final repeated-playback regression matrix was interrupted and is **not claimed as completed**. See [verification and limitations](docs/KNOWN_LIMITATIONS.md).

This is an independent open-source video utility. It is not affiliated with Cubetix, Instagram, WhatsApp, or any other social platform. No proprietary app binaries, decompiled code, private videos, or investigation captures are included.

## Development

```sh
git clone https://github.com/Uriel1010/storyflow-android.git
cd storyflow-android
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Use `gradlew.bat` on Windows. Install JDK 21 and Android SDK Platform 37 first. See [development](docs/DEVELOPMENT.md), [release signing](docs/RELEASING.md), and [contribution guidelines](CONTRIBUTING.md).

## License

[MIT](LICENSE) for this project. Dependencies retain their own licenses; see [third-party notices](THIRD_PARTY_NOTICES.md).
