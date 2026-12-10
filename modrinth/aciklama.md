**English** · [Türkçe aşağıda](#türkçe)

Ekranda Envanter ("inventory on screen") shows the things you keep checking, without opening your inventory:
your inventory, the durability of your armor and held items, potion effects, your arrow count and how many
inventory slots are still empty. Panels have no background by default, only icons and numbers, so the screen stays clean.

## What it shows

- **Inventory panel**, in the center of the screen around the crosshair: the 27 main inventory slots with item counts and durability bars. Empty slots are not drawn and the crosshair always stays on top. Press **J** to show or hide it.
- **Armor and hands**, on both sides of the hotbar: main hand, helmet and chestplate on the left; offhand, leggings and boots on the right. Items with durability show a percentage (green, yellow, red), other items show their count. When durability reaches the warning threshold (10% by default) the icon blinks red. Empty slots show a faint silhouette.
- **Potion effects**, top left: effect icon, name and level, and time left. The last 10 seconds are red.
- **Arrow counter**, bottom left, while you hold a bow or crossbow: all usable arrows, including tipped and spectral arrows, and fireworks for a crossbow.
- **Empty slot counter**, bottom right: how many slots (hotbar included) are still free.

## Settings

Press **K** to open the settings screen. You can turn each panel on or off, change the warning threshold, the HUD scale
and the background opacity (0% by default), and hide the game's own effect icons in the top right.
**Move panels…** opens a layout editor: drag any panel with the mouse. Panels cannot leave the screen, and
"Reset to defaults" puts them back. Both keys can be changed in Options → Controls → Key Binds.

## Good to know

- Client-side only. Servers do not need it and it works on multiplayer servers. It sends nothing to any server and only shows your own information.
- Requires **Fabric API**.
- Languages: English and Turkish.
- Settings are saved in `config/ekrandaenvanter.json`.
- This mod was developed with the help of generative AI (Claude, an AI assistant).

---

## Türkçe

Ekranda Envanter, sürekli baktığın şeyleri envanteri açmadan ekranda gösterir: envanterin, zırhının ve elindeki
eşyaların dayanıklılığı, iksir etkileri, ok sayın ve envanterde kaç boş yuva kaldığı. Paneller varsayılan olarak
arka plansızdır; yalnızca ikonlar ve sayılar görünür, ekran sade kalır.

## Neler gösterir

- **Envanter paneli**, ekranın ortasında, nişangâhın etrafında: ana envanterin 27 yuvası, adetler ve dayanıklılık çubuklarıyla. Boş yuvalar çizilmez, nişangâh her zaman üstte kalır. **J** ile açılıp kapanır.
- **Zırh ve eldekiler**, kısayol çubuğunun iki yanında: solda ana el, miğfer, göğüslük; sağda yan el, pantolon, bot. Dayanıklılığı olan eşyada yüzde (yeşil, sarı, kırmızı), olmayanda adet. Dayanıklılık uyarı eşiğine (varsayılan %10) inince ikon kırmızı yanıp söner. Boş yuvada soluk siluet görünür.
- **İksir etkileri**, sol üstte: efekt simgesi, adı ve seviyesi, kalan süre. Son 10 saniye kırmızıdır.
- **Ok sayacı**, sol altta, elde yay ya da arbalet varken: kullanılabilecek bütün oklar (renkli ve spektral oklar dahil, arbalette havai fişek de).
- **Boş yuva sayacı**, sağ altta: kısayol çubuğu dahil kaç yuvanın boş olduğu.

## Ayarlar

**K** ayar ekranını açar. Her paneli açıp kapatabilir; uyarı eşiğini, HUD ölçeğini ve arka plan koyuluğunu
(varsayılan %0) değiştirebilir, oyunun sağ üstteki kendi efekt simgelerini gizleyebilirsin.
**Panelleri taşı…** yerleşim düzenleyicisini açar: her paneli fareyle sürükle. Paneller ekran dışına çıkamaz,
"Varsayılana dön" onları ilk yerlerine taşır. İki tuş da Seçenekler → Kontroller → Tuş Atamaları'ndan değiştirilebilir.

## Bilmen gerekenler

- Yalnızca istemci tarafında çalışır. Sunucuya kurulması gerekmez, çok oyunculu sunucularda da çalışır. Hiçbir sunucuya veri göndermez ve yalnızca senin kendi bilgilerini gösterir.
- **Fabric API** gerekir.
- Diller: Türkçe ve İngilizce.
- Ayarlar `config/ekrandaenvanter.json` dosyasına kaydedilir.
- Bu mod üretken yapay zekâ (yapay zekâ asistanı Claude) yardımıyla geliştirildi.
