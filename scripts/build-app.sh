#!/usr/bin/env bash
# Die App bauen, aufs Kompakt installieren und starten.
#
#   bash scripts/build-app.sh              # bauen, installieren, starten
#   bash scripts/build-app.sh --no-install # nur bauen
#   bash scripts/build-app.sh --schnell    # minifiziert (R8)
#   ANDROID_SERIAL=<serial> bash scripts/build-app.sh
#
# Weitere Argumente gehen an Gradle durch, z. B. --offline oder --rerun-tasks.
# Die Toolchain (JDK, Android SDK, Gradle) löst scripts/toolchain.sh auf; was
# fehlt, installiert scripts/bootstrap.sh beim ersten Lauf unter vendor/.
set -euo pipefail
. "$(dirname "$0")/toolchain.sh"

INSTALL=1
GRADLE_ARGS=()
for arg in "$@"; do
  case "$arg" in
    --no-install) INSTALL=0 ;;
    --schnell|--release)
      GRADLE_TASK="assembleRelease"
      APK_DIR="$GRADLE_ROOT/app/build/outputs/apk/release"
      ;;
    *) GRADLE_ARGS+=("$arg") ;;
  esac
done

# Erster Lauf (oder gelöschtes vendor/): Toolchain vor dem Bauen einrichten.
if ! sdk_complete "$ANDROID_HOME"; then
  echo "(Toolchain unvollständig — scripts/bootstrap.sh läuft zuerst)"
  bash "$ROOT/scripts/bootstrap.sh"
fi
if ! JAVA_HOME="$(resolve_java_home)"; then
  echo "kein JDK ${JDK_MAJOR} gefunden (AGP 8.1.1 und Gradle 8.1.1 verlangen genau diese) —" >&2
  echo "einmal ausführen: bash scripts/bootstrap.sh" >&2
  exit 1
fi
export JAVA_HOME

# SDK-Pfad für das Android-Gradle-Plugin
echo "sdk.dir=$ANDROID_HOME" > "$GRADLE_ROOT/local.properties"

echo "[1/3] gradle $GRADLE_TASK"
"$GRADLEW" -p "$GRADLE_ROOT" "$GRADLE_TASK" ${GRADLE_ARGS[@]+"${GRADLE_ARGS[@]}"}

# app/build.gradle benennt die Ausgabe in maps-<version>(<code>)-<typ>.apk um,
# deshalb wird sie gesucht statt geraten.
APK="$(ls -t "$APK_DIR"/*.apk 2>/dev/null | head -1 || true)"
[ -n "$APK" ] || { echo "keine APK unter $APK_DIR" >&2; exit 1; }
echo "      APK: $APK ($(( $(stat -c%s "$APK" 2>/dev/null || stat -f%z "$APK") / 1024 / 1024 )) MB)"

[ "$INSTALL" = "1" ] || { echo "[2/3] (--no-install)"; exit 0; }

# Zielgerät wählen. Hängen mehrere, entscheidet ANDROID_SERIAL.
DEVS=$("$ADB" devices | grep -cw device || true)
if [ -n "${ANDROID_SERIAL:-}" ]; then
  SFLAG="-s ${ANDROID_SERIAL}"
elif [ "$DEVS" = "1" ]; then
  SFLAG=""
elif [ "$DEVS" = "0" ]; then
  echo "[2/3] (kein Gerät — Kompakt anstecken und erneut aufrufen)"
  exit 0
else
  echo "[2/3] $DEVS Geräte angeschlossen — eines auswählen:"
  "$ADB" devices | grep -w device | sed 's/^/     /'
  echo "     ANDROID_SERIAL=<serial> bash scripts/build-app.sh"
  exit 0
fi

# -d erlaubt den Rückschritt in der versionCode; die eigene steht auf 1, sofern
# VERSION_CODE nicht in der Umgebung steht.
echo "[2/3] installieren + starten ${ANDROID_SERIAL:+auf $ANDROID_SERIAL}"
if ! "$ADB" $SFLAG install -r -d "$APK"; then
  cat >&2 <<EOT

Installation fehlgeschlagen. Bei INSTALL_FAILED_UPDATE_INCOMPATIBLE steht eine
ältere Fassung *dieses* Forks mit anderer Signatur auf dem Gerät:
    adb $SFLAG uninstall $APP_ID
Die vorinstallierte Maps-App von Mudita ist nicht betroffen — sie hat eine
andere applicationId ($APP_ID gegen com.mudita.maps).
EOT
  exit 1
fi
"$ADB" $SFLAG shell am start -n "$APP_ID/$LAUNCH_ACTIVITY" >/dev/null
echo "[3/3] gestartet"
