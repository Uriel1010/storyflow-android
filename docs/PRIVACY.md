# Privacy and permissions

StoryFlow processes the selected video on the Android device. The application has no account backend, analytics integration, advertising integration, or `android.permission.INTERNET` declaration.

## Data used locally

- The video selected through the Android document picker or shared by another app.
- Video metadata used to display duration and plan cuts.
- Local preferences such as the last clip length and, where permission permits, a selected document URI.
- Temporary encoded clips in app cache and completed MP4 exports in Movies/StoryFlow.

It does not modify the source video or request blanket access to your photo/video library. The sender/picker controls the URI permission; temporary sharing access may end when Android finishes the task. A shared file is validated as video before editing.

AndroidX dependencies may declare network-state, wake-lock and an app-scoped receiver permission. Reading network state is not permission to upload files. Android, the gallery/provider and any destination app you select have their own privacy behavior.

## Export and sharing

Exports are added to the gallery through MediaStore. They remain after the app is uninstalled. Use your gallery/Files app to delete them. App-local preferences and cache can be cleared through Android settings.

**Share stories** sends selected exported URIs to Android's share sheet. StoryFlow does not choose the recipient or upload destination. Once you choose another app, that app controls its own processing, storage and transfers.

## Cancellation and process death

Normal cancellation/error handling attempts to roll back the current export batch and remove temporary files. Android process death, a forced stop, storage failures or provider errors can prevent cleanup. Cached files/pending gallery entries may need Android's cleanup or manual removal.

## Public project hygiene

The repository contains no private test media, screenshots from personal videos, ADB pairing codes, device identifiers, local filesystem paths, signing keys or investigation logs. Please preserve that boundary in contributions and reports.
