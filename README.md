# Spotter 2.12.8 — Android APK

Download: [Spotter 2.12.8 APK](Spotter-2.12.8-arm64.apk)

- Architecture: ARM64 (arm64-v8a)
- Minimum Android version: Android 8.0 (API 26)
- Version code: 85
- APK size: 18.9 MB

## Install and update

Install this APK once manually. Spotter 2.12.5 did not have the GitHub feed configured. After installing 2.12.8, open **Settings → App updates → Check for updates**. Android will show its normal install confirmation for each update.

The in-app checker reads `update.json`. For each new release:

1. Increase `versionCode` and `versionName` in the Android build.
2. Build and sign the new APK with the **same signing key** as this one; Android rejects updates signed with a different key.
3. Add the APK to this repository, then edit `update.json` with its version, HTTPS download URL, exact file size in bytes, and release notes.
4. Push both files to `main`.

## Email confirmation

Spotter signup uses a six-digit email confirmation code. In Supabase, set the signup confirmation email template to include `{{ .Token }}` so the email provides a code for the in-app verification screen.

## Update feed

This repository is public. The app checks the feed at `https://raw.githubusercontent.com/Eklavyaksp/Spotter/main/update.json`, then downloads the APK from the HTTPS URL in that file. Anyone can view and download the repository files; earlier APK versions also remain in Git history.

This APK is signed with the development certificate used for the previous Spotter build. Keep using the same signing key for future updates, and never put a private signing key in the repository.
