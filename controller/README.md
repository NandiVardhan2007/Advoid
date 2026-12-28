# Historical native tests through AdVoid 0.7

AdVoid is a launcher for two native packages. Version 0.7 had no network permission. Version 1.0 adds download access for setup. Its optional Accessibility service listens only for original YouTube window-state changes, without screen content access. The switch persists locally and selects the package for the Open button and assigned HTTP(S) links. When enabled in Accessibility, LaunchService opens the patched package on seeing the original main window while filtering is on. It may also redirect when returning from Recents. It does not rewrite the original icon. Morphe settings in the patched app control the filters themselves.

Build AdVoid with JDK 17, Android SDK 35 and Gradle 8.11.1 using gradle -p controller assembleDebug. The legacy web viewer and old accessibility implementation are not used by this launcher.

## Motorola Edge 50 Pro

The original com.google.android.youtube 21.51.370 installation remains intact. Morphe Desktop and patches v2.8.0 merged the four device splits and applied Hide ads and MicroG support. Its supported version list excludes this build. The patcher version check was overridden for this experimental copy. See native/native-test.log for application and localization warnings. The locally signed native/native-test.apk installs as app.morphe.android.youtube and uses the separate app.morphe.android.gms companion (MicroG-RE 8.0.0 ARM64 with icon). No account added. Battery optimization unchanged. The exemption prompt may recur.

The native switch test on the phone confirmed the foreground package com.google.android.youtube for off and app.morphe.android.youtube for on. Three signed-out video starts in the patched package showed content without an observed pre-roll or sponsored watch-page banner. No controlled exposure to known unskippable inventory. Mid-roll coverage, every banner format, signed-in playback and future updates remain unverified. Creator promotions embedded in videos and product links can remain visible.

## Previous 0.4 shortcut and link tests

On the Motorola, the pinned YouTube via AdVoid shortcut opened the patched app, the original app and then the patched app in an on/off/on test. The original app icons are unchanged. The launcher may show the long label YouTube via AdVoid.

Android user 0 has AdVoid selected for youtube.com, www.youtube.com, m.youtube.com and youtu.be. Stock YouTube supported-link handling was turned off to allow this selection. Android package manager resolution with MATCH_DEFAULT_ONLY returned Route for all four domains. Both target packages resolved watch, short, mobile Shorts, channel, playlist, live, home and subscription URLs. Actual external link playback was not tested. In-app browsers and explicitly targeted intents can bypass the router.

To undo default handling, disable supported links for AdVoid in Android app settings and enable them for the original YouTube. Remove the shortcut from the home screen if desired. The switch alone changes forwarding, not OS settings.


## Single-icon update (0.6)

Installed native/drawer.apk over native/native-test.apk with the same local signing identity. Only the eight launcher category lines changed in the decoded manifest. The controller opens the existing exported application home alias. Both apps remain listed in Android Settings. Reinstalling native/native-test.apk restores the second icon. Updating to another patched release may bring that icon back.

Motorola Edge 50 Pro test using app drawer search for YouTube and tapping the only matching icon each time. Android activity log showed original then patched at 16:02:03, original only at 16:02:22, original then patched at 16:02:40. Filtering left on.

## Update checks (0.7)

From the project root in PowerShell run ./native/Check-Update.ps1 -Apk native/drawer.apk for validation only. Adding -InstallOn followed by the ADB device serial installs after validation and checks both launcher counts. This check covers only installations through that script. It verifies the local signing certificate, patched package, absence of launcher entries, and the exported home alias and target. Direct installs bypass it. AdVoid checks the current launcher entries on resume and resolves the current original home activity in addition to known names.

On-device test: upgraded AdVoid 0.6 to 0.7 and installed the same patched 21.51.370 build over itself. Validation rejected native-test.apk before install. One Motorola drawer result throughout. On/off/on selected patched, stock, patched at 16:08:05, 16:08:23, 16:08:38. Accessibility remained enabled. No reboot or newer YouTube version tested.

