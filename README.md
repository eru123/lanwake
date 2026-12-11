# LAN Wake

A tiny, dependency-free Wake-on-LAN app for Android. Built with a plain text
editor — no Gradle, no Android Studio, just `javac`, `d8`, and `aapt2`.

![APK size: ~17KB](https://img.shields.io/badge/APK-17KB-blue)

## Features

- **One-tap wake** — big power button for the selected device; sends the magic
  packet 3× to the global broadcast (`255.255.255.255:9`) and the subnet
  broadcast of your Wi-Fi/Ethernet network (works with any prefix length)
- **Saved devices** — name + MAC, quick-wake button on every row, edit/delete
  from the ⋮ menu or long-press
- **Keep awake** — foreground service that re-sends every 60 seconds to the
  selected device, with a Stop button in the notification
- **Network status** — shows whether you're on Wi-Fi/Ethernet and your IP
- MAC input auto-formats as you type (`AA:BB:CC:DD:EE:FF`, `AA-BB-…` or bare hex)
- Light and dark mode, edge-to-edge layout, no third-party libraries

## How a magic packet works

102 bytes: `FF` ×6 followed by the target MAC repeated 16 times, sent as a
UDP broadcast. There's no handshake and no reply — the target machine's NIC
hardware-matches the pattern while the machine is powered off (drawing
standby power) and pulls the power-on line. The OS and CPU are completely
off; only the Ethernet card is listening.

Because it's a Layer-2 broadcast, it only works **on the same LAN** — routers
never forward it.

## Build

Requires only a JDK and the Android SDK command-line tools (build-tools 35,
platform 34):

```sh
SDK=~/android-sdk ./build.sh            # → build/LANWake.apk (debug key)
```

For a release build, sign with your own keystore:

```sh
keytool -genkeypair -v -keystore release.jks -alias lanwake \
  -keyalg RSA -keysize 4096 -validity 10000
KEYSTORE=release.jks KS_PASS=... KEY_ALIAS=lanwake ./build.sh
```

The UI is built in code (`MainActivity`), icons are drawn on a `Canvas`
(`IconDrawable`), and the only resources are the launcher icon in `res/`.
Play Store graphics live in `store/`.

## Install

Sideload the APK (allow "unknown sources"). Android will warn that the app
isn't from a store; it's self-signed.

## License

MIT — do whatever you want.
