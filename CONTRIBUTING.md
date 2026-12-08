# Contributing / Mitwirken

**English** · [Deutsch](#deutsch)

## English

Thanks for helping out! For larger changes, please open an issue first so we can agree on the idea.

### Development

- Requirements and build commands: see [Building](README.md#building).
- Keep it small: please don't add libraries unless there is a strong reason.
- Run `./gradlew testDebugUnitTest lintDebug` before opening a pull request. Pure logic belongs in `core/` and gets a unit test.
- UI strings go into `app/src/main/res/values/strings.xml` (English) and `values-de/strings.xml` (German). New languages are welcome: add a `values-xx` folder and the language in `ui/AppLanguage.kt`.
- If your change affects the look, update the screenshots (see [Screenshots and store graphics](README.md#screenshots-and-store-graphics)).
- Add changes to `CHANGELOG.md` (English) and `CHANGELOG.de.md` (German).

### License of contributions

Contributions are accepted under the [Apache License 2.0](LICENSE), see section 5 ("Submission of Contributions"): unless you state otherwise, a contribution you submit is licensed under Apache-2.0 without further terms. You wrote it yourself or have the right to submit it. If you used AI tools, you reviewed the result and say so in the pull request.

## Deutsch

Danke, dass du mithelfen möchtest! Bitte öffne bei größeren Änderungen zuerst ein Issue, damit wir die Idee abstimmen können.

### Entwicklung

- Voraussetzungen und Build-Befehle: siehe [Bauen](README.de.md#bauen).
- Klein halten: bitte keine Bibliotheken hinzufügen, außer es gibt einen guten Grund.
- Vor dem Pull Request `./gradlew testDebugUnitTest lintDebug` ausführen. Reine Logik gehört nach `core/` und bekommt einen Unit-Test.
- Oberflächentexte kommen nach `app/src/main/res/values/strings.xml` (Englisch) und `values-de/strings.xml` (Deutsch). Neue Sprachen sind willkommen: einen Ordner `values-xx` anlegen und die Sprache in `ui/AppLanguage.kt` ergänzen.
- Wenn sich das Aussehen ändert, die Screenshots neu erzeugen (siehe [Screenshots und Store-Grafiken](README.de.md#screenshots-und-store-grafiken)).
- Änderungen in `CHANGELOG.md` (Englisch) und `CHANGELOG.de.md` (Deutsch) eintragen.

### Lizenz der Beiträge

Beiträge werden unter der [Apache License 2.0](LICENSE) angenommen, siehe Abschnitt 5 („Submission of Contributions“): Sofern du nichts anderes angibst, steht ein eingereichter Beitrag ohne weitere Bedingungen unter Apache-2.0. Du hast ihn selbst geschrieben oder hast das Recht, ihn einzureichen. Wenn du KI-Werkzeuge genutzt hast, hast du das Ergebnis geprüft und kennzeichnest das im Pull Request.
