# Changelog

[English](CHANGELOG.md) · **Deutsch**

Alle nennenswerten Änderungen werden hier dokumentiert. Das Format folgt [Keep a Changelog](https://keepachangelog.com/de/1.1.0/), die Versionen folgen [Semantic Versioning](https://semver.org/lang/de/).

## [Unreleased]

## [0.4.2] - 2026-12-25

### Behoben

- Die Musik stoppt auch dann noch, wenn Android den Alarm des Timers mehr als zwei Minuten zu spät zustellt.
- Beim Start eines Timers öffnen sich nicht mehr die Benachrichtigungseinstellungen, wenn Benachrichtigungen nicht erlaubt sind.
- Ein neuer Timer, der während des Endes des alten startet, blockiert den Ton anderer Apps nicht mehr.
- Ein laufender Timer läuft nach einem Neustart des Handys oder einem App-Update weiter.
- „+10 min“ wirkt auch dann noch, wenn der Timer gerade endet und der Bildschirm gleich ausgeht.
- Geänderte Einstellungen (Ausblenden, Schütteln, Benachrichtigung) gelten auch für einen Timer, der schon läuft.
- Uhrzeiten richten sich nach dem 12- oder 24-Stunden-Format des Handys.
- Eine Lautstärke, die von einem abgebrochenen Ausblenden übrig ist, wird beim Start eines späteren Timers nicht mehr gesetzt. Nach einem Neustart wird sie sofort wiederhergestellt.

### Sicherheit

- Andere Apps können über die unsichtbare Hilfs-Activity keinen Timer mehr starten oder ändern.

## [0.4.1] - 2026-12-19

### Behoben

- Hat Android die App während des Ausblendens beendet, wird die ursprüngliche Lautstärke beim Ende oder Abbrechen des Timers wieder hergestellt.
- Die Kachel in den Schnelleinstellungen stürzt nicht mehr ab, wenn sie einen laufenden Timer nicht direkt verlängern kann; sie nutzt dann die unsichtbare Hilfs-Activity.
- Der Einrichtungs-Hinweis zur Benachrichtigung nennt keine feste „+5 min“-Taste mehr, da die Tasten einstellbar sind.

## [0.4.0] - 2026-12-16

### Neu

- Schalter „Querformat“: Drehst du das Handy quer, steht der Kreis links und die Bedienung rechts. Standardmäßig aus.

### Geändert

- Der Restminuten-Text in der Benachrichtigung lautet jetzt „25 Minuten verbleibend“.

## [0.3.1] - 2026-12-15

### Neu

- Schalter „Restminuten in der Benachrichtigung“: Der Text zeigt „Noch 25 Min.“ statt der Endzeit. Der Countdown oben bleibt. Standardmäßig aus.

## [0.3.0] - 2026-12-12

### Neu

- Schalter „Benachrichtigung zurückholen“: Wischst du die Benachrichtigung bei laufendem Timer weg (geht seit Android 14), erscheint sie sofort wieder. Standardmäßig an.

### Geändert

- Die Lizenz ist jetzt Apache-2.0 (vorher AGPL-3.0-or-later). Die Beitragsvereinbarung (CLA) entfällt. Frühere Releases bleiben unter ihrer Lizenz.

## [0.2.0] - 2026-12-07

### Neu

- Bildschirm abdunkeln: Der Bildschirm wird dunkler, während die Lautstärke sinkt (optional)
- Schalter „Notfalls mit PIN sperren“: Den Geräteadministrator als Fallback für Apps, die den Bildschirm anhalten, kann man jetzt direkt einschalten
- Das Abdunkeln braucht die Berechtigung „Über anderen Apps einblenden“, die Einstellungen fragen danach

### Behoben

- Geht der Bildschirm am Timer-Ende nicht aus (etwa weil eine Video-App ihn anhält), wird das Bildschirm-Timeout sofort zurückgesetzt statt erst nach 2 Minuten
- Ein Bildschirm-Timeout, das nach dem Beenden oder Neuinstallieren der App auf dem Minimum hängen geblieben ist, wird auf 30 s zurückgesetzt

## [0.1.1] - 2026-12-05

### Geändert

- Build-Werkzeuge auf Kotlin 2.5, Android Gradle Plugin 9.5 und Gradle 9.9 aktualisiert. Die App funktioniert wie bisher.
- Klarere README und Store-Beschreibung

## [0.1.0] - 2026-12-05

### Neu

- **Timer**
  - Countdown-Drehregler mit mehreren Umdrehungen (eine Umdrehung = 60 Minuten, bis zu 12 h)
  - Uhrzeit-Modus als Alternative zum Countdown, mit Ziffernblatt und einstellbarer Uhrzeit-Schnellwahl
  - Karte auf dem Startbildschirm mit Schnellwahl und dem, was am Timer-Ende passiert
  - Konfigurierbare Schnellauswahlen
- **Ende des Timers**
  - Lautstärke ausblenden bis zu 120 s
  - Medien pausieren per Audio-Fokus und Medientaste
  - Schalter, um danach die ursprüngliche Lautstärke wiederherzustellen
  - Bildschirmsperre über das Bildschirm-Timeout, sodass Fingerabdruck- und Gesichtsentsperrung erhalten bleiben
  - Optionale Sperre per Geräteadministrator, auch als Fallback, wenn eine Video-App den Bildschirm anhält
- **Noch wach?**
  - Handy schütteln verlängert den Timer
  - Einschalten des Displays verlängert den Timer
  - Konfigurierbare Verlängerung und konfigurierbares Zeitfenster
- **Bedienung**
  - Dauerhafte Benachrichtigung mit drei konfigurierbaren Buttons (Standard +10, −10, Stopp)
  - Schnelleinstellungs-Kachel
  - Homescreen-Widgets in drei Größen: groß (4×2), kompakt (2×1) und Schnellstart (1×1)
  - Launcher-Verknüpfungen
- **App**
  - Dunkles Material-3-Design mit Farbstilen: Nacht, Schwarz (AMOLED), Bernstein, Mono, Material You
  - Merkt sich zuletzt eingestellte Dauer, Uhrzeit und Modus
  - Startanimation: Der Ring läuft an Ort und Stelle voll, danach folgen Countdown und Tasten
  - TalkBack-Unterstützung für den Drehregler (Wischen nach oben/unten ändert in 5-Minuten-Schritten)
  - Englisch und Deutsch mit Sprachauswahl in der App
  - Einrichtungskarten, u. a. für die Akku-Optimierung
  - Info-Bereich mit Version, Lizenz und Link zum Quellcode
- **Datenschutz**
  - Keine Internet-Berechtigung
  - Keine Werbung, kein Tracking

[Unreleased]: https://github.com/JamDevLab/bonanox/compare/v0.4.2...HEAD
[0.4.2]: https://github.com/JamDevLab/bonanox/compare/v0.4.1...v0.4.2
[0.4.1]: https://github.com/JamDevLab/bonanox/compare/v0.4.0...v0.4.1
[0.4.0]: https://github.com/JamDevLab/bonanox/compare/v0.3.1...v0.4.0
[0.3.1]: https://github.com/JamDevLab/bonanox/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/JamDevLab/bonanox/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/JamDevLab/bonanox/compare/v0.1.1...v0.2.0
[0.1.1]: https://github.com/JamDevLab/bonanox/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/JamDevLab/bonanox/releases/tag/v0.1.0
