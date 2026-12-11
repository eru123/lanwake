# LAN Wake

[![CI](https://github.com/eru123/lanwake/actions/workflows/ci.yml/badge.svg)](https://github.com/eru123/lanwake/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
![Min Android 7.0](https://img.shields.io/badge/Android-7.0%2B-0FAF7E)

LAN Wake is a small Wake-on-LAN app for Android. It has no third-party libraries. You build it with `javac`, `d8` and `aapt2`. You do not need Gradle or Android Studio.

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

## Build

You need a JDK and the Android SDK command-line tools: build-tools 35 and platform 34.

```sh
SDK=~/android-sdk ./build.sh
```

The output is `build/LANWake.apk`, signed with the debug key.

To sign with your own key, create a keystore one time:

```sh
keytool -genkeypair -v -keystore release.jks -alias lanwake \
  -keyalg RSA -keysize 4096 -validity 10000
```

Then build with it:

```sh
KEYSTORE=release.jks KS_PASS=... KEY_ALIAS=lanwake ./build.sh
```

Keep `release.jks` and its password in a safe place outside the repo. You need the same key for every update.

## Test

The unit tests run on the JVM and need no phone:

```sh
SDK=~/android-sdk ./test.sh
```

The tests cover MAC parsing, MAC formatting, the magic packet layout and the broadcast address math. Code that calls Android APIs needs a manual test on a phone.

## Website

The website at https://lanwake.skiddph.com lives in `web/`. It is a React 19 site that Cloudflare Pages hosts. It also holds the legal pages that Google Play needs: privacy policy, terms of use, data safety and data deletion. Read [web/README.md](web/README.md) to build and deploy it.

## Project layout

- `src/` contains the Java code. `MainActivity` builds the UI in code.
- `test/` contains the unit tests.
- `IconDrawable` draws the icons on a `Canvas`.
- `res/` contains only the launcher icon.
- `store/` contains the Google Play icon, feature graphic and screenshots.
- `web/` contains the website.

## Install

Install the APK on your phone. Android shows a warning because the app does not come from a store.

## Privacy

LAN Wake collects no data and makes no internet connections. Read the [privacy policy](PRIVACY.md), also at https://lanwake.skiddph.com/privacy.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md). AI agents must follow [AGENTS.md](AGENTS.md). Report security problems as described in [SECURITY.md](SECURITY.md). For help, read [SUPPORT.md](SUPPORT.md).

## License

LAN Wake is released under the [MIT License](LICENSE).
