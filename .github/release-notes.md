## Install

Download the attached `StoryFlow-<version>.apk`, open it on Android 10+, and follow Android's installation prompt. `SHA256SUMS.txt` verifies the download. The PEM file is the public release signing certificate.

An older debug prototype has a different signature and must be uninstalled before installing this release. New source debug builds use a separate `.debug` package.

## Beta verification boundary

The source builds, planner tests and lint pass. Development-device checks exercised exports, incoming shares and offsets. The offset player/surface fix is included, but the final repeated-playback device regression matrix is still open. Read `docs/KNOWN_LIMITATIONS.md` before relying on codec/device compatibility or frame-exact output.

No private test media, device identifiers, pairing details or signing keys are published. Export is local and the app has no Internet permission.
