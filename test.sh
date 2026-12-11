#!/usr/bin/env bash
# Denetimler ve testler. Gerçek Minecraft klasörüne ASLA dokunmaz; istemci yalnızca ./run içinde çalışır.
#   ./test.sh          → dil dosyası + sabit metin denetimi, JUnit, derleme
#   ./test.sh client   → geliştirme istemcisini açar (gradlew runClient, çalışma klasörü ./run)
#   ./test.sh gametest [düğüm] → otomatik istemci testi + ekran görüntüleri (build/ekran-goruntuleri/<düğüm>/)
#   ./test.sh gametest-max <düğüm> → aynı test, grubun jar'ı grubun EN YÜKSEK Minecraft sürümünde
set -euo pipefail
cd "$(dirname "$0")"
source scripts/ortam.sh

kip="${1:-check}"
dugum="${2:-$VARSAYILAN_DUGUM}"
LANG_DIR="src/main/resources/assets/ekrandaenvanter/lang"

dil_denetimi() {
    echo "==> Dil dosyaları: tr_tr ve en_us anahtarları aynı mı?"
    python3 -I - "$LANG_DIR/tr_tr.json" "$LANG_DIR/en_us.json" <<'PY'
import json, sys
tr, en = (json.load(open(p, encoding="utf-8")) for p in sys.argv[1:3])
eksik_en, eksik_tr = sorted(set(tr) - set(en)), sorted(set(en) - set(tr))
bos = sorted(k for d in (tr, en) for k, v in d.items() if not str(v).strip())
for ad, liste in (("en_us'ta eksik", eksik_en), ("tr_tr'de eksik", eksik_tr), ("boş değer", bos)):
    for k in liste:
        print(f"   {ad}: {k}")
if eksik_en or eksik_tr or bos:
    sys.exit(1)
print(f"   tamam ({len(tr)} anahtar)")
PY
}

sabit_metin_denetimi() {
    echo "==> Kodda oyuncuya görünen sabit metin var mı? (Component.literal(\"...harf...\"))"
    # Bilinçli istisna gerekirse satır sonuna şu yorum eklenir:  // metin-denetimi: izinli
    if grep -rnE 'Component\.literal\("[^"]*[[:alpha:]]' src/main/java | grep -v 'metin-denetimi: izinli'; then
        echo "   HATA: yukarıdaki metinler dil dosyasına taşınmalı (Component.translatable)." >&2
        exit 1
    fi
    echo "   tamam"
}

kisisel_yol_denetimi() {
    echo "==> Depo dosyalarında kişisel yol var mı? (mutlak kullanıcı klasörü yolu, kullanıcı adı, ev klasörü)"
    # Git'e girecek bütün metin dosyaları (izlenen + yeni, .gitignore dışı). "~/..." serbesttir (kullanıcı adı içermez).
    python3 -I - "$(id -un)" "$HOME" <<'PY'
import re, subprocess, sys
kullanici, ev = sys.argv[1], sys.argv[2]
# Desenler parça parça yazılır ki bu betik kendini yakalamasın
desenler = [
    ("macOS kullanıcı klasörü", re.compile("/" + "Users/[^/\\s`'\")]+")),
    ("Linux ev klasörü", re.compile("/" + "home/[a-z_][a-z0-9_-]*")),
    ("Windows kullanıcı klasörü", re.compile("[A-Za-z]:\\\\" + "Users\\\\", re.I)),
]
sabitler = [("ev klasörü", ev)] if len(ev) > 1 else []
if len(kullanici) >= 4:
    sabitler.append(("kullanıcı adı", kullanici))
hata = 0
sys.stdout.reconfigure(line_buffering=True)
dosyalar = subprocess.run(["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
                          capture_output=True, check=True).stdout.decode("utf-8").split("\0")
if len(dosyalar) < 10:
    print("   HATA: dosya listesi alınamadı", file=sys.stderr)
    sys.exit(1)
for yol in dosyalar:
    if not yol:
        continue
    try:
        veri = open(yol, "rb").read()
    except OSError:
        continue  # silinmiş ama henüz commit edilmemiş dosya
    if b"\0" in veri[:8000]:
        continue  # ikili dosya (png, jar)
    metin = veri.decode("utf-8", "replace")
    for no, satir in enumerate(metin.splitlines(), 1):
        bulunan = [ad for ad, d in desenler if d.search(satir)] + [ad for ad, v in sabitler if v in satir]
        for ad in bulunan:
            print(f"   {yol}:{no}: {ad}")
            hata += 1
if hata:
    print("   HATA: depo dosyalarına mutlak/kişisel yol yazma; depo köküne göreli yol ya da ~/ kullan.", file=sys.stderr)
    sys.exit(1)
print("   tamam")
PY
}

case "$kip" in
    check)
        dil_denetimi
        sabit_metin_denetimi
        kisisel_yol_denetimi
        echo "==> JUnit testleri ve derleme ($dugum)"
        ./gradlew ":$dugum:test" ":$dugum:build" ":$dugum:compileGametestJava"
        echo "==> Test özeti"
        python3 -I - versions/"$dugum"/build/test-results/test <<'PY'
import glob, sys, xml.etree.ElementTree as ET
t = f = 0
for p in glob.glob(sys.argv[1] + "/*.xml"):
    r = ET.parse(p).getroot()
    t += int(r.get("tests")); f += int(r.get("failures")) + int(r.get("errors"))
print(f"   {t} test, {f} hata")
PY
        echo
        echo "TÜM DENETİMLER GEÇTİ"
        ;;
    client)
        # Geliştirme istemcisi projedeki ./run klasörünü kullanır; ilk açılışta dili Türkçe yap.
        mkdir -p run
        [ -f run/options.txt ] || echo "lang:tr_tr" > run/options.txt
        ./gradlew ":$dugum:runClient"
        ;;
    gametest)
        # Otomatik istemci testi: geçici test dünyası build/run/clientGameTest altında kurulur ve silinir.
        # Oyun penceresi birkaç saniye görünür; ekran görüntülerini oyun kendisi dosyaya yazar.
        ./gradlew ":$dugum:runClientGameTest"
        hedef="build/ekran-goruntuleri/$dugum"
        rm -rf "$hedef" && mkdir -p "$hedef"
        cp versions/"$dugum"/build/run/clientGameTest/screenshots/*.png "$hedef"/ 2>/dev/null || true
        echo
        echo "Ekran görüntüleri:"
        ls -1 "$PWD/$hedef"/*.png 2>/dev/null || echo "   (bulunamadı)"
        ;;
    gametest-max)
        # Grubun dağıtılacak jar'ını (en düşük sürüme karşı derlenmiş) grubun EN YÜKSEK sürümünde dener.
        # stonecutter.properties.toml: [düğüm] test.max_mc ve test.max_fabric_api. Geçici "<düğüm>-max" düğümü
        # yalnızca bu komut sırasında vardır (settings.gradle.kts).
        read -r max_mc max_api < <(python3 -I - "$dugum" <<'PY'
import sys, tomllib
bolum = tomllib.load(open("stonecutter.properties.toml", "rb")).get(sys.argv[1], {})
test = bolum.get("test", {})
if "max_mc" not in test or "max_fabric_api" not in test:
    sys.exit(f"HATA: [{sys.argv[1]}] bölümünde test.max_mc / test.max_fabric_api yok (grubun tek sürümü mü?)")
print(test["max_mc"], test["max_fabric_api"])
PY
        )
        echo "==> $dugum jar'ı, Minecraft $max_mc üzerinde (Fabric API $max_api)"
        # Eski adlı jar kalmasın (jar adı sürüm aralığını taşır; -max düğümü klasörde tek jar bekler)
        rm -rf versions/"$dugum"/build/libs
        ./gradlew ":$dugum:build"
        # Yapılandırma, az önce derlenen jar'ı okur: önbelleğe alınmış yapılandırma kullanılmasın
        ./gradlew --no-configuration-cache -Pekranda.maxOf="$dugum" -Pekranda.maxMc="$max_mc" \
            -Pekranda.maxFabricApi="$max_api" ":$dugum-max:runClientGameTest"
        hedef="build/ekran-goruntuleri/$dugum-max-$max_mc"
        rm -rf "$hedef" && mkdir -p "$hedef"
        cp versions/"$dugum"-max/build/run/clientGameTest/screenshots/*.png "$hedef"/ 2>/dev/null || true
        echo
        echo "Ekran görüntüleri:"
        ls -1 "$PWD/$hedef"/*.png 2>/dev/null || echo "   (bulunamadı)"
        ;;
    *)
        echo "Kullanım: ./test.sh [check|client|gametest|gametest-max] [düğüm]" >&2
        exit 2
        ;;
esac
