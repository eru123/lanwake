# LAN Wake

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

## Project layout

- `src/` contains the Java code. `MainActivity` builds the UI in code.
- `IconDrawable` draws the icons on a `Canvas`.
- `res/` contains only the launcher icon.
- `store/` contains the Google Play icon, feature graphic and screenshots.

## Install

Install the APK on your phone. Android shows a warning because the app does not come from a store.

## License

MIT
