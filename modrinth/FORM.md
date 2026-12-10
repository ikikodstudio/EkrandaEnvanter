# Modrinth formu: girilecek bilgiler

Yüklemeyi sen elle yaparsın. Önce [KURALLAR.md](KURALLAR.md)'deki **yapay zekâ** bölümünü oku: projenin herkese açık
yayımlanıp yayımlanamayacağını ve simgeyi doğrudan etkiliyor.

## Proje

| Alan | Değer |
|---|---|
| Proje türü | Mod |
| Ad (Name) | `Ekranda Envanter` |
| Kısa ad (URL / slug) | `ekranda-envanter` → `modrinth.com/mod/ekranda-envanter` |
| Özet (Summary) | [ozet.txt](ozet.txt) içindeki İngilizce cümle (biçimlendirme yok, adı tekrar etmez) |
| Açıklama (Description) | [aciklama.md](aciklama.md) içeriğinin tamamı (önce İngilizce, sonra Türkçe) |
| Görünürlük | Herkese açık (Public) **ya da** Liste dışı (Unlisted); bkz. KURALLAR.md §6 |
| Simge (Icon) | **Boş bırak** ya da kendi elinle çizdiğin bir simge. Hazırlanan simge yapay zekâ çıktısı; Modrinth sayfasında kullanılamaz (KURALLAR.md §6). |

**Kısa ad kontrolü:** 2026-12-10'da Modrinth'in herkese açık API'si giriş yapmadan sorgulandı:
- `ekranda-envanter` → HTTP 404 (boş)
- yedek `ekrandaenvanter` → HTTP 404 (boş)
- "ekranda envanter" araması → 0 sonuç

Yükleme gününe kadar başkası alabilir; formda kısa ad alınmışsa yedeği kullan.

## Etiketler ve ortam

| Alan | Değer |
|---|---|
| Kategoriler | `utility` (Utility / Araç). Modrinth'in mod kategorileri arasında HUD'a daha uygun bir kategori yok. `equipment` zırh/araç **ekleyen** modlar için; bu mod bir şey eklemediği için seçme. |
| İstemci tarafı (Client side) | **Required** (gerekli) |
| Sunucu tarafı (Server side) | **Unsupported** (sunucuda gerekmez / çalışmaz) |
| Lisans | `MIT` (MIT License); depodaki `LICENSE` ile aynı |
| İçerik açıklaması (Content disclosure) | **"Contains AI-generated content"** işaretlenmeli (KURALLAR.md §6.1) |

## Bağlantılar

Şimdilik hepsi boş (kaynak kodu kararı: [KAYNAK-KODU.md](KAYNAK-KODU.md)).
Kural 5.4: girilen her dış bağlantı herkese açık olmalı. Gizli GitHub deposu bağlantısı **girilmemeli**.

## Sürüm (Version) 0.1.0

| Alan | Değer |
|---|---|
| Dosya | `dist/ekrandaenvanter-0.1.0+mc26.2.jar` (depo kökünden göreli) |
| SHA-256 | `cb7c920cd021380fbeb9973d049d8882ebc09e03310a2f9567bc77bcba31d56d` (GitHub release'teki jar ile aynı) |
| Sürüm numarası | `0.1.0` |
| Sürüm adı | `Ekranda Envanter 0.1.0` |
| Kanal | Release |
| Oyun sürümü | `26.2` (Modrinth listesinde var, 2026-06-16) |
| Yükleyici | Fabric |
| Bağımlılık | Fabric API (`fabric-api`): **Required**. Modrinth'te 26.2 için 15 sürümü var; geliştirmede kullanılan `0.161.1+26.2` da mevcut. Belirli sürüm seçmek gerekmez ("any version"). |
| Değişiklik notu | [degisiklik-notu-0.1.0.md](degisiklik-notu-0.1.0.md) |
| Ek dosyalar | Yok |

## Galeri

Hepsi geliştirme istemcisinin otomatik test dünyasından gerçek oyun görüntüsü (854×480). Kullanıcı adı, sunucu,
dosya yolu ya da bildirim görünmüyor. Oyun dili Türkçe; açıklamada bu belirtilebilir.

| Dosya | Başlık | Açıklama | Öne çıkan |
|---|---|---|---|
| `galeri/1-hepsi-birlikte.png` | All panels | Inventory, armor, effects, arrow and empty slot counters together | Evet |
| `galeri/2-iksir-etkileri.png` | Potion effects | Name, level and time left; the last 10 seconds turn red | |
| `galeri/3-ayar-ekrani.png` | Settings (K) | Panels, warning threshold, HUD scale, background opacity | |
| `galeri/4-yerlesim-duzenleyici.png` | Layout editor | Drag panels with the mouse | |
| `galeri/5-arka-plan-50.png` | Background 50% | Optional background behind the panels | |
