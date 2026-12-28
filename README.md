# AdVoid

[Download the private Android release](https://github.com/NandiVardhan2007/Advoid/releases/latest)

AdVoid selects between Google’s YouTube installation and a separately signed, experimental native build. The single release APK contains the patched player. It downloads MicroG 8.0.0 ARM64 from [Morphe](https://morphe.software/microg) when requested. The installer verifies the SHA-256 hash of each file before requesting Android installation. No GitHub login is needed inside AdVoid.

## Set up a phone

Use an ARM64 phone running Android 12L (API 32) or newer with Google YouTube installed. Device policies, Android security settings and manufacturer restrictions can affect setup. This specific player build came from an English ARM64 xxhdpi split set. Other configurations may behave differently.

1. If you installed an earlier debug build, uninstall **AdVoid only** first. Its signing certificate differs. Leave YouTube and MicroG installed.
2. Install the release APK and open AdVoid. Allow installations from AdVoid when requested. Return to AdVoid, choose Download MicroG and confirm installation. Then install the bundled player. Existing packages are detected. You can revoke the install permission afterward.
3. To route the stock icon, open Accessibility settings and enable AdVoid YouTube routing. This optional service listens for YouTube window changes without reading the screen. Android may restrict sideloaded accessibility services. The original app can appear briefly or redirect on return from Recents.
4. For link routing, disable supported links for stock YouTube, then assign youtube.com, www.youtube.com, m.youtube.com and youtu.be to AdVoid. Other links formerly handled by YouTube may now open in a browser. Some in-app browsers ignore Android routing.
5. Test the original icon with filtering on and off. Turning off selects Google’s app. It does not modify ongoing playback. For direct launch use the button inside AdVoid.

The Morphe 2.8.0 filter on YouTube 21.51.370 is experimental. Ad removal varies by placement. There is no guarantee of complete blocking. The Google app remains intact. To undo setup, disable routing, restore stock links and remove the controller and patched package. Remove MicroG only if no other installed app needs it.

## Build and release

Use JDK 17 and Android SDK 35. The Android project is in controller. Private APK inputs and signing material are excluded from Git. Restore the pinned payload from the first private release before building.

```bash
gh release download v1.0.0 -p AdVoid-1.0.0.apk
mkdir -p controller/src/main/assets
unzip -p AdVoid-1.0.0.apk assets/player.bin > controller/src/main/assets/player.bin
cd controller
./gradlew assembleRelease
```

The local build is unsigned unless ADVOID_KEYSTORE and ADVOID_PASSWORD are set. The PKCS12 alias is advoid. The release signing certificate SHA-256 is A6262A41553B2A090E5DF483ACDE942493DB79106E7C5AD3D15B85FBAB848D71.

Actions uses ADVOID_KEYSTORE_BASE64 and ADVOID_KEYSTORE_PASSWORD. Keep the private v1.0.0 release available as the seed. Manual workflow dispatch on main builds and verifies without publishing. For a new release, increase versionCode and versionName in controller/build.gradle, commit, then push the matching vX.Y.Z tag. The workflow signs and publishes only for tag pushes in the private repository. Review changes to workflows and restrict write access to trusted contributors.

The Windows native folder contains the original local preparation and update-check tools. Do not publish the bundled third-party software outside this private repository. The archived web prototype, tests and extension are included for development history. They are separate from the release app. See [prior experiments](LEGACY.md) and [native device tests](controller/README.md).
