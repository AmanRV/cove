# cove

A lightweight, offline Android TV launcher with a frosted five-app dock, rotating 4K wallpapers and a remote-friendly app grid.

![cove home screen with five favorites over a layered sunset](docs/home.png)

## Remote controls

| Button | Action |
| --- | --- |
| Left or Right | Move between favorites |
| OK | Launch the selected app |
| Down or Menu | Open the Apps grid |
| Back | Close the grid |
| Up on Home | Show the next wallpaper |
| Home | Return to cove when Home routing is enabled |

The dock includes YouTube, Spotify, Netflix, Settings and Google Play. The Apps grid lists installed TV apps. Wallpapers change every five minutes while Home is visible.

![cove Apps grid over a blurred version of the sunset](docs/apps.png)

## Build and install

Tested on an onn. 4K Streaming Box running Android 14. The project requires JDK 17, Android SDK Platform 35, Build Tools 35, zip and adb. Set JAVA_HOME and ANDROID_HOME to your JDK and Android SDK directories.

```sh
export BT="$ANDROID_HOME/build-tools/35.0.0"
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
./build.sh
adb install --no-incremental -r build/cove.apk
adb shell am start -n dev.amanrv.cove/.Home
```

The build creates a local development key. Keep local.jks private and reuse it when installing updates. Use your own release signing process for distribution.

## Wallpapers

A fresh build draws three landscapes locally. To use photos, put three 3840 × 2160 JPEGs in assets named scene0.jpg, scene1.jpg and scene2.jpg before building. On macOS the included Swift helper prepares 16∶9 copies of your originals.

```sh
mkdir -p assets build
swiftc Photos.swift -o build/photos
build/photos first.HEIC second.HEIC third.HEIC
./build.sh
```

The assets folder is ignored by Git. A personalized APK contains your photos, so keep that build private.

## Home routing and privacy

On TVs that pin Google TV Home, open Settings → System → Accessibility and enable **cove Home**. Disable other Home overrides. Leave the stock launcher enabled. Turn off cove Home to return to the original launcher.

The optional service receives window-state events from Google TV Launcher and checks for its Home activity. It cannot retrieve window contents. cove requests no internet, account, shared media or notification permissions. Apps you launch have their own permissions.

## Rendering

The wallpaper surface requests 3840 × 2160 on UHD displays. A separate 3840 × 576 surface handles focus changes without repainting the full scene. A worker decodes the wallpaper and blurs a reduced copy for the dock and clock. The Apps grid slides into view, then renders at the display surface resolution.

The launcher uses native Android views and Canvas. Inter is bundled under the [SIL Open Font License](fonts/OFL.txt). App marks belong to their respective owners.
