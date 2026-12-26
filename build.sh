#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK directory}
tools=${BUILD_TOOLS:-$sdk/build-tools/35.0.0}
android=$sdk/platforms/android-35/android.jar
out=$(mktemp -d build.XXXXXXXX)
trap 'rm -rf "$out"' EXIT
mkdir -p build "$out/classes"
compiler=(javac)
if [[ -n "${ECJ:-}" ]]; then compiler=(java -jar "$ECJ"); fi
"${compiler[@]}" -encoding UTF-8 -source 8 -target 8 -proc:none -classpath "$android" -d "$out/classes" src/com/mjaggard/fonts/*.java
"${compiler[@]}" -encoding UTF-8 -source 8 -target 8 -proc:none -classpath "$out/classes" -d "$out" tests/*.java
java -cp "$out:$out/classes" com.mjaggard.fonts.StyleTest
java -cp "$out:$out/classes" com.mjaggard.fonts.NavigationSpaceTest
"$tools/aapt2" compile --dir res -o "$out/res.zip"
"$tools/aapt2" link -I "$android" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/res.zip"
"$tools/d8" --lib "$android" --min-api 26 --output "$out" "$out"/classes/com/mjaggard/fonts/*.class
(cd "$out" && zip -q app.apk classes.dex)
"$tools/zipalign" -f 4 "$out/app.apk" "$out/aligned.apk"
if [[ ! -e build/debug.keystore ]]; then
    keytool -genkeypair -keystore build/debug.keystore -storepass android -keypass android \
        -alias debug -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=Android Debug"
fi
"$tools/apksigner" sign --ks build/debug.keystore --ks-pass pass:android --out build/fonts-keyboard.apk "$out/aligned.apk"
"$tools/apksigner" verify --verbose build/fonts-keyboard.apk
