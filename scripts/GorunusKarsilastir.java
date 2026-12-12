import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import javax.imageio.ImageIO;

/**
 * ./test.sh gorunus: iki klasördeki aynı adlı PNG görüntülerini piksel piksel karşılaştırır (v0.2.0 ↔ şimdiki).
 * Kullanım: java scripts/GorunusKarsilastir.java <referans klasörü> <şimdiki klasör>
 * Çıkış kodu: hepsi aynıysa 0, farklı görüntü varsa 1. Son satır "ÖZET: ..." (tum-surumler tablosu okur).
 */
public final class GorunusKarsilastir {
    /** Kanal başına bu farkın altı "aynı" sayılmaz ama ayrıca raporlanır (gökyüzü titremesi). */
    private static final int TOLERANCE = 16;

    public static void main(String[] args) throws IOException {
        File ref = new File(args[0]), now = new File(args[1]);
        String[] names = ref.list((d, n) -> n.endsWith(".png"));
        if (names == null || names.length == 0) {
            System.out.println("ÖZET: referans görüntüsü yok (" + ref + ")");
            System.exit(1);
        }
        Arrays.sort(names);
        int same = 0, compared = 0, differ = 0, missing = 0;
        for (String name : names) {
            File a = new File(ref, name), b = new File(now, name);
            if (!b.exists()) {
                System.out.printf("   %-40s şimdikinde yok%n", name);
                missing++;
                continue;
            }
            compared++;
            BufferedImage ia = ImageIO.read(a), ib = ImageIO.read(b);
            if (ia.getWidth() != ib.getWidth() || ia.getHeight() != ib.getHeight()) {
                System.out.printf("   %-40s FARKLI BOYUT %dx%d ↔ %dx%d%n", name, ia.getWidth(), ia.getHeight(), ib.getWidth(), ib.getHeight());
                differ++;
                continue;
            }
            int exact = 0, big = 0, minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
            for (int y = 0; y < ia.getHeight(); y++) {
                for (int x = 0; x < ia.getWidth(); x++) {
                    int p = ia.getRGB(x, y), q = ib.getRGB(x, y);
                    if (p == q) continue;
                    exact++;
                    if (channelDiff(p, q) <= TOLERANCE) continue;
                    big++;
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
            if (exact == 0) {
                System.out.printf("   %-40s aynı%n", name);
                same++;
            } else if (big == 0) {
                System.out.printf("   %-40s %d pikselde küçük fark (≤%d, titreme)%n", name, exact, TOLERANCE);
                same++;
            } else {
                System.out.printf("   %-40s FARK: %d piksel (ekran x %d..%d, y %d..%d)%n", name, big, minX, maxX, minY, maxY);
                differ++;
            }
        }
        System.out.printf("ÖZET: %d/%d aynı, %d farklı, %d eksik%n", same, compared, differ, missing);
        System.exit(differ == 0 && missing == 0 ? 0 : 1);
    }

    private static int channelDiff(int p, int q) {
        int max = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            max = Math.max(max, Math.abs(((p >> shift) & 0xFF) - ((q >> shift) & 0xFF)));
        }
        return max;
    }
}
