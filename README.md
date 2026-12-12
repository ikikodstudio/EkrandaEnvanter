# Ekranda Envanter

[English](README.en.md)

Minecraft Java Edition (1.21 – 26.4) için istemci tarafı bir Fabric modu. Envanterini, zırhının ve elindeki eşyanın dayanıklılığını,
iksir etkilerini, ok sayını ve boş yuva sayısını envanteri açmadan ekranda gösterir.
Sade: az ayar, iyi varsayılanlar; paneller arka plansızdır, yalnızca ikonlar ve sayılar görünür.

![Bütün paneller bir arada](docs/ekran-goruntuleri/hepsi-birlikte.png)

## Neler gösterir

| Panel | Nerede | Ne gösterir |
|---|---|---|
| **Envanter** | Ekranın ortası, nişangâhın etrafında | Ana envanterin 27 yuvası (9×3): eşya, adet, dayanıklılık çubuğu. Boş yuvalar çizilmez, nişangâh her zaman üstte kalır. **J** ile açılıp kapanır. |
| **Zırh ve eldekiler** | Kısayol çubuğunun iki yanı | Solda ana el, miğfer, göğüslük; sağda yan el, pantolon, bot. Dayanıklılığı olan eşyada yüzde (yeşil / sarı / kırmızı), olmayanda adet. Dayanıklılık uyarı eşiğine inince ikon kırmızı yanıp söner. Yuva boşsa soluk siluet. |
| **İksir etkileri** | Sol üst | Efekt simgesi, adı ve seviyesi, kalan süre. Son 10 saniye kırmızı, sonsuz etkide `∞`. |
| **Ok sayacı** | Sol alt | Elde yay ya da arbalet varken: kullanılabilecek bütün oklar (renkli ve spektral oklar, arbalette havai fişek de). Yaratıcı modda `∞`. |
| **Boş yuva sayacı** | Sağ alt | Envanterde (kısayol çubuğu dahil) kaç boş yuva kaldığı. Envanter doluysa kırmızı `0`. |

![İksir etkileri](docs/ekran-goruntuleri/iksir-etkileri.png)

## Tuşlar

| Tuş | Ne yapar |
|---|---|
| **J** | Envanter panelini aç/kapat |
| **K** | Ayar ekranını aç |

Tuşlar oyunun **Seçenekler → Kontroller → Tuş Atamaları** menüsünde, "Ekranda Envanter" başlığı altında değiştirilebilir.

## Ayarlar (K)

![Ayar ekranı](docs/ekran-goruntuleri/ayar-ekrani.png)

- Her paneli aç/kapat (zırh ve eldekiler tek düğme)
- Uyarı eşiği (dayanıklılık, %1–%50; varsayılan %10)
- HUD ölçeği (%50–%200)
- Arka plan koyuluğu (%0–%100; varsayılan %0 = arka plan yok)
- Oyunun kendi efekt simgelerini (sağ üst) gizle
- **Panelleri taşı…**: yerleşim düzenleyici. Her paneli fareyle sürükle; paneller ekran dışına çıkamaz.
  "Varsayılana dön" panelleri ilk yerlerine taşır. Esc ya da "Bitti" ile kaydedilir.

![Yerleşim düzenleyici](docs/ekran-goruntuleri/yerlesim-duzenleyici.png)

Arka plan koyuluğu %50:

![Arka plan %50](docs/ekran-goruntuleri/arka-plan-50.png)

Ayarlar oyunun `config/ekrandaenvanter.json` dosyasına yazılır. Paneller ekranın en yakın köşesine ya da kenarına
göre konumlanır, bu yüzden pencere boyutu ya da GUI ölçeği değişince yerlerini korur.

## İndirme: Hangi Minecraft sürümüne hangi dosya?

Bütün dosyalar **[v0.2.0 sürümünün (GitHub Releases)](https://github.com/ikikodstudio/EkrandaEnvanter/releases/tag/v0.2.0)** altında.
Oyununun sürümünü başlatıcıda görürsün; tablodan ona denk gelen dosyayı indir. Her dosya yalnızca kendi satırındaki
sürümlerde açılır (yanlış dosyayı koyarsan Fabric oyun açılırken bunu söyler).

| Minecraft | Dosya | Fabric Loader (en az) |
|---|---|---|
| 26.4 | [`ekrandaenvanter-0.2.0+mc26.4.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.4.jar) | 0.20.0 |
| 26.3 | [`ekrandaenvanter-0.2.0+mc26.3.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.3.jar) | 0.19.3 |
| 26.2 | [`ekrandaenvanter-0.2.0+mc26.2.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.2.jar) | 0.18.4 |
| 26.1 – 26.1.2 | [`ekrandaenvanter-0.2.0+mc26.1-26.1.2.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.1-26.1.2.jar) | 0.18.4 |
| 1.21.11 | [`ekrandaenvanter-0.2.0+mc1.21.11.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.11.jar) | 0.17.3 |
| 1.21.9 – 1.21.10 | [`ekrandaenvanter-0.2.0+mc1.21.9-1.21.10.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.9-1.21.10.jar) | 0.17.0 |
| 1.21.6 – 1.21.8 | [`ekrandaenvanter-0.2.0+mc1.21.6-1.21.8.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.6-1.21.8.jar) | 0.16.13 |
| 1.21.4 – 1.21.5 | [`ekrandaenvanter-0.2.0+mc1.21.4-1.21.5.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.4-1.21.5.jar) | 0.16.9 |
| 1.21.2 – 1.21.3 | [`ekrandaenvanter-0.2.0+mc1.21.2-1.21.3.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.2-1.21.3.jar) | 0.16.8 |
| 1.21 – 1.21.1 | [`ekrandaenvanter-0.2.0+mc1.21-1.21.1.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21-1.21.1.jar) | 0.15.11 |

Her sürümde **Fabric API** de gerekir (oyun sürümüne uygun olanı).

İndirdiğin dosyayı doğrulamak istersen release'teki `SHA256SUMS.txt` dosyasını aynı klasöre indir ve şunu çalıştır
(Windows'ta: `certutil -hashfile <dosya> SHA256` çıktısını dosyadaki satırla karşılaştır):

```sh
sha256sum -c --ignore-missing SHA256SUMS.txt
```

## Kurulum

**Fabric başlatıcısıyla (resmî Minecraft başlatıcısı):**
1. [Fabric Loader](https://fabricmc.net/use/installer/)'ı kendi Minecraft sürümün için kur.
2. [Fabric API](https://modrinth.com/mod/fabric-api)'nin aynı Minecraft sürümüne ait dosyasını `mods` klasörüne koy.
3. Yukarıdaki tablodan indirdiğin `ekrandaenvanter-…jar` dosyasını `mods` klasörüne koy.
4. Oyunu Fabric profiliyle başlat.

**Modrinth App ile:**
1. Kendi Minecraft sürümün ve Fabric yükleyicili bir profil (instance) oluştur ya da var olanı aç.
2. Fabric API'yi Modrinth App'in içerik aramasından bu profile ekle.
3. Profilin içerik (Content) bölümünde **Add content** düğmesinin yanındaki menüden **Add from file** (dosyadan ekle) seç ve indirdiğin jar'ı göster.
4. Profili başlat.

Mod yalnızca istemcide çalışır. Sunucuya kurulması gerekmez, çok oyunculu sunucularda da kullanılabilir;
sunucuya hiçbir şey göndermez ve yalnızca senin kendi envanterini gösterir.

## Geliştiriciler için

```sh
./build.sh                 # 26.2 jar'ı → dist/
./build.sh all             # bütün sürüm gruplarının jar'ları → dist/
./test.sh                  # dil dosyası denetimleri + birim testleri + derleme
./test.sh client           # geliştirme istemcisi (run/ klasörü)
./test.sh gametest [düğüm] # otomatik istemci testi; ekran görüntüleri build/ekran-goruntuleri/
./test.sh gametest-max <düğüm> [birlikte]  # grubun jar'ını grubun en yüksek Minecraft sürümünde dener
./test.sh gametest-birlikte [düğüm]  # Ekranda Büyüler 0.2.0 yüklüyken (jar ../EkrandaBuyuler/dist/'ten okunur)
./test.sh gorunus <düğüm>  # v0.2.0 ile ekran görüntülerini piksel piksel karşılaştırır
./test.sh tum-surumler     # bütün düğümler, sonda özet tablosu
```

Java 25 gerekir (1.21.x için Java 21'i Gradle kendisi indirir). Çoklu sürüm: [Stonecutter](https://stonecutter.kikugie.dev/).
Ayrıntılı plan: [PLAN.md](PLAN.md) · Değişiklikler: [CHANGELOG.md](CHANGELOG.md)

### Diğer modlar için: çizilen alanlar

0.3.0'dan itibaren Ekranda Envanter o karede ekrana gerçekten çizdiği alanları (açık paneller ve envanterde dolu her
yuva) Fabric Loader'ın `ObjectShare`'ine koyar: anahtar `ekrandaenvanter:drawn/v1`. Değer yalnızca Java'nın kendi
türlerinden oluşur; başka bir HUD modu bağımlılık eklemeden bu alanlardan kaçabilir.
Biçim, okuyucu kuralları ve örnek: [docs/objectshare.md](docs/objectshare.md).

## Lisans

MIT, bkz. [LICENSE](LICENSE). Bu mod Mojang Studios ya da Microsoft ile bağlantılı değildir.

## Yapay zekâ notu

Bu mod Claude Code (yapay zekâ) yardımıyla yapıldı; fikir, tasarım ve testler bana ait.
