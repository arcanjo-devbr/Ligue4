#!/usr/bin/env bash
# Gera um APK de depuração com o SDK local, sem resolver dependências do Gradle.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Defina ANDROID_HOME para o diretório do SDK do Android}"
BT="$ANDROID_HOME/build-tools/35.0.0"
API="$ANDROID_HOME/platforms/android-35/android.jar"
SRC="$PWD/app/src/main"
OUT="$PWD/build/sdk"
mkdir -p "$OUT"
TEMP="$(mktemp -d "$OUT/temporario.XXXXXX")"
trap 'rm -rf "$TEMP"' EXIT
mkdir -p "$TEMP/gen" "$TEMP/classes" "$TEMP/dex"
sed 's/<manifest /<manifest package="br.dev.orbita4" /;s/<application /<application android:debuggable="true" /' \
    "$SRC/AndroidManifest.xml" > "$TEMP/AndroidManifest.xml"
"$BT/aapt2" compile --dir "$SRC/res" -o "$TEMP/res.zip"
"$BT/aapt2" link -o "$TEMP/base.apk" --manifest "$TEMP/AndroidManifest.xml" --java "$TEMP/gen" \
    -I "$API" --min-sdk-version 24 --target-sdk-version 35 --version-code 1 --version-name 1.0 "$TEMP/res.zip"
fontes=()
while IFS= read -r -d '' fonte; do fontes+=("$fonte"); done < <(find "$SRC/java" "$TEMP/gen" -name '*.java' -print0)
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -encoding UTF-8 \
    -bootclasspath "$API:$BT/core-lambda-stubs.jar" -d "$TEMP/classes" "${fontes[@]}"
java -m jdk.jartool/sun.tools.jar.Main cf "$TEMP/classes.jar" -C "$TEMP/classes" .
"$BT/d8" --min-api 24 --lib "$API" --output "$TEMP/dex" "$TEMP/classes.jar"
(cd "$TEMP/dex" && zip -q -j ../base.apk classes.dex)
"$BT/zipalign" -f -p 4 "$TEMP/base.apk" "$TEMP/aligned.apk"
# A chave é local, apenas para testes. Nunca use esta configuração para publicação.
if [ ! -f "$OUT/debug.jks" ]; then
    keytool -genkeypair -keystore "$OUT/debug.jks" -alias androiddebugkey -keyalg RSA -keysize 2048 \
        -validity 3650 -storepass android -keypass android -dname "CN=Android Debug,O=Android,C=BR"
fi
"$BT/apksigner" sign --ks "$OUT/debug.jks" --ks-pass pass:android --out "$OUT/Orbita4.apk" "$TEMP/aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/Orbita4.apk"
echo "APK gerado em $OUT/Orbita4.apk"
