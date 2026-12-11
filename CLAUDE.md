# CLAUDE.md — Ekranda Envanter

İstemci tarafı Fabric HUD modu. Ayrıntılı plan, sürüm tablosu ve gerekçeler: **PLAN.md**. Önce onu oku.

## Kimlik (değişmez)
- Ad: Ekranda Envanter · Mod kimliği: `ekrandaenvanter` · Paket: `com.ikikodstudio.ekrandaenvanter`
- Depo: `ikikodstudio/EkrandaEnvanter` (HERKESE AÇIK, 2026-12-10'dan beri) · Lisans: MIT
- Kullanıcıyla Türkçe konuş. **Raporlar (ara rapor, iş sonu raporu, tablolar dahil) her zaman Türkçe yazılır.**

## Kesin kurallar
1. **Gerçek Minecraft klasörüne (`~/Library/Application Support/minecraft`) ve dünyalarına ASLA dokunma.**
   Oradan okuma, oraya yazma, oraya jar kopyalama, oraya işaret eden yol/ayar ekleme yok.
   Testler yalnızca projenin geliştirme istemcisinde (`./test.sh client` = `gradlew runClient`, çalışma klasörü `run/`) yapılır.
2. **sudo kullanma, yönetici şifresi isteyen hiçbir şey yapma.** Kurulum gerekiyorsa kullanıcı-klasörü yolunu
   seç, komutu kullanıcıya göster; kullanıcı Terminal'de kendisi çalıştırır.
3. **Temiz oda:** Inventory HUD+ yalnızca fikir. Kodunu, dokularını, adını, metinlerini, ikonunu inceleme/kopyalama/taklit etme.
   Depoya oyun dokusu ya da başka moddan varlık koyma.
4. **Oyuncuya görünen her metin dil dosyasından** gelir (`assets/ekrandaenvanter/lang/tr_tr.json` birincil,
   `en_us.json` yedek). `Component.translatable(...)` kullan; oyuncuya görünen `Component.literal("…")` yasak.
   Yeni anahtar eklerken iki dosyaya birden ekle.
5. Bitmiş jar `dist/` klasöründe kalır; mods klasörüne kullanıcı kendisi koyar.
6. **Commit + push:** bir adım bitip `./test.sh` geçince sormadan commit + push yapılabilir. Commit mesajları Türkçe.
   **Yine onay gerekenler:** release/etiket yayımlama, jar'ı herhangi bir yerde paylaşma ve gerçek Minecraft klasörüne
   dokunan her şey.
7. Kod değişikliğinden önce kullanıcı onayı gereken aşamalar PLAN.md §7'dedir; plan dışı büyük değişikliği önce sor.
8. **Ekran görüntüsü:** panelleri görmek için ekran görüntüsü gerekecekse o adıma gelmeden önce kullanıcıya haber ver
   (VS Code'a Ekran Kaydı/Erişilebilirlik izni vermesi ve ekranı açık tutması gerekebilir).
9. **Modrinth:** yüklemeyi kullanıcı elle yapar. Modrinth hesabına, şifresine ya da API anahtarına erişmeye çalışma.
10. **Depo dosyalarına mutlak yol yazma.** Kullanıcı klasörü yolu (macOS, Linux ya da Windows ev klasörü), kullanıcı adı,
    gerçek ad, e-posta, token/anahtar/şifre depoya girmez. Depo köküne göreli yol (`dist/…`) ya da `~/…` kullan.
    `./test.sh` bunu denetler (`kisisel_yol_denetimi`). Depo herkese açık yayımlanır.

## Çoklu sürüm (Stonecutter)
- Düğümler `<mc>-fabric` adlı (`26.2-fabric`); tüm sürüm özellikleri tek dosyada: `stonecutter.properties.toml`.
- Kaynak kodda **Mojang adları** kullanılır (1.21.x'te `officialMojangMappings`, 26.x zaten karartmasız).
- Sürüm koşulları (`//? if >=1.21.6 {` …) **yalnızca `compat/` ve `fabric/` paketlerinde.**
  `core/`, `config/`, `hud/`, `input/`, `screen/` koşulsuz kalır; sürüme özel bir şey gerekirse `compat/` (`McCompat`, `Canvas`/`GuiCanvas`, ekranlar için `ModScreen`/`Widgets`) içine yöntem ekle.
- Her koşullu bloğun yanına kısa bir neden yorumu yaz (ör. `// 1.21.6: pose() artık Matrix3x2fStack`).
- Ham OpenGL çağrısı yok (26.2+ Vulkan). Sabit GLFW tuş kodu yok; `InputConstants` kullan (26.3+ SDL).
- Yükleyiciye özel kod yalnızca `fabric/` paketinde (ileride `neoforge/` eklenebilsin).
- Aktif sürümü değiştirdiysen işi bitirince `vcsVersion`'a (v0.1'de `26.2-fabric`) geri dön; git'e aktif olmayan sürümle commit atma.

## Komutlar
- `./build.sh` → `26.2-fabric` jar'ı `dist/` içine. (`./build.sh all` → v0.2'de tüm gruplar)
- `./test.sh` → dil anahtarı eşitliği + sabit metin taraması + JUnit (`core/`) + derleme
- `./test.sh client` → geliştirme istemcisi (`run/`, `lang:tr_tr`)
- `./test.sh gametest` → otomatik istemci testi; görüntüler `build/ekran-goruntuleri/` (ekran izni gerekmez).
  Görsel değişiklikten sonra çalıştır ve görüntülere bak. Yeni panel → `PanelScreenshotTest`'e senaryo ekle.
  1.21–1.21.3'te Fabric oyun testi API'si yok: aynı senaryolar `gametest/legacy/` düzeneğinde (yeni senaryoyu oraya da ekle).
- `./test.sh gametest-max <düğüm>` → grubun dağıtılacak jar'ı grubun en yüksek Minecraft sürümünde.
- **`runDirectory = run/` yalnızca `client` çalıştırma ayarına verilir.** Oyun testi kendi klasörünü her seferinde
  siler; `runConfigs.all` ile `run/` verilirse `run/` silinir (bir kez oldu, bkz. build.gradle.kts).
- Betikler Java 25'i `/usr/libexec/java_home -v 25` ya da `~/Library/Java/JavaVirtualMachines/jdk-25*` ile bulur.
  Sistem Java'sı 17'dir ve Gradle'ı çalıştırmaya yetmez.

## Araç sürümleri (değiştirmeden önce PLAN.md §2.3'ü güncelle)
Gradle 9.9.x · Loom 1.19.7 · Stonecutter 0.10.1 + loom-back-compat 0.4.3 · Fabric Loader 0.20.1 ·
26.2 için Fabric API 0.161.1+26.2 · Java 25 (26.x), 21 (1.21.x, toolchain kendisi indirir)

## Tasarım ilkeleri
- Sade: az ayar, iyi varsayılanlar. Yeni ayar eklemeden önce kullanıcıya sor.
- Varsayılan tuşlar J (envanter paneli) ve K (ayarlar). Yeni varsayılan tuş seçmeden önce `run/options.txt` ile vanilya çakışmasını kontrol et.
- Panel konumu = 3×3 ızgarada en yakın çapa + uzaklık; çizimde ekran içine sıkıştır.
- Paneller varsayılan olarak arka plansız: yalnızca ikon/sayı/yazı, boş yuva çizilmez (arka plan koyuluğu ayarı varsayılan 0).
- HUD öğesi vanilya nişangâhından ÖNCE kayıtlıdır; nişangâh her zaman panellerin üstünde kalmalı.
- `core/` saf Java'dır (Minecraft importu yok) ve JUnit ile test edilir. Hesaplama mantığını oraya koy.
- Kodda tanımlayıcılar İngilizce, yorumlar kısa ve Türkçe.
