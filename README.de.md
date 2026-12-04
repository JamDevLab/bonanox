# Bona Nox

[English](README.md) · **Deutsch**

Bona Nox ist ein Sleep-Timer für Android. Nach einem Countdown oder zu einer gewählten Uhrzeit pausiert die App die laufende Medienwiedergabe und sperrt danach den Bildschirm.

## Screenshots

<p>
  <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/1.png" width="200" alt="Dauer"> <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/2.png" width="200" alt="Uhrzeit"> <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/3.png" width="200" alt="Läuft"> <img src="fastlane/metadata/android/de-DE/images/phoneScreenshots/4.png" width="200" alt="Einstellungen">
</p>

## Funktionen

- **Countdown-Drehregler** mit konfigurierbaren Schnellauswahlen. Eine Umdrehung entspricht 60 Minuten; für längere Timer drehst du mehrmals (bis zu 12 h).
- **Uhrzeit-Modus** als Alternative zum Countdown: Endzeit am Ziffernblatt ziehen, für eine genaue Uhrzeit antippen oder eigene Uhrzeit-Schnellwahl nutzen.
- **Optionales Ausblenden der Lautstärke** vor dem Pausieren. Wurde die Wiedergabe gestoppt, wird danach die ursprüngliche Lautstärke wiederhergestellt.
- **Dauerhafte Benachrichtigung** mit laufendem Countdown und bis zu drei konfigurierbaren Buttons (z. B. −10 Min, +10 Min, Stopp).
- **Noch wach?** Kurz vor Ende verlängert Schütteln des Handys oder Einschalten des Displays den Timer (mit kurzer Vibration als Bestätigung).
- **Schnelleinstellungs-Kachel**: Start mit der letzten Dauer, erneutes Tippen verlängert.
- **Homescreen-Widgets** in drei Größen: groß (4×2) mit letzter Dauer, Schnellauswahlen, laufendem Countdown und den konfigurierten Buttons; kompakt (2×1) mit Starten, Verlängern und Stopp; Schnellstart (1×1), der die letzte Dauer mit einem Tippen startet.
- **App-Verknüpfungen**: Halte das Launcher-Symbol gedrückt, um eine deiner Schnellauswahlen zu starten.
- **Alles konfigurierbar**: Schnellauswahlen, Buttons, Dauer des Ausblendens, Länge und Zeitfenster der Verlängerung, Lautstärke wiederherstellen.
- **Zwei Arten, den Bildschirm zu sperren:**
  - **Bildschirm-Timeout** (Standard). Bona Nox setzt kurz das System-Timeout auf das Minimum, sodass sich der Bildschirm wenige Sekunden später von selbst ausschaltet (meist 10–15 s, geräteabhängig). Danach wird das ursprüngliche Timeout sofort wiederhergestellt. Da es ein normales Ausschalten ist, funktionieren Fingerabdruck- und Gesichtsentsperrung weiterhin.
  - **Geräteadministrator** (optional). Sperrt sofort, Android verlangt danach aber beim nächsten Entsperren PIN oder Muster.

  Hält eine Video-App den Bildschirm an und das Bildschirm-Timeout greift nicht, weicht Bona Nox auf den Geräteadministrator aus (sofern aktiviert).

  Bona Nox verwendet bewusst keinen Bedienungshilfen-Dienst: Play Protect und viele Hersteller blockieren Apps aus anderen Quellen, die einen solchen anfordern.
- **Material-3-/Jetpack-Compose-Oberfläche**, mit dunklen Farbstilen: Nacht (Standard), Schwarz (AMOLED), Bernstein, Mono und Material You (Hintergrundbildfarben, ab Android 12).
- **Sprachen:** Englisch und Deutsch, pro App umschaltbar (Sprachauswahl in der App).
- **Hinweis zur Akku-Optimierung** in den Einrichtungskarten, damit Timer zuverlässig laufen.
- **Info-Bereich** mit Version, Lizenz und Link zum Quellcode.

## Datenschutz

- Keine Internet-Berechtigung.
- Keine Werbung, kein Tracking, keine Analyse.
- Die einzige Systemeinstellung, die Bona Nox ändert, ist das Bildschirm-Timeout, und nur kurz am Ende des Timers.

## Voraussetzungen

- Android 9 (API 28) oder neuer.

## Installation

1. `BonaNox-X.Y.Z.apk` aus dem [neuesten Release](https://github.com/JamDevLab/bonanox/releases/latest) herunterladen.
2. Optional: die SHA-256-Prüfsumme mit der `.sha256`-Datei daneben vergleichen (`sha256sum BonaNox-X.Y.Z.apk`).
3. Die APK auf dem Handy öffnen und die Installation aus dieser Quelle erlauben, wenn Android fragt.

Updates werden genauso installiert, über die vorhandene App. Die Einstellungen bleiben erhalten.

## Einrichtungshinweise

- **Bildschirmsperre:** Erlaube Bona Nox „Systemeinstellungen ändern“ (die App verlinkt die richtige Seite).
- **Benachrichtigungen:** Erteile die Benachrichtigungsberechtigung, damit der Countdown sichtbar ist.
- **Alarme und Erinnerungen:** Erlaube „Alarme & Erinnerungen“ (exakte Alarme), damit Timer pünktlich auslösen.
- **Akku-Optimierung:** Manche Hersteller (Xiaomi, Samsung, Huawei) beenden Hintergrund-Apps aggressiv. Herstellerspezifische Schritte findest du auf [dontkillmyapp.com](https://dontkillmyapp.com).
- **Geräteadministrator:** Wenn du ihn nutzt, deaktiviere ihn vor dem Deinstallieren von Bona Nox in den App-Einstellungen (oder in den System-Sicherheitseinstellungen).

## Bauen

Voraussetzungen: JDK 17 oder neuer und das Android SDK (Plattform 36).

```sh
# Unit-Tests
./gradlew testDebugUnitTest

# Debug-APK
./gradlew assembleDebug
```

Die APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`. Installiere sie mit `adb install app/build/outputs/apk/debug/app-debug.apk` oder kopiere sie aufs Handy und öffne sie dort.

Jeder Push und jeder Pull Request wird außerdem per CI (GitHub Actions) gebaut: Unit-Tests, Lint und eine Debug-APK, die als Workflow-Artefakte hochgeladen werden.

### Screenshots und Store-Grafiken

Die Screenshots werden mit [Roborazzi](https://github.com/takahirom/roborazzi) auf der JVM gerendert (kein Emulator nötig) und landen direkt in `fastlane/metadata/android/<locale>/images/`. Daraus erzeugt headless Chrome das Social Preview, das Store-Icon und die Feature-Grafik (Node.js, keine npm-Pakete):

```sh
./gradlew recordRoborazziDebug -Pscreenshots --tests '*DocScreenshotTest*'
node tools/make-social.js
```

`DesignPreviewTest` rendert alle Farbstile nach `app/build/design-preview/`, um Designs zu vergleichen.

## Release erstellen

Releases sind signierte APKs, die GitHub Actions baut, sobald ein Versions-Tag gepusht wird.

1. Erstelle einmalig einen Keystore. Committe ihn niemals (`*.jks` und `keystore.properties` stehen bereits in der `.gitignore`):

   ```sh
   keytool -genkeypair -v -keystore release.jks -alias bonanox \
     -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Lokale Release-Builds (`./gradlew assembleRelease`) lesen die Signierkonfiguration entweder aus
   - `keystore.properties` im Projektverzeichnis mit den Schlüsseln `storeFile`, `storePassword`, `keyAlias`, `keyPassword`, oder aus
   - den Umgebungsvariablen `SIGNING_KEYSTORE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`.

3. Lege für GitHub diese Repository-Secrets an (Settings > Secrets and variables > Actions):
   - `SIGNING_KEYSTORE_BASE64`: Ausgabe von `base64 -w0 release.jks`
   - `SIGNING_STORE_PASSWORD`
   - `SIGNING_KEY_ALIAS`
   - `SIGNING_KEY_PASSWORD`

4. Aktualisiere [CHANGELOG.md](CHANGELOG.md) und [CHANGELOG.de.md](CHANGELOG.de.md), setze dann den Tag und pushe ihn:

   ```sh
   git tag vX.Y.Z
   git push origin vX.Y.Z
   ```

Der Release-Workflow führt die Tests aus, baut die signierte APK (`BonaNox-X.Y.Z.apk`) und veröffentlicht sie mit einer SHA-256-Prüfsumme als GitHub-Release. Die Release-Notizen stammen aus dem passenden Abschnitt der CHANGELOG.md.

## Projektstruktur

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

## Lizenz

Bona Nox steht unter der GNU Affero General Public License v3.0 (AGPL-3.0). Siehe [LICENSE](LICENSE). Fremde Komponenten sind in [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) aufgeführt.

## KI-Unterstützung

Bei der Entwicklung dieses Projekts wurden KI-Werkzeuge genutzt.
