# Ekranda Envanter

[English](README.en.md)

Minecraft Java Edition için istemci tarafı bir Fabric modu. Envanterini, zırhının ve elindeki eşyanın dayanıklılığını,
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

## İndirme

**[v0.1.0 sürümü (GitHub Releases)](https://github.com/ikikodstudio/EkrandaEnvanter/releases/tag/v0.1.0)**: `ekrandaenvanter-0.1.0+mc26.2.jar`
([doğrudan indir](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.1.0/ekrandaenvanter-0.1.0+mc26.2.jar))

SHA-256: `cb7c920cd021380fbeb9973d049d8882ebc09e03310a2f9567bc77bcba31d56d`

## Kurulum

**Fabric başlatıcısıyla (resmî Minecraft başlatıcısı):**
1. [Fabric Loader](https://fabricmc.net/use/installer/) kur (Minecraft 26.2 için, 0.18.4 ya da daha yenisi).
2. [Fabric API](https://modrinth.com/mod/fabric-api)'nin 26.2 sürümünü `mods` klasörüne koy.
3. İndirdiğin `ekrandaenvanter-0.1.0+mc26.2.jar` dosyasını `mods` klasörüne koy.
4. Oyunu Fabric profiliyle başlat.

**Modrinth App ile:**
1. Minecraft 26.2 ve Fabric yükleyicili bir profil (instance) oluştur ya da var olanı aç.
2. Fabric API'yi Modrinth App'in içerik aramasından bu profile ekle.
3. Profilin içerik (Content) bölümünde **Add content** düğmesinin yanındaki menüden **Add from file** (dosyadan ekle) seç ve indirdiğin jar'ı göster.
4. Profili başlat.

Mod yalnızca istemcide çalışır. Sunucuya kurulması gerekmez, çok oyunculu sunucularda da kullanılabilir;
sunucuya hiçbir şey göndermez ve yalnızca senin kendi envanterini gösterir.

## Desteklenen sürümler

| Mod | Minecraft | Yükleyici |
|---|---|---|
| 0.1.0 | 26.2 | Fabric (Fabric API gerekli) |

1.21 ile en yeni sürüm arasındaki diğer sürümler için destek planlanıyor (v0.2).

## Geliştiriciler için

```sh
./build.sh          # jar → dist/
./test.sh           # dil dosyası denetimleri + birim testleri + derleme
./test.sh client    # geliştirme istemcisi (run/ klasörü)
./test.sh gametest  # otomatik istemci testi; ekran görüntüleri build/ekran-goruntuleri/
```

Java 25 gerekir. Ayrıntılı plan: [PLAN.md](PLAN.md) · Değişiklikler: [CHANGELOG.md](CHANGELOG.md)

## Lisans

MIT, bkz. [LICENSE](LICENSE). Bu mod Mojang Studios ya da Microsoft ile bağlantılı değildir.

## Yapay zekâ notu

Bu mod Claude Code (yapay zekâ) yardımıyla yapıldı; fikir, tasarım ve testler bana ait.
