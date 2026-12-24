# Changelog

**English** · [Deutsch](CHANGELOG.de.md)

All notable changes are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.4.2] - 2026-12-25

### Fixed

- The music still stops when Android delivers the timer's alarm more than two minutes late.
- Starting a timer no longer opens the notification settings when notifications are not allowed.
- Starting a new timer while the old one is ending no longer keeps other apps' audio blocked.
- A running timer continues after a reboot or an app update.
- "+10 min" also works while the timer is ending and the screen is about to turn off.
- Changed settings (fade, shaking, notification) apply to a timer that is already running.
- Times follow the 12-hour or 24-hour format of the phone.
- A volume left over from an interrupted fade is no longer set when a later timer starts. After a reboot it is restored right away.

### Security

- Other apps can no longer start or change a timer through the invisible helper activity.

## [0.4.1] - 2026-12-19

### Fixed

- If Android ended the app during the volume fade, the original volume is now restored when the timer finishes or is cancelled.
- The quick settings tile no longer crashes when it cannot extend a running timer directly; it falls back to the invisible helper activity.
- The notification setup hint no longer names a fixed "+5 min" button, since the buttons are configurable.

## [0.4.0] - 2026-12-16

### Added

- "Landscape mode" switch: turn the phone sideways and the dial moves to the left, the controls to the right. Off by default.

### Changed

- The minutes-left notification text now reads "25 minutes left".

## [0.3.1] - 2026-12-15

### Added

- "Minutes left in notification" switch: the notification text shows "25 min left" instead of the end time. The countdown at the top stays. Off by default.

## [0.3.0] - 2026-12-12

### Added

- "Bring notification back" switch: if you swipe the notification away while a timer runs (possible since Android 14), it comes back right away. On by default.

### Changed

- The license is now Apache-2.0 (previously AGPL-3.0-or-later). The contributor license agreement (CLA) is dropped. Earlier releases stay under their license.

## [0.2.0] - 2026-12-07

### Added

- Dim screen: the screen gets darker while the volume fades out (optional)
- "Lock with PIN as fallback" switch: device admin can now be turned on directly as a fallback for apps that keep the screen on
- Dimming needs the "Display over other apps" permission, which the settings ask for

### Fixed

- If the screen does not turn off at the end of the timer (for example because a video app keeps it on), the screen timeout is restored right away instead of after 2 minutes
- A screen timeout left at the minimum after the app was killed or reinstalled is reset to 30 s

## [0.1.1] - 2026-12-05

### Changed

- Build tools updated to Kotlin 2.5, Android Gradle Plugin 9.5 and Gradle 9.9. The app works the same as before.
- Clearer README and store description

## [0.1.0] - 2026-12-05

### Added

- **Timer**
  - Countdown dial with multiple turns (one turn = 60 minutes, up to 12 h)
  - Clock-time mode as an alternative to the countdown, with a clock face dial and configurable clock quick picks
  - Home screen card with quick picks and what happens when the timer ends
  - Configurable quick presets
- **End of timer**
  - Volume fade-out of up to 120 s
  - Pauses media via audio focus and media key
  - Switch to restore the original volume afterwards
  - Screen lock via screen timeout, so fingerprint and face unlock keep working
  - Optional Device Admin lock, also used as fallback when a video app keeps the screen on
- **Still awake?**
  - Shake the phone to extend the timer
  - Turning on the screen extends the timer
  - Configurable extension amount and time window
- **Controls**
  - Ongoing notification with three configurable buttons (default +10, −10, Stop)
  - Quick settings tile
  - Home screen widgets in three sizes: large (4×2), compact (2×1) and quick start (1×1)
  - Launcher shortcuts
- **App**
  - Material 3 dark design with color styles: Night, Black (AMOLED), Amber, Mono, Material You
  - Remembers the last duration, clock time and mode
  - Start animation: the ring winds up in place, then countdown and buttons follow
  - TalkBack support for the dial (swipe up/down changes it in 5-minute steps)
  - English and German with in-app language choice
  - Setup cards, including battery optimization
  - About section with version, license and source link
- **Privacy**
  - No internet permission
  - No ads, no tracking

[Unreleased]: https://github.com/JamDevLab/bonanox/compare/v0.4.2...HEAD
[0.4.2]: https://github.com/JamDevLab/bonanox/compare/v0.4.1...v0.4.2
[0.4.1]: https://github.com/JamDevLab/bonanox/compare/v0.4.0...v0.4.1
[0.4.0]: https://github.com/JamDevLab/bonanox/compare/v0.3.1...v0.4.0
[0.3.1]: https://github.com/JamDevLab/bonanox/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/JamDevLab/bonanox/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/JamDevLab/bonanox/compare/v0.1.1...v0.2.0
[0.1.1]: https://github.com/JamDevLab/bonanox/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/JamDevLab/bonanox/releases/tag/v0.1.0
