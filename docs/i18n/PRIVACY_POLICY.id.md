# Kebijakan Privasi — FrostGauge

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** `maanindersinghsidhu@gmail.com`  
**Kebijakan yang Hosting:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Arsitektur Berbasis Offline
FrostGauge melakukan semua perhitungan diagnostik tekanan-suhu (PT) refrigeran, superheat, subcooling, dan muatan secara lokal di perangkat Anda. Anda tidak perlu membuat akun atau menyambung ke internet untuk menggunakan Konsol Manifold Ganda, Tabel PT, Widget Glance, atau logbook Tiket Servis lokal.

## 2. Data yang Disimpan Secara Lokal
Pembacaan servis, tag aset peralatan, unit pilihan (`°F / PSIG` atau `°C / bar`), ketinggian situs, and refrigeran favorit disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore Preferences.

## 3. Sinkronisasi Cloud Opsional &amp; Masuk Google (Pro)
Jika Anda memilih untuk masuk dengan Google di Pengaturan untuk mengaktifkan cadangan cloud multi-perangkat, FrostGauge mengautentikasi melalui Google Credential Manager dan Firebase Identity Platform (`tenantId: frostgauge-63lfy`) dan hanya menyimpan tiket servis yang disinkronkan, aset rak, and preferensi aplikasi di jalur Cloud Firestore berlingkup pengguna pribadi Anda (`/users/{uid}/...`).

## 4. Penerjemah Pelat Nama AI Opsional (Pro)
Ketika Anda secara eksplisit mengetuk **Pilih Foto Pelat Nama** di Penerjemah Pelat Nama AI, gambar yang dipilih dikirim melalui Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengekstrak produsen, model, target subcooling, kode refrigeran, dan catatan perbaikan. Gambar tidak dijual atau digunakan untuk periklanan.

## 5. Pembelian &amp; Iklan
FrostGauge menampilkan **nol iklan pihak ketiga** and **nol SDK pelacakan iklan**. Langganan Pro and pembukaan kunci seumur hidup diproses secara eksklusif oleh Google Play Billing.

## 6. Penghapusan Data
Anda dapat menghapus tiket dan aset lokal kapan saja di dalam aplikasi, atau menghapus penyimpanan aplikasi. Untuk meminta penghapusan catatan yang disinkronkan cloud opsional, email `maanindersinghsidhu@gmail.com`.