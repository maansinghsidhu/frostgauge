# FrostGauge — Çift Manifold HVAC/R Telemetri &amp; PT Konsolu

**FrostGauge** (`com.northfield.frostgauge`), HVAC/R servis teknisyenleri için Kotlin ve Jetpack Compose ile yerel olarak geliştirilmiş ticari sınıf bir Android saha telemetri konsoludur.

## Temel Yetenekler
- **%100 Çevrimdışı NIST/ASHRAE PT Motoru (32 Soğutucu Akışkan):** Rakım telafisi ile A2L karışımlarını (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFC'leri (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), HCFC dönüşümlerini (`R-22`, `R-417A`, `R-438A`) ve doğal gazları (`R-290`, `R-600a`, `R-744`, `R-717`) destekler.
- **Zeotropik Kabarcık/Çiy Kayması Ayrımı:** Buhar çiy noktasından kızgınlığı ve sıvı kabarcık noktasından alt soğumayı otomatik olarak hesaplar.
- **Senkronize Çift Manifold Kadran Destesi:** Canlı şarj sağlığı karar yayına (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`) sahip interaktif Compose `Canvas` emiş &amp; likit basınç göstergeleri.
- **Yerel Android Süper Güçleri:** Sabitlenmiş PT hızlı adımlaması için Glance Ana Ekran Widget'ı ve sürekli Çatı Servis Bildirim HUD'si.
- **Servis Kayıtları &amp; Dışa Aktarımlar:** Düz metin sevk paylaşımı, formül güvenli CSV dışa aktarımı, sınırlı JSON yedekleme/geri yükleme ve Pro markalı PDF denetim raporları içeren çevrimdışı Room veritabanı.
- **Pro Bulut &amp; Yapay Zeka Özellikleri (İsteğe Bağlı):** Gemini 2.5 Flash kondenser etiketi &amp; arıza kodu fotoğraftan yorumlayıcısı ve çok kiracılı Firebase Auth &amp; Cloud Firestore yedeği.

## Gizlilik &amp; İzinler
Temel manifold, PT tablosu ve kayıt tutma işlemleri, sıfır reklam ve sıfır zorunlu oturum açma ile **%100 çevrimdışı** çalışır. İsteğe bağlı bulut eşitleme ve yapay zeka etiket tarama yalnızca kullanıcı açıkça tetiklediğinde çalışır. Bkz. [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## Geliştirici
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`