# LamazTV

LamazTV is a free playlist player for Android TV, Google TV, and compatible Android-based Fire TV devices. Add a playlist and streams you have permission to use. LamazTV does not include IPTV accounts, subscriptions, or paid channels.

The TV APK supports ARM64 and ARMv7, and requires Android 8.0 (API 26) or later. On Fire TV, use an Android-based Fire OS version that meets that minimum. The x86_64 build is intended for compatible emulators.

## Install

Open the latest GitHub Release for LamazTV and download **LamazTV.apk**. The asset name stays the same in each release so the direct latest-release link can be used with Downloader.

## Build from source

Use JDK 25, the Gradle wrapper, and Android SDK Platform 37.0. Build the ARM APK with the command below. Supply your own signing configuration if you distribute builds under your own key.

```powershell
.\gradlew.bat :app:assembleStandardRelease
```

Release builds can point the updater at their own repository with the Gradle property `lamaztv.releaseRepo`. Use `assembleX86_64Release` for the emulator variant.

## Source and credits

LamazTV is a modified version of [OwnTV 5.2.2](https://github.com/ahXN00/OwnTV/tree/4205733704dcf6b06eed5f0cd88da3f26d86b5fd). The LamazTV changes, last updated on 2026-12-08, include branding, its launch sequence, playlist refresh from Home, league favorites in Sports, support for an initial French EPG source, and provider-supplied movie and series details. See [the upstream README and credits](docs/OwnTV-README.md).

The application is distributed under [GPLv3](LICENSE). Each release provides the matching LamazTV source archive and the corresponding sources and build scripts for [OwnTV Core and Player Core 1.0.71](https://github.com/ahXN00/OwnTV_Core/tree/core-1.0.71) and [OwnTV libmpv 2026.11.0](https://github.com/ahXN00/OwnTV_libmpv/tree/v2026.11.0). Their original notices and license texts are in the source archives.
