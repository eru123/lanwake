#!/usr/bin/env bash
# Builds build/LANWake.apk with only a JDK and the Android SDK command-line tools.
#   SDK=~/android-sdk ./build.sh
# Release signing: KEYSTORE=release.jks KS_PASS=... KEY_ALIAS=... ./build.sh
set -euo pipefail
cd "$(dirname "$0")"

SDK=${SDK:-$HOME/android-sdk}
BT=${BT:-$SDK/build-tools/35.0.0}
JAR=${JAR:-$SDK/platforms/android-34/android.jar}
KEYSTORE=${KEYSTORE:-$HOME/.android/debug.keystore}
KS_PASS=${KS_PASS:-android}
KEY_ALIAS=${KEY_ALIAS:-}

for tool in javac zip "$BT/d8" "$BT/aapt2" "$BT/zipalign" "$BT/apksigner"; do
  command -v "$tool" >/dev/null || { echo "Missing tool: $tool" >&2; exit 1; }
done
[ -f "$JAR" ] || { echo "android.jar not found at $JAR. Set SDK or JAR." >&2; exit 1; }

# A fresh machine or CI runner has no debug key, so create one with the
# standard Android debug values.
if [ "$KEYSTORE" = "$HOME/.android/debug.keystore" ] && [ ! -f "$KEYSTORE" ]; then
  echo "Creating debug keystore"
  mkdir -p "$HOME/.android"
  keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

rm -rf build/obj build/dex build/res.zip build/app.*.apk && mkdir -p build/obj build/dex

echo "Compiling Java"
javac -source 8 -target 8 -Xlint:-options -bootclasspath "$JAR" \
  -d build/obj src/com/skiddph/lanwake/*.java

echo "Converting to DEX"
"$BT/d8" --release --lib "$JAR" --min-api 24 --output build/dex \
  $(find build/obj -name '*.class')

echo "Compiling resources"
"$BT/aapt2" compile --dir res -o build/res.zip

echo "Linking"
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml \
  --min-sdk-version 24 --target-sdk-version 34 \
  -o build/app.unsigned.apk build/res.zip

echo "Packaging"
(cd build && zip -qj app.unsigned.apk dex/classes.dex)
"$BT/zipalign" -f -p 4 build/app.unsigned.apk build/app.aligned.apk

echo "Signing"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" \
  ${KEY_ALIAS:+--ks-key-alias "$KEY_ALIAS"} \
  --out build/LANWake.apk build/app.aligned.apk

echo "Done: build/LANWake.apk"
