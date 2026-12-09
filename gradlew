#!/bin/sh
#
# Simple Screen Lock - Gradle launcher.
#
# This keeps the repository free of binary files: instead of gradle-wrapper.jar
# it downloads the Gradle distribution named in gradle/wrapper/gradle-wrapper.properties,
# caches it in GRADLE_USER_HOME, and runs it.
#
set -eu

GRADLE_VERSION="8.7"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DIST_DIR="$GRADLE_USER_HOME/wrapper/dists"
DIST_ZIP="$DIST_DIR/gradle-$GRADLE_VERSION-bin.zip"
GRADLE_BIN="$DIST_DIR/gradle-$GRADLE_VERSION/bin/gradle"

if [ ! -x "$GRADLE_BIN" ]; then
    mkdir -p "$DIST_DIR"
    if [ ! -f "$DIST_ZIP" ]; then
        echo "Downloading Gradle $GRADLE_VERSION ..."
        curl -fsSL -o "$DIST_ZIP" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    fi
    echo "Unpacking Gradle $GRADLE_VERSION ..."
    (cd "$DIST_DIR" && unzip -q -o "gradle-$GRADLE_VERSION-bin.zip")
fi

exec "$GRADLE_BIN" "$@"
