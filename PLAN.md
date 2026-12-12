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
| **v0.3** | Aynı 10 jar. Fabric `ObjectShare` ile çizilen alanların başka modlara bildirilmesi (§9). Görünüş değişmez. |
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
      ✅ v0.2.0 yayımlandı (2026-12-11): 10 jar + `SHA256SUMS.txt` (`./build.sh` üretir) tek release'te.

---

## 8. Varsayımlar (itiraz edersen değiştiririm)

- Java paket adı: `com.ikikodstudio.ekrandaenvanter`.
- Varsayılan tuşlar J ve K (I/O 26.2'de dolu, bkz. §5).
- Kod tanımlayıcıları İngilizce, yorumlar ve commit mesajları Türkçe.
- Fabric API zorunlu bağımlılık (Fabric modlarında yaygın; mods klasöründe bulunmalı).
- Vanilya efekt göstergesi (sağ üst) varsayılan olarak görünür; ayarlardan gizlenebilir (§5, ayar 9).

---

## 9. v0.3.0 planı: ObjectShare ile "çizilen alanlar" (2026-12-12, onaylandı; kararlar §9.8)

**Amaç:** Ekranda Büyüler (EB, `../EkrandaBuyuler`) bugün bu modun panel bilgisini yansıtmayla okuyor
(`EkrandaEnvanter.HUD.lastRects()`, bkz. EB `PLAN.md` §5.2, §11.6 ve `compat/InventoryModPanels`) ve envanter
panelinde dolu yuvaların **dikdörtgen sınırını** kendisi hesaplıyor (`core/InventoryArea`): dağınık envanterde aradaki
boş yerler de dolu sayılıyor, EE'nin yuva düzeni (9×3, 18 px, 160×52) EB'nin içine gömülü. v0.3.0'da EE, o karede
**gerçekten çizdiği** her alanı Fabric Loader'ın `ObjectShare`'ine koyar; EB (kendi v0.3'ünde, sonra) oradan okur.

**Kesin sınırlar:** EE'nin görünüşü ve davranışı hiç değişmez (yeni ayar, yeni tuş, yeni metin yok; dil dosyaları
değişmez). EB'de şimdi hiçbir şey değişmez. İş `v0.3` dalında; `main`'e birleştirme ve release kullanıcı onayıyla.

### 9.1 ObjectShare (Fabric Loader 0.20.1 kaynağından okundu)

- `FabricLoader.getInstance().getObjectShare()`: iş parçacığı güvenli (eşzamanlı) bir `String → Object` tablosu.
  Anahtar kuralı yalnızca `modid:altanahtar` (ilk `:` başta ya da sonda olamaz); `/` serbest.
- `whenAvailable(anahtar, tüketici)` **yalnızca bir kez** tetiklenir (değer sonradan değişse de). Bu yüzden değer her
  karede yeniden konmaz; **bir kez** konan bir `Supplier` her karede yeni anlık görüntüyü döndürür (9.2).
- Hedeflenen en düşük loader (0.15.11) dahil bütün gruplarda var (API 0.12'den beri; 1. aşamada her düğümde derlenerek
  ve oyun testiyle doğrulanır, ayrıca indirme gerekmez).

### 9.2 Anahtar ve değer biçimi (v1)

**Anahtar:** `ekrandaenvanter:drawn/v1`

**Değer:** `java.util.function.Supplier<Map<String, Object>>`. İstemci başlarken (`onInitializeClient`) **bir kez**
konur. `get()` son çizilen karenin **değişmez** anlık görüntüsünü döndürür (hesaplama yok, yalnızca `volatile`
okuma). Görüntüdeki her şey JDK türüdür (`Map`, `List`, `String`, `Integer`, `Long`); EB'nin EE sınıflarını görmesi
gerekmez, EE'nin de EB'yi.

```
{
  "version": 1,               // Integer; anahtardaki sürümle aynı
  "frame":   1234L,           // Long; EE'nin HUD çizim sayacı, her çizimde +1 (0 = henüz çizilmedi)
  "screenWidth": 427, "screenHeight": 240,   // Integer; koordinatların ait olduğu GUI alanı
  "areas": [                  // List<Map<String,Object>>; o karede gerçekten çizilen alanlar, çizim sırasıyla
    {"panel": "equipment_left", "part": "panel", "x": 48, "y": 170, "width": 42, "height": 50},
    {"panel": "inventory", "part": "slot", "slot": 9,  "x": 133, "y": 94,  "width": 18, "height": 18},
    {"panel": "inventory", "part": "slot", "slot": 22, "x": 205, "y": 112, "width": 18, "height": 18},
    ...
  ]
}
```

Kurallar:
- Koordinatlar **GUI pikseli** (ölçeklenmiş arayüz alanı, sol üst köken), `width`/`height` > 0, ekran içine kırpılır.
- `panel` = `PanelId.key` (`inventory`, `equipment_left`, `equipment_right`, `effects`, `arrows`, `empty_slots`;
  zaten ayar dosyası anahtarı, değişmez).
- `part`:
  - `slot` — yalnızca envanter paneli: **dolu** her yuva için bir kutu; `slot` = envanter yuva numarası (9–35).
    Kutu ölçeksiz 18×18 (16 px simge + sağ alttaki adet yazısı ve gölgesi; dayanıklılık çubuğu ve bekleme
    örtüsü bunun içinde). Ölçekli: `x0 = px + floor(sütun·18·s)`, `x1 = px + ceil((sütun·18+18)·s)` (y aynı).
    Son sütun/satırda kutu panel alanını en çok 2·s px aşar (adet gölgesi gerçekten oraya çizilir).
  - `panel` — envanter dışındaki paneller: panelin `lastRects()`'teki alanının aynısı (ekipman sütunları boş
    yuvada siluet çizdiği için her zaman dolu sayılır; efekt/ok paneli içerik yokken zaten çizilmez).
  - `background` — yalnızca "arka plan koyuluğu" > 0 iken: panelin 2 px taşan arka planı
    (`px + floor(−2·s)` … `px + ceil((w+2)·s)`). Varsayılan 0 olduğu için normalde hiç yoktur (soru 2).
- **Kapalı panel**, içeriği olmayan panel, **boş envanter**: hiçbir öğe yok. Yerleşim düzenleyicinin yer tutucuları
  (`placeholder`) hiçbir zaman bildirilmez. Oyuncu yok / F1 kontrolü (`McCompat.isHudHidden`) → `areas` boş liste.
- **Taşınmış / büyütülmüş panel:** alanlar çizimle aynı hesaptan (`PanelPosition.resolve` + HUD ölçeği) gelir.
- Okuyucu bilinmeyen anahtarları ve bilinmeyen `part` değerlerini **yok saymalıdır** (v1 içinde yalnızca yeni,
  isteğe bağlı anahtar eklenebilir). Uyumsuz değişiklik → yeni anahtar `ekrandaenvanter:drawn/v2`; v1 en az bir
  ara sürüm daha birlikte konur.
- `frame`: EE'nin çizim işlevi o karede hiç çağrılmazsa (ör. vanilya HUD'u bütünüyle atladığında) görüntü bir önceki
  karede kalır; okuyucu bunu `frame`'in değişmemesinden anlayabilir. (EB de aynı HUD geçişinde çizildiği için pratikte
  sorun değil; belgeye yazılır.)

**Okuyucu kuralları** (kullanıcı kararı; `docs/objectshare.md`'de de aynen):
- Sayılar `Number` olarak okunur (`((Number) v).intValue()`); `Integer`/`Long`'a doğrudan dönüştürme yapılmaz.
- `screenWidth`/`screenHeight` o anki GUI boyutuyla uyuşmuyorsa görüntü bayattır (pencere boyutu ya da GUI ölçeği
  değişmiş): okuyucu o kareyi yok sayar ve kendi eski yöntemine düşer.
- Okuyucu aynı HUD geçişinde EE'den önce çiziliyorsa bir kare geriden gelir; bu beklenen davranıştır.
- `Supplier.get()` hiçbir zaman `null` döndürmez ve istisna fırlatmaz (henüz çizilmediyse `frame = 0`, `areas` boş
  liste; JUnit ile denetlenir). Okuyucu yine de çağrıyı `try/catch` içine alır (belgedeki örnekte de böyle).

**Kodun yeri** (CLAUDE.md kurallarına göre):
- `core/DrawnAreas` (saf Java, JUnit): yuva/arka plan kutusu hesabı, ekrana kırpma, anlık görüntüyü değişmez
  `Map`/`List` olarak kurma, `KEY`/`VERSION` sabitleri.
- `hud/HudRenderer`: aynı döngüde, **çizim komutlarına dokunmadan**, çizilen alanları toplar ve son görüntüyü
  `volatile` alanda tutar. `HudPanel`'e varsayılan yöntem (`panel` parçası); `InventoryPanel` dolu yuvaları
  `prepare` içinde bildirir. `lastRects()` ve `Rect` **olduğu gibi kalır** (9.3).
- `fabric/EkrandaEnvanterFabric.onInitializeClient`: `getObjectShare().put(KEY, supplier)` (yükleyiciye özel kod
  yalnızca `fabric/`'te). Sürüm koşulu gerekmez.

### 9.3 Uyumluluk

Eski EB (v0.2.0) yansıtmayla şunları okur; **hiçbiri değişmez** ve oyun testi korur:
- sınıf `com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter`, `public static` alan `HUD`;
- `HUD`'un sınıfında argümansız `public` `lastRects()` → `java.util.List`;
- öğelerde `public` `id()`, `x()`, `y()`, `width()`, `height()` (`int`), `placeholder()` (`boolean`)
  (`HudRenderer.Rect` kaydı, `public`);
- `String.valueOf(id())` envanter için `"INVENTORY"` (`PanelId` sabit adı; `toString` ezilmez);
- anlam: envanter alanı = tam panel (`ceil(160·s)×ceil(52·s)`), yuvalar 9–35 satır satır 9×3, 18 px aralık;
  yer tutucular yalnızca önizlemede ve `placeholder = true`.

| # | Karışım | Ne olur | Nerede denenir |
|---|---|---|---|
| 1 | yeni EE 0.3 + yeni EB (0.3, sonra) | EB `whenAvailable` + her karede `Supplier.get()`; yansıtma kullanılmaz | EE'de: yalnız JDK türleriyle okuyan sahte okuyucu (oyun testi). Gerçeği EB v0.3'te. |
| 2 | yeni EE 0.3 + eski EB 0.2.0 | EB yansıtmayla okur, yeni anahtarı bilmez; bugünkü davranış aynen | EE'de: eski okuyucu sözleşme testi + **gerçek EB 0.2.0 jar'ıyla** birlikte testi (her düğüm) |
| 3 | eski EE 0.2.0 + yeni EB | anahtar yok → EB yansıtmaya düşer | EB v0.3'ün işi (EE'de değişiklik yok) |
| 4 | yalnız EE 0.3 | anahtar konur, kimse okumaz; uyarı/günlük yok, görünüş aynı | EE'nin bütün oyun testleri + v0.2.0 görüntüleriyle piksel karşılaştırması |

### 9.4 Test planı (10 düğümün hepsinde, ayrıca `gametest-max`)

**JUnit (`./test.sh check`):** `DrawnAreasTest` — ölçek 0.5/1/1.5/2'de yuva kutusu (floor/ceil), son sütun taşması,
arka plan kutusu, ekrana kırpma, boş giriş → boş liste, görüntünün değişmezliği (`UnsupportedOperationException`),
anahtar biçimi (`modid:` öneki), sürüm sabiti.

**Oyun testi** — yeni `DrawnShareTest` (1.21.4+) ve eşi `gametest/legacy/LegacyDrawnShareTest` (1.21–1.21.3).
Okuma yalnızca `ObjectShare` + `Map`/`List`/`Integer` ile yapılır (EE sınıfı kullanılmaz; karışım 1'in benzeri).
Beklenen değerler testte bağımsız hesaplanır (panel konumu, ölçek, envanter içeriği), EE'nin koduyla değil.

| Senaryo | Denetim |
|---|---|
| anahtar | istemci açılınca anahtar var, değer `Supplier`, `version` = 1 |
| her kare | 10 kare boyunca `frame` her karede artıyor; eşya verilince **bir sonraki karede** yeni yuva görünüyor, alınınca kayboluyor |
| boş envanter | `inventory` öğesi yok; ekipman sütunları + boş yuva sayacı `panel` olarak var; efekt/ok yok |
| dağınık eşyalar | yuva 9 (sol üst), 22 (orta), 35 (sağ alt, 64 adet), 30: tam olarak 4 `slot`, koordinatlar birebir |
| panel kapalı | J ile envanter kapalı (eşyalar duruyor) → `inventory` öğesi yok; bütün paneller kapalı → `areas` boş |
| taşınmış/büyütülmüş | ayarla köşeye taşınmış + ölçek %150 ve %50; bir kez de yerleşim düzenleyicide **gerçek sürüklemeyle** (1.21.4+ fare, eski düzenekte ekran fare yöntemleri) → yeni yerden doğru kutular |
| efekt / yay | efekt verilince `effects`, elde yay varken `arrows` görünür; kaldırılınca kaybolur |
| arka plan | koyuluk %50 → her panel için `background` (karar soru 2'ye bağlı) |
| düzenleyici açık | yer tutucular ve kapalı paneller bildirilmez |
| **gerçekten çizildi mi** (piksel) | panel açık/kapalı iki görüntü (`LeakDiff`): her farklı piksel bildirilen bir kutunun içinde **ve** her kutuda en az bir farklı piksel var (fazla/eksik bildirim yok); ölçek 1, 1.5, 0.5 |
| **eski okuyucu sözleşmesi** | EB 0.2.0'ın `ForeignPanels` + `InventoryArea` mantığı testte birebir kopya (değiştirilmez yorumuyla); okuma hatasız, `INVENTORY` tam panel; eski kutu yeni `slot` kutularının birleşimini kapsıyor |

**Birlikte (karışım 2):** yeni `./test.sh gametest-birlikte [düğüm]` — o sürümün **EB 0.2.0** jar'ı
`../EkrandaBuyuler/dist/`'ten (göreli varsayılan; `EKRANDA_BUYULER_JAR` / `EKRANDA_BUYULER_DIR` ile değiştirilebilir)
git'e girmeyen `yan-modlar/` klasörüne kopyalanır, yalnızca bu kipte `modLocalRuntime` olarak eklenir. Denetim: EB
yüklendi, günlükte "Panel bilgisi okunamadı" yok, EB'nin `InventoryModPanels` okuyucusu (yansıtmayla, testten)
hatasız ve beklenen kutuyu veriyor; 1 ekran görüntüsü. Eşleme (EE düğümü → EB jar'ı):
1.21 → `mc1.21-1.21.1`; 1.21.2 → `mc1.21.2-1.21.4`; 1.21.4 → `mc1.21.2-1.21.4` (en yüksek 1.21.5'te `mc1.21.5`);
1.21.6, 1.21.9, 1.21.11, 26.1, 26.2, 26.3, 26.4 → aynı adlı grup. `stonecutter.properties.toml`'a `test.eb_title`
(+ gerekirse `test.max_eb_title`).

**Görünüş değişmedi:** `v0.2.0` etiketinden her düğümde bir kez mevcut ekran görüntüleri üretilir
(`build/ekran-goruntuleri-v0.2.0/`, git'e girmez), v0.3 görüntüleriyle piksel piksel karşılaştırılır
(`scripts/` altında küçük betik). Zamana bağlı kareler (parıltı, yanıp sönme, efekt süresi) ayrı listelenir.
Ayrıca mevcut `HudLeakTest`, `PanelScreenshotTest`, `SettingsScreenTest` ve eski eşleri değişmeden geçmeli.

**Test penceresi öne gelmesin** (EB v0.2 çözümü uyarlanır, yalnız gametest kaynak kümesinde):
- 1.21 → 26.2 (GLFW): ön başlatmada `GLFW_COCOA_MENUBAR` kapalı + küçük test mixin'i ile `GLFW_FOCUS_ON_SHOW` kapalı.
- 26.3, 26.4 (SDL): `SDL_HINT_MAC_BACKGROUND_APP = 1`, `SDL_HINT_WINDOW_ACTIVATE_WHEN_SHOWN = 0` ön başlatmada.
- `test.sh` oyun testi sürerken her saniye `lsappinfo front` (izin gerektirmez); test penceresi bir kez öne gelirse
  özette "pencere öne geldi". Eski düzenek (1.21–1.21.3) aynı test modunu yüklediği için orada da geçerli.

**Tam tur:** yeni `./test.sh tum-surumler` — 10 düğümde `check` + `gametest` + `gametest-max` + `gametest-birlikte`
(+ max'ta birlikte), sonunda Türkçe özet tablosu (düğüm × test, pencere odağı). Tahmini süre 2–3 saat; geliştirirken
yalnızca üzerinde çalışılan düğüm, tam tur sonda.

### 9.5 Aşamalar (her aşama `./test.sh` + o düğümün oyun testleri geçince commit + `v0.3` dalına push)

0. ✅ Dal `v0.3` (main'den), bu plan.
1. ✅ `core/DrawnAreas` (alan hesabı, değişmez görüntü, `Publisher` = ObjectShare'e konan `Supplier`) + JUnit (18 yeni test).
2. ✅ `hud/` toplama + `fabric/` `ObjectShare.put` (26.2'de). Sözleşme/oyun testleri, pencere odağı, `gametest-birlikte`,
   v0.2.0 görüntü karşılaştırması, `tum-surumler`.
3. **Durma noktası (öneri):** 26.2 sonuçları + görüntüler gösterilir.
4. Kalan düğümler yeniden eskiye: 26.4 → 26.3 → 26.1 → 1.21.11 → 1.21.9 → 1.21.6 → 1.21.4 → 1.21.2 → 1.21
   (her birinde `gametest`, `gametest-max`, birlikte). Kod koşulsuz olduğu için düğüm başına yalnızca test farkları beklenir.
5. Bitiş: `./test.sh tum-surumler` temiz; `mod.version = 0.3.0`; `./build.sh all` (10 jar + `SHA256SUMS.txt`);
   CHANGELOG 0.3.0; README (TR+EN) "Diğer mod geliştiricileri için" kısa bölüm + `docs/objectshare.md` (TR+EN, 9.2'deki
   biçim ve okuma örneği); kısa `KONTROL-v0.3.md` (görünüş aynı mı + EB 0.2.0 ile birlikte).
6. **Onayla:** `main`'e birleştirme, `v0.3.0` etiketi ve GitHub release. Ardından EB v0.3 (ayrı iş, ayrı onay; EB
   `PLAN.md` §11.6'daki `hud_rects_v1` adı o işte `drawn/v1` olarak güncellenir).

**İndirme:** beklenmiyor. 10 Minecraft sürümü + en yüksek sürümler, Fabric API'ler ve JDK 21 v0.2'den önbellekte;
EB 0.2.0 jar'ları yerelde. Gradle yine de bir şey indirmeye kalkarsa durulur ve sorulur.

### 9.6 Riskler

1. **18×18 yuva kutusu** bazı sürümlerde gerçek çizimi tam kapsamayabilir (adet yazısı, büyük eşya modeli). Piksel
   testi bunu yakalar; kutu gerekirse büyütülür (biçim aynı kalır).
2. **Kesirli ölçek** (%50, %150, %75): öğe çizimi ölçekli dönüşümle yapıldığı için yarım piksel kenarlar; floor/ceil
   kutuyu dışa yuvarlar, piksel testi üç ölçekte koşar.
3. **Eski EB yansıtması** `HudRenderer`'a yapılacak değişiklikte istemeden kırılabilir (alan adı, kayıt bileşeni,
   anlam). Sözleşme testi + gerçek EB 0.2.0 jar'ıyla birlikte testi her düğümde.
4. **Görüntü karşılaştırmasında oynaklık:** zamana bağlı kareler v0.2.0 ile aynı çıkmayabilir; bunlar ayrı raporlanır,
   kalan karelerde 0 fark beklenir.
5. **Bayat görüntü:** HUD hiç çizilmezse son görüntü kalır (`frame` ile anlaşılır, 9.2).
6. **Karışım 1 ve 3** gerçek haliyle ancak EB v0.3'te denenebilir; EE tarafında yalnız JDK türleriyle okuyan sahte
   okuyucu bunun yerini tutar.
7. **Pencere odağı** çözümü EE'nin eski düzeneğinde (1.21–1.21.3) EB'deki kadar denenmedi; tutmazsa yalnızca özette uyarı.
8. **Başarım:** her karede ≤ ~35 küçük `Map`; ölçülebilir etki beklenmez (gerekirse envanter değişmedikçe aynı liste).

### 9.7 Sorular (arşiv; cevaplar §9.8)

1. **Değer biçimi:** bir kez konan `Supplier<Map<String,Object>>` (öneri; `whenAvailable` tek sefer çalıştığı için
   okuyucu bir kez alıp her karede çağırır). Alternatif: her karede `put` ile düz `Map` (okuyucu her karede `get`).
2. **Arka plan koyuluğu > 0** iken arka plan dikdörtgeni `background` parçası olarak bildirilsin mi?
   (Öneri: evet; gerçekten çiziliyor. Sonucu: arka plan açıkken envanter paneli tümüyle engel olur.)
3. **Envanter dışı paneller** bütün panel kutusu olarak mı (öneri), satır satır mı?
4. **Belge:** README'de kısa bölüm + `docs/objectshare.md` (TR+EN) olsun mu? (Öneri: evet; depo herkese açık,
   başka modlar da okuyabilir.)
5. **v0.2.0 ile piksel karşılaştırması** 10 düğümün hepsinde mi? (Öneri: evet; turu ~1 saat uzatır.)
6. **EB 0.2.0 jar'ları** `../EkrandaBuyuler/dist/`'ten okunup EE'nin git'e girmeyen `yan-modlar/` klasörüne
   kopyalansın mı? (Öneri: evet; EB klasörüne yazılmaz.)
7. **Durma noktası:** 26.2 bitince sonuçları gösterip onayından sonra kalan 9 düğüme durmadan devam (öneri) mi?


### 9.8 Kararlar (2026-12-12, kullanıcı onayı)

1. Değer: bir kez konan `Supplier<Map<String,Object>>`.
2. Arka plan koyuluğu > 0 iken `background` parçası bildirilir.
3. Envanter dışındaki paneller tek panel kutusu.
4. README'de kısa bölüm (TR+EN) + `docs/objectshare.md` (TR+EN); mutlak yol ve kişisel bilgi yok.
5. v0.2.0 piksel karşılaştırması 10 düğümün hepsinde, ama **yalnızca** 26.2 durma noktasında ve sondaki tam turda
   (geliştirme sırasında her seferinde değil).
6. EB 0.2.0 jar'ları `../EkrandaBuyuler/dist/`'ten **yalnızca okunarak** kopyalanır; EB klasörüne hiçbir şey
   yazılmaz. `yan-modlar/` `.gitignore`'da; `test.sh`'in depo denetimi bu klasörden git'e hiçbir dosya girmediğini
   de denetler.
7. 26.2 bitince durulur (sonuçlar + ekran görüntüleri); onaydan sonra kalan 9 düğüme durmadan devam.
- Okuyucu kuralları §9.2'ye eklendi. Her aşamada test geçince commit + `v0.3` dalına push; `main`'e birleştirme,
  etiket ve release onayla.


### 9.9 İlerleme ve plan dışı notlar

**26.2 ✅ (2026-12-12):** `check` 47 JUnit ✔; `gametest` ✔ (DrawnShare: anahtar, her kare, boş envanter, dağınık 4 yuva
— eski EB kutusu 162×54 = 8748 px², yeni 4×18×18 = 1296 px² —, J/hepsi kapalı, %150/%50 taşınmış, efekt/ok, arka plan,
düzenleyici + gerçek sürükleme, F1, piksel denetimi 4 yapılandırmada **0 px pay ile** tamam); `gametest-birlikte`
(EB 0.2.0 jar'ı) ✔: EB yansıtmayla hatasız okudu; pencere hiçbirinde öne gelmedi.
- F1: vanilya HUD'u bütünüyle atladığı için EE'nin çizimi çağrılmıyor → görüntü bayat kalıyor, `frame` duruyor
  (belgelendiği gibi).
- **Plan dışı (görünüş karşılaştırması yöntemi):** ilk denemede (geliştirme düğümü ↔ v0.2.0 jar'ı) farklar çıktı;
  hepsi EE dışındaydı: gerçek zamana bağlı el animasyonu, Hız etkisinin görüş alanı geçişi, yerdeki eşya, rastgele
  zıplayan kalpler; EE içinde yalnız büyülü elma parıltısı ve gerçek saate göre yanıp sönen miğfer. Paneller saydam
  olduğundan arkadaki dünya panel piksellerini de etkiliyor. Son yöntem (`./test.sh gorunus`): v0.2.0 jar'ı ve
  şimdiki jar **aynı yoldan** (jar yükleyen `-max` düğümü, düğümün kendi sürümü, aynı test kümesi) çalışır; bu kipte
  her görüntüden önce 60 tik beklenir (sahne durulur) ve aynı karede paneller kapalı eş görüntü çekilir; test her
  görüntünün yanına `*.alanlar.txt` (EE panel alanları, zamana bağlı kutular: parıltılı eşya / gerçek saate göre
  yanıp sönen satır) yazar. Kural (`scripts/GorunusKarsilastir.java`): EE alanında zamana bağlı kutular dışında fark
  → HATA; EE alanı dışı yalnız listelenir (EE'nin oraya çizmediğini `HudLeakTest` aynı çalışmalarda denetler).
  Bozma denemesi: EE alanına boyanan 3×3 piksel FARK olarak yakalandı. 26.2 sonucu: 13/15 birebir aynı, 2 görüntüde
  fark yalnız parıltılı elma yuvasında, 0 farklı.
- Kullanıcı kararı (2026-12-12 gece): 26.2 durma noktası kaldırıldı; doğrudan `./test.sh tum-surumler` (en çok 2 tam
  tur); görünüş farkı / EB 0.2.0 birlikte hatası / indirme / karar gerektiren durumda durulur.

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
- ObjectShare: Fabric Loader 0.20.1 kaynak jar'ı (`net/fabricmc/loader/api/ObjectShare.java`,
  `net/fabricmc/loader/impl/ObjectShareImpl.java`; Gradle önbelleğinden okundu, 2026-12-12)
