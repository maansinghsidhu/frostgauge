# Privacy Policy — FrostGauge

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** `maanindersinghsidhu@gmail.com`  
**Hosted Policy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Offline-First Architecture
FrostGauge performs all refrigerant pressure-temperature (PT), superheat, subcooling, and charge diagnostic calculations locally on your device. You do not need to create an account or connect to the internet to use the core Dual-Manifold Console, PT Chart, Glance Widget, or local Service Ticket logbook.

## 2. Data Stored Locally
Service readings, equipment asset tags, preferred units (`°F / PSIG` or `°C / bar`), site elevation, and favorite refrigerants are stored locally on your device using Android Room and DataStore Preferences.

## 3. Optional Cloud Sync & Google Sign-In (Pro)
If you choose to sign in with Google in Settings to enable multi-device cloud backup, FrostGauge authenticates through Google Credential Manager and Firebase Identity Platform (`tenantId: frostgauge-63lfy`) and stores only your synced service tickets, rack assets, and app preferences in your private user-scoped Cloud Firestore path (`/users/{uid}/...`).

## 4. Optional AI Nameplate Interpreter (Pro)
When you explicitly tap **Pick Nameplate Photo** in the AI Nameplate Interpreter, the selected image is sent via Firebase AI Logic (`gemini-2.5-flash`) solely to extract manufacturer, model, target subcooling, refrigerant code, and repair notes. Images are not sold or used for advertising.

## 5. Purchases & Ads
FrostGauge displays **zero third-party advertisements** and **zero ad-tracking SDKs**. Pro subscriptions and lifetime unlocks are processed exclusively by Google Play Billing.

## 6. Data Deletion
You may delete local tickets and assets at any time inside the app, or clear app storage. To request deletion of optional cloud-synced records, email `maanindersinghsidhu@gmail.com`.
