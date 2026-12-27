# FrostGauge — Dual-Manifold HVAC/R Telemetry & PT Console

**FrostGauge** (`com.northfield.frostgauge`) is a commercial-grade Android field telemetry console for HVAC/R service technicians, built natively in Kotlin and Jetpack Compose.

## Key Capabilities
- **100% Offline NIST/ASHRAE PT Engine (32 Refrigerants):** Supports A2L blends (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFCs (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), HCFC retrofits (`R-22`, `R-417A`, `R-438A`), and naturals (`R-290`, `R-600a`, `R-744`, `R-717`) with altitude compensation.
- **Zeotropic Bubble/Dew Glide Separation:** Computes superheat from vapor dew point and subcooling from liquid bubble point automatically.
- **Synchronized Dual-Manifold Dial Deck:** Interactive Compose `Canvas` compound suction & liquid pressure gauges with live charge-health verdict arc (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Native Android Superpowers:** Glance Home Widget for pinned PT quick-stepping and a persistent Rooftop Service Notification HUD.
- **Service Tickets & Exports:** Offline Room database with plain-text dispatch sharing, formula-safe CSV export, bounded JSON backup/restore, and Pro branded PDF inspection reports.
- **Pro Cloud & AI Features (Optional):** Gemini 2.5 Flash condenser nameplate & fault-code photo interpreter, plus multi-tenant Firebase Auth & Cloud Firestore backup.

## Privacy & Permissions
Core manifold, PT chart, and ticket logging operate **100% offline** with zero ads and zero forced sign-in. Optional cloud sync and AI nameplate scanning only run when explicitly triggered by the user. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## Developer
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`
