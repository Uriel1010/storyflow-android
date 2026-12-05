# Contributing

Bug reports, focused fixes and documentation improvements are welcome. Check the [known limitations](docs/KNOWN_LIMITATIONS.md) before reporting.

For a bug, include the app version, Android version, what you tapped, expected/actual behavior, clip duration/format, direction and offset. Do not include device serials, pairing codes, private paths, secrets or private recordings. Prefer a small synthetic reproduction.

For code changes:

1. Fork and create a descriptive branch.
2. Keep the patch focused. Preserve chronological export order and lifecycle/surface ownership.
3. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
4. Add meaningful tests for segment/offset logic. Preview/codec changes also need real moving-video device evidence; passing planner tests cannot prove playback works.
5. Explain the behavior change and exactly what you checked in the PR template.

Use Material 3, semantic theme colors, native accessibility semantics and 48dp Android touch targets. Main screens should not become long scrolling forms. Do not add external services, trackers or broad storage permissions as a side effect of a UI change.

By contributing, you agree that your contribution is provided under the repository's MIT license. Third-party code/assets need their own compatible attribution and license treatment.
