#!/usr/bin/env bash
# Einmalige Einrichtung: alles, was der Build braucht, bereitstellen.
#
#   bash scripts/bootstrap.sh
#
# Idempotent — jederzeit erneut aufrufbar, erledigte Schritte werden
# übersprungen. Voraussetzung sind bash, curl, unzip/tar und ein paar Gigabyte
# Platz. Was schon auf der Maschine liegt (JDK 17, ein Android SDK, ~/.gradle),
# wird benutzt; was fehlt, landet unter vendor/ und kann durch Löschen von
# vendor/ zurückgesetzt werden.
#
# Einen Keystore legt dieses Skript nicht an: android/keystores/debug.keystore
# liegt im Repo und ist der Schlüssel, mit dem Mudita selbst signiert.
set -euo pipefail
. "$(dirname "$0")/toolchain.sh"

DL="$VENDOR/dl"

# ---------------------------------------------------------------- 1/4  JDK
echo "[1/4] JDK ${JDK_MAJOR}"
if JH="$(resolve_java_home)"; then
  echo "      benutze $JH ($(jdk_major "$JH"))"
else
  echo "      kein JDK ${JDK_MAJOR} gefunden, lade Temurin ${JDK_MAJOR} ($TC_OS/$TC_ARCH)"
  mkdir -p "$DL"
  url="https://api.adoptium.net/v3/binary/latest/${JDK_MAJOR}/ga/${TC_OS}/${TC_ARCH}/jdk/hotspot/normal/eclipse"
  curl -fsSL "$url" -o "$DL/jdk.tar.gz"
  rm -rf "$VENDOR/jdk" "$DL/jdk-x"
  mkdir -p "$DL/jdk-x"
  tar -xzf "$DL/jdk.tar.gz" -C "$DL/jdk-x"
  # Das Archiv hat ein einziges versioniertes Wurzelverzeichnis, macOS schachtelt tiefer.
  inner="$(find "$DL/jdk-x" -maxdepth 3 -type d -name bin -exec dirname {} \; | head -1)"
  mv "$inner" "$VENDOR/jdk"
  rm -rf "$DL/jdk-x" "$DL/jdk.tar.gz"
  JH="$VENDOR/jdk"
  echo "      installiert nach $JH ($(jdk_major "$JH"))"
fi
export JAVA_HOME="$JH"

if sdk_complete "$ANDROID_HOME"; then
  echo "[2/4] Android SDK vollständig: $ANDROID_HOME"
  echo "[3/4] Pakete schon da (${ANDROID_PLATFORM}, build-tools ${ANDROID_BUILD_TOOLS}, platform-tools)"
else
  # ----------------------------------------------- 2/4  SDK-Kommandozeilenwerkzeuge
  echo "[2/4] Android-SDK-Kommandozeilenwerkzeuge in $ANDROID_HOME"
  if [ -x "$SDKMANAGER" ]; then
    echo "      schon unter $ANDROID_HOME/cmdline-tools/latest"
  else
    mkdir -p "$DL"
    zip="$DL/cmdline-tools-${TC_OS}-${CMDLINE_TOOLS_BUILD}.zip"
    [ -f "$zip" ] || curl -fsSL \
      "https://dl.google.com/android/repository/commandlinetools-${TC_OS}-${CMDLINE_TOOLS_BUILD}_latest.zip" \
      -o "$zip"
    # sdkmanager besteht darauf, in cmdline-tools/latest/ zu liegen, sonst findet
    # es seine Nachbarverzeichnisse nicht.
    rm -rf "$DL/cmdline-x"
    unzip -q "$zip" -d "$DL/cmdline-x"
    mkdir -p "$ANDROID_HOME/cmdline-tools"
    rm -rf "$ANDROID_HOME/cmdline-tools/latest"
    mv "$DL/cmdline-x/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
    rm -rf "$DL/cmdline-x"
    echo "      installiert nach $ANDROID_HOME/cmdline-tools/latest"
  fi

  # ---------------------------------------------- 3/4  SDK-Pakete + Lizenzen
  echo "[3/4] SDK-Pakete (platform-tools, ${ANDROID_PLATFORM}, build-tools ${ANDROID_BUILD_TOOLS})"
  yes 2>/dev/null | "$SDKMANAGER" --sdk_root="$ANDROID_HOME" --licenses >/dev/null 2>&1 || true
  # sdkmanager malt seinen Fortschrittsbalken mit \r; an \r trennen und nur die
  # "Installing …"-Zeilen behalten, sonst ist das Protokoll unlesbar.
  "$SDKMANAGER" --sdk_root="$ANDROID_HOME" \
    "platform-tools" "platforms;${ANDROID_PLATFORM}" "build-tools;${ANDROID_BUILD_TOOLS}" \
    | tr '\r' '\n' | grep -E '^(Installing|Warning|Error)' | sed 's/^/      /' || true
  sdk_complete "$ANDROID_HOME" || {
    echo "      SDK weiterhin unvollständig — fehlt: " >&2
    [ -d "$ANDROID_HOME/platforms/$ANDROID_PLATFORM" ] || echo "        platforms/$ANDROID_PLATFORM" >&2
    [ -d "$ANDROID_HOME/build-tools/$ANDROID_BUILD_TOOLS" ] || echo "        build-tools/$ANDROID_BUILD_TOOLS" >&2
    [ -x "$ANDROID_HOME/platform-tools/adb" ] || echo "        platform-tools/adb" >&2
    exit 1
  }
fi

# ------------------------------------------------ 4/4  Gradle + local.properties
echo "[4/4] Gradle-Distribution (über den Wrapper) + local.properties"
echo "sdk.dir=$ANDROID_HOME" > "$GRADLE_ROOT/local.properties"
"$GRADLEW" -p "$GRADLE_ROOT" --version | grep -E '^(Gradle|Launcher JVM)' | sed 's/^/      /'

cat <<EOT

Fertig. Bauen, installieren und starten:

    bash scripts/build-app.sh

Toolchain:
    JAVA_HOME        $JAVA_HOME
    ANDROID_HOME     $ANDROID_HOME
    GRADLE_USER_HOME $GRADLE_USER_HOME
EOT
