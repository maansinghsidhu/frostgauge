# FrostGauge — Konsol Telemetri &amp; PT HVAC/R Manifold Ganda

**FrostGauge** (`com.northfield.frostgauge`) adalah konsol telemetri lapangan Android tingkat komersial untuk teknisi servis HVAC/R, yang dibangun secara natif dalam Kotlin dan Jetpack Compose.

## Kapasitas Utama
- **Mesin PT NIST/ASHRAE 100% Offline (32 Refrigeran):** Mendukung campuran A2L (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFC (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), retrofit HCFC (`R-22`, `R-417A`, `R-438A`), dan alami (`R-290`, `R-600a`, `R-744`, `R-717`) dengan kompensasi ketinggian.
- **Pemisahan Bubble/Dew Glide Zeotropik:** Menghitung superheat dari titik dew uap dan subcooling dari titik bubble cairan secara otomatis.
- **Dek Dial Manifold Ganda Tersinkronisasi:** Busur keputusan kesehatan muatan langsung pengukur tekanan suction &amp; liquid `Canvas` Compose interaktif (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Superpower Android Natif:** Widget Beranda Glance untuk langkah cepat PT yang disematkan dan HUD Notifikasi Servis Atap yang berkelanjutan.
- **Tiket Servis &amp; Ekspor:** Database Room offline dengan berbagi pengiriman teks biasa, ekspor CSV aman rumus, cadangan/pemulihan JSON terbatas, dan laporan inspeksi PDF bermerk Pro.
- **Fitur Cloud &amp; AI Pro (Opsional):** Penerjemah foto pelat nama &amp; kode kerusakan kondensor Gemini 2.5 Flash, ditambah cadangan Firebase Auth &amp; Cloud Firestore multi-tenant.

## Privasi &amp; Izin
Manifold inti, tabel PT, and pencatatan tiket beroperasi **100% offline** tanpa iklan dan tanpa paksaan masuk. Sinkronisasi cloud opsional dan pemindaian pelat nama AI hanya berjalan saat dipicu secara eksplisit oleh pengguna. Lihat [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## Pengembang
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`