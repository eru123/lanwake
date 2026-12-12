#!/usr/bin/env bash
# Runs the unit tests on the JVM. The Android classes come from android.jar, so
# only pure Java code can run here. Code that calls Android APIs needs a device.
#   SDK=~/android-sdk ./test.sh
set -euo pipefail
cd "$(dirname "$0")"

SDK=${SDK:-$HOME/android-sdk}
JAR=${JAR:-$SDK/platforms/android-36/android.jar}

if [ ! -f "$JAR" ]; then
  echo "android.jar not found at $JAR. Set SDK or JAR." >&2
  exit 1
fi

rm -rf build/test && mkdir -p build/test

echo "Compiling tests"
javac -source 8 -target 8 -Xlint:-options -cp "$JAR" \
  -d build/test src/com/skiddph/lanwake/*.java test/com/skiddph/lanwake/*.java

echo "Running tests"
java -cp "build/test:$JAR" com.skiddph.lanwake.WolSenderTest
