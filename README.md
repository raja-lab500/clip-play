# ClipPlay

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-24-blue)
![targetSdk](https://img.shields.io/badge/targetSdk-35-blue)
![Version](https://img.shields.io/badge/version-1.1.0-orange)
![License](https://img.shields.io/badge/license-MIT-green)

**Native Kotlin + Jetpack Compose YouTube paste-and-play Android app with Share-to-Play, queue, watch history, and Error 153 fix.**

Paste any YouTube URL (`watch?v=`, `youtu.be/`, `/shorts/`, `/live/`, `/embed/`, `?t=` timestamps, or raw 11-character video IDs) or share directly from YouTube/browser to start playback right away.

## Table of contents

- [Download](#download)
- [Features](#features)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Permissions](#permissions)
- [Build and run](#build-and-run)
- [Running the tests](#running-the-tests)
- [Continuous integration](#continuous-integration)
- [Contributing](#contributing)
- [License](#license)

## Download

- Debug APK (v1.1.0): [Google Drive](https://drive.google.com/file/d/1ZzOfxYUt2slNx5DOq8jDYyBlpziFHdOG/view?usp=drivesdk)
- Every push to `main` also builds `clip-play-v1.1.0-debug-apk` via GitHub Actions (see [Continuous integration](#continuous-integration)).

> This is a debug build for sideloading and is not signed for the Play Store. Allow installs from unknown sources when Android asks.

## Features

- **Error 153 Fix:** Uses `com.pierfrancescosoffritti.androidyoutubeplayer:core:13.1.0` with `IFramePlayerOptions.Builder(context)` so YouTube receives a valid app referrer automatically.
- **Share-to-Play:** Registered for Android `ACTION_SEND` (`text/plain`), so you can tap **Share → ClipPlay** directly from the YouTube app or browser.
- **Flexible URL Parsing:** Supports standard watch URLs, `youtu.be`, Shorts, Live, embeds, start timestamps (`?t=`), and raw 11-character video IDs.
- **Custom Controls:** Play/Pause, -10s/+10s seek, playback speed (`0.5x`–`2x`), mute, loop, copy clean link, and landscape fullscreen support.
- **Up Next Queue & History:** Auto-advances through queued videos and saves watch history locally with thumbnails.

## Tech stack

- **Language:** Kotlin 2.1.0 (JDK 17)
- **UI:** Jetpack Compose (BOM `2024.10.01`), Material 3, Material Icons Extended
- **Build:** Android Gradle Plugin 8.7.3, Gradle 8.9
- **Player:** `com.pierfrancescosoffritti.androidyoutubeplayer:core:13.1.0`
- **Images:** Coil Compose `2.7.0`
- **Testing:** JUnit `4.13.2`

## Project structure

```text
app/src/main/java/com/clipplay/app/
├── MainActivity.kt
├── model/VideoModels.kt
├── ui/
│   ├── ClipPlayScreen.kt
│   ├── components/
│   │   ├── ClipPlayIcons.kt
│   │   └── YouTubePlayerCard.kt
│   └── theme/Theme.kt
├── util/
│   ├── YouTubeMetadataFetcher.kt
│   └── YouTubeUrlParser.kt
└── viewmodel/PlayerViewModel.kt

app/src/test/java/com/clipplay/app/util/
└── YouTubeUrlParserTest.kt
```

## Permissions

| Permission | Purpose |
| --- | --- |
| `INTERNET` | Load YouTube playback and video metadata/thumbnails |
| `ACCESS_NETWORK_STATE` | Check connectivity status |

No accounts, analytics SDKs, or cloud storage are used. Queue and history stay on your device.

## Build and run

1. Open this folder in **Android Studio** (Ladybug or newer, JDK 17) and let Gradle sync.
2. Or build from the command line:

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Running the tests

```bash
./gradlew testDebugUnitTest
```

Includes 8 unit tests in `YouTubeUrlParserTest.kt`.

## Continuous integration

GitHub Actions (`.github/workflows/build-apk.yml`) runs `./gradlew testDebugUnitTest assembleDebug` on pushes and pull requests to `main`, uploading `clip-play-v1.1.0-debug-apk` as a 30-day artifact.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md). Security issues can be reported via [SECURITY.md](SECURITY.md).

## License

MIT License — see [LICENSE](LICENSE).
