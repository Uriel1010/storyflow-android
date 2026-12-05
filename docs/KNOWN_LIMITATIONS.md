# Beta status and known limitations

## What is verified

- The application builds, its 13 pure segment/offset tests pass, and Android lint completes without errors.
- Earlier physical-device development checks exercised a full export, a selected export batch, incoming video shares and an end-based offset.
- The offset-preview freeze was reproduced: the cut plan created a new ExoPlayer while the visible TextureView remained attached to the old player. The binding and explicit preview restart were corrected.

## What remains open

The final repeated-playback regression matrix was interrupted. A post-fix frame was recovered, but the second capture needed to confirm continued motion was incomplete. End-based changes, repeated changes, unchanged-setting replay and lifecycle interactions require fresh device regression. The initial public release is a **beta**, not a production or app-store certification.

Additional boundaries:

- Preview/export codec support depends on the phone. DRM is unsupported; HDR/HEVC and unusual audio formats are not universally verified.
- Millisecond input does not guarantee frame-exact output on every source. Encoding can change quality, size, color or duration slightly. There is no lossless-remux guarantee.
- Export is foreground-only: keep the app open. There is no foreground service or resumable background-job system.
- Cancellation/error rollback is best effort; process death can leave cache files or pending gallery entries.
- There is a 10,000-part safety bound and enough free space is required for all outputs plus one temporary clip.
- The app accepts one input video at a time. Incoming `ACTION_SEND_MULTIPLE` is not registered.
- Some gallery/file providers return non-seekable or cloud-only streams; download locally if a share cannot be opened.
- Destination apps can limit multi-file sharing or reorder files.
- Tablet/landscape, large text, TalkBack, all themes/states and all sender apps have not received a complete device matrix.
- The interface is English LTR, including on RTL-configured phones. There is no localized UI or in-app camera flow.

Report reproducible issues through the issue template. Use a small synthetic or non-sensitive sample instead of a personal recording.
