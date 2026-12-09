#!/usr/bin/env bash
# Denetimler ve testler. Gerçek Minecraft klasörüne ASLA dokunmaz; istemci yalnızca ./run içinde çalışır.
#   ./test.sh          → dil dosyası + sabit metin denetimi, JUnit, derleme
#   ./test.sh client   → geliştirme istemcisini açar (gradlew runClient, çalışma klasörü ./run)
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

case "$kip" in
    check)
        dil_denetimi
        sabit_metin_denetimi
        echo "==> JUnit testleri ve derleme ($dugum)"
        ./gradlew ":$dugum:test" ":$dugum:build"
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
    *)
        echo "Kullanım: ./test.sh [check|client] [düğüm]" >&2
        exit 2
        ;;
esac
