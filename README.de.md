<div align="center">

<img src="docs/icon.svg" width="96" alt="">

# Bona Nox

### Sleep timer for Android

[English](README.md) · **Deutsch**

[![Release](https://img.shields.io/github/v/release/JamDevLab/bonanox)](https://github.com/JamDevLab/bonanox/releases/latest)
[![License: AGPL-3.0](https://img.shields.io/badge/License-AGPL--3.0-blue)](LICENSE)
[![CI](https://github.com/JamDevLab/bonanox/actions/workflows/ci.yml/badge.svg)](https://github.com/JamDevLab/bonanox/actions/workflows/ci.yml)

</div>

Bona Nox ist ein Sleep-Timer für Android für alle, die mit Musik, Podcasts oder Videos einschlafen. Nach einem Countdown oder zu einer festen Uhrzeit blendet die App die Wiedergabe aus, pausiert sie und schaltet den Bildschirm aus. Fingerabdruck- und Gesichtsentsperrung funktionieren danach weiter.

<p>
  <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/1.png" width="200" alt="Dauer"> <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/2.png" width="200" alt="Uhrzeit"> <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/3.png" width="200" alt="Läuft"> <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/4.png" width="200" alt="Einstellungen">
</p>

## Funktionen

- **Countdown-Drehregler**: Eine Umdrehung sind 60 Minuten, mehrere Umdrehungen ergeben bis zu 12 h. Ein Tipp auf die Schnellwahl dreht den Regler mit einer kurzen Animation dorthin.
- **Uhrzeit-Modus** als Alternative zum Countdown: Endzeit am Ziffernblatt ziehen, für eine genaue Uhrzeit antippen oder eigene Uhrzeit-Schnellwahl nutzen.
- **Auf einen Blick:** Eine Karte auf dem Startbildschirm zeigt die Schnellwahl und was am Timer-Ende passiert. Ein Tipp darauf öffnet diese Einstellungen.
- **Optionales Ausblenden der Lautstärke** vor dem Pausieren. Wurde die Wiedergabe gestoppt, wird danach die ursprüngliche Lautstärke wiederhergestellt.
- **Bildschirm abdunkeln** (optional): Der Bildschirm wird dunkler, während die Lautstärke sinkt.
- **Dauerhafte Benachrichtigung** mit laufendem Countdown und bis zu drei konfigurierbaren Buttons (z. B. −10 Min, +10 Min, Stopp).
- **Noch wach?** Kurz vor Ende verlängert Schütteln des Handys oder Einschalten des Displays den Timer (mit kurzer Vibration als Bestätigung).
- **Schnelleinstellungs-Kachel**: Start mit der letzten Dauer, erneutes Tippen verlängert.
- **Homescreen-Widgets** in drei Größen: groß (4×2) mit letzter Dauer, Schnellauswahlen, laufendem Countdown und den konfigurierten Buttons; kompakt (2×1) mit Starten, Verlängern und Stopp; Schnellstart (1×1), der die letzte Dauer mit einem Tippen startet.
- **App-Verknüpfungen**: Halte das Launcher-Symbol gedrückt, um eine deiner Schnellauswahlen zu starten.
- **Alles konfigurierbar**: Schnellauswahlen, Buttons, Dauer des Ausblendens, Länge und Zeitfenster der Verlängerung, Lautstärke wiederherstellen.
- **Zwei Arten, den Bildschirm zu sperren:**
  - **Bildschirm-Timeout** (Standard). Bona Nox setzt kurz das System-Timeout auf das Minimum, sodass sich der Bildschirm wenige Sekunden später von selbst ausschaltet (meist 10 bis 15 s, je nach Gerät). Danach wird das ursprüngliche Timeout sofort wiederhergestellt. Da es ein normales Ausschalten ist, funktionieren Fingerabdruck- und Gesichtsentsperrung weiterhin.
  - **Geräteadministrator** (optional). Sperrt sofort, Android verlangt danach aber beim nächsten Entsperren PIN oder Muster.

  Manche Apps halten den Bildschirm an, zum Beispiel Video-Player oder Apps mit Kurzvideos. Dann greift das Bildschirm-Timeout nicht. Ist der Geräteadministrator aktiviert, sperrt Bona Nox nach 45 s darüber (danach ist einmal die PIN nötig). Einschalten lässt sich das in den Einstellungen unter „Notfalls mit PIN sperren“.

  Bona Nox verwendet bewusst keinen Bedienungshilfen-Dienst: Play Protect und viele Hersteller blockieren Apps aus anderen Quellen, die einen solchen anfordern.
- **Material-3-/Jetpack-Compose-Oberfläche**, mit dunklen Farbstilen: Nacht (Standard), Schwarz (AMOLED), Bernstein, Mono und Material You (Hintergrundbildfarben, ab Android 12).
- **Sprachen:** Englisch und Deutsch, pro App umschaltbar (Sprachauswahl in der App).
- **Hinweis zur Akku-Optimierung** in den Einrichtungskarten, damit Timer zuverlässig laufen.
- **Info-Bereich** mit Version, Lizenz und Link zum Quellcode.

## Datenschutz

- Keine Internet-Berechtigung.
- Keine Werbung, kein Tracking, keine Analyse.
- Die einzige Systemeinstellung, die Bona Nox ändert, ist das Bildschirm-Timeout, und nur kurz am Ende des Timers.

## Schnellstart

Benötigt Android 9 (API 28) oder neuer.

1. `BonaNox-X.Y.Z.apk` aus dem [neuesten Release](https://github.com/JamDevLab/bonanox/releases/latest) herunterladen und auf dem Handy öffnen.
2. Die Berechtigungen aus den Einrichtungskarten erlauben, eine Dauer wählen und **Timer starten** tippen.

## Installation

- **Prüfsumme (optional):** `SHA256SUMS.txt` aus demselben Release laden und `sha256sum -c SHA256SUMS.txt --ignore-missing` ausführen.
- **Unbekannte Quellen:** Android fragt einmal, ob Browser oder Dateimanager Apps installieren dürfen.
- **Updates** werden genauso installiert, über die vorhandene App. Deine Einstellungen bleiben erhalten.

### Einrichtungshinweise

- **Bildschirmsperre:** Erlaube Bona Nox „Systemeinstellungen ändern“ (die App verlinkt die richtige Seite).
- **Benachrichtigungen:** Erteile die Benachrichtigungsberechtigung, damit der Countdown sichtbar ist.
- **Alarme und Erinnerungen:** Erlaube „Alarme & Erinnerungen“ (exakte Alarme), damit Timer pünktlich auslösen.
- **Akku-Optimierung:** Manche Hersteller (Xiaomi, Samsung, Huawei) beenden Hintergrund-Apps aggressiv. Herstellerspezifische Schritte findest du auf [dontkillmyapp.com](https://dontkillmyapp.com).
- **Über anderen Apps einblenden** (optional): Nötig für das Abdunkeln. Die Einstellungen fragen danach, wenn du es einschaltest.
- **Geräteadministrator:** Wenn du ihn nutzt, deaktiviere ihn vor dem Deinstallieren von Bona Nox in den App-Einstellungen (oder in den System-Sicherheitseinstellungen).

## Entwicklung

Voraussetzungen: JDK 17 oder neuer und das Android SDK (Plattform 36).

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Die APK liegt danach in `app/build/outputs/apk/debug/app-debug.apk`. Installieren mit `adb install app/build/outputs/apk/debug/app-debug.apk` oder die Datei aufs Handy kopieren und dort öffnen. Die CI (GitHub Actions) führt bei jedem Push und Pull Request Unit-Tests und Lint aus und baut eine Debug-APK.

### Screenshots und Store-Grafiken

Die Screenshots werden mit [Roborazzi](https://github.com/takahirom/roborazzi) auf der JVM gerendert (kein Emulator nötig) und landen direkt in `fastlane/metadata/android/<locale>/images/`. Daraus erzeugt headless Chrome das Social Preview, das Store-Icon und die Feature-Grafik (Node.js, keine npm-Pakete):

```sh
./gradlew recordRoborazziDebug -Pscreenshots --tests '*DocScreenshotTest*'
node tools/make-social.mjs
```

`DesignPreviewTest` rendert alle Farbstile nach `app/build/design-preview/`, um Designs zu vergleichen.

### Release erstellen

Releases sind signierte APKs, die GitHub Actions baut, sobald ein Versions-Tag gepusht wird.

1. Erstelle einmalig einen Keystore. Committe ihn niemals (`*.jks` und `keystore.properties` stehen bereits in der `.gitignore`):

   ```sh
   keytool -genkeypair -v -keystore release.jks -alias bonanox \
     -keyalg EC -groupname secp256r1 -validity 10000
   ```

2. Lokale Release-Builds (`./gradlew assembleRelease`) lesen die Signierkonfiguration entweder aus
   - `keystore.properties` im Projektverzeichnis mit den Schlüsseln `storeFile`, `storePassword`, `keyAlias`, `keyPassword`, oder aus
   - den Umgebungsvariablen `SIGNING_KEYSTORE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`.

3. Lege für GitHub diese Repository-Secrets an (Settings > Secrets and variables > Actions):
   - `SIGNING_KEYSTORE_BASE64`: Ausgabe von `base64 -w0 release.jks`
   - `SIGNING_STORE_PASSWORD`
   - `SIGNING_KEY_ALIAS` (optional, Standard `bonanox`)
   - `SIGNING_KEY_PASSWORD` (optional, Standard: das Keystore-Passwort)

4. Aktualisiere [CHANGELOG.md](CHANGELOG.md) und [CHANGELOG.de.md](CHANGELOG.de.md), setze dann den Tag und pushe ihn:

   ```sh
   git tag vX.Y.Z
   git push origin vX.Y.Z
   ```

Der Release-Workflow führt die Tests aus, baut die signierte APK (`BonaNox-X.Y.Z.apk`) und veröffentlicht sie mit `SHA256SUMS.txt` als GitHub-Release. Die Release-Notizen stammen aus dem passenden Abschnitt der CHANGELOG.md.

### Projektstruktur

```
app/src/main/java/de/jamdevlab/bonanox/
├── core/     Reine Kotlin-Timerlogik, durch Unit-Tests abgedeckt
├── service/  Vordergrunddienst, Alarme, Medien pausieren, Schüttel-/Display-an-Erkennung
├── shortcuts/ Schnelleinstellungs-Kachel und Launcher-Verknüpfungen
├── widget/   Homescreen-Widgets
├── lock/     Bildschirm-Timeout-Sperre und Geräteadministrator-Receiver
└── ui/       Compose-Bildschirme
```

## Mitwirken

Issues und Pull Requests sind willkommen, siehe [CONTRIBUTING.md](CONTRIBUTING.md#deutsch) und den [Verhaltenskodex](CODE_OF_CONDUCT.md#deutsch). Sicherheitslücken bitte privat melden, wie in [SECURITY.md](SECURITY.md) beschrieben.

## KI-Unterstützung

Dieses Projekt wurde mit Hilfe von KI-Werkzeugen (Claude von Anthropic) entwickelt. Anforderungen, Designentscheidungen sowie Prüfung und Test der Ergebnisse liegen beim Maintainer.

## Lizenz

Bona Nox steht unter der [GNU Affero General Public License v3.0](LICENSE) oder neuer (AGPL-3.0-or-later). Copyright (C) 2026 JamDevLab. Komponenten von Dritten: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
