# Public APK release checklist

The website is independent of the app's release schedule. Keep `site/release.json` at `unreleased` until a public Android APK is signed, verified, and approved for release. Never upload internal, instrumented or partially verified APKs through this flow.

1. Record the app source revision, APK version, covered features, Android versions, supported ABIs, device/emulator scope, and all remaining limitations. Test the exact signed artifact on the Android targets that will be claimed.
2. Verify the APK signature, file size and SHA-256. Review included dependencies and confirm notices and source obligations are met. Check that the binary has no private data or secrets.
3. After public release approval, create a versioned GitHub Release in this repository and upload only the reviewed APK. Verify it is publicly downloadable without signing in and recheck the downloaded SHA-256.
4. Set the release status to `verified` only after these steps. Provide `version` (the release tag), `filename` (of the form `Nova-Orbit-<version>-<architecture>.apk`), exact `url` at this repository's GitHub Releases download path, lowercase `sha256`, exact `bytes`, and `androidTested: true` and `authorized: true` inside `artifact`. The website fails closed if this data is missing or malformed. This manifest controls display; it is not a substitute for verifying a downloaded SHA-256.
5. Deploy the reviewed website update and check the visible version, checksum, download target and no-login behavior. If the GitHub Release is withdrawn, set the manifest to `unreleased` with `artifact: null` and redeploy.

## Website hosting

For a new Vercel project, use the static **Other** framework with the repository's `main` branch, `site` as Root Directory, and no build or installation command. The website needs no environment variables or server. Test with an unavailable release by default; a test-only fake URL must never be committed into the release manifest.
