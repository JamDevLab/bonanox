# Bona Nox

Android sleep timer: after a countdown or at a clock time it fades out and pauses media, then turns the screen off so that fingerprint unlock keeps working. Profile: android-app (JamDevLab playbook, `~/workspace/01-opensource-playbook`).

## Commands

```bash
./gradlew testDebugUnitTest      # run before reporting anything as done
./gradlew lintDebug assembleRelease
./gradlew recordRoborazziDebug -Pscreenshots --tests '*DocScreenshotTest*'   # store/README screenshots
node tools/make-social.mjs       # regenerate docs/social-preview.png, icon.png, featureGraphic.png
```

WSL has about 6 GB RAM: Gradle, Kotlin and the test JVM are capped in `gradle.properties` and `app/build.gradle.kts`. Run Gradle tasks one at a time with a timeout.

## Structure

- `core/`: pure Kotlin logic (timer, dial and clock math), no Android imports, every function tested in `app/src/test/.../core/`.
- `service/`: foreground `TimerService`, alarms, media pause, fade, shake/screen-on watcher. `TimerStore` holds the state for UI, widgets and tile.
- `lock/`: `ScreenLocker` (screen-timeout trick, Device Admin fallback), `ScreenOverlay` (dimming, leaving apps that keep the screen on).
- `ui/`: Compose screens. `MainActivity.kt` holds the home screen (`SetupPanel`, `RunningPanel`), `Dials.kt`/`ClockDial.kt` the dials.
- `ui/Theme.kt`: color styles (`DesignStyle`) and type tokens; the only place for design values.
- `widget/`, `shortcuts/`: RemoteViews widgets, quick settings tile, launcher shortcuts.
- Screenshot tests in `app/src/test/.../screenshots/` only run with `-Pscreenshots`.

## Must not break

- Package ID `de.jamdevlab.bonanox` and the release signing key: changing either makes updates impossible.
- SharedPreferences keys in `AppSettings.kt` and `TimerStore`: renaming them resets users' settings or loses a running timer.
- Widget receiver class names in the manifest: renaming removes placed widgets from home screens.
- The screen timeout must always be restored (`ScreenLocker.restoreTimeout` in a `finally`), otherwise the user's display timeout stays at the minimum.
- SetupPanel and RunningPanel share the same layout below the dial (card + 64 dp button), so the ring stays in place on start. Change both together.

## Exceptions to the playbook

- Material 3 skill lives as a copy in `.claude/skills/material-3/` (gitignored), source in `SOURCE.txt` there.
