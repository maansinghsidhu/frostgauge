# FrostGauge — Bespoke Design Identity (`com.northfield.frostgauge`)

## 1. Visual & Interaction Archetype
- **Archetype:** *Cryogenic Dark-Mode Instrument Deck* (Tactile field telemetry hardware engineered for bright rooftops and dim mechanical rooms).
- **Navigation Paradigm:** **Dual-Manifold Telemetry Console** — a 4-station bottom navigation bar (`Manifold`, `PT Chart`, `Tickets`, `Settings`) paired with a compact instrument top deck showing active refrigerant, A2L/Safety classification chip, unit system toggle (`°F / PSIG` ↔ `°C / bar`), and live Rooftop Notification Pin action.
- **Anti-Slop Differentiation:** Zero generic purple Material cards, zero multi-page onboarding carousel, zero forced login wall. Launches directly into a live, working synchronized Dual-Manifold Telemetry Console pre-loaded with R-454B (the 2025/2026 A2L industry standard) at typical field operating pressures (`118.0 PSIG` suction / `315.0 PSIG` liquid).

## 2. Verified WCAG AA (`>= 4.5:1`) Color System
### Cryogenic Dark Palette (Default Field Deck)
- `background` / `surface`: `#0A1018` (Deep Cryo Slate)
- `surfaceContainerLow`: `#0F1824` · `surfaceContainer`: `#152130` · `surfaceContainerHigh`: `#1D2C3F`
- `onSurface`: `#E8F0F8` (`15.8:1` on `#0A1018`)
- `onSurfaceVariant`: `#9BB1C7` (`7.9:1` on `#0A1018`)
- `primary` (Suction Cryo Cyan): `#00ACC1` (`7.2:1` on `#0A1018`) · `onPrimary`: `#031F24` (`7.6:1`)
- `secondary` (Liquid High-Side Thermal Coral): `#FF5252` (`5.9:1` on `#0A1018`) · `onSecondary`: `#2C0404` (`6.0:1`)
- `tertiary` (Optimal Charge Emerald): `#2ECC71` (`8.5:1` on `#0A1018`)
- `warning` (Trim / Glide Amber): `#FFB300` (`10.2:1` on `#0A1018`)

### Daylight Rooftop Light Palette
- `background` / `surface`: `#EEF3F8` (Frosted Ice Field)
- `surfaceContainerLow`: `#FFFFFF` · `surfaceContainer`: `#E2EAF2` · `surfaceContainerHigh`: `#D5E0EC`
- `onSurface`: `#0B1520` (`15.9:1` on `#EEF3F8`)
- `onSurfaceVariant`: `#3D4F61` (`7.3:1` on `#EEF3F8`)
- `primary`: `#006978` (`5.6:1` on `#EEF3F8`, `6.2:1` with `#FFFFFF` `onPrimary`)
- `secondary`: `#C62828` (`5.2:1` on `#EEF3F8`, `5.8:1` with `#FFFFFF` `onSecondary`)
- `tertiary`: `#1B7A43` (`4.9:1` on `#EEF3F8`)
- *(Note: Bright `#00ACC1` and `#FF5252` remain decorative gauge arc strokes on dark instrument bezels inside dials, while all interactive text/labels use `#006978` and `#C62828` on light surfaces to guarantee `>= 4.5:1` WCAG AA contrast.)*
- **Material You Dynamic Color:** Supported as an optional toggle in Settings (default `false` so the Cryogenic Instrument Deck signature remains unmistakable).

## 3. Typography & Tabular Numerals (`tnum`)
- **Display / Gauge Numerals:** `Chakra Petch` (`chakra_petch_medium`, `chakra_petch_semibold`, `chakra_petch_bold`) with `fontFeatureSettings = "tnum"` on all PSIG, °F/°C, SH/SC, and glide readouts so digits never jitter during scrubbing.
- **Body / Diagnostic Copy:** `Inter` (`sans-serif` fallback / bundled family) with `tnum` on PT table columns and `150%` `fontScale` resilience (scrollable containers, `minHeightIn` rather than fixed `height`, single-line truncation only with expandable detail).

## 4. Signature Interactive Compose `Canvas` Component
- **Synchronized Dual-Manifold Dial Deck (`DualManifoldCanvas`):**
  - Left dial: **Low-Side Suction Compound Gauge** (`-30 inHg` to `250 PSIG` / scaled to refrigerant), `#00ACC1` arc, interactive horizontal/circular drag scrubbing + fine steppers, showing live Suction PSIG, **Dew Point Saturation Temp** (for Superheat), and Zeotropic Glide Band highlight.
  - Right dial: **High-Side Liquid Pressure Gauge** (`0` to `650 PSIG`), `#FF5252` arc, interactive drag scrubbing + fine steppers, showing live Liquid PSIG, **Bubble Point Saturation Temp** (for Subcooling), and A2L / High-Head caution zone.
  - Center **Charge-Health Telemetry Bridge**: Animated green (`OPTIMAL`), amber (`TRIM NEEDED`), or crimson (`UNDER/OVERCHARGED` / `RESTRICTION`) status arc with spring physics (`animateFloatAsState`) and subtle `HapticFeedbackType.TextHandleMove` ticks when crossing integer PSIG or optimal target thresholds.

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`FrostGaugeWidget`):** Displays the technician's pinned favorite refrigerant, A2L badge, Bubble/Dew PT quick rows, and interactive `-5 / +5 PSIG` pressure step controls directly on the launcher.
2. **Ongoing Rooftop Service Notification Pin:** Sticky status notification displaying active refrigerant, live Suction/Liquid PSIG, Superheat/Subcooling, and target verdict while working with clamps/meters on rooftops.
3. **App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for `Manifold Console`, `Offline PT Chart`, and `AI Nameplate Scan`.
