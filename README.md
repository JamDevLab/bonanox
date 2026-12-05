<div align="center">

<img src="docs/icon.svg" width="96" alt="">

# Bona Nox

### Sleep timer for Android

**English** · [Deutsch](README.de.md)

[![Release](https://img.shields.io/github/v/release/JamDevLab/bonanox)](https://github.com/JamDevLab/bonanox/releases/latest)
[![License: AGPL-3.0](https://img.shields.io/badge/License-AGPL--3.0-blue)](LICENSE)
[![CI](https://github.com/JamDevLab/bonanox/actions/workflows/ci.yml/badge.svg)](https://github.com/JamDevLab/bonanox/actions/workflows/ci.yml)

</div>

Bona Nox is a sleep timer for Android, for everyone who falls asleep to music, podcasts or videos. After a countdown, or at a chosen clock time, it fades out and pauses whatever is playing and then turns the screen off, in a way that keeps fingerprint and face unlock working.

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Duration"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Clock time"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="Running"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="Settings">
</p>

## Features

- **Countdown dial** with quick presets that glide the dial to their value. One turn of the dial is 60 minutes; turn it several times for longer timers (up to 12 h).
- **At clock time** mode as an alternative to the countdown: drag the end time on a clock face, tap for an exact time, or use your own clock quick picks.
- **Gradual volume fade-out** before pausing, optional. If playback has stopped, the original volume is restored afterwards.
- **Ongoing notification** with a live countdown and up to three configurable buttons (e.g. −10 min, +10 min, Stop).
- **Still awake?** Near the end, shaking the phone or turning on the screen extends the timer (with a short vibration as confirmation).
- **Quick settings tile**: start with the last duration, tap again to extend.
- **Home screen widgets** in three sizes: large (4×2) with last duration, presets, live countdown and the configured buttons; compact (2×1) with start, extend and stop; quick start (1×1) that starts the last duration with one tap.
- **App shortcuts**: long-press the launcher icon to start one of your presets.
- **Everything configurable**: presets, buttons, fade duration, extension amount and time window, volume restore.
- **Two ways to lock the screen:**
  - **Screen timeout** (default). Bona Nox briefly sets the system screen timeout to the minimum, so the screen turns off on its own a few seconds later (usually 10–15 s, device dependent) and the original timeout is restored right after. Because this is a normal screen-off, fingerprint and face unlock keep working.
  - **Device Admin** (optional). Locks immediately, but Android then requires PIN or pattern on the next unlock.

  If a video app keeps the screen on and the screen timeout has no effect, Bona Nox falls back to Device Admin (if enabled).

  Bona Nox deliberately does not use an accessibility service: Play Protect and many vendors block sideloaded apps that request one.
- **Material 3 / Jetpack Compose UI**, with dark color styles: Night (default), Black (AMOLED), Amber, Mono and Material You (wallpaper colors, Android 12+).
- **Languages:** English and German, switchable per app (in-app language choice).
- **At a glance:** a card on the home screen shows the presets and what happens when the timer ends; tap it to jump to those settings.
- **Battery-optimization hint** in the setup cards, so timers keep running reliably.
- **About section** with version, license and a link to the source code.

## Privacy

- No internet permission.
- No ads, no tracking, no analytics.
- The only system setting Bona Nox changes is the screen timeout, and only for a moment at the end of the timer.

## Quick start

Requires Android 9 (API 28) or newer.

1. Download `BonaNox-X.Y.Z.apk` from the [latest release](https://github.com/JamDevLab/bonanox/releases/latest) and open it on the phone.
2. Allow the permissions the setup cards ask for, pick a duration and tap **Start timer**.

## Installation

- **Checksum (optional):** download `SHA256SUMS.txt` from the same release and run `sha256sum -c SHA256SUMS.txt --ignore-missing`.
- **Unknown sources:** Android asks once to allow installing from your browser or file manager.
- **Updates** are installed the same way, over the existing app. Your settings are kept.

### Setup notes

- **Screen lock:** allow "Modify system settings" for Bona Nox (the app links to the right page).
- **Notifications:** grant the notification permission so the countdown is visible.
- **Alarms and reminders:** allow "Alarms & reminders" (exact alarms) so timers fire punctually.
- **Battery optimization:** some vendors (Xiaomi, Samsung, Huawei) kill background apps aggressively. See [dontkillmyapp.com](https://dontkillmyapp.com) for vendor-specific steps.
- **Device Admin:** if you use it, deactivate it in the app settings (or in the system security settings) before uninstalling Bona Nox.

## Development

Requirements: JDK 17 or newer and the Android SDK (platform 36).

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install app/build/outputs/apk/debug/app-debug.apk`, or copy it to the phone and open it there. CI (GitHub Actions) runs unit tests and lint and builds a debug APK on every push and pull request.

### Screenshots and store graphics

Screenshots are rendered on the JVM with [Roborazzi](https://github.com/takahirom/roborazzi) (no emulator needed) straight into `fastlane/metadata/android/<locale>/images/`. The social preview, the store icon and the feature graphic are made from them with headless Chrome (Node.js, no npm packages):

```sh
./gradlew recordRoborazziDebug -Pscreenshots --tests '*DocScreenshotTest*'
node tools/make-social.mjs
```

`DesignPreviewTest` renders every color style to `app/build/design-preview/` for comparing designs.

### Releasing

Releases are signed APKs built by GitHub Actions when a version tag is pushed.

1. Create a keystore once. Never commit it (`*.jks` and `keystore.properties` are already in `.gitignore`):

   ```sh
   keytool -genkeypair -v -keystore release.jks -alias bonanox \
     -keyalg EC -groupname secp256r1 -validity 10000
   ```

2. Local release builds (`./gradlew assembleRelease`) read the signing config from either
   - `keystore.properties` in the project root with the keys `storeFile`, `storePassword`, `keyAlias`, `keyPassword`, or
   - the environment variables `SIGNING_KEYSTORE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`.

3. For GitHub, add these repository secrets (Settings > Secrets and variables > Actions):
   - `SIGNING_KEYSTORE_BASE64`: output of `base64 -w0 release.jks`
   - `SIGNING_STORE_PASSWORD`
   - `SIGNING_KEY_ALIAS` (optional, default `bonanox`)
   - `SIGNING_KEY_PASSWORD` (optional, default: the store password)

4. Update [CHANGELOG.md](CHANGELOG.md) and [CHANGELOG.de.md](CHANGELOG.de.md), then tag and push:

   ```sh
   git tag vX.Y.Z
   git push origin vX.Y.Z
   ```

The release workflow runs the tests, builds the signed APK (`BonaNox-X.Y.Z.apk`) and publishes it with `SHA256SUMS.txt` as a GitHub release. The release notes are taken from the matching CHANGELOG.md section.

### Project structure

```
app/src/main/java/de/jamdevlab/bonanox/
├── core/     Pure Kotlin timer logic, covered by unit tests
├── service/  Foreground service, alarms, media pause, shake / screen-on watcher
├── shortcuts/ Quick settings tile and launcher shortcuts
├── widget/   Home screen widgets
├── lock/     Screen-timeout lock and Device Admin receiver
└── ui/       Compose screens
```

## Contributing

Issues and pull requests are welcome, see [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md). Please report security issues privately as described in [SECURITY.md](SECURITY.md).

## AI assistance

This project was developed with the help of AI tools (Claude by Anthropic). The maintainer set the requirements, made the design decisions and reviewed and tested the results.

## License

Bona Nox is licensed under the [GNU Affero General Public License v3.0](LICENSE) or later (AGPL-3.0-or-later). Copyright (C) 2026 JamDevLab. Third-party components: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
