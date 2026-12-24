# cove

A minimal Google TV launcher that recreates the look and feel of Apple TV.

![cove Home with a garden and pond wallpaper](docs/cove-garden.png)

<p>
  <img src="docs/cove-alpine-cabin.png" width="49%" alt="cove Home with an alpine cabin wallpaper">
  <img src="docs/cove-mountain-valley.png" width="49%" alt="cove Home with a mountain valley wallpaper">
</p>

## Using cove

Use Left and Right to pick an app and OK to open it. Press Down or Menu to see all your TV apps. Press Back to return to the dock.

Press Up on Home to change the wallpaper. It also changes every five minutes.

![Apps with Settings selected](docs/cove-app-grid.png)

## Build and install

Tested on an onn. 4K Streaming Box running Android 14.

Install JDK 17, Android SDK Platform 35, Build Tools 35, zip and adb. Set JAVA_HOME and ANDROID_HOME to your JDK and Android SDK folders.

```sh
export BT="$ANDROID_HOME/build-tools/35.0.0"
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
./build.sh
adb install --no-incremental -r build/cove.apk
adb shell am start -n dev.amanrv.cove/.Home
```

Keep the local.jks development key private. You need it to install updates over your existing build.

## Home button

If Google TV takes over the Home button, turn on **cove Home** in Settings → System → Accessibility. Leave the stock launcher enabled. Turn off cove Home to go back to Google TV.

The optional service checks when Google TV Home opens. It cannot read screen contents. cove runs offline and needs no Google account.

## Wallpapers

The build includes three simple landscapes. To use your own photos, put three 3840 × 2160 JPEGs in the assets folder before building. Name them scene0.jpg, scene1.jpg and scene2.jpg.

On macOS you can make copies from HEIC photos with the included helper.

```sh
mkdir -p assets build
swiftc Photos.swift -o build/photos
build/photos first.HEIC second.HEIC third.HEIC
./build.sh
```

Git ignores the assets folder. Your APK contains the photos you use.

Inter is included under the [SIL Open Font License](fonts/OFL.txt).
