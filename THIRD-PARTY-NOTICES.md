# Third-party notices / Fremde Komponenten

**English:** Bona Nox itself is licensed under the [AGPL-3.0](LICENSE). The Android app (APK) includes the following third-party libraries. All of them are licensed under the Apache License 2.0, which is compatible with the AGPL-3.0. R8 removes unused code at build time, so the APK only contains the parts that are actually used.

**Deutsch:** Bona Nox selbst steht unter der [AGPL-3.0](LICENSE). Die Android-App (APK) enthält die folgenden fremden Bibliotheken. Alle stehen unter der Apache License 2.0, die mit der AGPL-3.0 vereinbar ist. R8 entfernt beim Bauen ungenutzten Code, die APK enthält also nur die tatsächlich genutzten Teile.

## Android app (APK)

| Komponente / Component | Lizenz / License | Copyright |
|---|---|---|
| [Jetpack Compose](https://developer.android.com/jetpack/compose) (ui, foundation, animation, runtime, material3, material-icons-core) | Apache-2.0 | The Android Open Source Project / Google LLC |
| [AndroidX](https://developer.android.com/jetpack/androidx) (core-ktx, activity-compose, lifecycle-runtime-compose and their dependencies) | Apache-2.0 | The Android Open Source Project / Google LLC |
| [Kotlin Standard Library](https://github.com/JetBrains/kotlin) | Apache-2.0 | JetBrains s.r.o. and Kotlin Programming Language contributors |
| [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) | Apache-2.0 | JetBrains s.r.o. and contributors |

The icons from material-icons-core and the pause and volume icons in `ui/BonaNoxIcons.kt` are [Material Symbols/Icons](https://github.com/google/material-design-icons) by Google (Apache-2.0). The app icon is part of Bona Nox (AGPL-3.0-or-later). / Die Icons aus material-icons-core sowie die Pause- und Lautstärke-Icons in `ui/BonaNoxIcons.kt` sind Material Icons von Google (Apache-2.0). Das App-Icon gehört zu Bona Nox (AGPL-3.0-or-later).

## Build and test only / Nur zum Bauen und Testen

These tools are not included in the APK. / Diese Werkzeuge sind nicht in der APK enthalten.

| Komponente / Component | Lizenz / License |
|---|---|
| [Gradle](https://gradle.org) (wrapper), [Android Gradle Plugin](https://developer.android.com/build) | Apache-2.0 |
| [JUnit 4](https://junit.org/junit4/) | EPL-1.0 |
| [Robolectric](https://github.com/robolectric/robolectric) | MIT |
| [Roborazzi](https://github.com/takahirom/roborazzi) | Apache-2.0 |
| AndroidX Test, Compose UI Test | Apache-2.0 |

## Apache License 2.0

The full license text is available at <https://www.apache.org/licenses/LICENSE-2.0>. / Der vollständige Lizenztext steht unter <https://www.apache.org/licenses/LICENSE-2.0>.
