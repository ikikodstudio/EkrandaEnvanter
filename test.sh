#!/usr/bin/env bash
# Denetimler ve testler. Gerçek Minecraft klasörüne ASLA dokunmaz; istemci yalnızca ./run içinde çalışır.
#   ./test.sh          → dil dosyası + sabit metin + kişisel yol + yan-modlar denetimi, JUnit, derleme
#   ./test.sh client   → geliştirme istemcisini açar (gradlew runClient, çalışma klasörü ./run)
#   ./test.sh gametest [düğüm] → otomatik istemci testi + ekran görüntüleri (build/ekran-goruntuleri/<düğüm>/)
#   ./test.sh gametest-birlikte [düğüm] → aynı test, Ekranda Büyüler 0.2.0'ın o sürüm jar'ı yüklüyken
#       (jar ../EkrandaBuyuler/dist/'ten YALNIZCA OKUNUR; EKRANDA_BUYULER_JAR = jar dosyası ya da EKRANDA_BUYULER_DIR =
#       proje klasörü ile değiştirilebilir; git'e girmeyen yan-modlar/'a kopyalanır)
#   ./test.sh gametest-max <düğüm> [birlikte] → grubun dağıtılacak jar'ı grubun EN YÜKSEK Minecraft sürümünde
#   ./test.sh gorunus <düğüm> → v0.2.0 jar'ı ile şimdiki jar aynı oyun testinde; görüntüler piksel piksel karşılaştırılır
#   ./test.sh tum-surumler → bütün düğümlerde check + gametest + max + birlikte + max+birlikte + görünüş, özet tablosu
# Her oyun testinde ön plandaki uygulama saniyede bir okunur (lsappinfo, izin gerektirmez); test penceresi öne
# gelirse çıktıda ve özette uyarı yazılır.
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

yan_modlar_denetimi() {
    echo "==> yan-modlar/ git'e girmiyor mu? (başka modların jar'ları; depo herkese açık)"
    if ! git check-ignore -q yan-modlar/deneme.jar; then
        echo "   HATA: yan-modlar/ .gitignore'da değil" >&2
        exit 1
    fi
    local girenler
    girenler="$(git ls-files --cached --others --exclude-standard -- yan-modlar)"
    if [ -n "$girenler" ]; then
        echo "$girenler" | sed 's/^/   /'
        echo "   HATA: yan-modlar/ içinden git'e dosya giriyor" >&2
        exit 1
    fi
    echo "   tamam"
}

# toml_oku <düğüm> <anahtar>: stonecutter.properties.toml'dan düğüme özel değer (yoksa boş)
toml_oku() {
    python3 -I -c '
import sys, tomllib
d = tomllib.load(open("stonecutter.properties.toml", "rb")).get(sys.argv[1], {})
for k in sys.argv[2].split("."):
    d = d.get(k, {}) if isinstance(d, dict) else {}
print(d if isinstance(d, str) else "")
' "$1" "$2"
}

# Bütün düğümler, toml'daki sırayla (1.21 → 26.4)
tum_dugumler() {
    python3 -I -c '
import tomllib
t = tomllib.load(open("stonecutter.properties.toml", "rb"))
print(" ".join(k for k, v in t.items() if isinstance(v, dict) and k.endswith("-fabric")))
'
}

# Test penceresi öne geldi mi? Ön plandaki uygulamanın süreci oyun testiyse (geliştirme başlatıcısı) kaydedilir.
ODAK_PID=""
ODAK_DOSYA=""
odak_izle_basla() {
    ODAK_DOSYA="build/odak/$1.txt"
    mkdir -p build/odak && : > "$ODAK_DOSYA"
    command -v lsappinfo >/dev/null || return 0
    (
        while true; do
            pid=$(lsappinfo info -only pid "$(lsappinfo front 2>/dev/null)" 2>/dev/null \
                | grep -oE 'pid ?= ?[0-9]+' | grep -oE '[0-9]+' | head -n 1 || true)
            if [ -n "$pid" ] && ps -o command= -p "$pid" 2>/dev/null | grep -qE 'fabric[.]client[.]gametest'; then
                date '+%H:%M:%S' >> "$ODAK_DOSYA"
            fi
            sleep 1
        done
    ) &
    ODAK_PID=$!
}
odak_izle_bitir() {
    if [ -n "$ODAK_PID" ]; then
        kill "$ODAK_PID" 2>/dev/null || true
        wait "$ODAK_PID" 2>/dev/null || true
    fi
    ODAK_PID=""
    if [ -s "$ODAK_DOSYA" ]; then
        echo "Pencere odağı: UYARI — test penceresi öne geldi ($(wc -l < "$ODAK_DOSYA" | tr -d ' ') sn, ilk $(head -n 1 "$ODAK_DOSYA"))"
    else
        echo "Pencere odağı: test penceresi öne gelmedi"
    fi
}
trap '[ -n "$ODAK_PID" ] && kill "$ODAK_PID" 2>/dev/null; true' EXIT

# oyun_testi <gradle projesi> <görüntü klasörü adı> [gradle argümanları...]
# Geçici test dünyası versions/<proje>/build/run/clientGameTest altında kurulur ve silinir. Oyun penceresi birkaç
# saniye görünür (öne gelmez); ekran görüntülerini oyun kendisi dosyaya yazar (ekran izni gerekmez).
oyun_testi() {
    local proje="$1" ad="$2"
    shift 2
    local calisma="versions/$proje/build/run/clientGameTest" durum=0
    odak_izle_basla "$ad"
    ./gradlew "$@" ":$proje:runClientGameTest" || durum=$?
    echo
    odak_izle_bitir
    local hedef="build/ekran-goruntuleri/$ad"
    rm -rf "$hedef" && mkdir -p "$hedef"
    cp "$calisma"/screenshots/*.png "$hedef"/ 2>/dev/null || true
    cp "$calisma"/screenshots/*.alanlar.txt "$hedef"/ 2>/dev/null || true  # ./test.sh gorunus için
    echo "Çizilen alanlar (ObjectShare):"
    grep -ho '\[cizilen\].*' "$calisma"/logs/latest.log 2>/dev/null | sed 's/^/   /' || echo "   (bulunamadı)"
    echo "Ekran görüntüleri: $hedef/ ($(ls -1 "$hedef"/*.png 2>/dev/null | wc -l | tr -d ' ') dosya)"
    return $durum
}

# Ekranda Büyüler 0.2.0'ın düğüme uyan jar'ını yan-modlar/'a koyar. EB klasörüne hiçbir şey yazılmaz (yalnızca okunur).
# eb_jar_hazirla <düğüm> [max]: max ile grubun en yüksek sürümünü kapsayan jar (test.max_eb_title, yoksa test.eb_title)
eb_jar_hazirla() {
    local baslik jar="${EKRANDA_BUYULER_JAR:-}"
    baslik="$(toml_oku "$1" test.eb_title)"
    if [ "${2:-}" = max ] && [ -n "$(toml_oku "$1" test.max_eb_title)" ]; then baslik="$(toml_oku "$1" test.max_eb_title)"; fi
    if [ -z "$jar" ]; then
        jar="${EKRANDA_BUYULER_DIR:-../EkrandaBuyuler}/dist/ekrandabuyuler-0.2.0+mc$baslik.jar"
    fi
    if [ ! -f "$jar" ]; then
        echo "HATA: Ekranda Büyüler jar'ı bulunamadı (0.2.0+mc$baslik). EKRANDA_BUYULER_JAR ya da EKRANDA_BUYULER_DIR ver." >&2
        return 1
    fi
    mkdir -p yan-modlar && rm -f yan-modlar/*.jar
    cp "$jar" yan-modlar/
    echo "==> Yan mod: $(basename "$jar")"
}

check_calistir() {
    dil_denetimi
    sabit_metin_denetimi
    kisisel_yol_denetimi
    yan_modlar_denetimi
    echo "==> JUnit testleri ve derleme ($1)"
    ./gradlew ":$1:test" ":$1:build" ":$1:compileGametestJava"
    echo "==> Test özeti"
    python3 -I -c '
import glob, sys, xml.etree.ElementTree as ET
t = f = 0
for p in glob.glob(sys.argv[1] + "/*.xml"):
    r = ET.parse(p).getroot()
    t += int(r.get("tests")); f += int(r.get("failures")) + int(r.get("errors"))
print(f"   {t} test, {f} hata")
' versions/"$1"/build/test-results/test
}

# gametest_max <düğüm> [birlikte]; grubun en yüksek sürümü tanımlı değilse çıkış 2 (özet "—")
gametest_max() {
    local d="$1" ek="${2:-}" max_mc max_api
    max_mc="$(toml_oku "$d" test.max_mc)"
    max_api="$(toml_oku "$d" test.max_fabric_api)"
    if [ -z "$max_mc" ] || [ -z "$max_api" ]; then
        echo "[$d] bölümünde test.max_mc / test.max_fabric_api yok (karartılmamış tek sürümlü grup): atlandı" >&2
        return 2
    fi
    local args=(--no-configuration-cache -Pekranda.maxOf="$d" -Pekranda.maxMc="$max_mc" -Pekranda.maxFabricApi="$max_api")
    local ad="$d-max"
    case "$ek" in
        birlikte) eb_jar_hazirla "$d" max || return 1; args+=(-Pekranda.yanModlar=true); ad="$d-max-birlikte" ;;
        "") ;;
        *) echo "HATA: bilinmeyen ek: $ek (birlikte)" >&2; return 2 ;;
    esac
    echo "==> $d jar'ı, Minecraft $max_mc üzerinde (Fabric API $max_api) ${ek:+[$ek]}"
    # Eski adlı jar kalmasın (jar adı sürüm aralığını taşır; -max düğümü klasörde tek jar bekler)
    rm -rf versions/"$d"/build/libs
    ./gradlew ":$d:build"
    # Yapılandırma az önce derlenen jar'ı okur: önbelleğe alınmış yapılandırma kullanılmasın (--no-configuration-cache)
    oyun_testi "$d-max" "$ad" "${args[@]}"
}

# v0.2.0 jar'ları (karşılaştırma için): dist/'ten bir kez build/referans-v0.2.0/'a kopyalanır, SHA-256 denetlenir
REFERANS="build/referans-v0.2.0"
referans_hazirla() {
    if [ ! -f "$REFERANS/SHA256SUMS.txt" ]; then
        if ! grep -q 'ekrandaenvanter-0\.2\.0+' dist/SHA256SUMS.txt 2>/dev/null; then
            echo "HATA: dist/ içinde v0.2.0 jar'ları yok; $REFERANS/ içine v0.2.0 jar'larını ve SHA256SUMS.txt'yi koy." >&2
            return 1
        fi
        mkdir -p "$REFERANS"
        cp dist/ekrandaenvanter-0.2.0+*.jar dist/SHA256SUMS.txt "$REFERANS"/
    fi
    (cd "$REFERANS" && shasum -a 256 -c SHA256SUMS.txt --quiet) || { echo "HATA: v0.2.0 jar'larının SHA-256'sı tutmuyor" >&2; return 1; }
}

# gorunus <düğüm>: v0.2.0 jar'ı ile şimdiki jar aynı yoldan (jar'ı yükleyen "-max" düğümü, düğümün kendi Minecraft
# sürümünde, yeni ObjectShare testi hariç aynı testler) çalıştırılır; ekran görüntüleri piksel piksel karşılaştırılır.
# Bu kipte her görüntünün aynı karede paneller kapalı eşi de çekilir; karşılaştırma EE'nin görüntüye katkısını
# (açık ↔ kapalı) iki sürüm arasında karşılaştırır, arkadaki dünyanın gerçek zamana bağlı farkları düşer
# (kural: scripts/GorunusKarsilastir.java).
gorunus() {
    local d="$1" mc api eski yeni
    referans_hazirla || return 1
    mc="${d%-fabric}"
    api="$(toml_oku "$d" deps.fabric_api)"
    eski="$REFERANS/ekrandaenvanter-0.2.0+mc$(toml_oku "$d" mod.mc_title).jar"
    [ -f "$eski" ] || { echo "HATA: $eski yok" >&2; return 1; }
    rm -rf versions/"$d"/build/libs
    ./gradlew ":$d:build" || return 1
    yeni="$(ls -1 versions/"$d"/build/libs/*.jar | grep -v -- '-sources\.jar$' | head -n 1)"
    local tur jar
    for tur in v0.2.0 simdiki; do
        [ "$tur" = simdiki ] && jar="$yeni" || jar="$eski"
        echo "==> $d, Minecraft $mc: $(basename "$jar") ($tur)"
        oyun_testi "$d-max" "$d-gorunus-$tur" --no-configuration-cache -Pekranda.maxOf="$d" -Pekranda.maxMc="$mc" \
            -Pekranda.maxFabricApi="$api" -Pekranda.modJar="$PWD/$jar" -Pekranda.gorunus=true || return 1
    done
    echo "==> Görüntü karşılaştırması: v0.2.0 ↔ şimdiki"
    "$JAVA_HOME/bin/java" scripts/GorunusKarsilastir.java "build/ekran-goruntuleri/$d-gorunus-v0.2.0" \
        "build/ekran-goruntuleri/$d-gorunus-simdiki"
}

# tum_surumler: her adım ayrı günlüğe yazılır; biri kalsa da sonrakiler sürer. Özet: build/tum-surumler/ozet.md
tum_surumler() {
    local kok="build/tum-surumler"
    rm -rf "$kok" && mkdir -p "$kok"
    local ozet="$kok/ozet.md"
    {
        echo "| Düğüm | Minecraft | Jar | check | gametest | max | birlikte | max+birlikte | görünüş (v0.2.0) | Pencere öne geldi |"
        echo "|---|---|---|---|---|---|---|---|---|---|"
    } > "$ozet"
    adim() {  # adim <düğüm> <ad> <test.sh argümanları...> → geçti / KALDI / — (atlandı)
        local d="$1" a="$2" kod=0
        shift 2
        echo "==> [$d] $a" >&2
        "$0" "$@" > "$kok/$d-$a.log" 2>&1 || kod=$?
        case "$kod" in 0) echo "geçti" ;; 2) echo "—" ;; *) echo "KALDI" ;; esac
    }
    local d c g m b mb gr odak jar
    for d in $(tum_dugumler); do
        rm -rf versions/"$d"/build/libs  # eski adlı jar kalmasın
        c=$(adim "$d" check check "$d")
        jar=$(ls -1 versions/"$d"/build/libs/*.jar 2>/dev/null | grep -v -- '-sources\.jar$' | head -n 1 | xargs -n 1 basename 2>/dev/null || true)
        g=$(adim "$d" gametest gametest "$d")
        gr=$(adim "$d" gorunus gorunus "$d")
        [ "$gr" = geçti ] && gr="aynı" || gr="$gr ($(grep -ho 'ÖZET.*' "$kok/$d-gorunus.log" 2>/dev/null | tail -n 1))"
        m=$(adim "$d" max gametest-max "$d")
        b=$(adim "$d" birlikte gametest-birlikte "$d")
        mb=$(adim "$d" max-birlikte gametest-max "$d" birlikte)
        odak=$(cat "$kok/$d"-*.log | grep -c 'test penceresi öne geldi' || true)
        echo "| $d | $(toml_oku "$d" mod.mc_title) | ${jar:-?} | $c | $g | $m | $b | $mb | $gr | $([ "$odak" = 0 ] && echo hayır || echo "EVET ($odak test)") |" >> "$ozet"
    done
    echo
    cat "$ozet"
    echo
    echo "Günlükler: $kok/"
    ! grep -q 'KALDI' "$ozet"
}

case "$kip" in
    check)
        check_calistir "$dugum"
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
        oyun_testi "$dugum" "$dugum"
        ;;
    gametest-birlikte)
        # Ekranda Büyüler 0.2.0 yalnızca yan-modlar/ üzerinden oyun testine eklenir; gerçek Minecraft klasörüne dokunulmaz
        eb_jar_hazirla "$dugum"
        oyun_testi "$dugum" "$dugum-birlikte" -Pekranda.yanModlar=true
        ;;
    gametest-max)
        [ -n "${2:-}" ] || { echo "Kullanım: ./test.sh gametest-max <düğüm> [birlikte]" >&2; exit 2; }
        gametest_max "$2" "${3:-}"
        ;;
    gorunus)
        [ -n "${2:-}" ] || { echo "Kullanım: ./test.sh gorunus <düğüm>" >&2; exit 2; }
        gorunus "$2"
        ;;
    tum-surumler)
        tum_surumler
        ;;
    *)
        echo "Kullanım: ./test.sh [check|client|gametest|gametest-birlikte|gametest-max|gorunus|tum-surumler] [düğüm]" >&2
        exit 2
        ;;
esac
