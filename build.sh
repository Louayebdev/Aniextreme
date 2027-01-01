#!/usr/bin/env bash
# Extreme IPTV extension build — no Gradle.
# Compiles Kotlin against aniyomi extensions-lib v16 (compileOnly, provided by AniZen at runtime),
# dexes with d8, packages with aapt2, aligns and debug-signs.
set -euo pipefail
cd "$(dirname "$0")"

TC="$HOME/workspace/android-toolchain"
export PATH="$TC/jdk/bin:$PATH"
JAVA="$TC/jdk/bin/java"
KEYTOOL="$TC/jdk/bin/keytool"
ANDROID_JAR="$TC/sdk/platforms/android-35/android.jar"
BT="$TC/sdk/build-tools/35.0.0"
LIBS=libs
CP="$ANDROID_JAR:$LIBS/aar/classes.jar:$LIBS/okhttp-4.12.0.jar:$LIBS/okio-jvm-3.9.0.jar:$LIBS/injekt.jar:$LIBS/injekt-api.jar:$LIBS/kotlin-stdlib-2.2.0.jar:$LIBS/annotations-13.0.jar"
SRC=src/main/java/eu/kanade/tachiyomi/animeextension/all/extremeiptv
OUT=build
APK=extreme-iptv-v16.6.apk

rm -rf "$OUT/classes" "$OUT/test-classes" "$OUT/dex" "$OUT/res.zip" "$OUT/unsigned.apk" "$OUT/aligned.apk"
mkdir -p "$OUT/classes" "$OUT/test-classes" "$OUT/dex"

echo "== parser tests =="
"$JAVA" -cp "$LIBS/kotlin-compiler-embeddable-2.2.0.jar:$LIBS/kotlin-stdlib-2.2.0.jar:$LIBS/annotations-13.0.jar:$LIBS/kotlinx-coroutines-core-jvm-1.10.2.jar" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -cp "$LIBS/kotlin-stdlib-2.2.0.jar" -d "$OUT/test-classes" \
  "$SRC/XtreamLinkParser.kt" "$SRC/AccountInfo.kt" "$SRC/Categories.kt" "$SRC/Features.kt" \
  src/test/java/eu/kanade/tachiyomi/animeextension/all/extremeiptv/ParserTest.kt \
  src/test/java/eu/kanade/tachiyomi/animeextension/all/extremeiptv/ExpiryTest.kt \
  src/test/java/eu/kanade/tachiyomi/animeextension/all/extremeiptv/CategoryTest.kt \
  src/test/java/eu/kanade/tachiyomi/animeextension/all/extremeiptv/FeaturesTest.kt
"$JAVA" -cp "$OUT/test-classes:$LIBS/kotlin-stdlib-2.2.0.jar" \
  eu.kanade.tachiyomi.animeextension.all.extremeiptv.ParserTestKt
"$JAVA" -cp "$OUT/test-classes:$LIBS/kotlin-stdlib-2.2.0.jar" \
  eu.kanade.tachiyomi.animeextension.all.extremeiptv.ExpiryTestKt
"$JAVA" -cp "$OUT/test-classes:$LIBS/kotlin-stdlib-2.2.0.jar" \
  eu.kanade.tachiyomi.animeextension.all.extremeiptv.CategoryTestKt
"$JAVA" -cp "$OUT/test-classes:$LIBS/kotlin-stdlib-2.2.0.jar" \
  eu.kanade.tachiyomi.animeextension.all.extremeiptv.FeaturesTestKt

echo "== compile extension =="
"$JAVA" -cp "$LIBS/kotlin-compiler-embeddable-2.2.0.jar:$LIBS/kotlin-stdlib-2.2.0.jar:$LIBS/annotations-13.0.jar:$LIBS/kotlinx-coroutines-core-jvm-1.10.2.jar" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -cp "$CP" -d "$OUT/classes" "$SRC/XtreamLinkParser.kt" "$SRC/AccountInfo.kt" "$SRC/Categories.kt" "$SRC/Features.kt" "$SRC/ExtremeIptv.kt"

echo "== dex =="
"$BT/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

echo "== package =="
"$BT/aapt2" compile --dir src/main/res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$ANDROID_JAR" \
  --manifest src/main/AndroidManifest.xml "$OUT/res.zip"
(cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ ! -f "$OUT/debug.keystore" ]; then
  "$KEYTOOL" -genkeypair -keystore "$OUT/debug.keystore" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$OUT/debug.keystore" --ks-pass pass:android --key-pass pass:android \
  --out "$APK" "$OUT/aligned.apk"
"$BT/apksigner" verify "$APK"
echo "== built $APK =="
"$BT/aapt2" dump badging "$APK" | head -5
ls -lh "$APK"
