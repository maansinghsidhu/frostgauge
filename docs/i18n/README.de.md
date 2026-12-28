# FrostGauge — Dual-Manometer-Telemetrie & PT-Konsole für Kälte-/Klimatechnik

**FrostGauge** (`com.northfield.frostgauge`) ist eine professionelle Android-Telemetriekonsole für Kälteanlagenbauer und Klimatechniker, nativ entwickelt in Kotlin und Jetpack Compose.

## Zentrale Funktionen
- **100 % Offline NIST/ASHRAE-PT-Engine (32 Kältemittel):** Unterstützt A2L-Gemische (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFKW (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), HFCKW-Ersatzstoffe (`R-22`, `R-417A`, `R-438A`) sowie natürliche Kältemittel (`R-290`, `R-600a`, `R-744`, `R-717`) mit Höhenkompensation.
- **Siede-/Taupunkt-Gleittrennung bei zeotropen Gemischen:** Berechnet Überhitzung automatisch aus dem Dampf-Taupunkt und Unterkühlung aus dem Flüssigkeits-Siedepunkt.
- **Synchronisiertes Dual-Manometer-Deck:** Interaktive Compose-`Canvas`-Manometer für Saug- und Flüssigkeitsdruck mit Live-Füllstandsdiagnose (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Native Android-Funktionen:** Glance-Startbildschirm-Widget für angeheftete PT-Schnellabfragen und dauerhafte Dach-Service-Benachrichtigung (HUD).
- **Serviceberichte & Exporte:** Lokale Room-Datenbank mit Klartext-Versand, formelsicherem CSV-Export, begrenzter JSON-Sicherung/-Wiederherstellung und kundenfertigen PDF-Prüfberichten (Pro).
- **Optionale Pro-Cloud- & KI-Funktionen:** Gemini 2.5 Flash Foto-Interpreter für Verflüssiger-Typenschilder und Fehlercodes sowie mandantenfähige Sicherung via Firebase Auth und Cloud Firestore.

## Datenschutz & Berechtigungen
Manometer, PT-Tabelle und Messprotokolle arbeiten **100 % offline**, ohne Werbung und ohne Anmeldezwang. Cloud-Synchronisierung und KI-Typenschilderkennung werden nur nach ausdrücklicher Auslösung durch den Nutzer ausgeführt. Siehe [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md).

## Entwickler
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`
