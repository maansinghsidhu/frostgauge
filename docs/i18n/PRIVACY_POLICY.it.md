# Informativa sulla Privacy — FrostGauge

**Data di Entrata in Vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** `maanindersinghsidhu@gmail.com`  
**Politica Ospitata:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Architettura Offline-First
FrostGauge esegue tutti i calcoli di pressione-temperatura (PT) dei refrigeranti, surriscaldamento, sottoraffreddamento e diagnostica di carica localmente sul dispositivo. Non è necessario creare un account o connettersi a internet per utilizzare la console a doppio manometro, la tabella PT, il widget Glance o il registro interventi locale.

## 2. Dati Memorizzati Localmente
Letture di servizio, etichette delle apparecchiature, unità preferite (`°F / PSIG` o `°C / bar`), altitudine del sito e refrigeranti preferiti sono memorizzati localmente sul dispositivo tramite Android Room e DataStore Preferences.

## 3. Sincronizzazione Cloud Opzionale & Accesso Google (Pro)
Se scegli di accedere con Google nelle impostazioni per abilitare il backup cloud multi-dispositivo, FrostGauge si autentica tramite Google Credential Manager e Firebase Identity Platform (`tenantId: frostgauge-63lfy`) salvando solo gli interventi sincronizzati, le attività rack e le preferenze nel percorso Cloud Firestore privato dell'utente (`/users/{uid}/...`).

## 4. Interprete IA Targhette Opzionale (Pro)
Quando tocchi esplicitamente **Scegli Foto Targhetta** nell'interprete IA, l'immagine selezionata viene inviata tramite Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per estrarre costruttore, modello, sottoraffreddamento target, codice refrigerante e note di riparazione. Le immagini non vengono vendute o utilizzate per pubblicità.

## 5. Acquisti & Pubblicità
FrostGauge mostra **zero pubblicità di terze parti** e **zero SDK di tracciamento**. Gli abbonamenti Pro e gli sblocchi a vita sono elaborati esclusivamente da Google Play Billing.

## 6. Eliminazione dei Dati
Puoi eliminare interventi e beni locali in qualsiasi momento all'interno dell'app o cancellando i dati dell'applicazione. Per richiedere la rimozione dei record sincronizzati sul cloud, invia un'e-mail a `maanindersinghsidhu@gmail.com`.