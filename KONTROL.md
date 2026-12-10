# Ekranda Envanter 0.1.0: elle kontrol listesi

Gerçek oyunda (Minecraft 26.2, Fabric) deneyeceğin şeyler. Bir maddede sorun görürsen yanına not düş
(ne yaptın, ne bekledin, ne oldu); mümkünse ekran görüntüsü al.

Jar: `dist/ekrandaenvanter-0.1.0+mc26.2.jar`

## 0. Hazırlık
- [ ] Denemeden önce önemli dünyalarının yedeği var (mod dünyalara yazmaz, yine de iyi alışkanlık)
- [ ] Fabric Loader (26.2 için, 0.18.4+) kurulu
- [ ] `mods` klasöründe Fabric API'nin 26.2 sürümü var
- [ ] Jar'ı `mods` klasörüne koydun
- [ ] Oyun açıldı; ana menüde hata ya da çökme yok
- [ ] Ana menü → Modlar listesi varsa (Mod Menu kuruluysa) "Ekranda Envanter" görünüyor (zorunlu değil)

## 1. İlk açılış
- [ ] Bir dünyaya girince paneller görünüyor: ortada envanter, kısayol çubuğunun iki yanında zırh ve eldekiler, sağ altta boş yuva sayacı
- [ ] Nişangâh envanter panelinin üstünde her zaman görünüyor
- [ ] Yazılar Türkçe (oyun dili Türkçeyken)

## 2. Envanter paneli
- [ ] Envantere eşya alınca/atınca panel hemen güncelleniyor
- [ ] Boş yuvalar çizilmiyor, dolu yuvalarda adet ve dayanıklılık çubuğu doğru
- [ ] **J** paneli kapatıyor, tekrar **J** açıyor
- [ ] Oyunu kapatıp açınca J ile verdiğin son durum (açık/kapalı) korunuyor
- [ ] Sohbet yazarken J'ye basmak paneli kapatmıyor

## 3. Zırh ve eldekiler
- [ ] Sol sütun (yukarıdan aşağı): ana el, miğfer, göğüslük; sağ sütun: yan el, pantolon, bot
- [ ] Dayanıklılığı olan eşyada yüzde var; renk %50 üstü yeşil, %26–50 sarı, %25 ve altı kırmızı
- [ ] Blok/yemek gibi eşyada adet görünüyor
- [ ] Boş yuvada soluk siluet var (kılıç, kalkan, zırh parçaları); çimende, karda, gecede okunabiliyor
- [ ] Bir zırh parçası %10'a (varsayılan eşik) inince ikonun arkası kırmızı yanıp sönüyor
- [ ] Sol elini kullanan oyuncu ayarında (Seçenekler → Görünüm → Ana el: Sol) bir sorun yok

## 4. İksir etkileri
- [ ] Bir iksir içince sol üstte simge, ad, seviye (ör. "Hız II") ve kalan süre çıkıyor
- [ ] Süre geri sayıyor; son 10 saniye kırmızı
- [ ] Etki bitince satır kayboluyor; hiç etki yokken panel görünmüyor
- [ ] Sağ üstteki oyunun kendi simgeleri de görünüyor (ayar kapalıyken)

## 5. Ok sayacı ve boş yuva sayacı
- [ ] Elde yay varken sol altta ok ikonu ve sayısı var; ok atınca azalıyor
- [ ] Renkli/spektral oklar da sayılıyor; sıradaki okun ikonu gösteriliyor
- [ ] Arbalette yan eldeki havai fişek de sayılıyor
- [ ] Hiç ok yokken kırmızı 0; elde yay/arbalet yokken sayaç görünmüyor
- [ ] Yaratıcı modda `∞`
- [ ] Boş yuva sayısı doğru (kısayol çubuğu dahil 36 yuva üzerinden); envanter dolunca kırmızı 0

## 6. Ayar ekranı (K)
- [ ] **K** ayar ekranını açıyor; Esc ve "Bitti" kapatıyor
- [ ] Her panel düğmesi ilgili paneli gizleyip gösteriyor ("Zırh ve eldekiler" iki sütunu birlikte)
- [ ] Uyarı eşiğini değiştirince yanıp sönme yeni eşiğe göre çalışıyor
- [ ] HUD ölçeği %50 ve %200'de paneller düzgün ve ekranın içinde
- [ ] Arka plan koyuluğu %0'da arka plan yok, %50'de yarı saydam, %100'de tam siyah
- [ ] "Oyunun efekt simgelerini gizle" açıkken sağ üstteki simgeler kayboluyor
- [ ] "Varsayılana dön" bütün ayarları ve konumları sıfırlıyor

## 7. Yerleşim düzenleyici ("Panelleri taşı…")
- [ ] Bütün paneller çerçeveli görünüyor; efekt yokken ve elde yay yokken de yer tutucu kutu var
- [ ] Her panel (envanter, sol sütun, sağ sütun, efektler, ok sayacı, boş yuva sayacı) ayrı ayrı sürükleniyor
- [ ] Bir paneli ekranın dışına sürüklemeye çalışınca kenarda kalıyor
- [ ] Üstteki düğmelerin altına bırakılan panel yine tutulup çekilebiliyor
- [ ] "Varsayılana dön" yalnızca konumları sıfırlıyor (kapalı panel kapalı kalıyor)
- [ ] Esc ve "Bitti" ayar ekranına dönüyor; konumlar korunuyor

## 8. Kalıcılık ve ekran değişiklikleri
- [ ] Oyunu tamamen kapatıp açınca bütün ayarlar ve panel konumları korunuyor
- [ ] Pencere boyutunu değiştirince ve tam ekrana geçince paneller köşelerine/kenarlarına bağlı kalıyor, ekran dışına taşmıyor
- [ ] GUI ölçeğini (Seçenekler → Görüntü) değiştirince paneller ekranın içinde kalıyor
- [ ] **F1** (arayüzü gizle) açıkken paneller de gizleniyor
- [ ] F3 hata ayıklama ekranı, sohbet, envanter ekranı ve sandık açıkken görüntü bozulmuyor

## 9. Diğer durumlar
- [ ] Çok oyunculu bir sunucuda (mod sunucuda kurulu değilken) sorunsuz çalışıyor
- [ ] Ölüp yeniden doğunca paneller doğru
- [ ] Nether ve End'e geçince paneller doğru
- [ ] Oyun dilini İngilizce yapınca bütün yazılar İngilizce (ayar ekranı, tuş adları)
- [ ] Kontroller menüsünde "Ekranda Envanter" başlığı altında J ve K var; başka tuşa atanabiliyor
- [ ] Uzun süre oynarken FPS'te fark edilir düşüş yok
- [ ] Kullandığın diğer modlarla (ör. harita, ışık modları) çakışma yok
- [ ] Ekranda tuhaf büyük şekiller yok. Not: iksir içince kendi efekt parçacıkların birinci şahısta bazen
      kameranın önünden geçer; bu oyunun kendi davranışıdır, modla ilgisi yoktur.

## 10. Sonuç
- [x] Simge seçildi (2. seçenek)
- [x] Simge oyunda doğru görünüyor (Mod Menu kuruluysa mod listesinde)
- [x] Yukarıdaki maddeler tamam; v0.1.0 yayımına onay veriyorum

**2026-12-10:** Kullanıcı bütün maddeleri gerçek oyunda (Modrinth App, 26.2 Fabric profili) denedi, sorun yok; yayına onay verdi.
`v0.1.0` etiketi ve GitHub release oluşturuldu (depo gizli). Release'teki jar geri indirildi, SHA-256 `dist/` ile aynı:
`cb7c920cd021380fbeb9973d049d8882ebc09e03310a2f9567bc77bcba31d56d`.
Sıradaki: Modrinth hazırlığı (9. adım); yüklemeyi kullanıcı yapar.
