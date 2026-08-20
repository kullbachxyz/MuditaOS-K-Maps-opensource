# TODO

Offene Punkte des Forks. Der Befund zur Suche steht ausführlich in `CLAUDE.md`,
hier steht nur, was noch zu tun ist.

## Suche — der Grund für den Fork

1. **`ObjectType.POI_TYPE` in die Whitelist** (`SearchViewModel.kt:192`). Das ist die
   Ein-Zeilen-Ursache dafür, dass „Supermarkt", „Apotheke" oder „Tankstelle" nichts
   finden. Reicht allein nicht: `showSearchResults` (`:305`) bildet unbekannte
   Objekttypen auf `SearchItemType.HISTORY` ab, und POI_TYPE-Treffer haben keine
   `location` — sie landeten als Eintrag bei 0°/0°. Braucht einen eigenen
   `SearchItemType`, ein Symbol und ein Klick-Handling, das den Typ selektiert und die
   Umkreissuche startet.
2. **`apis.clear()` in `SearchUICore.init()`** (`:391`) und den doppelten Aufruf in
   `MapActivity.kt:294` entfernen. Nach dem ersten Start stehen rund 35 statt 14
   API-Instanzen in der Liste, jede weitere `MapActivity`-Erzeugung legt 21 drauf.
3. **Debounce** von 1000 ms herunter (`SearchViewModel.kt:43`), sinnvoll erst nach 2.
   Nebenbefund aus dem „dm"-Test: eine Suche über drei `.obf` dauerte beim ersten Mal
   7 s, beim zweiten 2,6 s — der Seitencache des Systems macht den Unterschied, nicht
   der Code.
4. Kleinkram: invertierte Bedingung `SearchViewModel.kt:229`, No-Op in
   `MapActivity.kt:1174`, `ONLINE_SEARCH` fehlt in der Whitelist
   (`QuickSearchHelper.java:368`).

## Leistung — am Gerät beobachtet, noch nicht untersucht

Beides am 2026-08-20 auf dem Kompakt gesehen, Ursache offen. Erst messen, dann
vermuten.

* **Das Aufbereiten der Karte nach dem Download dauert sehr lange.** Was in dieser
  Phase überhaupt passiert, ist noch nicht nachgesehen — Kandidaten sind das
  Entpacken, `ResourceManager.indexingMaps()` und das Schreiben von `ind.cache`.
  Zu klären: Wo geht die Zeit hin, läuft es einmalig oder bei jedem Start, und
  hängt die Oberfläche währenddessen oder arbeitet sie nur langsam?
* **Das Nachladen beim Zoomen ist sehr langsam.** Betrifft das Kachel-Rendering des
  nativen Cores. Zu klären: ist es das Rendern selbst, das Lesen aus der `.obf`, oder
  der Panel-Neuaufbau? Ein E-Ink-Panel zeichnet ohnehin träge — es muss also erst
  auseinandergehalten werden, was Rechenzeit ist und was Anzeigezeit.

### Was das Protokoll schon hergibt

OsmAnd schreibt seine eigenen Zeiten nach `System.out`, sie stehen also im `logcat`.
Am 2026-08-20 gegen 21:20 während einer Suche mitgeschnitten, mit Rheinland-Pfalz
(564 MB) und Köln (485 MB) auf dem Gerät:

```
BinaryMapPoiReaderAdapter Searched poi structure in  658ms. Found 311 subtrees
BinaryMapPoiReaderAdapter Whole poi by name search is done in 3575ms. Found 0
BinaryMapPoiReaderAdapter Searched poi structure in  612ms. Found 221 subtrees
BinaryMapPoiReaderAdapter Whole poi by name search is done in 2394ms. Found 0
BinaryMapPoiReaderAdapter Searched poi structure in 1031ms. Found   3 subtrees
BinaryMapPoiReaderAdapter Whole poi by name search is done in 1040ms. Found 0
```

Drei Durchgänge pro Suche, einer je `.obf` (Rheinland-Pfalz, Köln, Weltbasiskarte),
zusammen **6–8 Sekunden** — und dreimal `Found 0`. Dieser Block wiederholte sich
innerhalb von 20 Sekunden dreimal; ob das an weiteren Tastenanschlägen lag oder an
der Mehrfachregistrierung aus Punkt 2, ist noch nicht auseinandergehalten. Genau das
wäre der erste Messpunkt: einmal tippen, `logcat` mitschneiden, Durchgänge zählen.

Das Rendern selbst ist dagegen unauffällig — `MapRenderRepositories Searching: 57–114 ms`,
`OsmandRenderer Rendering: 249–696 ms`. Die Trägheit beim Zoomen kommt also eher aus
dem Panel-Neuaufbau als aus der Kartenberechnung, aber auch das ist noch zu belegen.

Weiter messen ohne Umbau: `adb logcat` zeigt OsmAnds eigene Zeitstempel beim
Indizieren, und `adb shell top -H -p $(adb shell pidof de.karten.kompakt)` zeigt, ob
überhaupt eine CPU arbeitet oder auf Ein-/Ausgabe gewartet wird.

## Renderer — untersucht, entschieden, abgehakt

OsmAnd hat drei Renderer, diese App benutzt den langsamsten. Das ist der Grund,
warum sie sich gegen Organic Maps zäh anfühlt. Beide Alternativen sind geprüft und
scheiden aus:

* **Nativer OpenGL-Core** (`libOsmAndCoreWithJNI.so`, 32 MB, liegt im Repo) lädt
  nicht: `dlopen failed: library "libQt5Core.so" not found`. `NativeCore` braucht
  `c++_shared`, `Qt5Core`, `Qt5Network`, `Qt5Sql`, `OsmAndCoreWithJNI`; die drei
  Qt-Bibliotheken fehlen im Repo, im AAR und in der ausgelieferten App. `readelf`
  zeigt sie als harte `DT_NEEDED`-Abhängigkeit — ein Shared-Qt-Build, ohne die
  Dateien nicht zu laden.
  **Entschieden am 2026-08-20: wird nicht verfolgt.** Die Bibliotheken ließen sich
  aus einem offiziellen OsmAnd-APK übernehmen (GPLv3, gleiche Lizenz), das kostet
  aber rund 40 MB pro ABI und bindet den Fork an eine fremde Binärquelle.
* **Nativer C++-Rasterizer** (`libosmand.so`) ist in
  `MapRenderRepositories.java:697` von Hand auf `null` gesetzt, mit dem Kommentar
  „Native renderer has too many bugs". Ausprobiert: er lädt, zeichnet aber die
  ganze Karte voll schwarzer Punkte statt Symbole — vermutlich weil
  `copyMapPOIIcons` in `compose/common/build-common.gradle` auskommentiert ist,
  die POI-Symbole also fehlen. Schneller war er dabei auch nicht (570–1697 ms
  gegen 250–700 ms). Der Kommentar stimmt, es bleibt aus.

Damit ist die Kartendarstellung so schnell, wie sie in diesem Aufbau sein kann.
Was an Leistung noch zu holen ist, steht oben unter „Leistung" — Debounce,
Aufbereitung nach dem Download, Nachladen beim Zoomen.

## Erledigt

* Standalone-Build ohne Muditas Nexus (`CLAUDE.md`, Abschnitt „Grundregel").
* Eigene `applicationId` `de.karten.kompakt`, App steht neben dem Original.
* Direkte Standortabfrage statt Sprung in die Systemeinstellungen
  (`MapActivity.requestLocationAccess`) — ohne Zwischendialog, direkt beim ersten Tipp
  auf den Standortknopf und nach dem Willkommensbildschirm.
* `FIRST_WORD_MIN_LENGTH` von 3 auf 2 (`SearchCoreFactory.java:590`): „dm" findet jetzt
  die Drogerie, vorher lief bei zwei Buchstaben gar keine POI-Suche an. Siehe
  `CLAUDE.md`.
