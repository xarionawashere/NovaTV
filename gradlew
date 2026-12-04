#!/usr/bin/env sh
# Lightweight bootstrap for environments where the Gradle Wrapper JAR is not included.
# Downloads the pinned Gradle distribution once, then delegates all arguments to it.
set -eu

GRADLE_VERSION="8.9"
BASE_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/nova-bootstrap"
GRADLE_HOME="$BASE_DIR/gradle-$GRADLE_VERSION"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    if ! command -v unzip >/dev/null 2>&1; then
        echo "Hata: Gradle arşivini açmak için unzip gerekli." >&2
        exit 1
    fi
    mkdir -p "$BASE_DIR"
    ZIP_PATH="$BASE_DIR/gradle-$GRADLE_VERSION-bin.zip"
    URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"

    echo "Gradle $GRADLE_VERSION bulunamadı; ilk kullanım için indiriliyor..."
    if command -v curl >/dev/null 2>&1; then
        curl --fail --location --retry 2 --output "$ZIP_PATH" "$URL"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$ZIP_PATH" "$URL"
    else
        echo "Hata: Gradle'ı indirmek için curl veya wget gerekli." >&2
        exit 1
    fi

    unzip -q -o "$ZIP_PATH" -d "$BASE_DIR"
    rm -f "$ZIP_PATH"
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
