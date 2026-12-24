#!/bin/bash
set -eu
export PATH="$JAVA_HOME/bin:$BT:$PATH"
umask 077
mkdir -p build/classes assets
media=$(mktemp -d build/media.XXXXXXXX)
cp fonts/* "$media"/
for f in assets/scene[012].jpg; do if [ -f "$f" ]; then cp "$f" "$media"/; fi; done
aapt2 compile --dir res -o build/res.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A "$media" -o build/base.apk build/res.zip
javac --release 11 -cp "$ANDROID_JAR" -d build/classes *.java
d8 --min-api 28 --lib "$ANDROID_JAR" --output build build/classes/dev/amanrv/cove/*.class
(cd build && zip -q base.apk classes.dex)
zipalign -f 4 build/base.apk build/aligned.apk
if [ ! -f local.jks ]; then
  keytool -genkeypair -keystore local.jks -alias local -storepass android -keypass android -keyalg RSA -keysize 3072 -validity 10000 -dname CN=cove
fi
apksigner sign --ks local.jks --ks-pass pass:android --out build/cove.apk build/aligned.apk
apksigner verify build/cove.apk
aapt dump permissions build/cove.apk
