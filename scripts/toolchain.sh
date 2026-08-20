#!/usr/bin/env bash
# Gemeinsame Toolchain-Auflösung — wird von bootstrap.sh und build-app.sh
# eingebunden (`.`), nie selbst aufgerufen.
#
# Vorbild ist ../logbuch: das Projekt muss sich auf einer nackten Maschine bauen
# lassen, ohne systemweite Installation, aber alles, was schon brauchbar
# vorliegt, wird benutzt statt gedoppelt. Was fehlt, landet unter vendor/
# (gitignoriert) und sonst nirgends.
#
# Ein Unterschied zu logbuch: dort *ist* das Repo das Gradle-Projekt, hier liegt
# es unter android/ (das Repo ist ein repo-manifest-Verbund aus OsmAnd-Quellen,
# siehe manifest.xml). Deshalb ROOT und GRADLE_ROOT getrennt.
#
# Jeder Pfad ist aus der Umgebung überschreibbar:
#   VENDOR            wohin die vendored Toolchain kommt   (Standard: <repo>/vendor)
#   JAVA_HOME         JDK 17, exakt                        (Standard: System-JDK, sonst vendor)
#   ANDROID_HOME      Android SDK                          (Standard: local.properties, ~/Android/Sdk, sonst vendor)
#   GRADLE_USER_HOME  Gradle-Distribution + Cache          (Standard: ~/.gradle, sonst vendor)
#   ANDROID_SERIAL    Zielgerät, wenn mehrere hängen

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
GRADLE_ROOT="$ROOT/android"
VENDOR="${VENDOR:-$ROOT/vendor}"

# Angenagelte Versionen. Hier ändern, danach scripts/bootstrap.sh erneut laufen lassen.
#
# JDK 17 exakt, und das ist keine Vorliebe: android/app/build.gradle setzt
# jvmTarget 17, das Android-Gradle-Plugin steht auf 8.1.1, und der Gradle-Wrapper
# auf 8.1.1 — Gradle lernte Java 21 erst mit 8.5. Ein 21er JDK (das hier auf der
# Maschine liegt) bricht den Build beim Start ab.
JDK_MAJOR=17
ANDROID_PLATFORM="android-34"      # build.gradle: compile_sdk = 34
ANDROID_BUILD_TOOLS="34.0.0"       # passend zu compileSdk 34
CMDLINE_TOOLS_BUILD="16111833"     # commandlinetools-<os>-<build>_latest.zip, Revision 23.0

# Was gebaut, installiert und gestartet wird.
#
# Die applicationId ist de.karten.kompakt (android/app/build.gradle), nicht
# com.mudita.maps: dieser Build steht **neben** der vorinstallierten Maps-App,
# beide lassen sich gleichzeitig benutzen und vergleichen. Signiert wird mit
# android/keystores/debug.keystore, dem AOSP-Testschlüssel aus dem Repo
# (Alias system-debug) — für eine Nebeninstallation ist der Schlüssel egal.
GRADLE_TASK="assembleDebug"
# Der Dateiname der APK trägt die versionCode in Klammern (app/build.gradle
# benennt die Ausgabe um), deshalb wird nicht der Name festgehalten, sondern
# das Verzeichnis — build-app.sh sucht darin die jüngste APK.
APK_DIR="$GRADLE_ROOT/app/build/outputs/apk/debug"
APP_ID="de.karten.kompakt"
LAUNCH_ACTIVITY="net.osmand.plus.activities.MapActivity"
GRADLEW="$GRADLE_ROOT/gradlew"

case "$(uname -s)" in
  Darwin) TC_OS=mac ;;
  *)      TC_OS=linux ;;
esac
case "$(uname -m)" in
  arm64|aarch64) TC_ARCH=aarch64 ;;
  *)             TC_ARCH=x64 ;;
esac

# Hauptversion des JDK unter $1, oder nichts, wenn dort keines liegt.
jdk_major() {
  [ -x "$1/bin/javac" ] || return 1
  "$1/bin/java" -version 2>&1 | head -1 |
    sed -E 's/.*version "1\.([0-9]+).*/\1/; s/.*version "([0-9]+).*/\1/'
}

# Genau JDK 17. Ein explizites JAVA_HOME gewinnt, dann das vendored, dann was
# das System hat.
resolve_java_home() {
  local cand major
  for cand in "${JAVA_HOME:-}" "$VENDOR/jdk" \
              /usr/lib/jvm/java-${JDK_MAJOR}-openjdk-* /usr/lib/jvm/temurin-${JDK_MAJOR}-* \
              /usr/lib/jvm/openjdk-${JDK_MAJOR} \
              /Library/Java/JavaVirtualMachines/*/Contents/Home; do
    [ -n "$cand" ] && [ -d "$cand" ] || continue
    major="$(jdk_major "$cand" || true)"
    if [ "$major" = "$JDK_MAJOR" ]; then echo "$cand"; return 0; fi
  done
  if command -v javac >/dev/null 2>&1; then
    cand="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
    major="$(jdk_major "$cand" || true)"
    if [ "$major" = "$JDK_MAJOR" ]; then echo "$cand"; return 0; fi
  fi
  return 1
}

# Hat das SDK unter $1 alles, was der Build braucht?
sdk_complete() {
  [ -d "$1/platforms/$ANDROID_PLATFORM" ] &&
  [ -d "$1/build-tools/$ANDROID_BUILD_TOOLS" ] &&
  [ -x "$1/platform-tools/adb" ]
}

# sdk.dir aus einer vorhandenen local.properties (die schreibt auch Android Studio).
sdk_from_local_properties() {
  [ -f "$GRADLE_ROOT/local.properties" ] || return 1
  sed -nE 's/^[[:space:]]*sdk\.dir[[:space:]]*=[[:space:]]*(.+)$/\1/p' \
    "$GRADLE_ROOT/local.properties" | tail -1
}

# Erstes SDK, das vollständig ist; sonst dasjenige, in das bootstrap.sh
# nachinstalliert (ein vorhandenes vor dem vendored, damit nichts doppelt liegt).
resolve_android_home() {
  local cand first=""
  for cand in "${ANDROID_HOME:-}" "$(sdk_from_local_properties || true)" \
              "$HOME/Android/Sdk" "$HOME/Library/Android/sdk" "$VENDOR/android-sdk"; do
    [ -n "$cand" ] || continue
    [ -n "$first" ] || first="$cand"
    if sdk_complete "$cand"; then echo "$cand"; return 0; fi
  done
  echo "${first:-$VENDOR/android-sdk}"
}

export ANDROID_HOME="$(resolve_android_home)"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
SDKMANAGER="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
ADB="$ANDROID_HOME/platform-tools/adb"

# Gradle-Cache: der vorhandene, wenn es einen gibt. OsmAnd zieht mehrere
# Gigabyte an Abhängigkeiten — die gehören nicht zweimal auf die Platte.
if [ -z "${GRADLE_USER_HOME:-}" ]; then
  if [ -d "$HOME/.gradle" ]; then
    export GRADLE_USER_HOME="$HOME/.gradle"
  else
    export GRADLE_USER_HOME="$VENDOR/gradle-home"
  fi
fi
