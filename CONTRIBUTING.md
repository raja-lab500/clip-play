# Contributing to ClipPlay

Thanks for taking the time to help. Small, focused changes are the easiest to review.

## Development setup

- JDK 17
- Android SDK with platform 35 (`minSdk 24`, `targetSdk 35`)
- Android Studio (Ladybug or newer) or `./gradlew`

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Guidelines

- Add or update unit tests in `app/src/test/java/com/clipplay/app/util/YouTubeUrlParserTest.kt` when changing URL parsing.
- Follow existing Kotlin, Jetpack Compose, and Material 3 conventions.
- Do not commit APKs, build outputs, keystores, or `local.properties`.

By contributing, you agree that your contributions are licensed under the MIT License (see [LICENSE](LICENSE)).
