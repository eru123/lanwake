# Changelog

This file lists the changes in each release. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [2.1.1] - 2026-12-12

### Added

- Manual GitHub release workflow that builds the signed APK and attaches it to a release.

### Changed

- CI installs platform 36, to match `build.sh`.

## [2.1] - 2026-12-12

### Added

- `android/bundle.sh` builds and signs the Play bundle, and checks that the bundle contains the resources.
- Unit tests for MAC parsing, magic packet layout and broadcast address math. Run them with `android/test.sh`.
- CI workflow that runs the tests and the build on each push and pull request.
- License, security policy, privacy policy, contributing guide, code of conduct and support guide.
- Issue templates, a pull request template and agent instructions.
- Google Play store graphics and listing text in `android/store/`.
- F-Droid metadata in `android/fastlane/` and a draft build recipe in `android/fdroid/`.
- Website in `web/` for lanwake.skiddph.com, built with React 19 and pre-rendered for Cloudflare Pages. It has the privacy policy, terms of use, data safety, data deletion, support and security pages.

### Changed

- The package name is now `com.skiddph.lanwake`. Install it as a new app.
- The app targets Android 16 (API 36) and builds against platform 36. Before this change, `build.sh` forced API 34.
- The Android app files moved into the `android/` folder. Run the build and test scripts from there.
- `build.sh` checks for the required tools and creates a debug key when none exists.
- The writing style of the README, code comments and UI text is now plain and short.

## [2.0] - 2026-12-11

### Added

- New design with a power button, device cards and light and dark mode.
- Keep awake service with a Stop button in the notification.
- Network status in the header.
- Automatic colons in the MAC address field.

### Changed

- The app finds the broadcast address from the network, not from Wi-Fi info.

### Fixed

- The subnet broadcast did not send because the app lacked the Wi-Fi state permission.

### Removed

- The built-in default MAC address.

## [1.2] - 2026-12-11

### Added

- Background service, saved devices and delete.

[Unreleased]: https://github.com/eru123/lanwake/compare/v2.0...HEAD
[2.0]: https://github.com/eru123/lanwake/compare/v1.2...v2.0
[1.2]: https://github.com/eru123/lanwake/releases/tag/v1.2
