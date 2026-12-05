# Release signing and publication

## Signing identity

The public APK is release-signed with a dedicated RSA key, not the Android debug key. The public certificate and its SHA-256 fingerprint are checked into `docs/release-signing-certificate.pem` and `docs/release-signing-certificate.sha256`.

The **private key and passwords are not in this repository**. The first release was signed locally. Keep an encrypted, offline backup of that signing material; losing it prevents normal upgrades for this package ID. Do not generate a replacement key for an ordinary update. Do not commit a keystore, base64 key, `.env`, or password file.

## Local signed build

Set these environment variables in your private shell/secret manager:

| Variable | Value |
| --- | --- |
| `STORYFLOW_KEYSTORE_PATH` | Absolute path to your private PKCS12/JKS keystore. |
| `STORYFLOW_KEYSTORE_PASSWORD` | Keystore password. |
| `STORYFLOW_KEY_ALIAS` | Release key alias. |
| `STORYFLOW_KEY_PASSWORD` | Key password. |

```sh
./gradlew --no-daemon :app:verifyReleaseSigning :app:assembleRelease :app:testDebugUnitTest :app:lintDebug
"$ANDROID_HOME/build-tools/37.0.0/apksigner" verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```

Compare the reported signer certificate SHA-256 digest with `docs/release-signing-certificate.sha256`. A successful Gradle build alone does not prove that a distributable APK is signed. Without signing variables, ordinary `assembleRelease` is intentionally unsigned.

Never put a password directly on a command line, in a commit, or in a release attachment. Do not enable shell tracing or print signing environment variables.

## Initial release / manual publication

1. Update `appVersionName` and monotonically increase `appVersionCode` in `gradle.properties`.
2. Update the changelog, README's beta download link, and known verification limits.
3. Run build/test/lint, the device checklist in DEVELOPMENT.md, and the source sanitation check. Do not promote to stable while the beta's playback regression remains open.
4. Build and verify with the existing private signing identity.
5. Copy the signed APK to `StoryFlow-<version>.apk` outside Git. Generate `SHA256SUMS.txt` for that exact filename and include the public certificate.
6. Commit source, push an annotated `v<version>` tag, and create a prerelease with the signed APK/checksum/certificate attachments. Do not attach caches, private signing backups, test recordings, or debug logs.

The initial public beta is published from a local signed build. No private signing secret is uploaded to GitHub automatically by preparing this repository.

## Optional GitHub Actions release

The manual **Signed beta release** workflow does not run for PRs or ordinary tag pushes. Before using it, the maintainer must configure these repository Actions secrets:

- `STORYFLOW_SIGNING_KEY_BASE64`: base64 of the existing private keystore.
- `STORYFLOW_KEYSTORE_PASSWORD`
- `STORYFLOW_KEY_ALIAS`
- `STORYFLOW_KEY_PASSWORD`

Only use trusted maintainer-controlled tags and workflows. Base64 is not encryption; GitHub stores the value as a secret, and the workflow decodes it only under the runner's temporary directory with restricted file permissions. A trap removes the temporary key at step exit. The APK's signer fingerprint must match the committed public certificate before publication.

Create/push the matching version tag, then dispatch the workflow with that tag. It creates a new prerelease and intentionally fails if the version mismatches, secrets are absent, the signer changes, checks fail, or a release with that tag already exists. Review any existing release before deliberately replacing an asset; do not add automatic overwrite flags.

The CI build needs no signing secrets and uses read-only repository permissions. Both workflows pin Actions to immutable commits; Dependabot proposes updates for review.
