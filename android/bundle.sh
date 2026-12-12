#!/usr/bin/env bash
# Builds build/LANWake.aab for Google Play and signs it with your upload key.
#   SDK=~/android-sdk BUNDLETOOL=~/bundletool.jar \
#     KEYSTORE=upload.jks KEY_ALIAS=lanwake ./bundle.sh
# The script asks for the keystore password. Set KS_PASS to skip the prompt.
# Download bundletool-all from https://github.com/google/bundletool/releases.
set -euo pipefail
cd "$(dirname "$0")"

SDK=${SDK:-$HOME/android-sdk}
BT=${BT:-$SDK/build-tools/35.0.0}
JAR=${JAR:-$SDK/platforms/android-36/android.jar}
BUNDLETOOL=${BUNDLETOOL:-$HOME/bundletool.jar}
KEYSTORE=${KEYSTORE:-}
KEY_ALIAS=${KEY_ALIAS:-}

# Play rejects a bundle that carries the debug key, so there is no default key.
if [ -z "$KEYSTORE" ] || [ -z "$KEY_ALIAS" ]; then
  echo "Set KEYSTORE and KEY_ALIAS to your upload key." >&2
  exit 1
fi
[ -f "$KEYSTORE" ] || { echo "Keystore not found: $KEYSTORE" >&2; exit 1; }
[ -f "$BUNDLETOOL" ] || { echo "bundletool not found at $BUNDLETOOL. Set BUNDLETOOL." >&2; exit 1; }
[ -f "$JAR" ] || { echo "android.jar not found at $JAR. Set SDK or JAR." >&2; exit 1; }
for tool in javac java jarsigner zip unzip "$BT/d8" "$BT/aapt2"; do
  command -v "$tool" >/dev/null || { echo "Missing tool: $tool" >&2; exit 1; }
done

pass_args=()
if [ -n "${KS_PASS:-}" ]; then pass_args=(-storepass:env KS_PASS); fi

B=build/bundle
rm -rf "$B" build/LANWake.aab && mkdir -p "$B/obj" "$B/dex" "$B/module/manifest" "$B/module/dex"

echo "Compiling Java"
javac -source 8 -target 8 -Xlint:-options -bootclasspath "$JAR" \
  -d "$B/obj" src/com/skiddph/lanwake/*.java

echo "Converting to DEX"
"$BT/d8" --release --lib "$JAR" --min-api 24 --output "$B/dex" \
  $(find "$B/obj" -name '*.class')

echo "Compiling resources"
"$BT/aapt2" compile --dir res -o "$B/res.zip"

# The bundle needs the protobuf resource format. The APK build uses the binary one.
echo "Linking"
"$BT/aapt2" link --proto-format -I "$JAR" --manifest AndroidManifest.xml \
  -o "$B/linked.ap_" "$B/res.zip"

# The base module needs the manifest, the code, the resources and the resource table.
echo "Assembling the base module"
unzip -q "$B/linked.ap_" -d "$B/linked"
cp "$B/linked/AndroidManifest.xml" "$B/module/manifest/"
cp -r "$B/linked/res" "$B/module/res"
cp "$B/linked/resources.pb" "$B/module/"
cp "$B/dex/classes.dex" "$B/module/dex/"
(cd "$B/module" && zip -qrX ../base.zip .)

echo "Building the bundle"
java -jar "$BUNDLETOOL" build-bundle --modules="$B/base.zip" --output=build/LANWake.aab

echo "Signing"
jarsigner -keystore "$KEYSTORE" ${pass_args[@]+"${pass_args[@]}"} \
  -sigalg SHA256withRSA -digestalg SHA-256 -sigfile UPLOAD \
  build/LANWake.aab "$KEY_ALIAS"

echo "Checking"
java -jar "$BUNDLETOOL" validate --bundle=build/LANWake.aab
jarsigner -verify build/LANWake.aab >/dev/null
unzip -Z1 build/LANWake.aab | grep -q '^base/resources.pb$' \
  || { echo "The bundle has no resources." >&2; exit 1; }

echo "Done: build/LANWake.aab"
