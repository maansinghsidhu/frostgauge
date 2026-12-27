# Datenschutzerklärung — FrostGauge

**Stand:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** `maanindersinghsidhu@gmail.com`  
**Gehostete Richtlinie:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Offline-First-Architektur
FrostGauge führt sämtliche Kältemittel-Druck-Temperatur-(PT)-Berechnungen, Überhitzungs-, Unterkühlungs- und Füllstandsdiagnosen lokal auf Ihrem Gerät durch. Sie benötigen weder ein Benutzerkonto noch eine Internetverbindung, um die Dual-Manometer-Konsole, die PT-Tabelle, das Glance-Widget oder das lokale Serviceberichts-Protokoll zu nutzen.

## 2. Lokal gespeicherte Daten
Messwerte, Anlagenkennungen, bevorzugte Einheiten (`°F / PSIG` oder `°C / bar`), Standorthöhe und angeheftete Kältemittel werden lokal auf Ihrem Gerät mithilfe von Android Room und DataStore Preferences gespeichert.

## 3. Optionale Cloud-Synchronisierung & Google-Anmeldung (Pro)
Wenn Sie sich in den Einstellungen freiwillig mit Google anmelden, um die geräteübergreifende Cloud-Sicherung zu aktivieren, authentifiziert sich FrostGauge über Google Credential Manager und Firebase Identity Platform (`tenantId: frostgauge-63lfy`) und speichert ausschließlich Ihre synchronisierten Serviceberichte, Anlagen und App-Einstellungen in Ihrem privaten Cloud-Firestore-Pfad (`/users/{uid}/...`).

## 4. Optionaler KI-Typenschild-Scanner (Pro)
Wenn Sie im KI-Typenschild-Scanner ausdrücklich auf **Typenschildfoto wählen** tippen, wird das ausgewählte Bild über Firebase AI Logic (`gemini-2.5-flash`) ausschließlich zum Auslesen von Hersteller, Modell, Soll-Unterkühlung, Kältemittelcode und Reparaturhinweisen übertragen. Bilder werden weder verkauft noch für Werbung verwendet.

## 5. Käufe & Werbung
FrostGauge zeigt **keinerlei Drittanbieter-Werbung** und enthält **keine Werbe-Tracking-SDKs**. Pro-Abonnements und lebenslange Freischaltungen werden ausschließlich über Google Play Billing abgewickelt.

## 6. Datenlöschung
Sie können lokale Berichte und Anlagen jederzeit in der App löschen oder die App-Daten über die Systemeinstellungen entfernen. Um die Löschung optional synchronisierter Cloud-Datensätze anzufordern, senden Sie eine E-Mail an `maanindersinghsidhu@gmail.com`.
