import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * ./test.sh gorunus: v0.2.0 jar'ıyla ve şimdiki jar'la aynı testte çekilen görüntülerde EE'nin KATKISINI karşılaştırır.
 * Kullanım: java scripts/GorunusKarsilastir.java <v0.2.0 klasörü> <şimdiki klasör>
 *
 * Her görüntünün ({@code <ad>.png}) yanında aynı karede paneller kapalı çekilmiş eşi ({@code <ad>.kapali.png}) ve
 * alanlar dosyası ({@code <ad>.alanlar.txt}, gametest/ScreenshotAreas) bulunur. Test bu kipte her görüntüden önce
 * sahneyi durultur (ScreenshotAreas.SETTLE_TICKS). Piksel başına:
 *   - EE'nin panel alanlarının ({@code ee}, LeakDiff.MARGIN payıyla) dışındaki fark → "EE dışı", yalnızca listelenir
 *     (EE oraya çizmez; HudLeakTest bunu iki sürümde de, bu çalışmalarda da denetler; ör. rastgele zıplayan kalpler);
 *   - iki sürümün açık görüntüsü aynı → tamam;
 *   - açık görüntüler farklı ama kapalılar (arkadaki dünya) AYNI → EE farklı çizmiş: HATA;
 *   - ikisi de farklı → dünya farkı: EE iki sürümde de oraya çizmediyse "dünya", ikisinde de çizdiyse saydam karışım
 *     ("karışım"), yalnızca birinde çizdiyse "belirsiz" (dünya rengi tesadüfen EE rengine denk gelmiş olabilir) → HATA;
 *   - {@code zaman} kutularında (parıltılı eşya, gerçek saate göre yanıp sönen satır) fark yalnızca listelenir.
 * Çıkış kodu: hata yoksa 0. Son satır "ÖZET: ..." (tum-surumler tablosu okur).
 */
public final class GorunusKarsilastir {
    /** Kanal başına bu kadar fark yok sayılır (aynı durumda bile gökyüzü titremesi 1–3 birim). */
    private static final int TOLERANCE = 16;

    public static void main(String[] args) throws IOException {
        File ref = new File(args[0]), now = new File(args[1]);
        String[] names = ref.list((d, n) -> n.endsWith(".png") && !n.endsWith(".kapali.png"));
        if (names == null || names.length == 0) {
            System.out.println("ÖZET: referans görüntüsü yok (" + ref + ")");
            System.exit(1);
        }
        Arrays.sort(names);
        int same = 0, explained = 0, differ = 0, missing = 0;
        for (String name : names) {
            String base = name.substring(0, name.length() - 4);
            File[] files = {new File(ref, name), new File(ref, base + ".kapali.png"), new File(now, name), new File(now, base + ".kapali.png")};
            if (!files[2].exists() || !files[1].exists() || !files[3].exists()) {
                System.out.printf("   %-30s eksik dosya (şimdiki ya da paneller kapalı eş görüntü)%n", name);
                missing++;
                continue;
            }
            BufferedImage onA = ImageIO.read(files[0]), offA = ImageIO.read(files[1]);
            BufferedImage onB = ImageIO.read(files[2]), offB = ImageIO.read(files[3]);
            if (!sameSize(onA, offA, onB, offB)) {
                System.out.printf("   %-30s FARKLI BOYUT%n", name);
                differ++;
                continue;
            }
            int gui = 1;
            boolean full = false;
            List<int[]> timed = new ArrayList<>(), ee = new ArrayList<>();
            for (File dir : new File[] {ref, now}) {
                File f = new File(dir, base + ".alanlar.txt");
                if (!f.exists()) continue;
                for (String line : Files.readAllLines(f.toPath())) {
                    String[] p = line.trim().split(" ");
                    if (p[0].equals("gui")) gui = Integer.parseInt(p[1]);
                    if (p[0].equals("tam")) full = true;
                    if (p[0].equals("zaman") || p[0].equals("ee")) {
                        (p[0].equals("ee") ? ee : timed).add(new int[] {Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                                Integer.parseInt(p[3]), Integer.parseInt(p[4])});
                    }
                }
            }
            int drawnDiff = 0, unclear = 0, world = 0, blend = 0, inTimed = 0, outsideEe = 0;
            int[] bad = null;
            for (int y = 0; y < onA.getHeight(); y++) {
                for (int x = 0; x < onA.getWidth(); x++) {
                    if (!differs(onA, onB, x, y)) continue;
                    if (!full && !inside(ee, x / gui, y / gui, 2)) {
                        outsideEe++;
                        continue;
                    }
                    if (inside(timed, x / gui, y / gui, 1)) {
                        inTimed++;
                        continue;
                    }
                    if (!differs(offA, offB, x, y)) {
                        drawnDiff++;
                        bad = grow(bad, x, y);
                        continue;
                    }
                    boolean eeA = differs(onA, offA, x, y), eeB = differs(onB, offB, x, y);
                    if (!eeA && !eeB) world++;
                    else if (eeA && eeB) blend++;
                    else {
                        unclear++;
                        bad = grow(bad, x, y);
                    }
                }
            }
            String notes = (inTimed > 0 ? ", zamana bağlı öğede " + inTimed + " px" : "")
                    + (blend > 0 ? ", saydam karışım (arkadaki dünya farklı) " + blend + " px" : "")
                    + (world > 0 ? ", yalnız dünya " + world + " px" : "")
                    + (outsideEe > 0 ? ", EE alanı dışında " + outsideEe + " px" : "");
            if (drawnDiff + unclear > 0) {
                System.out.printf("   %-30s FARK: EE'nin katkısı %d px farklı, %d px belirsiz (ekran x %d..%d, y %d..%d)%s%n",
                        name, drawnDiff, unclear, bad[0], bad[2], bad[1], bad[3], notes);
                differ++;
            } else if (notes.isEmpty()) {
                System.out.printf("   %-30s aynı%n", name);
                same++;
            } else {
                System.out.printf("   %-30s EE'nin katkısı aynı%s%n", name, notes);
                explained++;
            }
        }
        System.out.printf("ÖZET: %d/%d birebir aynı, %d görüntüde EE'nin katkısı aynı (fark EE dışında/zamana bağlı öğede), %d farklı, %d eksik%n",
                same, names.length, explained, differ, missing);
        System.exit(differ == 0 && missing == 0 ? 0 : 1);
    }

    private static boolean sameSize(BufferedImage... images) {
        for (BufferedImage i : images) {
            if (i.getWidth() != images[0].getWidth() || i.getHeight() != images[0].getHeight()) return false;
        }
        return true;
    }

    private static boolean differs(BufferedImage p, BufferedImage q, int x, int y) {
        int a = p.getRGB(x, y), b = q.getRGB(x, y);
        if (a == b) return false;
        int max = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            max = Math.max(max, Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)));
        }
        return max > TOLERANCE;
    }

    private static boolean inside(List<int[]> boxes, int x, int y, int pad) {
        for (int[] b : boxes) {
            if (x >= b[0] - pad && x < b[0] + b[2] + pad && y >= b[1] - pad && y < b[1] + b[3] + pad) return true;
        }
        return false;
    }

    private static int[] grow(int[] box, int x, int y) {
        if (box == null) return new int[] {x, y, x, y};
        box[0] = Math.min(box[0], x);
        box[1] = Math.min(box[1], y);
        box[2] = Math.max(box[2], x);
        box[3] = Math.max(box[3], y);
        return box;
    }
}
