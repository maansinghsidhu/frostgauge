# FrostGauge — Console di Telemetria e PT HVAC/R a Doppio Manometro

**FrostGauge** (`com.northfield.frostgauge`) è una console di telemetria da campo di livello commerciale per tecnici di servizio HVAC/R, sviluppata nativamente in Kotlin e Jetpack Compose.

## Funzionalità Principali
- **Motore PT NIST/ASHRAE al 100% Offline (32 Refrigeranti):** Supporta miscele A2L (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze`), HFC (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), retrofit HCFC (`R-22`, `R-417A`, `R-438A`) e naturali (`R-290`, `R-600a`, `R-744`, `R-717`) con compensazione altimetrica.
- **Separazione Glide Bolla/Rugiada Zeotropica:** Calcola automaticamente il surriscaldamento dal punto di rugiada del vapore e il sottoraffreddamento dal punto di bolla del liquido.
- **Pannello a Doppio Manometro Sincronizzato:** Quadranti di pressione di aspirazione e liquido in `Canvas` interattivo con arco di verdetto dello stato di carica (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Superpoteri Nativi Android:** Widget Glance per schermata iniziale e HUD di notifica persistente per interventi sui tetti.
- **Interventi di Servizio & Esportazioni:** Database Room offline con condivisione di testo, esportazione CSV, backup JSON e report PDF professionali Pro.
- **Funzionalità Cloud & IA Pro (Opzionali):** Interprete fotografico targhette e codici di guasto Gemini 2.5 Flash, più backup Firebase Auth e Cloud Firestore.

## Privacy & Permessi
Il manometro principale, la tabella PT e la registrazione degli interventi funzionano al **100% offline** senza pubblicità né accessi obbligatori. La sincronizzazione cloud e la scansione IA si attivano solo su richiesta esplicita dell'utente. Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md).

## Sviluppatore
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`