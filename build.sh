#!/usr/bin/env bash
# Mod jar'ını derler ve dist/ klasörüne koyar. Jar'ı mods klasörüne kendin kopyalarsın.
#   ./build.sh            → varsayılan düğüm (26.2-fabric)
#   ./build.sh 26.2-fabric → belirli düğüm
#   ./build.sh all        → tüm düğümler (v0.2)
set -euo pipefail
cd "$(dirname "$0")"
source scripts/ortam.sh

hedef="${1:-$VARSAYILAN_DUGUM}"
rm -rf dist
if [ "$hedef" = "all" ]; then
    ./gradlew build collectJar
else
    ./gradlew ":$hedef:build" ":$hedef:collectJar"
fi

# Release'e eklenecek özet dosyası; elle yazılmaz, her derlemede jar'lardan üretilir
if command -v sha256sum >/dev/null; then
    (cd dist && sha256sum *.jar > SHA256SUMS.txt)
else
    (cd dist && shasum -a 256 *.jar > SHA256SUMS.txt)
fi

echo
echo "Hazır jar(lar):"
ls -1 dist/*.jar
echo "SHA-256 özetleri: dist/SHA256SUMS.txt"
