# LAN Wake

[![CI](https://github.com/eru123/lanwake/actions/workflows/ci.yml/badge.svg)](https://github.com/eru123/lanwake/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
![Min Android 7.0](https://img.shields.io/badge/Android-7.0%2B-0FAF7E)

LAN Wake is a small Wake-on-LAN app. The Android app has no third-party libraries. You build it with `javac`, `d8` and `aapt2`. You do not need Gradle or Android Studio.

## Features

- **One-tap wake.** Tap the power button to wake the selected computer. The app sends the magic packet 3 times to `255.255.255.255:9` and to the subnet broadcast of your network.
- **Saved devices.** Save each computer by name and MAC address. Each row has a wake button. Edit or delete a device from the row menu.
- **Keep awake.** A foreground service sends the packet every 60 seconds. Stop it from the notification.
- **Network status.** The header shows the network type and your IP address.
- **MAC input.** The app adds the colons as you type.
- **Light and dark mode.** The app follows the system theme.

## How a magic packet works

A magic packet has 102 bytes. It starts with 6 bytes of `FF`. Then the target MAC address repeats 16 times. The app sends it as a UDP broadcast.

The network card of the computer listens for this pattern while the computer is off. When it finds a match, it turns the computer on. Routers do not forward broadcasts, so the phone and the computer must be on the same network.

## Website

The website at https://lanwake.skiddph.com lives in `web/`. It is a React 19 site that Cloudflare Workers hosts. It also holds the legal pages that Google Play needs: privacy policy, terms of use, data safety and data deletion. Read [web/README.md](web/README.md) to build and deploy it.

## Repository layout

Each platform lives in its own top-level folder and has its own README, build commands and tests. The legal and community files stay at the root and apply to every platform.

| Folder | Contents |
| --- | --- |
| `android/` | The Android app, the Play Store graphics and the release scripts. Read [android/README.md](android/README.md) to build and test it. |
| `web/` | The website. Read [web/README.md](web/README.md) to build and deploy it. |

A future iOS app goes in `ios/`.

## Privacy

LAN Wake collects no data and makes no internet connections. Read the [privacy policy](PRIVACY.md), also at https://lanwake.skiddph.com/privacy.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md). AI agents must follow [AGENTS.md](AGENTS.md). Report security problems as described in [SECURITY.md](SECURITY.md). For help, read [SUPPORT.md](SUPPORT.md).

## License

LAN Wake is released under the [MIT License](LICENSE).
