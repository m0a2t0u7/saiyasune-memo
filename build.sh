#!/usr/bin/env bash
set -euo pipefail
BT=${BT:-$ANDROID_HOME/build-tools/35.0.0}
API=${API:-$ANDROID_HOME/platforms/android-35/android.jar}
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out"/{classes,test,dex}
compile(){
 if [[ -n "${ECJ:-}" ]]; then java -jar "$ECJ" -1.8 -nowarn "$@"; else javac -encoding UTF-8 -source 8 -target 8 "$@"; fi
}
compile -d "$out/test" src/Price.java Test.java
java -ea -cp "$out/test" jp.latte.lowmemo.Test
compile -cp "$API" -d "$out/classes" src/*.java
"$BT/aapt2" compile --dir res -o "$out/res.zip"
"$BT/aapt2" link -I "$API" --manifest AndroidManifest.xml -o "$out/base.apk" "$out/res.zip"
"$BT/d8" --min-api 26 --lib "$API" --output "$out/dex" "$out"/classes/jp/latte/lowmemo/*.class
zip -qj "$out/base.apk" "$out"/dex/*.dex
"$BT/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
if [[ "${UNSIGNED_ONLY:-0}" == 1 ]]; then
  cp "$out/aligned.apk" unsigned.apk
  exit 0
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass env:PASS --out saiyasune-memo.apk "$out/aligned.apk"
"$BT/apksigner" verify --verbose --print-certs saiyasune-memo.apk
"$BT/aapt" dump badging saiyasune-memo.apk > "$out/info"
head -6 "$out/info"
sha256sum saiyasune-memo.apk
