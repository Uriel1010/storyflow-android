# Security policy

Only the current release line is maintained. This is a beta project with a limited device test matrix.

Please report vulnerabilities privately through [GitHub's private vulnerability reporting](https://github.com/Uriel1010/storyflow-android/security/advisories/new), rather than placing exploit details, private videos or credentials in a public issue.

Include the affected release, Android version, minimal non-sensitive reproduction and impact. Do not send a keystore, signing password, access token, pairing code or personal recording. No response-time or bounty commitment is made.

Release APKs use the public certificate in `docs/release-signing-certificate.pem`. A checksum verifies file integrity; it does not independently establish who published the checksum. Verify the APK signature when validating signer identity.
