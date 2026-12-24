# cove

An offline, remote-first Android TV home screen. Native Java, no third-party runtime dependencies. Built for a 16∶9 Android TV box and tested on an onn. 4K Streaming Box running Android 14.

## Remote

- Left and Right move between YouTube, Spotify, Netflix, Settings, Play Store and Apps. OK opens the selected item.
- Up changes the photo. The three images rotate every five minutes on Home.
- Down or Menu opens the TV app grid. Back closes it.
- Home returns through the optional cove Home service on Google TV.

## Rendering

A fixed-size SurfaceView draws a UHD scene on a 4K display even when Android reports a 1080p logical workspace. The second surface is 3840 × 480 and draws only the focus animation. A worker decodes the JPEG and runs three separable blur passes on a small copy. The launcher releases scene references after 30 seconds away. The system controls memory reclamation.

## Local build

Use JDK 17, Android SDK platform 35 and Android build tools 35. Export JAVA_HOME, BT (the build-tools version directory) and ANDROID_JAR (the full path to android.jar). On macOS you can prepare your own photos with the included Swift helper.

```sh
mkdir -p assets build
swiftc Photos.swift -o build/photos
build/photos first.HEIC second.HEIC third.HEIC
./build.sh
adb install --no-incremental -r build/cove.apk
adb shell am start -n dev.amanrv.cove/.Home
```

Alternatively put three 3840 × 2160 JPEGs in assets named scene0.jpg through scene2.jpg. Without photos, the build uses gradients. Optional local PNGs 544007664, 324684580, 363590051 and settings supply icon art. The source uses installed TV banners or generated symbols when these files are absent. Inter is bundled under its included OFL. Personal photos, third-party icon files, the local development keystore and APKs are excluded from version control. A personalized APK contains the photos and icons. Keep it private. The local development key is for device testing only. Keep local.jks to sign updates.

## Home and privacy

No internet, account, shared media or notification permissions. The optional accessibility service receives window-state events only from Google TV Launcher. It checks the Home activity class and starts cove. It cannot retrieve window contents. The Android system and launched apps have their own permissions.

On a box that pins Google TV, turn on cove Home in Settings → System → Accessibility. Leave the stock launcher and recovery components enabled. Turn off cove Home there to return to Google TV. Disable competing Home overrides. No root or boot script is needed.
