#!/usr/bin/env bash
# Peluncur Maven: memakai `mvn` di PATH, atau instalasi Maven yang sudah ada
# di cache ~/.m2/wrapper/dists (dipakai mesin ini).
set -e

if command -v mvn >/dev/null 2>&1; then
    exec mvn "$@"
fi

MAVEN_BIN=""
for candidate in "$HOME"/.m2/wrapper/dists/apache-maven-*/**/bin/mvn "$HOME"/.m2/wrapper/dists/apache-maven-*/bin/mvn; do
    if [ -x "$candidate" ]; then
        MAVEN_BIN="$candidate"
        break
    fi
done

if [ -z "$MAVEN_BIN" ]; then
    echo "Maven tidak ditemukan." >&2
    echo "Pasang Maven (https://maven.apache.org/download.cgi) lalu jalankan: mvn spring-boot:run" >&2
    exit 1
fi

exec "$MAVEN_BIN" "$@"
