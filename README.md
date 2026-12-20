<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Daymark icon" width="96" />

# Daymark

**A Material You countdown widget and companion app for Android.**

Live day counts on your home screen, wallpaper-matched theming, and automatic midnight refresh.

[![Download APK](https://img.shields.io/badge/Download-DAYMARK-v1.0-0877d2?style=for-the-badge&logo=android&logoColor=white)](https://github.com/akanni-fijab/daymark/releases/latest/download/daymark-v1.0.apk)

</div>

## About

Daymark keeps the days that matter in view. Place a countdown widget on your home screen,
pick a target date and an optional label, and Daymark counts down the days left — then
automatically flips to counting days since (or showing "Passed", if you prefer) once the date
arrives. Everything is stored locally on the device.

## Features

- **Home screen widgets** in three layouts: compact `2×1`, square `2×2`, and wide `4×2`
- **Live day counts** with optional event labels (e.g. "Tokyo Trip", "Anniversary")
- **Today / Tomorrow / Yesterday** states plus configurable behavior after the date passes
  (count days since, or show "Passed")
- **Automatic midnight refresh** using WorkManager, with extra safety triggers for date,
  time, and timezone changes, reboots, and app updates
- **Material You dynamic theming** on Android 12+ with warm fallback palettes for older versions
- **Companion app** to create, preview, edit, and delete countdowns and to pin a widget to the
  home screen
- **Quick date presets** when configuring: Tomorrow, +7, +30, and +100 days
- **Local-first**: countdowns are stored on-device with Jetpack DataStore — no account or
  network connection required

## Download

Grab the latest APK from the [Releases page](https://github.com/akanni-fijab/daymark/releases/latest):

**[Download Daymark v1.0 APK](https://github.com/akanni-fijab/daymark/releases/latest/download/daymark-v1.0.apk)**

- Package: `com.aistudio.daymark.qvtxrk`
- Version: `1.0` (versionCode `1`)
- Minimum Android: **Android 7.0 (API 24)**
- Target SDK: **37**

> The prebuilt APK is debug-signed for easy sideloading and testing. Enable "Install unknown
> apps" for your browser/file manager, then open the APK to install.

## Usage

1. Open **Daymark** and tap **New Countdown** to create a saved countdown, or tap
   **Add Widget to Home Screen** to pin one directly.
2. You can also long-press your home screen → **Widgets** → drag **Day Countdown** onto your
   home screen.
3. When the widget opens its configuration screen, choose a target date, add an optional
   label, and pick what happens after the date passes.
4. Tap any placed widget at any time to edit it.

## Building from source

### Prerequisites

- JDK 17 or newer (built and tested with OpenJDK 27)
- Android SDK with **platform 37** and **build-tools 37.0.0**
- Android Studio (optional)

### Steps

```bash
git clone https://github.com/akanni-fijab/daymark.git
cd daymark

# Point Gradle at your Android SDK
echo "sdk.dir=$HOME/android-sdk" > local.properties

# Optional: provide the default secrets file
cp .env.example .env

# The debug build uses the standard Android debug keystore at ./debug.keystore
keytool -genkeypair -v -keystore debug.keystore -storepass android \
  -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
  -validity 10000 -dname "CN=Android Debug,O=Android,C=US"

# Build the APK
./gradlew assembleDebug
```

The APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

Install it on a connected device or emulator with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Run unit tests with:

```bash
./gradlew testDebugUnitTest
```

### Release builds

Release builds expect a keystore named `my-upload-key.jks` in the project root (or at
`$KEYSTORE_PATH`) with alias `upload`, plus `STORE_PASSWORD` and `KEY_PASSWORD` environment
variables. These are intentionally not committed to the repository.

## Project structure

```
.
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/         # DataStore-backed countdown repository
│       │   │   ├── model/        # Timezone-safe day math and countdown states
│       │   │   ├── ui/           # Compose home, config screen, themes, widgets
│       │   │   └── widget/       # Glance app widget, config activity, schedulers
│       │   └── res/              # Layouts, drawables, fonts, strings
│       ├── test/                 # Unit and Robolectric tests
│       └── androidTest/          # Instrumented tests
├── gradle/libs.versions.toml     # Dependency and plugin versions
├── build.gradle.kts
└── settings.gradle.kts
```

## Tech stack

- **Kotlin** 2.4.21
- **Jetpack Compose** with Material 3
- **Jetpack Glance** for app widgets
- **Jetpack DataStore** for local persistence
- **WorkManager** for midnight refresh
- **Gradle** 9.3.1 with AGP 9.1.1

## Credits

Originally scaffolded and exported from [Google AI Studio](https://ai.google.dev/).
