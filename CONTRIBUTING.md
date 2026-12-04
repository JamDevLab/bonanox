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

### Contributor license agreement (CLA)

By submitting a pull request (or any other contribution) you agree to the following. Add this line to the pull request description: **"I agree to the contributor agreement in CONTRIBUTING.md."**

1. **Your own work:** You wrote the contribution yourself or have the right to submit it. It contains no third-party code under a conflicting license. If you used AI tools, you reviewed the result and say so in the pull request.
2. **License to the project:** You grant the project owner (JamDevLab) a worldwide, perpetual, irrevocable, royalty-free, non-exclusive right to use, modify, reproduce, publish and distribute your contribution, **including under license terms other than AGPL-3.0** (including sublicensing and use in versions under a different license).
3. **You keep your copyright.** You may continue to use your contribution freely yourself.
4. **Public under the AGPL:** Your contribution is published with the project under the [AGPL-3.0](LICENSE).
5. **No warranty:** You provide the contribution without warranty. Accepting a contribution creates no claim to payment or publication.
6. **Your employer:** If your employer might have rights to your work, you have their permission.

Contributions without this agreement will not be merged.

## Deutsch

Danke, dass du mithelfen möchtest! Bitte öffne bei größeren Änderungen zuerst ein Issue, damit wir die Idee abstimmen können.

### Entwicklung

- Voraussetzungen und Build-Befehle: siehe [Bauen](README.de.md#bauen).
- Klein halten: bitte keine Bibliotheken hinzufügen, außer es gibt einen guten Grund.
- Vor dem Pull Request `./gradlew testDebugUnitTest lintDebug` ausführen. Reine Logik gehört nach `core/` und bekommt einen Unit-Test.
- Oberflächentexte kommen nach `app/src/main/res/values/strings.xml` (Englisch) und `values-de/strings.xml` (Deutsch). Neue Sprachen sind willkommen: einen Ordner `values-xx` anlegen und die Sprache in `ui/AppLanguage.kt` ergänzen.
- Wenn sich das Aussehen ändert, die Screenshots neu erzeugen (siehe [Screenshots und Store-Grafiken](README.de.md#screenshots-und-store-grafiken)).
- Änderungen in `CHANGELOG.md` (Englisch) und `CHANGELOG.de.md` (Deutsch) eintragen.

### Beitragsvereinbarung (CLA)

Mit dem Absenden eines Pull Requests (oder anderer Beiträge) erklärst du dich mit Folgendem einverstanden. Schreibe dazu in die Beschreibung des Pull Requests: **„Ich stimme der Beitragsvereinbarung in CONTRIBUTING.md zu.“**

1. **Eigenes Werk:** Du hast den Beitrag selbst geschrieben oder hast das Recht, ihn einzureichen. Er enthält keinen fremden Code, dessen Lizenz dem widerspricht. Wenn du KI-Werkzeuge genutzt hast, hast du das Ergebnis geprüft und kennzeichnest das im Pull Request.
2. **Lizenz an das Projekt:** Du räumst dem Projektinhaber (JamDevLab) ein weltweites, dauerhaftes, unwiderrufliches, unentgeltliches und einfaches Recht ein, deinen Beitrag zu nutzen, zu ändern, zu vervielfältigen, zu veröffentlichen und weiterzugeben, **auch unter anderen Lizenzbedingungen als der AGPL-3.0** (einschließlich Unterlizenzierung und einer Verwendung in Versionen mit anderer Lizenz).
3. **Dein Urheberrecht bleibt bei dir.** Du darfst deinen Beitrag weiterhin selbst frei verwenden.
4. **Öffentlich unter der AGPL:** Dein Beitrag wird zusammen mit dem Projekt unter der [AGPL-3.0](LICENSE) veröffentlicht.
5. **Keine Gewähr:** Du stellst den Beitrag ohne Gewähr bereit. Aus der Annahme eines Beitrags entsteht kein Anspruch auf Vergütung oder Veröffentlichung.
6. **Dein Arbeitgeber:** Wenn dein Arbeitgeber Rechte an deiner Arbeit haben könnte, hast du seine Erlaubnis.

Beiträge ohne diese Zustimmung werden nicht übernommen.
