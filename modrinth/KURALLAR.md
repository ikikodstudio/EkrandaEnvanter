# Modrinth içerik kuralları: Ekranda Envanter 0.1.0 kontrolü

**Kaynaklar** (2026-12-10'da okundu):
- Content Rules: <https://modrinth.com/legal/rules> (son değişiklik: 13 Ağustos 2026)
- Disclosure and Usage of AI: <https://support.modrinth.com/en/articles/16551575-disclosure-and-usage-of-ai> (24 Ağustos 2026)
- Proje onayı için ayrı bir gereksinim makalesi bulunamadı. Project Review Times makalesine göre inceleme hedefi 24–48 saat, ama 2–4 hafta da sürebilir.

Durum işaretleri: ✅ uyuyor · ⚠️ dikkat / senin kararın · ❌ uymuyor

## ⚠️ Önce bunu oku: §6 Üretken yapay zekâ

Bu modun kodunun neredeyse tamamı, simgesi, açıklamaları ve çevirileri bir yapay zekâ asistanı (Claude) tarafından yazıldı.
Senin katkın: fikir, tasarım kararları, yönlendirme, onaylar ve gerçek oyunda test.

| Kural | Durum | Açıklama |
|---|---|---|
| 6.1 Açıklama zorunluluğu: kodun önemli kısmı, varlıklar ya da açıklama yapay zekâ çıktısıysa "Contains AI-generated content" işaretlenir | ⚠️ | İşaretlenmeli (FORM.md'de yazıyor). `aciklama.md` sonunda da bir cümleyle belirtildi. |
| 6.2.1 Galeri, simge ya da sayfadaki herhangi bir görsel yapay zekâ çıktısı olamaz. Destek makalesi simge ve markalama görsellerini açıkça sayıyor; elle çizilmiş basit bir simge ya da hiç simge olmaması tercih edilir. | ❌ simge · ✅ galeri | Seçilen simge benim ürettiğim çizim; Modrinth sayfasında **kullanılamaz**, bu yüzden `modrinth/` klasörüne konmadı. Seçenekler: simgesiz yüklemek ya da kendi elinle çizmek (benim çizimimi kopyalamadan). Galeri görüntüleri oyunun gerçek ekran görüntüleri; üretilmiş görsel değiller. |
| 6.2.2 İçeriği tamamen ya da büyük ölçüde yapay zekâ çıktısı olan projeler herkese açık yayımlanamaz | ❌ büyük olasılıkla | Makaleye göre insan katkısı istem yazma ve testten ibaretse proje herkese açık yayımlanamaz; bu tür projelerin çoğu **liste dışı (unlisted)** olarak yüklenebilir (aramada çıkmaz, bağlantıyla paylaşılır). Bu projede kodun neredeyse tamamı yapay zekâ çıktısı. Kesin kararı Modrinth'in incelemesi verir, ama herkese açık başvurunun reddedilmesi büyük olasılık. |

**Senin seçeneklerin (karar senin):**
1. **Liste dışı (Unlisted)** yükle, "Contains AI-generated content" işaretli, simgesiz ya da kendi çizdiğin simgeyle. Kurallara en uygun yol.
2. Herkese açık başvur ve incelemeyi bekle. Ret olasılığı yüksek; ret sonrası her değişiklik projeyi sıranın sonuna gönderir.
3. Modrinth'e yükleme. Mod yalnızca GitHub release'ten dağıtılır (depo açık olmalı, bkz. [KAYNAK-KODU.md](KAYNAK-KODU.md)).

Bu bölümü açıklamadan gizlemek ya da işareti koymamak kural 2 (dürüst açıklama), 5.9 (doğru içerik açıklaması) ve 6.1'e aykırı olur.

## 1. Yasak içerik

| Kural | Durum | Açıklama |
|---|---|---|
| 1.1–1.2 Saldırgan, müstehcen, nefret içeren, şiddeti ya da ayrımcılığı özendiren içerik yok | ✅ | Yalnızca HUD panelleri ve ayar ekranı. |
| 1.3 Patent, marka, telif ihlali yok | ✅ | Kod özgün; başka moddan kod, doku, ad, metin alınmadı ("temiz oda" kuralı, PLAN.md §1). Boş yuva siluetleri ve efekt simgeleri oyunun kendi dokularından **çalışma anında** çiziliyor, jar'a kopyalanmıyor. |
| 1.4 Başkalarının hakları (gizlilik dahil) | ✅ | Kişisel veri işlemez. |
| 1.5 Yasa dışı faaliyet | ✅ | Yok. |
| 1.6–1.7 Gereksiz rahatsızlık, yanıltıcı iddia | ✅ | Açıklama yalnızca var olan özellikleri anlatıyor. |
| 1.8–1.9 Kimliğe bürünme, sahte onay ima etme | ✅ | Mojang ya da Modrinth ile bağlantı iddiası yok (README'de "bağlantılı değildir" yazıyor). |
| 1.10 Aşırı küfür | ✅ | Yok. |
| 1.11 Kullanıcının seçmediği uzak sunucuya veri yükleme | ✅ | Ağ kodu yok; sunucuya hiçbir şey göndermez, yalnızca yerel ayar dosyası yazar. |
| 1.12 Mojang'ın sunucu kısıtlamalarını aşma | ✅ | Yok. |

## 2. Açık ve dürüst işlev

| Kural | Durum | Açıklama |
|---|---|---|
| 2.1.1 Ne yaptığı | ✅ | "What it shows" bölümü her paneli anlatıyor. |
| 2.1.2 Neden indirilmeli | ✅ | İlk paragraf: envanteri açmadan sürekli bakılan bilgileri gösterir, ekran sade kalır. |
| 2.1.3 İndirmeden önce bilinmesi gerekenler | ✅ | Yalnızca istemci, Fabric API gerekli, diller, ayar dosyası, yapay zekâ notu ("Good to know"). |
| 2.2 Düz metin sürümü | ✅ | Açıklama tamamen metin; görsel yalnızca galeride. |
| 2.2 Başlıklar gövde metni için kullanılmamalı | ✅ | Başlıklar yalnızca bölüm adı. |
| 2.2 İngilizce çeviri zorunlu | ✅ | Açıklama önce İngilizce, sonra Türkçe; özet İngilizce. |

## 3. Hile

| Kural | Durum | Açıklama |
|---|---|---|
| 3.1 "Hile/hack" olarak tanıtılmıyor | ✅ | |
| 3.2 Çok oyunculuda haksız avantaj | ✅ | Yalnızca oyuncunun zaten görebildiği kendi envanter, zırh, efekt ve ok bilgisini gösterir (vanilya envanter ekranında da var). Başka oyuncular ya da dünya hakkında gizli bilgi göstermez. |
| 3.3.1–3.3.6 X-ray, nişan yardımı, hareket hilesi, otomatik PvP, mod gizleme, eşya çoğaltma | ✅ | Hiçbiri yok. |

## 4. Telif ve yeniden yükleme

| Kural | Durum | Açıklama |
|---|---|---|
| 4.1 Gerekli haklara sahip olmak | ✅ ⚠️ | Kod MIT lisanslı ve depoda; başka projeden alınmadı. Yapay zekâ çıktısının telif durumu ülkeden ülkeye değişebilir; hukuki bir değerlendirme yapmadım. |
| 4.2 Başkasının içeriğini yeniden yüklememek | ✅ | Özgün proje, çatal (fork) değil. |
| 4.3 Başkasının içeriğine atıf | ✅ | Üçüncü taraf içerik yok. Fabric API jar'a gömülmedi, bağımlılık olarak listeleniyor. |

## 5. Diğer

| Kural | Durum | Açıklama |
|---|---|---|
| 5.1 Bütün meta veriler doğru ve tutarlı | ✅ | İstemci gerekli / sunucu desteklenmiyor (`fabric.mod.json`: `"environment": "client"`); lisans MIT (LICENSE ile aynı); 26.2 + Fabric; yapay zekâ açıklaması işaretli olacak. |
| 5.2 Başlıkta yalnızca proje adı | ✅ | `Ekranda Envanter` |
| 5.3 Özet kısa, biçimlendirmesiz, adı tekrar etmiyor | ✅ | `ozet.txt` |
| 5.4 Dış bağlantılar herkese açık ve ilgili | ✅ | Bağlantı girilmiyor. Gizli depo bağlantısı girilmemeli. Açıklamada bağlantı yok. |
| 5.5 Galeri ilgili ve yanıltıcı değil | ✅ | 5 gerçek oyun görüntüsü, modun gerçek görünüşü. |
| 5.6 Bütün bağımlılıklar listelenmeli | ✅ | Fabric API, zorunlu. |
| 5.7 "Ek dosyalar" yalnızca belirli amaçlar için | ✅ | Ek dosya yok. |
| 5.8 Dosyalar projeyle ilgili | ✅ | Tek jar. |
| 5.9 İçerik açıklamaları doğru ve güncel | ⚠️ | "Contains AI-generated content" işaretlenirse ✅. |

## Jar içindeki simge

Oyun içi mod listesinde görünen `assets/ekrandaenvanter/icon.png` da benim çizimim. Kural 6.2.1 Modrinth **sayfasındaki**
görselleri kapsıyor; jar içindeki dosya proje varlığı sayılır ve 6.1 açıklamasına girer. Tamamen güvenli tarafta olmak
istersen sonraki sürümde jar'daki simgeyi kaldırabilir ya da senin çizeceğin bir simgeyle değiştirebiliriz.
