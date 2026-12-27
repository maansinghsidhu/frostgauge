# Gizlilik Politikası — FrostGauge

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**İletişim:** `maanindersinghsidhu@gmail.com`  
**Barındırılan Politika:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Çevrimdışı Öncelikli Mimari
FrostGauge, tüm soğutucu akışkan basınç-sıcaklık (PT), kızgınlık, alt soğuma ve şarj teşhis hesaplamalarını doğrudan cihazınızda yerel olarak gerçekleştirir. Temel Çift Manifold Konsolunu, PT Tablosunu, Glance Widget'ını veya yerel Servis Kayıt defterini kullanmak için bir hesap oluşturmanız veya internete bağlanmanız gerekmez.

## 2. Yerel Olarak Saklanan Veriler
Servis ölçümleri, cihaz varlık etiketleri, tercih edilen birimler (`°F / PSIG` veya `°C / bar`), tesis rakımı ve favori soğutucu akışkanlar, Android Room ve DataStore Tercihleri kullanılarak cihazınızda yerel olarak saklanır.

## 3. İsteğe Bağlı Bulut Eşitleme &amp; Google ile Oturum Açma (Pro)
Çok cihazlı bulut yedeğini etkinleştirmek için Ayarlar'da Google ile oturum açmayı seçerseniz, FrostGauge Google Credential Manager ve Firebase Identity Platform (`tenantId: frostgauge-63lfy`) aracılığıyla kimlik doğrulaması yapar ve yalnızca eşitlenen servis kayıtlarınızı, rack varlıklarınızı ve uygulama tercihlerinizi özel kullanıcı kapsamlı Cloud Firestore yolunuzda (`/users/{uid}/...`) saklar.

## 4. İsteğe Bağlı Yapay Zeka Etiket Yorumlayıcı (Pro)
Yapay Zeka Etiket Yorumlayıcısı'nda açıkça **Etiket Fotoğrafı Seç** seçeneğine dokunduğunuzda, seçilen görüntü üreticiyi, modeli, hedef alt soğumayı, soğutucu akışkan kodunu ve onarım notlarını çıkarmak üzere yalnızca Firebase AI Logic (`gemini-2.5-flash`) aracılığıyla gönderilir. Görüntüler satılmaz veya reklam amaçlı kullanılmaz.

## 5. Satın Alımlar &amp; Reklamlar
FrostGauge **sıfır üçüncü taraf reklamı** ve **sıfır reklam izleme SDK'sı** barındırır. Pro abonelikler ve ömür boyu kilit açma işlemleri yalnızca Google Play Faturalandırma tarafından gerçekleştirilir.

## 6. Veri Silme
Uygulama içinde istediğiniz zaman yerel kayıtları ve varlıkları silebilir veya uygulama depolama alanını temizleyebilirsiniz. İsteğe bağlı bulut eşitlenen kayıtların silinmesini talep etmek için `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.