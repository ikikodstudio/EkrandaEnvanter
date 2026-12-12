package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.Anchor;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.core.PanelPosition;
import com.ikikodstudio.ekrandaenvanter.gametest.SharedReader.Area;
import com.ikikodstudio.ekrandaenvanter.gametest.SharedReader.Snapshot;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

/**
 * v0.3: ObjectShare'e konan "çizilen alanlar" (PLAN.md §9.2, §9.4). Fabric oyun testi (DrawnShareTest, 1.21.4+) ve
 * 1.21–1.21.3 düzeneği (legacy/LegacyDrawnShareTest) aynı senaryoları bu sınıfla oynatır.
 *
 * Değer yalnızca {@link SharedReader} ile (ObjectShare + JDK türleri) okunur; beklenen koordinatlar testte elle
 * yazılmıştır (427×240 GUI alanı), EE'nin hesabından alınmaz. Eski EB (v0.2.0) okuyucusu {@link EbV020Reader} ile
 * her senaryoda yeniden denenir.
 */
public final class DrawnShareChecks {
    /** Test düzeneğinin (Fabric oyun testi / eski düzenek) sunduğu işlemler. */
    public interface Harness {
        void command(String cmd);

        void waitTicks(int n);

        /** En az bir yeni karenin çizilmesini bekler. */
        void waitFrame();

        <T> T compute(Function<Minecraft, T> f);

        default void run(Consumer<Minecraft> c) {
            compute(m -> {
                c.accept(m);
                return null;
            });
        }

        void pressKey(int key);

        /** Parçacıksız Hız etkisi (görüntü durağan kalsın, bkz. TestEffects). */
        void giveEffect();

        /** Sahneyi durdur/sürdür (eski düzenekte /tick freeze; Fabric testinde kısmi tik zaten sabit). */
        void freeze(boolean frozen);

        /**
         * Bildirim/sohbet temizlenmiş sabit bir kare: görüntü ve AYNI karede istemcide hesaplanan değer.
         * {@link #finish} ile bırakılır.
         */
        <T> Shot<T> capture(String name, Function<Minecraft, T> sameFrame);

        /** Görüntüyü kapatır; {@code keep} ise screenshots/ altında kalır (kanıt ya da örnek). */
        void finish(Shot<?> shot, boolean keep);

        int argb(NativeImage image, int x, int y);

        /** K → "Panelleri taşı…": yerleşim düzenleyici. */
        void openLayoutEditor();

        /** Basılı tutup (dx, dy) GUI pikseli kadar sürükler (düzenleyici açıkken). */
        void drag(double fromX, double fromY, int dx, int dy);

        /** Esc → ayar ekranı → "Bitti": oyuna dönüş. */
        void closeLayoutEditor();

        void log(String message);
    }

    public record Shot<T>(String name, NativeImage image, T value, Object handle) {}

    private static final int W = 427, H = 240;
    /** Kanal başına fark eşiği (gökyüzü titremesi; bkz. LeakDiff.TOLERANCE). */
    private static final int TOLERANCE = LeakDiff.TOLERANCE;

    private final Harness h;
    private final SharedReader reader = new SharedReader();
    private final EbV020Reader oldReader = new EbV020Reader();

    private DrawnShareChecks(Harness h) {
        this.h = h;
    }

    public static void run(Harness h) {
        new DrawnShareChecks(h).runAll();
    }

    private void runAll() {
        h.run(mc -> EkrandaEnvanter.resetSettings());
        h.command("effect clear @a");
        h.command("clear @a");
        h.waitTicks(5);

        keyExists();
        everyFrame();
        emptyInventory();
        scattered();
        panelClosed();
        movedAndScaled();
        effectsArrowsBackground();
        layoutEditor();
        hudHidden();
        pixels();
        together();

        h.run(mc -> EkrandaEnvanter.resetSettings());
        h.command("effect clear @a");
        h.command("clear @a");
    }

    // ---- anahtar ve her kare ----

    private void keyExists() {
        check(reader.available(), "ObjectShare'de " + SharedReader.KEY + " yok (whenAvailable tetiklenmedi)");
        Object raw = reader.rawValue();
        check(raw instanceof Supplier<?>, "değer Supplier değil: " + raw);
        Snapshot s = fresh();
        check(s.version() == 1, "version 1 olmalı: " + s.version());
        int[] gui = h.compute(mc -> new int[] {mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()});
        check(s.screenWidth() == gui[0] && s.screenHeight() == gui[1],
                "screenWidth/screenHeight GUI alanıyla aynı olmalı: " + s.screenWidth() + "×" + s.screenHeight());
        check(gui[0] == W && gui[1] == H, "test GUI alanı 427×240 bekleniyordu: " + gui[0] + "×" + gui[1]);
        h.log("[cizilen] anahtar var, Supplier, version 1, GUI " + W + "×" + H);
    }

    private void everyFrame() {
        long prev = read().frame();
        for (int i = 0; i < 10; i++) {
            h.waitFrame();
            long f = read().frame();
            check(f > prev, "frame her karede artmalı: " + prev + " → " + f);
            prev = f;
        }
        // Eşya istemciye ulaştığı anda okunan kareden sonraki kare onu göstermeli
        h.command("item replace entity @a inventory.4 with minecraft:diamond 5"); // yuva 13
        waitClient(mc -> !mc.player.getInventory().getItem(13).isEmpty(), "eşya istemciye ulaşsın");
        long seen = read().frame();
        Snapshot s = fresh();
        check(s.frame() > seen && hasSlot(s, 13), "verilen eşya bir sonraki karede görünmeli: " + s.slots());
        h.command("clear @a");
        waitClient(mc -> mc.player.getInventory().getItem(13).isEmpty(), "eşya istemciden silinsin");
        s = fresh();
        check(s.slots().isEmpty(), "alınan eşya bir sonraki karede kaybolmalı: " + s.slots());
        h.log("[cizilen] frame her karede artıyor; eşya verilince/alınınca sonraki kare güncel");
    }

    // ---- envanter senaryoları ----

    private void emptyInventory() {
        h.command("clear @a");
        h.command("effect clear @a");
        waitClient(mc -> occupied(mc).length == 27 && count(occupied(mc)) == 0, "envanter boşalsın");
        Snapshot s = fresh();
        check(s.of("inventory").isEmpty(), "boş envanter hiçbir şey bildirmemeli: " + s.of("inventory"));
        check(s.of("effects").isEmpty() && s.of("arrows").isEmpty(), "efekt/ok paneli çizilmiyor, bildirilmemeli: " + s.areas());
        for (String id : List.of("equipment_left", "equipment_right", "empty_slots")) {
            List<Area> a = s.of(id);
            check(a.size() == 1 && a.get(0).part().equals("panel"), id + " tek panel kutusu olmalı: " + a);
            matchesRect(a.get(0), id);
        }
        check(s.areas().size() == 3, "yalnız 3 panel bekleniyordu: " + s.areas());
        oldContract(s, "boş envanter");
        h.log("[cizilen] boş envanter: inventory yok, 3 panel kutusu");
    }

    private void scattered() {
        giveScattered();
        Snapshot s = fresh();
        List<Area> slots = s.slots();
        check(slots.size() == 4, "4 dolu yuva bekleniyordu: " + slots);
        check(slots.stream().allMatch(a -> a.panel().equals("inventory")), "yuvalar envanter panelinin olmalı");
        expectSlot(s, 9, 133, 94, 18, 18);
        expectSlot(s, 22, 205, 112, 18, 18);
        expectSlot(s, 30, 187, 130, 18, 18);
        expectSlot(s, 35, 277, 130, 18, 18);
        EbV020Reader.Box old = oldContract(s, "dağınık");
        int oldArea = (old.right() - old.left()) * (old.bottom() - old.top());
        h.log("[cizilen] dağınık: 4 yuva kutusu (toplam " + 4 * 18 * 18 + " px²); eski EB kutusu "
                + (old.right() - old.left()) + "×" + (old.bottom() - old.top()) + " = " + oldArea + " px²");
    }

    private void panelClosed() {
        h.pressKey(InputConstants.KEY_J);
        waitClient(mc -> !EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY), "J envanteri kapatsın");
        Snapshot s = fresh();
        check(s.of("inventory").isEmpty(), "kapalı envanter bildirilmemeli: " + s.of("inventory"));
        check(s.of("equipment_left").size() == 1, "diğer paneller sürmeli: " + s.areas());
        oldContract(s, "envanter kapalı");
        h.pressKey(InputConstants.KEY_J);
        waitClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY), "J envanteri açsın");
        check(fresh().slots().size() == 4, "J ile açılınca yuvalar geri gelmeli");

        setAllPanels(false);
        Snapshot off = fresh();
        check(off.areas().isEmpty(), "bütün paneller kapalıyken alan listesi boş olmalı: " + off.areas());
        check(fresh().frame() > off.frame(), "paneller kapalıyken de frame artmalı");
        setAllPanels(true);
        h.log("[cizilen] J ile kapalı envanter ve bütün paneller kapalı: bildirim yok");
    }

    private void movedAndScaled() {
        h.run(mc -> {
            ModSettings st = EkrandaEnvanter.settings();
            st.panel(PanelId.INVENTORY).set(new PanelPosition(Anchor.TOP_LEFT, 10, 20));
            st.hudScale = 1.5;
        });
        Snapshot s = fresh();
        expectSlot(s, 9, 10, 20, 27, 27);
        expectSlot(s, 22, 118, 47, 27, 27);
        expectSlot(s, 30, 91, 74, 27, 27);
        expectSlot(s, 35, 226, 74, 27, 27);
        for (String id : List.of("equipment_left", "equipment_right", "empty_slots")) matchesRect(s.of(id).get(0), id);
        oldContract(s, "sol üst, %150");

        h.run(mc -> {
            ModSettings st = EkrandaEnvanter.settings();
            st.panel(PanelId.INVENTORY).set(new PanelPosition(Anchor.BOTTOM_RIGHT, 4, 4));
            st.hudScale = 0.5;
        });
        s = fresh();
        expectSlot(s, 9, 343, 210, 9, 9);
        expectSlot(s, 22, 379, 219, 9, 9);
        expectSlot(s, 30, 370, 228, 9, 9);
        expectSlot(s, 35, 415, 228, 9, 9);
        oldContract(s, "sağ alt, %50");
        h.run(mc -> EkrandaEnvanter.resetSettings());
        h.log("[cizilen] taşınmış + %150 ve %50: yuva kutuları birebir");
    }

    private void effectsArrowsBackground() {
        h.giveEffect();
        h.command("item replace entity @a hotbar.0 with minecraft:bow");
        waitClient(mc -> !mc.player.getActiveEffects().isEmpty() && mc.player.getMainHandItem().is(Items.BOW),
                "efekt ve yay istemcide");
        Snapshot s = fresh();
        for (String id : List.of("effects", "arrows")) {
            check(s.of(id).size() == 1, id + " paneli bildirilmeli: " + s.areas());
            matchesRect(s.of(id).get(0), id);
        }
        h.command("effect clear @a");
        h.command("item replace entity @a hotbar.0 with minecraft:air");
        waitClient(mc -> mc.player.getActiveEffects().isEmpty() && mc.player.getMainHandItem().isEmpty(),
                "efekt ve yay kalksın");
        s = fresh();
        check(s.of("effects").isEmpty() && s.of("arrows").isEmpty(), "efekt/ok kalkınca bildirilmemeli: " + s.areas());

        h.run(mc -> EkrandaEnvanter.settings().backgroundOpacity = 50);
        s = fresh();
        List<Area> bg = s.areas().stream().filter(a -> a.part().equals("background")).toList();
        check(bg.size() == 4, "4 çizilen panelin her biri için arka plan bekleniyordu: " + bg);
        Area invBg = bg.stream().filter(a -> a.panel().equals("inventory")).findFirst()
                .orElseThrow(() -> new AssertionError("envanter arka planı yok"));
        expect(invBg, 131, 92, 164, 56, "envanter arka planı");
        check(s.areas().indexOf(invBg) < s.areas().indexOf(s.slots().get(0)), "arka plan yuvalardan önce (çizim sırası)");
        h.run(mc -> EkrandaEnvanter.settings().backgroundOpacity = 0);
        check(fresh().areas().stream().noneMatch(a -> a.part().equals("background")), "koyuluk 0: arka plan yok");
        h.log("[cizilen] efekt/ok paneli görünür-kaybolur; arka plan %50 → background");
    }

    private void layoutEditor() {
        h.run(mc -> EkrandaEnvanter.settings().setEnabled(PanelId.EQUIPMENT_RIGHT, false));
        h.openLayoutEditor();
        Snapshot s = fresh();
        List<HudRenderer.Rect> rects = h.compute(mc -> EkrandaEnvanter.HUD.lastRects());
        check(rects.size() == PanelId.values().length, "düzenleyicide bütün paneller yerleşmeli: " + rects.size());
        check(rects.stream().filter(HudRenderer.Rect::placeholder).count() == 3,
                "efekt, ok ve kapalı sağ sütun yer tutucu olmalı: " + rects);
        for (String id : List.of("effects", "arrows", "equipment_right")) {
            check(s.of(id).isEmpty(), "yer tutucu / kapalı panel bildirilmemeli: " + id + " " + s.of(id));
        }
        check(s.slots().size() == 4 && s.of("equipment_left").size() == 1, "çizilen paneller bildirilmeli: " + s.areas());

        HudRenderer.Rect inv = rects.stream().filter(r -> r.id() == PanelId.INVENTORY).findFirst().orElseThrow();
        int dx = -100, dy = -60;
        h.drag(inv.x() + inv.width() / 2.0, inv.y() + inv.height() / 2.0, dx, dy);
        Snapshot moved = fresh();
        shifted(s, moved, dx, dy, "sürüklemeden sonra (düzenleyici açık)");
        h.closeLayoutEditor();
        Snapshot after = fresh();
        shifted(s, after, dx, dy, "düzenleyici kapandıktan sonra");
        oldContract(after, "sürüklenmiş");
        h.run(mc -> EkrandaEnvanter.resetSettings());
        h.log("[cizilen] düzenleyici: yer tutucular yok; gerçek sürükleme " + dx + "," + dy + " birebir");
    }

    private void hudHidden() {
        h.pressKey(InputConstants.KEY_F1);
        waitClient(McCompat::isHudHidden, "F1 arayüzü gizlesin");
        h.waitFrame();
        Snapshot a = read();
        for (int i = 0; i < 3; i++) h.waitFrame();
        Snapshot b = read();
        boolean empty = b.areas().isEmpty() && b.frame() > a.frame();
        boolean stale = b.frame() == a.frame();
        check(empty || stale, "F1: ya boş kare ya da hiç çizim (bayat, frame duruyor) olmalı: " + a.frame() + " → "
                + b.frame() + ", " + b.areas().size() + " alan");
        h.log("[cizilen] F1: " + (empty ? "çizim çağrılıyor, alan listesi boş" : "çizim çağrılmıyor, frame duruyor (bayat)"));
        h.pressKey(InputConstants.KEY_F1);
        waitClient(mc -> !McCompat.isHudHidden(mc), "F1 arayüzü geri getirsin");
        check(!fresh().areas().isEmpty(), "F1 kapanınca alanlar geri gelmeli");
    }

    // ---- gerçekten çizildi mi (piksel) ----

    private void pixels() {
        giveScattered();
        h.command("item replace entity @a armor.head with minecraft:iron_helmet[minecraft:damage=40]");
        h.command("item replace entity @a armor.chest with minecraft:diamond_chestplate");
        h.command("item replace entity @a weapon.offhand with minecraft:shield");
        h.command("item replace entity @a hotbar.0 with minecraft:bow");
        h.giveEffect();
        waitClient(mc -> mc.player.getMainHandItem().is(Items.BOW) && !mc.player.getActiveEffects().isEmpty(), "eşyalar");
        h.waitTicks(80); // elde yeni eşya adı sönsün
        h.freeze(true);
        int guiScale = h.compute(mc -> (int) Math.round((double) mc.getWindow().getGuiScale()));
        List<String> failures = new ArrayList<>();
        record Config(String name, double scale, int background) {}
        for (Config c : List.of(new Config("olcek-100", 1.0, 0), new Config("olcek-150", 1.5, 0),
                new Config("olcek-50", 0.5, 0), new Config("arka-plan-50", 1.0, 50))) {
            h.run(mc -> {
                EkrandaEnvanter.settings().hudScale = c.scale();
                EkrandaEnvanter.settings().backgroundOpacity = c.background();
            });
            setAllPanels(true);
            h.waitFrame();
            Shot<Snapshot> on = h.capture("cizilen-alanlar-" + c.name(), mc -> reader.read());
            setAllPanels(false);
            h.waitFrame();
            Shot<Snapshot> off = h.capture("cizilen-alanlar-" + c.name() + "-kapali", mc -> reader.read());
            check(off.value().areas().isEmpty(), "paneller kapalı karede alan olmamalı");
            String problem = comparePixels(on, off, guiScale);
            h.log("[cizilen] piksel " + c.name() + ": " + (problem == null ? "tamam" : problem) + " ("
                    + on.value().areas().size() + " alan)");
            if (problem != null) failures.add(c.name() + ": " + problem);
            h.finish(on, true);
            h.finish(off, problem != null);
        }
        setAllPanels(true);
        h.run(mc -> EkrandaEnvanter.resetSettings());
        h.freeze(false);
        if (!failures.isEmpty()) throw new AssertionError("Bildirilen alanlar çizimle uyuşmuyor:\n" + String.join("\n", failures));
    }

    /**
     * Paneller açık / kapalı iki kare: her farklı piksel bildirilen bir alanın içinde olmalı (eksik bildirim yok) ve
     * her alanda en az bir farklı piksel olmalı (fazla bildirim yok). Sorun yoksa null.
     */
    private String comparePixels(Shot<Snapshot> on, Shot<?> off, int guiScale) {
        List<Area> areas = on.value().areas();
        int[] inside = new int[areas.size()];
        int outside = 0, minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        NativeImage a = on.image(), b = off.image();
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (channelDiff(h.argb(a, x, y), h.argb(b, x, y)) <= TOLERANCE) continue;
                int gx = x / guiScale, gy = y / guiScale;
                boolean any = false;
                for (int i = 0; i < areas.size(); i++) {
                    if (areas.get(i).contains(gx, gy)) {
                        inside[i]++;
                        any = true;
                    }
                }
                if (!any) {
                    outside++;
                    minX = Math.min(minX, gx);
                    minY = Math.min(minY, gy);
                    maxX = Math.max(maxX, gx);
                    maxY = Math.max(maxY, gy);
                }
            }
        }
        List<String> problems = new ArrayList<>();
        if (outside > 0) {
            problems.add(outside + " farklı piksel hiçbir alanda değil (GUI x " + minX + ".." + maxX + ", y " + minY
                    + ".." + maxY + ")");
        }
        for (int i = 0; i < areas.size(); i++) {
            if (inside[i] == 0) problems.add("alanda hiç çizim yok: " + areas.get(i));
        }
        return problems.isEmpty() ? null : String.join("; ", problems);
    }

    private static int channelDiff(int p, int q) {
        int max = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            max = Math.max(max, Math.abs(((p >> shift) & 0xFF) - ((q >> shift) & 0xFF)));
        }
        return max;
    }

    // ---- gerçek Ekranda Büyüler 0.2.0 ile birlikte (./test.sh gametest-birlikte) ----

    private void together() {
        if (!FabricLoader.getInstance().isModLoaded("ekrandabuyuler")) {
            h.log("[cizilen] birlikte: Ekranda Büyüler yüklü değil, atlandı");
            return;
        }
        String version = FabricLoader.getInstance().getModContainer("ekrandabuyuler").orElseThrow()
                .getMetadata().getVersion().getFriendlyString();
        giveScattered();
        Snapshot s = fresh();
        int[] expected = union(s.slots());
        List<int[]> boxes = h.compute(mc -> {
            try {
                Object hud = Class.forName("com.ikikodstudio.ekrandabuyuler.hud.EnchantmentHud").getField("INSTANCE").get(null);
                Object panels = hud.getClass().getMethod("otherPanels").invoke(hud);
                List<int[]> out = new ArrayList<>();
                for (Object box : (List<?>) panels.getClass().getMethod("boxes", Minecraft.class).invoke(panels, mc)) {
                    Class<?> c = box.getClass();
                    out.add(new int[] {(int) c.getMethod("left").invoke(box), (int) c.getMethod("top").invoke(box),
                            (int) c.getMethod("right").invoke(box), (int) c.getMethod("bottom").invoke(box)});
                }
                if ((boolean) panels.getClass().getMethod("failed").invoke(panels)) {
                    throw new AssertionError("Ekranda Büyüler " + version + " Ekranda Envanter'i okuyamadı (failed)");
                }
                return out;
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Ekranda Büyüler'in okuyucusuna ulaşılamadı", e);
            }
        });
        check(boxes.stream().anyMatch(b -> java.util.Arrays.equals(b, expected)),
                "Ekranda Büyüler " + version + " envanter kutusunu bulamadı: beklenen " + java.util.Arrays.toString(expected));
        check(boxes.size() == s.areas().size() - s.slots().size() + 1,
                "Ekranda Büyüler her panel için bir kutu görmeli: " + boxes.size());
        h.log("[cizilen] birlikte: Ekranda Büyüler " + version + " yansıtmayla okudu, hata yok, envanter kutusu "
                + java.util.Arrays.toString(expected));
    }

    // ---- eski EB (v0.2.0) okuyucusu ----

    /** EB 0.2.0'ın okuduğu her şey hâlâ aynı mı; eski kutu = yeni yuva kutularının birleşimi. Eski kutuyu döndürür. */
    private EbV020Reader.Box oldContract(Snapshot s, String what) {
        List<EbV020Reader.Panel> panels = h.compute(mc -> oldReader.read());
        check(oldReader.failure() == null, "eski EB okuyucusu kırıldı (" + what + "): " + oldReader.failure());
        Map<String, HudRenderer.Rect> rects = new HashMap<>();
        h.compute(mc -> EkrandaEnvanter.HUD.lastRects()).forEach(r -> rects.put(r.id().name(), r));
        boolean invEnabled = h.compute(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY));
        EbV020Reader.Panel inv = panels.stream().filter(p -> p.id().equals("INVENTORY")).findFirst().orElse(null);
        check((inv != null) == invEnabled, "eski okuyucu envanter panelini " + (invEnabled ? "görmeli" : "görmemeli"));
        if (inv == null) return null;
        HudRenderer.Rect r = rects.get("INVENTORY");
        double scale = h.compute(mc -> EkrandaEnvanter.settings().hudScale);
        check(inv.x() == r.x() && inv.y() == r.y() && inv.width() == (int) Math.ceil(160 * (float) scale)
                && inv.height() == (int) Math.ceil(52 * (float) scale), "eski okuyucu tam paneli görmeli: " + inv);
        boolean[] occupied = h.compute(DrawnShareChecks::occupied);
        EbV020Reader.Box old = EbV020Reader.drawnArea(inv, occupied);
        if (count(occupied) == 0) {
            check(old == null, "boş envanterde eski kutu olmamalı");
            return null;
        }
        int[] u = union(s.slots());
        check(old.left() == u[0] && old.top() == u[1] && old.right() == u[2] && old.bottom() == u[3],
                "eski EB kutusu yeni yuvaların birleşimi olmalı (" + what + "): eski " + old + ", yeni "
                        + java.util.Arrays.toString(u));
        return old;
    }

    // ---- yardımcılar ----

    private void giveScattered() {
        h.command("clear @a");
        h.command("item replace entity @a inventory.0 with minecraft:diamond 64");                          // yuva 9
        h.command("item replace entity @a inventory.13 with minecraft:iron_pickaxe[minecraft:damage=200]"); // 22 (orta)
        h.command("item replace entity @a inventory.21 with minecraft:cobblestone 64");                     // 30
        h.command("item replace entity @a inventory.26 with minecraft:arrow 64");                           // 35
        waitClient(mc -> {
            boolean[] o = occupied(mc);
            return count(o) == 4 && o[0] && o[13] && o[21] && o[26];
        }, "dağınık eşyalar istemcide");
    }

    private Snapshot read() {
        return h.compute(mc -> reader.read());
    }

    /** Bir sonraki karenin görüntüsü (frame artmış olmalı). */
    private Snapshot fresh() {
        long before = read().frame();
        h.waitFrame();
        Snapshot s = read();
        check(s.frame() > before, "yeni kare çizilmedi: frame " + before + " → " + s.frame());
        return s;
    }

    private void waitClient(Predicate<Minecraft> condition, String what) {
        for (int i = 0; i < 200; i++) {
            if (h.compute(condition::test)) return;
            h.waitTicks(1);
        }
        throw new AssertionError("beklenen olmadı: " + what);
    }

    private void setAllPanels(boolean enabled) {
        h.run(mc -> {
            for (PanelId id : PanelId.values()) EkrandaEnvanter.settings().setEnabled(id, enabled);
        });
    }

    private static boolean[] occupied(Minecraft mc) {
        boolean[] o = new boolean[27];
        for (int i = 0; i < o.length; i++) o[i] = !mc.player.getInventory().getItem(9 + i).isEmpty();
        return o;
    }

    private static int count(boolean[] b) {
        int n = 0;
        for (boolean v : b) if (v) n++;
        return n;
    }

    private static boolean hasSlot(Snapshot s, int slot) {
        return s.slots().stream().anyMatch(a -> a.slot() == slot);
    }

    private static int[] union(List<Area> areas) {
        int[] u = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        for (Area a : areas) {
            u[0] = Math.min(u[0], a.x());
            u[1] = Math.min(u[1], a.y());
            u[2] = Math.max(u[2], a.right());
            u[3] = Math.max(u[3], a.bottom());
        }
        return u;
    }

    private static void expectSlot(Snapshot s, int slot, int x, int y, int w, int hgt) {
        Area a = s.slots().stream().filter(v -> v.slot() == slot).findFirst()
                .orElseThrow(() -> new AssertionError("yuva " + slot + " bildirilmedi: " + s.slots()));
        expect(a, x, y, w, hgt, "yuva " + slot);
    }

    private static void expect(Area a, int x, int y, int w, int hgt, String what) {
        check(a.x() == x && a.y() == y && a.width() == w && a.height() == hgt,
                what + ": beklenen " + x + "," + y + " " + w + "×" + hgt + ", bulunan " + a);
    }

    /** Envanter dışı panel: kutusu panelin lastRects alanıyla aynı. */
    private void matchesRect(Area a, String key) {
        HudRenderer.Rect r = h.compute(mc -> EkrandaEnvanter.HUD.lastRects()).stream()
                .filter(v -> v.id().key.equals(key)).findFirst()
                .orElseThrow(() -> new AssertionError(key + " lastRects'te yok"));
        expect(a, r.x(), r.y(), r.width(), r.height(), key);
    }

    private static void shifted(Snapshot before, Snapshot after, int dx, int dy, String what) {
        check(before.slots().size() == after.slots().size(), what + ": yuva sayısı değişti");
        for (Area a : before.slots()) {
            Area b = after.slots().stream().filter(v -> v.slot() == a.slot()).findFirst()
                    .orElseThrow(() -> new AssertionError(what + ": yuva " + a.slot() + " kayboldu"));
            expect(b, a.x() + dx, a.y() + dy, a.width(), a.height(), what + ", yuva " + a.slot());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
