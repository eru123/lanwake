# LAN Wake

A tiny, dependency-free Wake-on-LAN app for Android. Built with a plain text
editor — no Gradle, no Android Studio, just `javac`, `d8`, and `aapt2`.

![APK size: ~17KB](https://img.shields.io/badge/APK-17KB-blue)

## Features

- **Wake** — sends the magic packet 3× to both the global broadcast
  (`255.255.255.255:9`) and the current Wi-Fi subnet broadcast
- **Background service** — toggle it on and it auto-sends every 60 seconds as
  a foreground service (survives app close / screen off, shows an ongoing
  notification with the send count)
- **Saved devices** — name + MAC, tap a row to load it back into the form,
  ✕ to delete
- MACs accept `AA:BB:CC:DD:EE:FF`, `AA-BB-CC-DD-EE-FF`, or bare hex

## How a magic packet works

102 bytes: `FF` ×6 followed by the target MAC repeated 16 times, sent as a
UDP broadcast. There's no handshake and no reply — the target machine's NIC
hardware-matches the pattern while the machine is powered off (drawing
standby power) and pulls the power-on line. The OS and CPU are completely
off; only the Ethernet card is listening.

Because it's a Layer-2 broadcast, it only works **on the same LAN** — routers
never forward it.

## Build

Requires only a JDK and the Android SDK command-line build tools:

```sh
SDK=$HOME/android-sdk
BT=$SDK/build-tools/35.0.0

# compile (Java 8 target, no lambdas — plain anonymous classes)
javac -source 8 -target 8 \
  -bootclasspath $SDK/platforms/android-34/android.jar \
  -d build/obj src/com/jericho/wol/*.java

# dex
$BT/d8 --release --lib $SDK/platforms/android-34/android.jar \
  --min-api 24 --output build/apk $(find build/obj -name '*.class')

# package
$BT/aapt2 link -I $SDK/platforms/android-34/android.jar \
  --manifest AndroidManifest.xml \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code 3 --version-name 1.2 \
  -o build/app.unsigned.apk

# assemble + sign
cd build
zip -qj app.unsigned.apk apk/classes.dex
$BT/zipalign -f 4 app.unsigned.apk app.aligned.apk
$BT/apksigner sign --ks ~/.android/debug.keystore --ks-pass pass:android \
  --out LANWake.apk app.aligned.apk
```

(Signed with a debug key here — generate your own keystore for release.)

## Install

Sideload the APK (allow "unknown sources"). Android will warn that the app
isn't from a store; it's self-signed.

## License

MIT — do whatever you want.
