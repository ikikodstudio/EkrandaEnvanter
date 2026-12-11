# Ekranda Envanter — Plan

İstemci tarafı Fabric HUD modu. Mod kimliği: `ekrandaenvanter` (değişmez).
Depo: `ikikodstudio/EkrandaEnvanter` (başta gizliydi; 2026-12-10'dan beri herkese açık), MIT lisans.
Bilgiler 2026-12-09 tarihinde resmi kaynaklardan alındı (kaynaklar en altta).

---

## 1. Temiz oda (clean-room) kuralı

Inventory HUD+ yalnızca **fikir** olarak örnek alınır. Kodu, dokuları, adı, menü/ayar yazıları,
ikon ve ekran görüntüleri incelenmez, kopyalanmaz, taklit edilmez. Tüm kod, metin ve ikon sıfırdan yazılır.
Paneller düz renkli dikdörtgenlerle ve oyunun kendi eşya/efekt çizicileriyle çizilir.
Depoya oyun dokusu konmaz; yalnızca kendi çizdiğimiz mod ikonu (`icon.png`) bulunur.

---

## 2. Sürüm hedefleri

| Sürüm | Hedef |
|---|---|
| **v0.1** | Yalnızca **26.2** (`"minecraft": "~26.2"`). Bu jar 26.2.x dışında yüklenmez. |
| **v0.2** | 1.21 → o günkü en yeni kararlı sürüm (bugün: **26.4**). Aşağıdaki 11 grup. |
| sonra | NeoForge (isteğe bağlı). Yapı buna engel olmayacak şekilde kuruluyor (bkz. §4). |

### 2.1 Sürüm grupları (v0.2)

Her grup = bir Stonecutter düğümü = bir jar. Her jar, grubun **en düşük** sürümüne karşı derlenir
ve grubun **en yüksek** sürümünde de denenir. "Loader (min)" değeri o Fabric API'nin kendi
`depends` alanından alınmıştır; geliştirmede hep en yeni kararlı loader **0.20.1** kullanılır.

| # | Grup (fabric.mod.json) | Java | Fabric Loader (min) | Fabric API (derleme) | Loom eklentisi |
|---|---|---|---|---|---|
| 1 | `>=1.21 <=1.21.1` | 21 | 0.15.11 | 0.116.19+1.21.1 | `fabric-loom-remap` |
| 2 | `>=1.21.2 <=1.21.3` | 21 | 0.16.8 | 0.114.1+1.21.3 | `fabric-loom-remap` |
| 3+4 | `>=1.21.4 <=1.21.5` (birleşti) | 21 | 0.16.9 | 0.119.4+1.21.4 | `fabric-loom-remap` |
| 5 | `>=1.21.6 <=1.21.8` | 21 | 0.16.13 | 0.128.2+1.21.6 | `fabric-loom-remap` |
| 6 | `>=1.21.9 <=1.21.10` | 21 | 0.17.0 | 0.134.1+1.21.9 | `fabric-loom-remap` |
| 7 | `1.21.11` | 21 | 0.17.3 | 0.141.7+1.21.11 | `fabric-loom-remap` |
| 8 | `~26.1` (26.1–26.1.2) | **25** | 0.18.4 | 0.155.4+26.1.2 | `fabric-loom` (remapsız) |
| 9 | `~26.2` ← **v0.1** | 25 | 0.18.4 | 0.161.1+26.2 | `fabric-loom` |
| 10 | `~26.3` | 25 | 0.19.3 | 0.169.0+26.3 | `fabric-loom` |
| 11 | `~26.4` | 25 | 0.20.0 | 0.169.3+26.4 | `fabric-loom` |

Notlar:
- 3 ve 4 (1.21.4–1.21.5) v0.2'de denendi ve **tek jar** yapıldı (10 jar); ayrıntı §7 adım 10.
- 1.21.x arasında protokol değişse de mod yalnızca istemci tarafında çizim yaptığı için bu gruplama sorun çıkarmaz.
- Oyuncunun mods klasöründe **Fabric API** de bulunmalı (bağımlılık).

### 2.2 Gruplar arasındaki önemli farklar

**HUD'a çizim kaydı**
- 1–2 (1.21–1.21.3): `HudRenderCallback(GuiGraphics, DeltaTracker)` — ama her şeyden SONRA çalışır (nişangâhın
  ve efekt simgelerinin üstüne). Bu yüzden v0.2'de küçük bir mixin kullanılır (`fabric/mixin/GuiMixin`, yalnızca bu jar'larda).
- 3–4 (1.21.4–1.21.5): `HudLayerRegistrationCallback` (katmanlı; eski callback "deprecated").
- 5–7 (1.21.6–1.21.11): `HudElementRegistry` + `HudElement.render(...)`. Fabric'in eski katman API'si kaldırıldı.
- 8–10 (26.1–26.3): `HudElement.extractRenderState(GuiGraphicsExtractor, DeltaTracker)`.
  `GuiGraphics` sınıfının adı `GuiGraphicsExtractor` oldu ve `HudRenderCallback` tamamen kaldırıldı.
- 11 (26.4): `extractRenderState(GuiGraphicsExtractor)` ve ayrı bir `update(DeltaTracker)`.
  Ekran (Screen) metotlarına artık mouseX/mouseY/delta parametresi gelmiyor.

**Çizim (GuiGraphics)**
- 1.21.2: doku çizimleri ilk argüman olarak `RenderType` fonksiyonu alır.
- 1.21.6: GUI "render state" yeniden yazımı. `pose()` artık `Matrix3x2fStack` (2B) döndürür,
  önceden `PoseStack` dönüyordu. Ölçekleme ve öteleme kodu bu yüzden ikiye ayrılır.
  `drawString` artık değer döndürmüyor.
- 1.21.9: çerçeve çizimi yeniden adlandırıldı (Yarn adıyla `drawBorder` → `drawStrokedRectangle`).
- 1.21.11: `GuiGraphics` kurucusu ve dokulu çizimlerin parametreleri değişti (`GpuSampler`).
- 26.2: deneysel Vulkan arka ucu geldi; doğrudan OpenGL çağrısı **yasak** (zaten kullanmayacağız).
  GUI/HUD yöntemlerinin bir kısmı ayrı `Gui`/`Hud` sınıflarına taşındı (ör. `Minecraft.getInstance().gui.setScreen()`).

**Tuş girişi**
- 1.21–1.21.8: `KeyMapping(ad, tuş, "kategori metni")`; ekranlarda `keyPressed(int,int,int)` ve `mouseClicked(double,double,int)`.
- 1.21.9+: `KeyMapping.Category` nesnesi var. Ekran olayları `KeyEvent`, `MouseButtonEvent` ve `CharacterEvent` kayıtlarıyla gelir.
- 26.1+: Fabric'teki `KeyBindingHelper` sınıfının adı `KeyMappingHelper` oldu (`fabric-key-mapping-api-v1`).
- 26.3+: GLFW yerine SDL kullanılıyor; tuş kodlarının bir kısmı değişti. Kodda sabit GLFW numarası **kullanılmaz**, yalnızca `InputConstants` kullanılır.

**Eşleme (obfuscation)**
- 1.21–1.21.11: oyun karartılmış (obfuscated). Loom çalışma zamanında intermediary adları kullanır.
  Biz **Mojang resmi eşlemelerini** (`officialMojangMappings`) kullanırız, böylece kaynak kodda her sürümde aynı adlar görünür.
- 26.1+: Mojang karartmayı kaldırdı. Intermediary ve Yarn bitti; remapsız Loom (`net.fabricmc.fabric-loom`) kullanılıyor.
  Mojang adları burada doğrudan çalışma zamanı adları.
- Ad farkı: 1.21.11'den itibaren Mojang adlarında `ResourceLocation` → `Identifier` oldu. Stonecutter dize değiştirmesiyle çözülür.
- 1.21.x için derlenmiş bir jar 26.x'te **çalışmaz**; her grup ayrı derlenir.

### 2.3 Araçlar ve sürümleri

| Araç | Sürüm | Not |
|---|---|---|
| JDK (Gradle'ı çalıştıran) | **Temurin 25** | Loom 1.19 ve Stonecutter 0.10 Java 25 istiyor. Sistemdeki Java 17 yetmez. |
| JDK 21 | v0.2'de, 1.21.x için | Gradle toolchain (foojay) `~/.gradle/jdks` içine kendisi indirir, yönetici izni gerekmez. |
| Gradle (wrapper) | 9.9.x | Stonecutter en az 9.7, Loom 1.19 en az 9.8 istiyor. |
| Fabric Loom | 1.19.7 (sabit) | SNAPSHOT değil, tekrar üretilebilirlik için sabit sürüm. |
| Stonecutter | 0.10.1 | + `dev.kikugie.loom-back-compat` 0.4.3 (remaplı/remapsız Loom'u sürüme göre seçer). |
| Fabric Loader | 0.20.1 | geliştirmede. |
| Derleme betiği | Kotlin DSL (`*.gradle.kts`) | Resmi Stonecutter Fabric şablonu temel alınır. |

### 2.4 Disk ve indirme tahmini

| Kalem | İndirme | Disk |
|---|---|---|
| Temurin JDK 25 (macOS arm64) | 137 MB | ~0.3 GB |
| Gradle 9.9 dağıtımı + eklentiler (Loom, Stonecutter, Kotlin) | ~0.4 GB | ~0.6 GB |
| MC 26.2: istemci+sunucu jar, kütüphaneler | ~0.2 GB | ~0.2 GB |
| MC 26.2 sesleri ve dokuları (assets, yalnızca runClient için) | ~0.48 GB | ~0.48 GB |
| Loom önbelleği (birleştirilmiş jar, kaynak kod çözümü) | — | ~0.5 GB |
| **v0.1 toplam** | **~1.2 GB** | **~2–2.5 GB** |
| v0.2 ek: JDK 21 + 10 sürüm daha (assets ortak saklanır, toplamı ~1.26 GB) | ~+3 GB | ~+4–6 GB |
| **v0.2 toplam** | **~4–4.5 GB** | **~6–9 GB** |

Jar ve JDK boyutları ölçüldü; Loom önbelleği tahmini. Diskte 519 GB boş yer var, sorun yok.

---

## 3. Java kurulumu (yönetici şifresi gerekmez, sudo yok)

Temurin 25, kullanıcı klasörüne (`~/Library/Java/JavaVirtualMachines`) kurulur. Komutları Terminal'de sen çalıştıracaksın:

```sh
mkdir -p ~/Library/Java/JavaVirtualMachines && cd ~/Library/Java/JavaVirtualMachines
curl -L -o temurin25.tar.gz "https://api.adoptium.net/v3/binary/version/jdk-25.0.5.1%2B2/mac/aarch64/jdk/hotspot/normal/eclipse"
shasum -a 256 temurin25.tar.gz
# beklenen: 248353ea41be39d5d2c1c67c7ce0ae4d1668966aacd0c5308464bc1be42f677b
tar -xzf temurin25.tar.gz && rm temurin25.tar.gz
~/Library/Java/JavaVirtualMachines/jdk-25.0.5.1+2/Contents/Home/bin/java -version
```

- Sistemdeki Java 17'ye dokunulmaz, varsayılan `java` değişmez.
- `build.sh` ve `test.sh` Java 25'i kendileri bulur: önce `/usr/libexec/java_home -v 25`, bulamazsa yukarıdaki klasör.
- JDK 21 (v0.2) için ayrıca bir şey yapman gerekmez; Gradle `~/.gradle/jdks` içine kendisi indirir.

---

## 4. Proje yapısı

```
EkrandaEnvanter/
├─ PLAN.md  CLAUDE.md  README.md  LICENSE (MIT)  .gitignore
├─ build.sh                 # jar üretir → dist/
├─ test.sh                  # denetimler + birim testleri (+ isteğe bağlı geliştirme istemcisi)
├─ settings.gradle.kts      # Stonecutter düğüm listesi
├─ stonecutter.gradle.kts   # aktif sürüm + sürümler arası dize değişimleri
├─ build.gradle.kts         # tüm düğümler için ortak derleme mantığı
├─ gradle.properties
├─ stonecutter.properties.toml  # TÜM düğümlerin sürüm özellikleri tek dosyada (MC aralığı, Fabric API, …)
├─ versions/<mc>-fabric/    # Stonecutter'ın düğüm başına derleme klasörü (git'e girmez)
└─ src/
   ├─ main/java/com/ikikodstudio/ekrandaenvanter/
   │  ├─ EkrandaEnvanter.java   # MOD_ID ve ortak sabitler
   │  ├─ core/      # Minecraft'tan BAĞIMSIZ saf mantık: yerleşim/çapa, eşik, süre biçimi, ayar modeli
   │  ├─ config/    # JSON ayar dosyası okuma/yazma (Gson)
   │  ├─ hud/       # paneller: Inventory, Durability, Effects, Arrows (+ ortak HudPanel arayüzü)
   │  ├─ input/     # tuşların ne yaptığı (kayıt fabric/ içinde, KeyMapping oluşturma compat/ içinde)
   │  ├─ screen/    # ayar ekranı + yerleşim düzenleyici (sürükle-bırak)
   │  ├─ compat/    # SÜRÜM FARKLARININ TEK YERİ (çizim, HUD kaydı, tuşlar, efekt ikonu, ekran olayları)
   │  └─ fabric/    # yükleyiciye özel giriş noktası (ClientModInitializer) ve Fabric API çağrıları
   ├─ main/resources/
   │  ├─ fabric.mod.json
   │  └─ assets/ekrandaenvanter/{lang/tr_tr.json, lang/en_us.json, icon.png}
   └─ test/java/...         # core/ için JUnit testleri
```

**Çoklu sürüm ilkeleri**
- Ortak kod tek kaynak ağacında durur. Stonecutter koşulları (`//? if >=1.21.6 {`) **yalnızca `compat/` ve `fabric/`**
  içinde kullanılır; `core/`, `hud/` ve `screen/` koşulsuz kalır.
- `compat/` paneller için ince bir çizim arayüzü sunar (`fill`, `text`, `item`, `pushScale/pop`).
  Panel kodu `GuiGraphics` sürüm farklarını hiç görmez.
- Düğümler `<mc>-fabric` diye adlandırılır (`26.2-fabric`). NeoForge eklenirse `<mc>-neoforge` düğümleri ve
  `neoforge/` paketi eklenir; yükleyiciden bağımsız kod olduğu gibi kalır.
- v0.1'de `settings.gradle.kts` içinde **yalnızca `26.2-fabric`** düğümü bulunur, böylece gereksiz indirme yapılmaz.
  v0.2'de diğer düğümler tek tek eklenir.

---

## 5. v0.1 özellikleri ve tasarım

Her panel açılıp kapatılabilir ve sürükle-bırakla taşınabilir (7. adım).
Konumlar 3×3 ızgaradaki en yakın çapa noktasına (köşeler, kenar ortaları, merkez) göre uzaklık olarak saklanır.
Böylece pencere boyutu ve GUI ölçeği değişince paneller ekran dışına kaymaz.

**Görünüm:** Paneller varsayılan olarak **arka plansız** ve yuva kutusuz çizilir; yalnızca ikonlar, sayılar ve yazılar görünür.
Boş yuvalar çizilmez. Arka plan koyuluğu ayardan açılabilir (7. adım, varsayılan 0).

**Varsayılan yerleşim** (kullanıcının oyunda kullandığı bir HUD modunun *yerleşim fikri* örnek alındı;
kod ya da görsel kopyalanmadı):

| Panel | Varsayılan konum | İçerik |
|---|---|---|
| **Envanter** | Ekranın tam ortası, nişangâhın etrafında | Ana envanterin 27 yuvası (9×3, kısayol çubuğu hariç): eşya ikonu, adet, oyunun kendi dayanıklılık çubuğu. Yuva aralığı 18 px, panel 160×52 (kısayol çubuğu 182 px). Nişangâh her zaman en üstte çizilir (bkz. not). Tuşla aç/kapat. |
| **Zırh ve eldeki eşyalar** (4. adım) | Kısayol çubuğunun iki yanı: solda ana el + miğfer + göğüslük, sağda yan el + pantolon + bot | Her parça için ikon + yüzde. Renk yüksekte yeşil, ortada sarı, düşükte kırmızı. Eşiğin (varsayılan **%10**) altında yanıp söner. Ana el ve yan el de bu sütunlarda; ayrıntı §5.1. |
| **İksir etkileri** (5. adım) | Sol üst köşe (envanter ortada, zırh altta, oyunun kendi simgeleri sağ üstte; hiçbiriyle çakışmaz) | Oyunun efekt simgesi (18 px), ad + seviye (oyunun kendi çevirisiyle, ör. "Hız II"), alt satırda kalan süre `dd:ss` (son 10 sn kırmızı); sonsuz etkide `∞`. Efekt yoksa panel çizilmez. |
| **Ok sayacı** (6. adım) | Kısayol çubuğunun sol altı | Silahın sıradaki mermisinin ikonu + sayı (hiç yoksa kırmızı 0). Yalnızca elde yay/arbalet varken görünür. Silahın kullanabildiği tüm mermiler sayılır (envanter + yan el; renkli/spektral oklar, arbalette havai fişek). Yaratıcı modda `∞`. |
| **Boş yuva sayacı** (6. adım, **yeni**) | Kısayol çubuğunun sağ altı | Kendi çizdiğimiz küçük yuva ikonu + envanterdeki boş yuva sayısı (ana envanter + kısayol çubuğu, 36 yuva); envanter doluysa kırmızı 0. |

Not (nişangâh): Envanter paneli HUD sırasında nişangâhtan **önce** çizilir. Oyun nişangâhı ters renk karışımıyla
üstüne çizdiği için ortadaki yuvada eşya olsa bile nişangâh görünür kalır ve 9×3 düzen bozulmaz.
Görüntüde yetersiz kalırsa yedek çözüm: ortadaki yuvaya boşluk bırakmak.

### 5.1 Zırh ve eldeki eşyalar (kesin, kullanıcı kararı)
- Kısayol çubuğunun iki yanında iki sütun. **Sol** (yukarıdan aşağı): ana el, miğfer, göğüslük.
  **Sağ**: yan el, pantolon, bot. Sütunlar çubuğun kenarından 32 px uzakta (solda oyunun yan el yuvası,
  sağda saldırı göstergesi için yer); en alt sıra ok sayacı / boş yuva sayacına ayrılmıştır.
- Hepsi **her zaman** görünür. Dayanıklılığı olan eşya: ikon + yüzde (Türkçede `%85`).
  Olmayan eşya (blok, yemek…): ikon + adet.
- Renk: %50 üstü yeşil, %26–50 sarı, %25 ve altı kırmızı. Uyarı eşiğinde/altında ikonun arkası kırmızı
  yanıp söner (250 ms yanık / 250 ms sönük).
- Boş yuva: oyunun kendi `container/slot/*` siluetleri (ana el kılıç, yan el kalkan, zırh yuvaları),
  1 px gölgeyle; yazı yok. Başka modun görseli kullanılmaz.
- Sol sütunda değer ikonun solunda (ikon çubuğa bakar), sağ sütunda ikonun sağında.

**Tuşlar** (vanilya "Kontroller" menüsünde, "Ekranda Envanter" kategorisinde, değiştirilebilir):
- Envanter panelini aç/kapat: varsayılan **J**
- Ayar ekranını aç: varsayılan **K**
  (İlk öneri I/O idi. 26.2'de O = Arkadaşlar, I = F3+I hata ayıklama kısayolu olduğu için
  ikisi de boş olan J/K seçildi. Kontrol, geliştirme istemcisinin `options.txt` dosyasıyla yapıldı.)

**Ayar ekranı** (K tuşu; Mod Menu gerekmez). Ayarlar az ve varsayılanları iyi. Değişiklik hemen uygulanır
(arkadaki HUD soluk görünür), ekran kapanınca `config/ekrandaenvanter.json` dosyasına yazılır:
1. Envanter paneli: açık/kapalı (varsayılan açık; J tuşu da bunu değiştirir ve durum kaydedilir)
2. Zırh ve eldekiler: açık/kapalı (açık). Sol ve sağ sütun tek düğmeyle birlikte açılıp kapanır.
3. İksir etkileri: açık/kapalı (açık)
4. Ok sayacı: açık/kapalı (açık)
5. Boş yuva sayacı: açık/kapalı (açık)
6. Uyarı eşiği (dayanıklılık): %1–%50 (10)
7. HUD ölçeği: %50–%200, 5'er adım (%100)
8. Arka plan koyuluğu: %0–%100, 5'er adım (varsayılan **0** = arka plan yok). Siyah, panelin 2 px dışına taşar.
9. Oyunun efekt simgelerini gizle (sağ üstteki vanilya göstergesi): açık/kapalı (varsayılan **kapalı**)
10. Düğmeler: "Panelleri taşı…" (yerleşim düzenleyici), "Varsayılana dön" (tüm ayarlar + konumlar), "Bitti"

**Yerleşim düzenleyici:** paneller arkadaki HUD'da gerçek yerlerinde ve gerçek içerikleriyle çizilir (önizleme kipi),
düzenleyici üstlerine çerçeve çizer. Altı parça ayrı ayrı sürüklenir: envanter, sol sütun, sağ sütun, efektler,
ok sayacı, boş yuva sayacı. O an içeriği olmayan paneller (ör. efekt yok, elde yay yok) yarı saydam yer tutucu kutu,
kapalı paneller gri çerçeveyle görünür. Fare üstündeki panelin adı gösterilir. Paneller ekran dışına çıkamaz
(bırakılan konum ekran içine sıkıştırılır ve en yakın 3×3 çapaya göre saklanır). "Varsayılana dön" yalnızca konumları
sıfırlar (açık/kapalı durumu korunur). Esc ya da "Bitti" ile kaydedilip ayar ekranına dönülür.

**İleride belki (v0.1 kapsamı dışında, kullanıcı kararı 2026-12-10):** birinci şahısta oyuncunun kendi efekt
parçacıklarını gizleme. Bu vanilya davranışıdır (bkz. §6 `TestEffects` notu), modun işi sayılmadı; ayar eklenmedi.

**Diğer davranışlar**
- F1 (arayüz gizli) açıkken paneller çizilmez.
- Ayarlar yalnızca o Minecraft örneğinin `config/ekrandaenvanter.json` dosyasına yazılır.
- Mod yalnızca istemcide çalışır (`"environment": "client"`); sunucuya bir şey göndermez.

**Dil:** oyuncunun gördüğü her yazı (tuş adları, ayar etiketleri, ipuçları, `∞` dahil biçimler)
`tr_tr.json` dosyasından gelir; yedek dil `en_us.json`. Kodda oyuncuya görünen sabit metin bulunmaz.
`test.sh` iki dil dosyasının anahtarlarının birebir aynı olduğunu ve kodda sabit `Component.literal("…")` metni olmadığını denetler.

---

## 6. Test ve derleme

**Gerçek Minecraft klasörüne (`~/Library/Application Support/minecraft`) asla dokunulmaz.**
Testler yalnızca projenin geliştirme istemcisinde yapılır. Bu istemcinin çalışma klasörü projenin içindeki `run/`
dizinidir (git'e girmez). Oyun dosyaları Gradle önbelleğine (`~/.gradle`) iner.

- `./build.sh`: Java 25'i bulur, `26.2-fabric` jar'ını derler ve `dist/ekrandaenvanter-<sürüm>+mc26.2.jar` olarak kopyalar.
  v0.2'de `./build.sh all` tüm grupları derler. Jar'ı mods klasörüne **sen** koyarsın.
- `./test.sh`: dil anahtarı ve sabit metin denetimleri, `core/` JUnit testleri, derleme.
- `./test.sh client`: geliştirme istemcisini açar (`gradlew runClient`). İlk açılışta `run/options.txt` içine `lang:tr_tr` yazılır.
  Dünya `run/saves/` altında, oyuncu adı geliştirme varsayılanıdır (çevrimdışı).
- `./test.sh gametest`: Fabric istemci oyun testi (`src/gametest/`). Geçici bir test dünyası kurar
  (`versions/<düğüm>/build/run/clientGameTest`, her çalıştırmada silinip yeniden kurulur), envantere örnek eşyalar koyar,
  J tuşunu gerçekten basarak dener ve ekran görüntülerini `build/ekran-goruntuleri/` altına koyar.
  - Görüntüleri oyun kendi çizim belleğinden yazar. macOS Ekran Kaydı/Erişilebilirlik izni **gerekmez**;
    oyun penceresi birkaç saniye görünür.
  - Test penceresi 854×480 boyutunda (otomatik GUI ölçeği 2, arayüz alanı 427×240 ≈ 1920×1080 + ölçek 4).
    `TestScreenshotOptions.withSize()` kullanılmaz: dünyayı büyütür ama arayüzü yeniden yerleştirmez.
  - EULA kullanıcı adına kabul edilmez (`eula = false`); tek oyunculu testte gerekmez.
  - Testlerde efektler **parçacıksız** verilir (`TestEffects`). Vanilyada oyuncunun kendi efekt parçacıkları birinci
    şahısta kameranın önünden geçer ve ekranda dev, tek renkli halkalar olarak görünür (ör. Güç = altın sarısı).
    `/effect give … true` simgeyi de gizlediği için efekt kodla verilir.
  - `HudLeakTest`: paneller açık ve kapalı iki görüntü (her yapılandırmada 30 kare) karşılaştırılır;
    panel alanı dışındaki her fark testi düşürür.
  - `SettingsScreenTest`: K tuşu, düğmeler ve gerçek fare sürüklemesiyle ayar ekranı ve yerleşim düzenleyici;
    ekran dışına sürüklenen panelin köşeye sıkıştığı, "Varsayılana dön", kaydırıcı ve ayarların dosyaya yazıldığı
    (dosya diskten yeniden okunarak) denetlenir. Görüntüler 12–15.

**v0.1 elle kontrol listesi:** paneller doğru çiziliyor; tuşlar çalışıyor; sürükle-bırak ve kayıt çalışıyor;
eşik altında yanıp sönüyor; yay/arbalet ok sayısı doğru; etki süreleri geri sayıyor; Türkçe ve İngilizce metinler tam;
pencere boyutu ve GUI ölçeği değişince paneller ekranda kalıyor.

---

## 7. İş adımları

**Hazırlık (onaydan sonra)**
0. ✅ JDK 25 kuruldu; git + gizli GitHub deposu açıldı.

Her adım `./test.sh` geçince commit + push edilir (onay gerekmez). Release ve jar paylaşımı onayla yapılır.

**v0.1 (26.2)**
1. ✅ İskelet: Stonecutter + Loom + `26.2-fabric`. Boş mod derlenir, geliştirme istemcisi açılır, mod yüklenir.
2. ✅ Ayar modeli + JSON, tuşlar, dil dosyaları, `compat/` çizim arayüzü.
3. ✅ Envanter paneli (+ istemci oyun testi ve ekran görüntüleri). Yeni yerleşim: ekran ortası, arka plansız.
4. ✅ Zırh dayanıklılığı (hotbar'ın iki yanı) + eldeki eşya + yanıp sönme.
5. ✅ İksir etkileri paneli (sol üst) + oyunun kendi efekt simgelerini gizleme ayarı.
6. ✅ Ok sayacı (sol alt) + boş yuva sayacı (sağ alt).
7. ✅ Ayar ekranı (K; arka plan koyuluğu dahil) + yerleşim düzenleyici (sürükle-bırak, varsayılana dön).
8. ✅ README (TR + EN, `docs/ekran-goruntuleri/`), `CHANGELOG.md`, elle kontrol listesi `KONTROL.md`, jar `dist/` klasöründe.
   Simge: 3 seçenek `docs/simge-secenekleri/` (üretici: `scripts/simge-ciz.py`, özgün piksel çizim).
   Simge: kullanıcı **2. seçeneği** seçti (manzara üstünde 9×3 envanter + nişangâh) → `assets/ekrandaenvanter/icon.png`.
   Kaynak kodu / ana sayfa bağlantıları 9. adımda (Modrinth) kararlaştırılacak; şimdilik `fabric.mod.json`'da yok.
   Kullanıcı gerçek oyunda `KONTROL.md`'ye göre denedi ve onay verdi → `v0.1.0` etiketi + GitHub release yapıldı
   (2026-12-10, depo gizli; release'teki jar'ın SHA-256'sı `dist/` ile aynı).
9. ✅ **Modrinth hazırlığı** (2026-12-10): `modrinth/` (aciklama.md, ozet.txt, degisiklik-notu-0.1.0.md, galeri/, FORM.md,
   KURALLAR.md, KAYNAK-KODU.md). **Önemli:** Modrinth'in yapay zekâ kuralı (§6) nedeniyle simge sayfada kullanılamaz ve
   herkese açık yayın büyük olasılıkla kabul edilmez; seçenekler KURALLAR.md'de.
   **Karar (2026-12-10):** Modrinth'e şimdilik yüklenmiyor (`modrinth/DURUM.md`). Depo GitHub'da herkese açık yapıldı;
   dağıtım GitHub Releases'ten. Açmadan önce bütün geçmiş kişisel/gizli bilgi için tarandı; bulunan tek kullanıcı
   klasörü yolu (9. adım commit'i) kullanıcı onayıyla o tek commit yeniden yazılarak temizlendi. `./test.sh` artık
   depo dosyalarında kişisel yol denetimi yapıyor.
   **v0.2'ye not:** `fabric.mod.json`'a `"contact": {"sources": "https://github.com/ikikodstudio/EkrandaEnvanter",
   "issues": "https://github.com/ikikodstudio/EkrandaEnvanter/issues"}` eklenecek. v0.1.0 jar'ı değiştirilmez.
   Özgün plan:
   - `modrinth/` klasörüne:
     - Açıklama, Türkçe + İngilizce. Inventory HUD+ adı ve yazıları kullanılmaz.
     - Kısa özet.
     - v0.1.0 değişiklik notu.
     - 512×512 simge.
     - Panelleri gösteren 3–4 ekran görüntüsü. Geliştirme istemcisinden alınır; kişisel bilgi
       (gerçek kullanıcı adı, sunucu, dosya yolu, bildirim) görünmez.
   - Formda girilecek bilgilerin listesi (`modrinth/FORM.md`):
     - Proje adı ve önerilen kısa ad (slug).
     - Kategoriler.
     - Ortam: istemci gerekli, sunucu gerekmez.
     - Lisans: MIT.
     - Oyun sürümü: 26.2.
     - Yükleyici: Fabric.
     - Bağımlılık: Fabric API (zorunlu).
     - Kaynak kodu bağlantısı. Deponun açık mı gizli mi olacağına kullanıcı yükleme sırasında karar verir.
   - Modrinth'in güncel içerik kuralları kontrol edilir ve modun bunlara uyduğu `modrinth/KURALLAR.md` içinde maddeler halinde yazılır.
   - Yüklemeyi kullanıcı elle yapar. Modrinth hesabına, şifresine ya da API anahtarına erişilmez.

**v0.2 (1.21 → en yeni)**
10. En yeni sürümden geriye doğru düğüm ekle: 26.4 → 26.3 → 26.1 → 1.21.11 → … → 1.21.
    Her grupta: derle, eksik `compat/` dallarını yaz, grubun en düşük ve en yüksek sürümünde oyun testi
    (sızıntı testi + ekran görüntüleri), ardından 26.2 testleri yeniden.
    - En yüksek sürüm testi: `./test.sh gametest-max <düğüm>` geçici bir `<düğüm>-max` düğümü ekler; bu düğüm kendi
      kodunu derlemez, grubun **dağıtılacak jar'ını** (en düşük sürüme karşı derlenmiş) en yüksek sürümde yükler.
    - Jar adı sürüm aralığını taşır (`mod.mc_title`, ör. `ekrandaenvanter-0.2.0+mc1.21-1.21.1.jar`).
    - 26.4.1 bugün (2026-12-11) yalnızca RC; 26.4, 26.3, 26.2 gruplarının tek kararlı sürümü var.
    - **1.21–1.21.3 için Fabric'te istemci oyun testi API'si yok** (`fabric-client-gametest-api-v1` ilk kez 1.21.4'te).
    - ✅ 26.4: `HudElement.extractRenderState(g)` + ayrı `update(DeltaTracker)`, `GuiPipeline.TEXTURED`,
      `InputConstants.Type.KEYBOARD`, ekran yöntemlerinde fare/delta yok (`graphics.mouseX()`).
      Bulunan hata: yerleşim düzenleyici sol tuşu sabit `0` ile denetliyordu; SDL'de sol tuş `1` →
      `InputConstants.MOUSE_BUTTON_LEFT`.
    - ✅ 26.3: tek fark `InputConstants.Type.KEYSYM → KEYBOARD` (SDL'e geçiş 26.3'te).
    - ✅ 26.1 (26.1–26.1.2): `Gui`/`Hud` ayrımı yok → `Gui.getMobEffectSprite`, `options.hideGui`,
      `Minecraft.setScreen`/`screen`. Oyun testindeki sürüm farkları `gametest/compat/TestCompat` içinde
      (bildirim/sohbet temizleme, parça bekleme: 26.1'de `getClientLevel()`, 1.21.x'te `getClientWorld()`).
      26.1 jar'ı 26.1.2'de denendi (`gametest-max`).
    - ✅ 1.21.11: ilk karartılmış sürüm (Mojang eşlemesi, Java 21). Sınıf adı `GuiGraphics` ↔ `GuiGraphicsExtractor`
      Stonecutter dize değişimiyle; yöntem adları (`drawString`, `renderItem`, `renderOutline`), ekranlarda
      `render`/`renderBackground`, `HudElement.render`, `VanillaHudElements.STATUS_EFFECTS`, `KeyBindingHelper`
      koşullu dallarda. Oyun testi: `withTickDelta` (26.1'de `withDeltaTicks`). Dağıtılacak ara adlı (intermediary)
      jar da `gametest-max` ile aynı sürümde denendi.
    - ✅ 1.21.9 (1.21.9–1.21.10): çerçeve `submitOutline` (yalnızca bu iki sürümde; 1.21.11'de yine `renderOutline`),
      `Util` `net.minecraft` paketinde (1.21.11'de `net.minecraft.util`). 1.21.9 jar'ı 1.21.10'da denendi.
    - ✅ 1.21.6 (1.21.6–1.21.8): tuş kategorisi düz dil anahtarı (`KeyMapping.Category` 1.21.9'da geldi), ekran fare
      olayları `(x, y, button)`. 1.21.6 jar'ı 1.21.8'de denendi.
    - ✅ 1.21.4–1.21.5 **tek jar** (10 jar oldu): HUD `HudLayerRegistrationCallback` + `IdentifiedLayer`, çizim yığını
      3B `PoseStack`, dokular `RenderType::guiTextured`, efekt simgeleri ayrı atlasta (`getMobEffectTextures()`;
      bunun için `Canvas.effectIcon` eklendi). İki sürüme karşı derlenen 37 sınıf bayt bayt aynı çıktı; 1.21.4 jar'ı
      (`>=1.21.4 <=1.21.5`) 1.21.5'te oyun testinden geçti. Testte 1.21.5 öncesi efekt adları
      `MOVEMENT_SPEED`/`DAMAGE_BOOST`, `getGuiScale()` double.
    - Test iyileştirmeleri: yanıp sönme kareleri artık evrenin başında çekiliyor (önceden 5 tik arayla çekilen iki kare
      de sönük çıkabiliyordu); oyun testinde `-Dfabric.noGui=true` (mod yüklenemezse hata penceresinde beklemesin).
    - ✅ 1.21.2 (1.21.2–1.21.3) ve 1.21 (1.21–1.21.1): HUD için iki enjeksiyonlu mixin (`GuiMixin`): paneller
      `renderCameraOverlays` dönüşünde (nişangâhtan hemen önce), vanilya efekt simgeleri ayara göre `renderEffects`
      başında iptal. Mixin yalnızca 1.21.4 öncesi jar'larda listelenir (`ekrandaenvanter.mixins.json` şablon);
      dağıtılan jar'da hedefler ara adlara çevrilmiş (`method_…`), refmap gerekmez. Boş yuva siluetleri 1.21.4 öncesi
      blok atlasında (`item/empty_armor_slot_*`, `item/empty_slot_sword`) → `Canvas.slotSilhouette`. 1.21–1.21.1:
      renk parametreli `blitSprite` yok (`setColor`), `Inventory.SELECTION_SIZE` özel.
      **Test düzeneği** (`gametest/legacy/`, yalnızca 1.21.4 öncesi derlenir): oyunun kendi yolundan düz dünya kurar,
      eşyaları komutla verir, J/K'yi klavye işleyicisine basar, görüntüyü oyunun çizim belleğinden alır,
      sızıntı testini (`/tick freeze` ile durağan sahne) ve ayar ekranını ekran fare yöntemleriyle dener; aynı görüntü
      adları, aynı `[sızıntı]` satırları. Ortak parçalar `gametest/TestItems` ve `gametest/LeakDiff`.
      İki grubun jar'ı 1.21.3 ve 1.21.1'de de geçti (`gametest-max`).
11. 1.21.4/1.21.5 birleştirme denemesi; `./build.sh all`; `v0.2.0`.
    - ✅ Birleştirme yapıldı (10 jar). `fabric.mod.json`'a ana sayfa/kaynak/hata bağlantıları, `mod.version` 0.2.0,
      `./build.sh all` 10 jar'ı `dist/` içine üretiyor, README (TR+EN) "hangi sürüme hangi dosya" tablosu, CHANGELOG 0.2.0.
      Release kullanıcı jar'ları (26.2 + bir 1.21 grubu) denedikten sonra; bütün jar'lar tek v0.2.0 release'inde.

---

## 8. Varsayımlar (itiraz edersen değiştiririm)

- Java paket adı: `com.ikikodstudio.ekrandaenvanter`.
- Varsayılan tuşlar J ve K (I/O 26.2'de dolu, bkz. §5).
- Kod tanımlayıcıları İngilizce, yorumlar ve commit mesajları Türkçe.
- Fabric API zorunlu bağımlılık (Fabric modlarında yaygın; mods klasöründe bulunmalı).
- Vanilya efekt göstergesi (sağ üst) varsayılan olarak görünür; ayarlardan gizlenebilir (§5, ayar 9).

---

## Kaynaklar

- Mojang sürüm listesi ve her sürümün `javaVersion` alanı: https://piston-meta.mojang.com/mc/game/version_manifest_v2.json
- Yeni sürüm numaralandırması: https://www.minecraft.net/en-us/article/minecraft-new-version-numbering-system
- Karartmanın kaldırılması: https://www.minecraft.net/en-us/article/removing-obfuscation-in-java-edition
- Fabric: https://fabricmc.net/develop/ , https://meta.fabricmc.net/v2/versions/loader ,
  https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml
- Fabric blog (sürüm notları): https://fabricmc.net/2025/10/31/obfuscation.html , https://fabricmc.net/2025/12/05/12111.html ,
  https://fabricmc.net/2026/03/14/261.html , https://fabricmc.net/2026/06/15/262.html , https://fabricmc.net/2026/09/15/263.html ,
  https://fabricmc.net/2026/12/08/264.html (ve 1.21 / 1.21.2 / 1.21.4 / 1.21.5 / 1.21.6 / 1.21.9 yazıları)
- Stonecutter: https://stonecutter.kikugie.dev/ , https://stonecutter.kikugie.dev/wiki/v2/guides/tips/loom-back-compat ,
  https://github.com/stonecutter-versioning/stonecutter-template-fabric
- Temurin: https://api.adoptium.net/
