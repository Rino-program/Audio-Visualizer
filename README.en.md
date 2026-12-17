# Audio Visualizer

[日本語](README.md) | [English](README.en.md) | [简体中文](README.zh-CN.md) | [한국어](README.ko-KR.md)

An audio visualizer for local media playback on Android. Tailored for F-Droid distribution with no external service dependencies.
Supported version: v1.3.0 (version code 22)

## Features

- Play local audio and video files (video can be shown as audio only, in a window, or as a background)
- Add music from the device library (MediaStore) with search, folder filter, and sorting
- Metadata and album art display, plus background playback with notification, lock-screen, and headset controls
- Restore the last track and playback position, and keep the screen on
- 9 visualizer modes and real-time microphone input visualization
- 8-band equalizer and playback settings persistence
- Theme color settings with Dark / Light / Monochrome / Sepia presets
- Language settings (System default / Japanese / English / Simplified Chinese / Korean)
- Adjustable text/UI size (70%–130%) and UI frame transparency
- Settings backup and restore (JSON / .txt)

Note: Video export and recording are not supported yet.

## Project Structure

- [android-app/](android-app/) - Android application source
- [fdroid/metadata/](fdroid/metadata/) - F-Droid build metadata
- [branding/](branding/) - Icon and branding assets
- [LICENSE](LICENSE) - MIT License

## Setup

Required environment:

- Node.js 22 or higher (Capacitor CLI 8.5.3)
- JDK 21 (for Android builds)

```bash
cd android-app
npm ci
npx cap sync
```

### Continuous Verification of Third-Party Licenses

To check for dependencies missing license metadata or verify that no disallowed licenses were introduced on the Android side, run the following in `android-app`:

```bash
npm run licenses:check
```

- `licenses:npm` lists licenses for production dependencies (`dependencies`) and their transitive dependencies.
- `licenses:npm:json` outputs machine-readable JSON.
- `licenses:android` verifies Android release dependencies with Licensee and generates a report in `android-app/android/app/build/reports/licensee/androidRelease/`.
  If there are licenses not on the allowlist or licenses that cannot be identified, the Android verification will fail.

Automated reports serve as a starting point. For final user-facing notices, please manually verify and update [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) and [android-app/www/licenses/THIRD_PARTY_LICENSES.txt](android-app/www/licenses/THIRD_PARTY_LICENSES.txt).

## Building

```bash
cd android-app/android
.\gradlew.bat assembleRelease
```

On macOS / Linux, use `./gradlew assembleRelease`.

Alternatively, in the `android-app` directory, you can run `npm run build-release` (Windows) or `npm run build-release:unix` (macOS / Linux).

If `keystore.properties` is not present, the release APK will be output as an unsigned `app-release-unsigned.apk`. Please sign release APKs with your release key.

To generate a signed distribution APK, configure your existing release key in `android-app/android/keystore.properties`.

`keystore.properties` is read by `android-app/android/app/build.gradle`, and `storeFile` is resolved relative to `android-app/android/app`. Example:

```properties
storeFile=release.keystore
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

Do not commit secret credentials to the repository.

Debug APKs can be built with:

```bash
cd android-app/android
.\gradlew.bat assembleDebug
```

On macOS / Linux, use `./gradlew assembleDebug`.

## License and Notice

This application is open-source software released under the MIT License. Anyone is free to use, modify, and redistribute it.

For the application code license, see [LICENSE](LICENSE).
The MIT License text is also bundled into the APK at [android-app/www/licenses/LICENSE.txt](android-app/www/licenses/LICENSE.txt).
For third-party components included in the application (such as Capacitor, Capawesome File Picker, AndroidX, Cordova, Kotlin, and fonts), please refer to [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
The same license texts are also viewable in the app under the "Developer" tab.

The app's icons, splash screens, and launcher graphics were created from artwork generated via GitHub Copilot as SVG. To the best of our knowledge, there is no external source material or third-party copyright holder.

## Request from the Creator (Optional)

If you use this app in your projects or enjoy using it, sharing it on X (formerly Twitter) with the hashtag **#AudioVisualizerFDroid** or letting the author know at **@Rinoprogram** would be greatly appreciated and serve as wonderful encouragement for ongoing development!
*(This is entirely optional—feel free to use the app freely without any notification!)*

## Notes for F-Droid

This repository is scoped specifically to Android distribution deliverables. Obsolete Web and desktop instructions and development configurations have been removed.
