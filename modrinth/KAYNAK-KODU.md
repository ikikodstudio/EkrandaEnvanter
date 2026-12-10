# Kaynak kodu bağlantısı: iki seçenek

Karar senin; şimdilik `fabric.mod.json`'da ve Modrinth formunda bağlantı yok.

## A) Depo gizli kalır

- Modrinth formunda "Source code" alanı **boş** kalır. Kural 5.4'e göre gizli depo bağlantısı girilmemeli (açılmayan bir bağlantı olur).
- Modrinth kaynak kodu zorunlu tutmuyor; kurallarda MIT lisanslı bir projenin kaynağını açma zorunluluğu yok.
  MIT, jar'ı alanlara aynı lisansla dağıtım izni verir. Lisans metni jar'da (`LICENSE_ekrandaenvanter`).
- Kullanıcılar kodu inceleyemez, hata bildirimi için bir yer olmaz (istersen Modrinth'te "Issues" bağlantısı da boş kalır).
- Hiçbir şey yapmak gerekmez.

## B) Depo herkese açık yapılır

Açmadan önce yapılan kontrol (2026-12-10, bütün dallar ve bütün commit'ler):

| Kontrol | Sonuç |
|---|---|
| Commit yazarı / işleyen e-postası | Hepsi GitHub'ın `…@users.noreply.github.com` adresi; gerçek e-posta yok ✅ |
| Commit adları | Hepsi `ikikodstudio` ✅ |
| Geçmişin herhangi bir sürümünde kullanıcı adın, gerçek e-postan ya da `/Users/` yolu | Bulunmadı ✅ |
| Geçmişte silinmiş dosya | Tek dosya: `versions/26.2-fabric/logs/latest.log` (2. adımda yanlışlıkla eklenmiş, sonra silinmişti). İçinde yalnızca bir JUnit uyarısı ve rastgele adlı bir macOS geçici klasör yolu (`/var/folders/…/T/junit-…`) var; kullanıcı adı ya da kişisel bilgi yok ✅ |
| Şu anki dosyalar | `run/`, `dist/`, `build/`, `.claude/settings.local.json` git dışında ✅ |

Açık olunca görünecek ama kişisel olmayan şeyler (bilmen için):
- Commit mesajlarındaki `Co-Authored-By: Claude …` satırları: kodun yapay zekâ yardımıyla yazıldığı açıkça görünür (Modrinth açıklamasıyla tutarlı).
- `CLAUDE.md` ve `PLAN.md`: çalışma kuralları, plan; "Inventory HUD+ yalnızca fikir" notu ve gerçek Minecraft klasörüne dokunulmaması kuralı (genel `~/Library/...` yolu, kullanıcı adı yok).

Yapılacaklar (sen onay verirsen):
1. Depoyu GitHub'da herkese açık yap (Settings → Danger Zone → Change visibility). Bunu senin yapman daha doğru; istersen `gh repo edit --visibility public` komutunu senin onayınla ben de çalıştırabilirim.
2. `fabric.mod.json`'a `"contact": { "sources": "https://github.com/ikikodstudio/EkrandaEnvanter", "issues": ".../issues" }` ekle. Bu bir sonraki sürümle (0.1.1 ya da 0.2.0) jar'a girer; 0.1.0 jar'ı değişmez.
3. Modrinth formunda "Source code" ve "Issues" bağlantılarını doldur.
4. Mevcut `v0.1.0` release ve jar'ı herkese görünür olur.
