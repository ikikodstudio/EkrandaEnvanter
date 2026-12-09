#!/usr/bin/env bash
# build.sh ve test.sh tarafından "source" edilir: Java 25'i bulur ve JAVA_HOME'u ayarlar.
# Sistemdeki varsayılan Java'ya (17) dokunmaz; yalnızca bu betiklerin içinde geçerlidir.

java25_bul() {
    local aday
    if aday=$(/usr/libexec/java_home -v 25 2>/dev/null); then
        echo "$aday"; return 0
    fi
    for aday in "$HOME"/Library/Java/JavaVirtualMachines/jdk-25*/Contents/Home; do
        if [ -x "$aday/bin/java" ]; then echo "$aday"; return 0; fi
    done
    return 1
}

if ! JAVA_HOME=$(java25_bul); then
    echo "HATA: Java 25 bulunamadı. Kurulum adımları için PLAN.md §3'e bak." >&2
    exit 1
fi
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"

# Varsayılan düğüm (v0.1). v0.2'de "all" ile tüm düğümler derlenir.
VARSAYILAN_DUGUM="26.2-fabric"
