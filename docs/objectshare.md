# Ekranda Envanter: çizilen alanlar (ObjectShare)

[Türkçe](#türkçe) · [English](#english)

## Türkçe

Ekranda Envanter 0.3.0'dan itibaren o karede ekrana **gerçekten çizdiği** alanları Fabric Loader'ın
`ObjectShare`'ine koyar. Başka bir HUD modu bu alanlardan kaçabilir (ör. Ekranda Büyüler). İki modun birbirinin
sınıflarını görmesi gerekmez: değer yalnızca Java'nın kendi türlerinden oluşur. Derleme ya da çalışma zamanı
bağımlılığı yoktur.

### Anahtar ve değer

- Anahtar: `ekrandaenvanter:drawn/v1`
- Değer: `java.util.function.Supplier<Map<String, Object>>`. İstemci başlarken **bir kez** konur.
  `get()` son çizilen karenin değişmez görüntüsünü döndürür.

```
{
  "version": 1,                       // sayı; anahtardaki sürümle aynı
  "frame": 1234,                      // sayı; Ekranda Envanter'in HUD çizim sayacı, her çizimde +1 (0 = henüz çizilmedi)
  "screenWidth": 427, "screenHeight": 240,   // sayı; koordinatların ait olduğu GUI alanı
  "areas": [                          // o karede gerçekten çizilen alanlar, çizim sırasıyla
    {"panel": "equipment_left", "part": "panel", "x": 48, "y": 170, "width": 42, "height": 50},
    {"panel": "inventory", "part": "slot", "slot": 22, "x": 205, "y": 112, "width": 18, "height": 18}
  ]
}
```

- Koordinatlar **GUI pikseli** cinsindendir (ölçeklenmiş arayüz alanı, sol üst köken). `width` ve `height` her zaman
  0'dan büyüktür. Alanlar ekran içine kırpılır.
- `panel`: `inventory`, `equipment_left`, `equipment_right`, `effects`, `arrows`, `empty_slots`.
- `part`:
  - `slot`: yalnızca envanter panelinde, **dolu** her yuva için bir kutu (`slot` = envanter yuva numarası, 9–35).
    Kutu simgeyi, adet yazısını ve gölgesini kapsar.
  - `panel`: envanter dışındaki her açık panelin bütün alanı.
  - `background`: yalnızca "arka plan koyuluğu" 0'dan büyükken; panelin arka planı.
- Kapalı panel, içeriği olmayan panel ve boş envanter hiçbir alan bildirmez. Taşınmış ya da büyütülmüş panel
  çizildiği yerle bildirilir.
- Bilinmeyen anahtarları ve bilinmeyen `part` değerlerini yok sayın; v1 içinde yalnızca isteğe bağlı yeni anahtarlar
  eklenebilir. Uyumsuz bir değişiklik yeni bir anahtarla (`ekrandaenvanter:drawn/v2`) gelir.

### Okuyucu kuralları

- Sayıları `Number` olarak okuyun (`((Number) v).intValue()`). `Integer` ya da `Long`'a doğrudan dönüştürmeyin.
- `screenWidth`/`screenHeight` o anki GUI boyutuyla uyuşmuyorsa görüntü bayattır (pencere boyutu ya da GUI ölçeği
  değişmiş). O kareyi yok sayın ve kendi eski yönteminize düşün.
- Modunuz aynı HUD geçişinde Ekranda Envanter'den önce çiziliyorsa bir kare geriden gelirsiniz. Bu beklenen
  davranıştır.
- `Supplier.get()` hiçbir zaman `null` döndürmez ve istisna fırlatmaz (henüz çizilmediyse `frame = 0`, `areas` boş
  liste). Yine de çağrıyı `try/catch` içine alın.
- `frame` değişmiyorsa Ekranda Envanter o karede hiç çizilmemiştir (ör. arayüz gizliyken).
- `ObjectShare.whenAvailable` yalnızca bir kez çağrılır: `Supplier`'ı bir kez alıp saklayın, her karede `get()` çağırın.

### Örnek (yalnızca JDK ve Fabric Loader)

```java
private static volatile Supplier<?> drawn;

// onInitializeClient içinde (yükleme sırasından bağımsız)
FabricLoader.getInstance().getObjectShare().whenAvailable("ekrandaenvanter:drawn/v1", (key, value) -> {
    if (value instanceof Supplier<?> s) drawn = s;
});

// Her karede: engel kutuları {x, y, genişlik, yükseklik}; okunamazsa null → kendi eski yönteminiz
static List<int[]> obstacles(int guiWidth, int guiHeight) {
    Supplier<?> s = drawn;
    if (s == null) return null;
    try {
        if (!(s.get() instanceof Map<?, ?> m)) return null;
        if (((Number) m.get("screenWidth")).intValue() != guiWidth
                || ((Number) m.get("screenHeight")).intValue() != guiHeight) return null; // bayat
        List<int[]> out = new ArrayList<>();
        for (Object o : (List<?>) m.get("areas")) {
            Map<?, ?> a = (Map<?, ?>) o;
            out.add(new int[] {((Number) a.get("x")).intValue(), ((Number) a.get("y")).intValue(),
                    ((Number) a.get("width")).intValue(), ((Number) a.get("height")).intValue()});
        }
        return out;
    } catch (RuntimeException e) {
        return null;
    }
}
```

## English

Since 0.3.0, Ekranda Envanter puts the areas it **actually drew** in the current frame into Fabric Loader's
`ObjectShare`. Another HUD mod can use them to stay clear (e.g. Ekranda Büyüler). The two mods never see each
other's classes: the value is made of plain Java types only. There is no compile-time or runtime dependency.

### Key and value

- Key: `ekrandaenvanter:drawn/v1`
- Value: `java.util.function.Supplier<Map<String, Object>>`, put **once** when the client starts.
  `get()` returns an immutable snapshot of the last drawn frame.

```
{
  "version": 1,                       // number; same as the version in the key
  "frame": 1234,                      // number; Ekranda Envanter's HUD draw counter, +1 per draw (0 = not drawn yet)
  "screenWidth": 427, "screenHeight": 240,   // number; the GUI area the coordinates belong to
  "areas": [                          // areas actually drawn in that frame, in drawing order
    {"panel": "equipment_left", "part": "panel", "x": 48, "y": 170, "width": 42, "height": 50},
    {"panel": "inventory", "part": "slot", "slot": 22, "x": 205, "y": 112, "width": 18, "height": 18}
  ]
}
```

- Coordinates are in **GUI pixels** (scaled GUI space, top-left origin). `width` and `height` are always greater
  than 0. Areas are clipped to the screen.
- `panel`: `inventory`, `equipment_left`, `equipment_right`, `effects`, `arrows`, `empty_slots`.
- `part`:
  - `slot`: inventory panel only, one box per **occupied** slot (`slot` = inventory slot index, 9–35).
    The box covers the icon, the count text and its shadow.
  - `panel`: the whole area of every other open panel.
  - `background`: only while "background opacity" is above 0; the panel's background.
- A closed panel, a panel with nothing to show and an empty inventory report nothing. A moved or scaled panel is
  reported where it is drawn.
- Ignore unknown keys and unknown `part` values; v1 may only gain new optional keys. An incompatible change comes
  with a new key (`ekrandaenvanter:drawn/v2`).

### Reader rules

- Read numbers as `Number` (`((Number) v).intValue()`). Do not cast to `Integer` or `Long` directly.
- If `screenWidth`/`screenHeight` do not match the current GUI size, the snapshot is stale (window size or GUI scale
  changed). Ignore that frame and fall back to your own method.
- If your mod draws before Ekranda Envanter in the same HUD pass, you are one frame behind. This is expected.
- `Supplier.get()` never returns `null` and never throws (before the first draw: `frame = 0`, `areas` empty).
  Still wrap the call in `try/catch`.
- If `frame` does not change, Ekranda Envanter did not draw at all in that frame (e.g. while the HUD is hidden).
- `ObjectShare.whenAvailable` fires only once: keep the `Supplier` and call `get()` every frame.

The Java example in the Turkish section above works as is (only JDK and Fabric Loader types).
