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

### Contribution terms

By submitting a pull request you agree that your contribution is your own work (or you have the right to submit it), contains no third-party code under a conflicting license, and is provided without warranty. You retain copyright and grant the project a license under the [Apache-2.0](LICENSE) terms (inbound=outbound). If your employer might have rights to your work, you confirm you have their permission.

## Deutsch

Danke, dass du mithelfen möchtest! Bitte öffne bei größeren Änderungen zuerst ein Issue, damit wir die Idee abstimmen können.

### Entwicklung

- Voraussetzungen und Build-Befehle: siehe [Bauen](README.de.md#bauen).
- Klein halten: bitte keine Bibliotheken hinzufügen, außer es gibt einen guten Grund.
- Vor dem Pull Request `./gradlew testDebugUnitTest lintDebug` ausführen. Reine Logik gehört nach `core/` und bekommt einen Unit-Test.
- Oberflächentexte kommen nach `app/src/main/res/values/strings.xml` (Englisch) und `values-de/strings.xml` (Deutsch). Neue Sprachen sind willkommen: einen Ordner `values-xx` anlegen und die Sprache in `ui/AppLanguage.kt` ergänzen.
- Wenn sich das Aussehen ändert, die Screenshots neu erzeugen (siehe [Screenshots und Store-Grafiken](README.de.md#screenshots-und-store-grafiken)).
- Änderungen in `CHANGELOG.md` (Englisch) und `CHANGELOG.de.md` (Deutsch) eintragen.

### Beitragsbedingungen

Mit einem Pull Request bestätigst du, dass der Beitrag dein eigenes Werk ist (oder du das Recht hast, ihn einzureichen), keinen fremden Code unter einer kollidierenden Lizenz enthält und ohne Gewähr bereitgestellt wird. Du behältst das Urheberrecht und lizenzierst den Beitrag unter den Bedingungen der [Apache-2.0](LICENSE) (inbound=outbound). Falls dein Arbeitgeber Rechte an deiner Arbeit haben könnte, bestätigst du dessen Einverständnis.
