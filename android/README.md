# LAN Wake for Android

This folder holds the Android app. It has no third-party libraries. You build it with `javac`, `d8` and `aapt2`. You do not need Gradle or Android Studio.

Run every command in this file from the `android/` folder.

## Build

You need a JDK and the Android SDK command-line tools: build-tools 35 and platform 36.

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

## Build the Play bundle

Google Play needs an Android App Bundle (`.aab`), not an APK. Download `bundletool-all` from the [bundletool releases](https://github.com/google/bundletool/releases). Then build and sign the bundle with your upload key:

```sh
BUNDLETOOL=~/bundletool.jar KEYSTORE=upload.jks KEY_ALIAS=lanwake ./bundle.sh
```

The output is `build/LANWake.aab`. The script asks for the keystore password. It refuses to run without a key, because Play rejects a bundle signed with the debug key. It checks that the bundle is valid and contains the resources.

## Test

The unit tests run on the JVM and need no phone:

```sh
SDK=~/android-sdk ./test.sh
```

The tests cover MAC parsing, MAC formatting, the magic packet layout and the broadcast address math. Code that calls Android APIs needs a manual test on a phone.

## Layout

- `src/` contains the Java code. `MainActivity` builds the UI in code.
- `test/` contains the unit tests.
- `IconDrawable` draws the icons on a `Canvas`.
- `res/` contains only the launcher icon.
- `store/` contains the Google Play icon, feature graphic and screenshots.

## Install

Install the APK on your phone. Android shows a warning because the app does not come from a store.

Read the [main README](../README.md) for the features and for how a magic packet works.
