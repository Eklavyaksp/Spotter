# Riff source and APK downloads

The complete Android project is on the [`codespace/android-source` branch](https://github.com/Eklavyaksp/Spotter/tree/codespace/android-source). It includes the Android app source, Gradle wrapper and build scripts, native source, CI workflow, and a Codespaces configuration. Gradle caches and installed SDK/toolchains are generated locally by Gradle and the Codespaces setup script; they are not source files and are not stored in Git.

## APKs

- **Current checked-in ARM64 release:** [`Riff-2.12.20-arm64.apk`](../Riff-2.12.20-arm64.apk). See [`APK-RELEASES.md`](../APK-RELEASES.md) for version and installation notes.
- **Latest CI development builds (ARM64, 32-bit ARM, and universal):** [GitHub Actions run 48032304181](https://github.com/Eklavyaksp/Spotter/actions/runs/48032304181). Open the run and download `riff-dev-2e8348089341909a86f19168cc5d985e6f8b4306` under **Artifacts**. GitHub keeps this development artifact for 14 days.

The CI APKs use the development/debug signing key and cannot update an installed release signed with the Riff release key. The checked-in release APK uses the release signing key.

## UI source bundle

[`Riff-UI-Source.zip`](downloads/Riff-UI-Source.zip) contains the Jetpack Compose UI files and visual resources as an editable bundle. It excludes auth/playback implementation, credentials, caches, and build outputs.

## Build locally

Install JDK 21 and the Android SDK packages listed in [`RIFF-BUILD.md`](../RIFF-BUILD.md), then run:

```sh
./gradlew :app:assembleDev
```

To build the 64-bit, 32-bit, and universal development APKs:

```sh
./gradlew :app:assembleDev -Priff.allAbis=true
```
