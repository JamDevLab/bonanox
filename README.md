# Dusk

Dusk is a sleep timer for Android. After a countdown, or at a chosen clock time, it pauses whatever media is playing and then locks the screen.

## Features

- **Countdown dial** with quick presets (15, 30, 45, 60 and 90 minutes).
- **At clock time** mode as an alternative to the countdown.
- **Gradual volume fade-out** before pausing, optional. If playback has stopped, the original volume is restored afterwards.
- **Ongoing notification** with a live countdown and +5 min, +15 min and Stop buttons.
- **Two ways to lock the screen:**
  - **Accessibility service** (default). It behaves like pressing the power button, so fingerprint and face unlock keep working.
  - **Device Admin** (fallback). Android then requires PIN or pattern on the next unlock.
- **Material 3 / Jetpack Compose UI**, dark by default, with optional Material You colors.
- **Languages:** English and German.

## Privacy

- No internet permission.
- No ads, no tracking, no analytics.
- The accessibility service cannot read screen content. It only performs the lock action.

## Requirements

- Android 9 (API 28) or newer.

## Setup notes

- **Android 13 and newer:** sideloaded apps must first allow restricted settings before the accessibility service can be enabled. Open App info, tap the ⋮ menu and choose "Allow restricted settings". Then enable the accessibility service.
- **Notifications:** grant the notification permission so the countdown is visible.
- **Alarms and reminders:** allow "Alarms & reminders" (exact alarms) so timers fire punctually.
- **Battery optimization:** some vendors (Xiaomi, Samsung, Huawei) kill background apps aggressively. See [dontkillmyapp.com](https://dontkillmyapp.com) for vendor-specific steps.
- **Device Admin:** if you use it, deactivate it in the app settings (or in the system security settings) before uninstalling Dusk.

## Building

Requirements: JDK 17 or newer and the Android SDK (platform 36).

```sh
# Unit tests
./gradlew testDebugUnitTest

# Debug APK
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install app/build/outputs/apk/debug/app-debug.apk`, or copy it to the phone and open it there.

## Project structure

```
app/src/main/java/app/dusk/sleeptimer/
├── core/     Pure Kotlin timer logic, covered by unit tests
├── service/  Foreground service, alarms, media pause
├── lock/     Accessibility service and Device Admin receiver
└── ui/       Compose screens
```

## License

Dusk is licensed under the GNU Affero General Public License v3.0 (AGPL-3.0). See [LICENSE](LICENSE).

## AI assistance

AI tools were used during the development of this project.
