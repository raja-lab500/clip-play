# Changelog

All notable changes to ClipPlay are documented in this file.

## [1.1.0] - 2026-12-29

### Added
- Improved playback controls, queue management, and persistent watch history.
- Launcher icon mipmaps across mdpi, hdpi, xhdpi, xxhdpi, and xxxhdpi densities.
- Unit tests for YouTube URL parsing (`YouTubeUrlParserTest`, 8 tests).

### Fixed
- Resolved YouTube Error 153 using `androidyoutubeplayer:core:13.1.0` with `IFramePlayerOptions.Builder(context)` so YouTube receives a valid app referrer.

## [1.0.0] - 2026-12-29

### Added
- Initial release with YouTube URL parsing, Share-to-Play (`ACTION_SEND`), custom player controls, and fullscreen support.
