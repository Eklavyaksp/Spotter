# Spotters Android build

This fork uses Square 2.12.0 (commit 62633757c2c2dced3312190172c4abed9778bc7e) as its base. Its source and upstream license are included.

## Build

Use JDK 21 and the Android SDK and native tools in `.github/actions/setup/action.yml`.

```sh
./gradlew :app:assembleRelease
```

For a test build with ARM64 native libraries from the original Spotters APK, extract `libsquarecore.so` and `libspotstretch.so` to an `arm64-v8a` subdirectory. Pass the parent directory as `-Pspotters.nativeLibs=/path/to/parent`. Without this property Gradle builds the native libraries from source.

## App updates

Set `-Pspotters.updateFeed=https://your-domain.example/releases/latest.json` when building. Serve a JSON document like this from your admin panel after uploading the APK.

```json
{
  "version": "2.12.2",
  "url": "https://your-domain.example/releases/Spotters-2.12.2-arm64.apk",
  "notes": "Release notes"
}
```

The APK URL must use HTTPS. Serve HTTP 204 if no release is available. Spotters checks on launch and in **Settings → About → Update app**. It uses the Android installer for confirmation. Each release needs a higher `versionCode` and the same Android package ID and signing key as the installed app. Keep the signing key on the build machine and use the project's local `keystore.properties` for release signing.
