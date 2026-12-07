# Spotter 2.12.6 — Android APK

Download: [Spotter 2.12.6 APK](Spotter-2.12.6-arm64.apk)

- Architecture: ARM64 (arm64-v8a)
- Minimum Android version: Android 8.0 (API 26)
- Version code: 83
- APK size: 18 MB

## Install and update

Install this APK once manually. Spotter 2.12.5 did not have the GitHub feed configured. After installing 2.12.6, open **Settings → App updates → Check for updates**. Android will show its normal install confirmation for each update.

The in-app checker reads `update.json`. For each new release:

1. Increase `versionCode` and `versionName` in the Android build.
2. Build and sign the new APK with the **same signing key** as this one; Android rejects updates signed with a different key.
3. Add the APK to this repository, then edit `update.json` with its version, HTTPS download URL, exact file size in bytes, and release notes.
4. Push both files to `main`.

## Make the updater feed available

The repository must be public for the app to read the feed without a GitHub login. On GitHub, open **Settings → General → Danger Zone → Change repository visibility → Make public**, then confirm the change. Anyone will be able to view and download the repository files. Its current branch contains the APK, this README, and the update feed; earlier APK versions also remain in Git history.

This APK is signed with the development certificate used for the previous Spotter build. Keep using the same signing key for future updates, and never put a private signing key in the repository.
