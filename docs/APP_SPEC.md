# FrostGauge (`frostgauge`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #32 of 150 (Wave 2 · Position #2/30)
- **Package ID:** `com.northfield.frostgauge`
- **Google Play Title (`<= 30` chars):** `FrostGauge: PT Chart & Log`
- **Cluster & Pillar:** `A1` — MEP Trades: Electrical, HVAC, Plumbing, Refrigeration & Solar Installers (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `frostgauge-63lfy`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `frostgauge`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Dual-manifold superheat/subcooling PT deck for A2L & zeotropic refrigerants with service logs
- **Competitor Gap Verified:** Existing Play Store tools (PT Chart: Superheat Calculator, HVAC Calculator & PT Chart, HVAC Superheat & Subcool Calculator) separate PT tables, manifold gauges, and service ticketing across clunky Material 2 screens, rely on ads/IAPs, and lack offline client-ready diagnostic logs.
- **Primary ASO Keyword:** `superheat subcooling calculator`
- **Secondary ASO Keywords:** `refrigerant pt chart offline`, `r454b pt chart app`, `hvac manifold calculator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Dual-Manifold Telemetry Console**
- **Design Archetype:** Cryogenic Dark-Mode Instrument Deck
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#EEF3F8` · Dark Surface: `#0A1018`
  - Primary Accent: `#00ACC1` · Secondary Accent: `#FF5252`
- **Typography Pairing:** Chakra Petch (Gauge Numerals) + Inter (Ticket & Diagnostic Copy) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Synchronized dual digital manifold dials (suction low-side & liquid high-side) with live zeotropic bubble/dew temperature glide band and green/amber/red charge-health arc.
- **Native Android Superpower:** Glance Home Widget for pinned favorite refrigerant PT quick-slider + Ongoing Service Notification pin showing live target SH/SC while on rooftops
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Offline NIST/ASHRAE-polynomial Pressure-Temperature (PT) engine supporting 30+ refrigerants including A2L blends (R-454B, R-32, R-410A, R-22, R-404A, R-407C, R-134a, R-290, R-744) with exact bubble-point (subcooling) and dew-point (superheat) separation for zeotropic glides, plus TXV/fixed-orifice target superheat and charge-verdict diagnostics.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline 30+ refrigerant PT chart with zeotropic bubble/dew glide and superheat/subcooling calculator with zero ads or login
- Synchronized dual-manifold digital gauge dial (suction & liquid PSI) with live charge-health arc indicator
- Local single-unit diagnostic session & refrigerant charge-delta log
- One-tap plain-text & CSV service reading export for dispatch tickets

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`frostgauge_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`frostgauge_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`frostgauge_pro_lifetime`): `$59.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) condenser nameplate photo parser and diagnostic ticket summary generator
- Multi-tech cloud sync of rack/RTU equipment history & tickets via Firebase Auth + Cloud Firestore
- Branded customer-ready PDF refrigeration inspection & refrigerant-usage EPA log report
- Unlimited customer asset logbook, pressure-enthalpy trend history, and custom target SH/SC presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Equipment nameplate & fault-code photo interpreter via Firebase AI Logic (gemini-2.5-flash): snap/pick an outdoor condenser rating plate or digital controller alarm photo to auto-fill target subcooling, refrigerant type, factory charge oz, and generate a structured repair note.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`service_tickets`, `rack_assets`, `pt_favorites`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-refrigerant-pt-glide-lookup.yaml`
- `.maestro/02-superheat-subcool-diagnosis.yaml`
- `.maestro/03-service-ticket-export.yaml`
