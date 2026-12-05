# User guide

## Pick a video

Launch StoryFlow and tap **Choose a video**, or select one video in your gallery, Photos, a messaging app, or a file manager and choose **Share → StoryFlow**. One source video is handled at a time. If a sender hides StoryFlow from its first row, open the full Android share list.

The sender must provide a readable video URI. A generic file share is accepted only if Android can actually read a video track from it. Cloud-only items may need downloading first. No library-wide storage permission is requested.

## Find the moment

The video opens as planned stories. Tap the left/right sides of the video, or use the previous/next buttons. The center play button pauses/resumes. The header shows your position and how many clips you have kept. The timestamps below the video are absolute source times.

Tap **Edit** to open the cutting sheet:

| Control | Meaning |
| --- | --- |
| From start | Begin after the start-edge offset and review forward. |
| From end | Stop before the end-edge offset and review from the last clip backward. Each individual clip still plays normally. |
| Offset (seconds) | Skip this much material at the selected edge. `0` keeps that edge; `10.321` means 10 seconds and 321 milliseconds. |
| Clip length (s) | Length of full clips, as a positive whole number. Presets are 15, 30 and 60 seconds. |
| Preview from here | Apply the plan and begin reviewing near the chosen edge. |

The sheet displays the calculated source timestamp before you apply. Invalid offsets that would leave no video are disabled. With end-based cutting, the short remainder is at the beginning rather than the end. Changing the plan clears the old clip selection.

**Example:** a 65-second video, 15-second clips, From end + 10 seconds. The last 10 seconds are excluded. The clips are 00:00–00:10, 00:10–00:25, 00:25–00:40 and 00:40–00:55; review starts with the last one. This does not reverse the video or the export order.

## Keep and export

Tap **Keep** for a useful clip; tap **Kept** again to deselect it. **Export N** appears once at least one clip is selected. The list icon opens exact timestamps, selection checkboxes, and Select all. Reviewing the list is optional.

Export writes H.264/AAC MP4 files to **Movies/StoryFlow**, using ordered filenames. Source files are not modified. Selected clips are saved in chronological source order even when you reviewed backward.

Keep StoryFlow open until export finishes. Cancellation attempts to remove that batch's partial outputs. If Android kills the process, cleanup cannot be guaranteed. Export needs free space for the batch plus one temporary clip.

The success screen offers **Share stories**, **Back to clips**, and another video. Android and the destination app determine whether multiple files are supported and whether their order is preserved.

## Verify a download

Download the APK and `SHA256SUMS.txt` from the same GitHub release.

Linux/macOS with `sha256sum` installed:

```sh
sha256sum -c SHA256SUMS.txt
```

Windows PowerShell:

```powershell
Get-FileHash .\StoryFlow-1.4.1-beta.1.apk -Algorithm SHA256
```

Compare the complete hash with `SHA256SUMS.txt`. The project's public signing certificate is in [release-signing-certificate.pem](release-signing-certificate.pem); APK-signature verification is documented in [Releasing](RELEASING.md).

## Troubleshooting

- **App not installed / signatures differ:** uninstall the old experimental debug build before installing the signed release. Never uninstall to fix a normal same-signer upgrade without considering your app-local data.
- **Video will not open:** try a downloaded local MP4, confirm the sender granted read access, or use Choose a video. Codec support depends on your phone. Protected media is unsupported.
- **Preview freezes after editing:** the player-binding fix is included, but its final device regression matrix remains open. See [known limitations](KNOWN_LIMITATIONS.md) and include reproducible steps in a bug report; do not attach private media.
- **No export button:** keep at least one story first.
- **Exports missing from a gallery app:** look in the system Files app under Movies/StoryFlow and allow the gallery time to refresh.
- **Export fails:** check free storage and try a shorter, conventional SDR MP4. The app reports codec/storage errors without uploading your file.
