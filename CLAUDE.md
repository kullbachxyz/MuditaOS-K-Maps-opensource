# Maps-Fork für das Mudita Kompakt

Fork von `mudita/MuditaOS-K-Maps-opensource` — dem Quelltext der Maps-App des Mudita
Kompakt, ein OsmAnd-Abkömmling unter GPLv3. Ziel des Forks ist die **Suche**: sie
findet Adressen, aber keine Einrichtungen. Warum, steht unten unter „Der Befund".

Das Upstream-Repo ist kein Entwicklungsrepo, sondern eine Quelltextveröffentlichung:
zwei Commits (`Start` 2025-08-14, `release 1.2.0` 2026-05-28), keine Issues, nie ein
Pull Request. Entwickelt wird bei Mudita intern (Jira-Nummern, `develop`-Branch — der
hier gar nicht existiert). Ein PR ist trotzdem der richtige Weg, er ist nur kein
eingespielter.

## Grundregel: der Fork muss allein bauen

Der Originalbuild zieht vier Dinge aus Muditas privatem Nexus, für das es keine
öffentlichen Zugangsdaten gibt. Ohne sie brach Gradle schon beim Auflösen ab, weil die
Repository-URL zum String `"null"` wurde. Alle vier sind ersetzt oder entfernt:

| Was | Wo es hing | Was jetzt dort steht |
|---|---|---|
| `com.mudita:kompakt-ui:31.0.38-maps` | `compose/common/build.gradle.kts` | Modul `:kompakt-ui`, aufgesetzt auf `com.mudita:MMD` von Maven Central |
| `com.mudita.sentry.plugins.release` + `com.mudita:sentry-sdk` | `settings.gradle.kts`, `app/build.gradle:18` | nicht mehr angewandt; im Code fielen zwei Zeilen in `OsmandApplication.kt`. Die Dateien `gradle/sentry-config.gradle` und `gradle/dependencies/sentry.gradle` bleiben liegen, damit der PR-Diff klein bleibt — sie werden von nichts mehr eingebunden. |
| `com.mudita.kompakt:about-libraries` | `app/build.gradle` | entfernt — keine Referenz im ganzen Baum |
| `com.mudita:kompakt-sdk-android` | nur im Version-Catalog | war nie von einem Modul benutzt |

**Was nicht ersetzt werden musste**, und das ist der Grund, warum das Ganze überhaupt
in einem Tag geht: die nativen Bibliotheken liegen vorgebaut im Repo
(`android/app/libs/*/libosmand.so`, `libOsmAndCoreWithJNI.so`,
`OsmAndCore_android-4.3.aar`, 29 MB). Kein NDK, kein CMake, kein `core-legacy`-Build.
Für `arm64-v8a`, `armeabi-v7a` **und** `x86_64` — letzteres steht nicht in den
`abiFilters`, ließe sich aber für den Emulator dort eintragen.

## Das Modul `:kompakt-ui`

Muditas Designsystem gibt es öffentlich: **`com.mudita:MMD` liegt auf Maven Central**
(1.0.2, Juni 2026) mit `ThemeMMD`, `eInkTypography`, `eInkColorScheme`, `ButtonMMD`,
`OutlinedButtonMMD`, `TopAppBarMMD`, `LazyColumnMMD` samt Scroll-Anzeige,
`SwitchMMD`, `RadioButtonMMD`, `CircularProgressIndicatorMMD`. Das ist dasselbe MMD,
das auch `../logbuch` benutzt.

Das nicht-öffentliche `kompakt-ui` ist eine dünnere Schicht darüber. Der Rest der App
importiert daraus **22 Symbole**, mehr nicht — abgezählt über alle `.kt`-Dateien:
fünf Farben, zwei `Typography`-Objekte, `KompaktTheme`, neun Composables und drei
Hilfsmittel. Genau die bildet `:kompakt-ui` nach.

Zwei Entscheidungen, die dabei zählen:

* **Der Namensraum ist `com.mudita.kompakt.commonUi`**, nicht etwas Eigenes. Eine
  Fundstelle greift auf die R-Klasse darunter zu
  (`SearchHistoryScreen.kt:72` → `commonUi.R.drawable.close`), deshalb liegt dieses
  eine Drawable im Modul.
* **Form, Farbe und Rahmen der Knöpfe kommen unverändert aus MMD.** Der erste Entwurf
  überschrieb `shape` und `colors` mit eigenen Werten — genau an solchen Stellen driftet
  ein Nachbau vom Original weg. `KompaktButtonAttributes` trägt nur noch, was MMD nicht
  führt: Mindesthöhe, Schriftgröße, Symbolgröße.

**Die Schriftskala ist nachgemessen, nicht geraten.** MMDs `eInkTypography` ist kleiner
als die von kompakt-ui, und zwar ungleichmäßig. Ermittelt über denselben Text in beiden
Fassungen, Breite in Pixeln aus je einem Bildschirmfoto (480×800, 213 dpi):

| Text | Stil | Original | Fork roh | Faktor |
|---|---|---|---|---|
| „Einstellungen" | `titleMedium` | 199 px | 156 px | 1,28 |
| „Menü" | `titleMedium` | 83 px | 65 px | 1,28 |
| „Bildschirm ist immer an" | `labelMedium` | 287 px | 197 px | 1,46 |
| „Speicher" | `labelMedium` | 108 px | 73 px | 1,48 |
| „Maßeinheiten" | `labelMedium` | 175 px | 120 px | 1,46 |

Nachgetragen am 2026-08-20, nachdem auf „Karten verwalten" auffiel, dass der
Kartenname zu groß war: der pauschale Faktor 1,46 stimmt **nur** für `labelMedium`
und auch da nicht genau. Gemessen gegen dieselben Bildschirme des Originals:

| Stil | Fundstelle | Original | Fork bei 1,46 | Faktor jetzt |
|---|---|---|---|---|
| `bodyMedium` | Kartenname „Regierungsbezirk Köln" | 278 px | 351 px | **1,16** ✔ danach exakt 278 px |
| `labelMedium` | Reiter „Heruntergeladen" | 211 px | 225 px | **1,38** |
| `labelMedium` | „Speicher" | 108 px | 114 px | 1,38 |
| `labelSmall` | Untertitel der Kartenzeile | 338 px | 373 px | **1,32** — schwach belegt, die Nachmessung verglich versehentlich unterschiedlichen Text |
| `labelLarge` | „Daten werden geladen…" | — | — | **1,16** — **nicht gemessen**, mit `bodyMedium` gleichgesetzt |

In `Theme.kt` stehen deshalb mehrere Faktoren: 1,46 allgemein, 1,21 für `titleMedium`
(1,28 ergab 210 statt 199 px — der Zusammenhang ist nicht linear, also wurde
nachjustiert statt gerechnet). Für alle übrigen Stile gibt es **keine Messung**, sie
laufen auf dem allgemeinen Faktor mit. Wer einen davon schief findet, misst nach
demselben Muster nach und trägt ihn ein.

Die Kopfzeile brauchte drei Anläufe, jeder mit einer eigenen Ursache:

* Die Höhe gehört an MMDs Parameter `expandedHeight`, nicht an den Modifier. Mit
  `Modifier.height()` saß der Titel **27 px zu hoch** — MMD zentriert selbst und kann
  das nur, wenn es die Höhe kennt. (Der Name stammt aus Material3 1.3, dessen
  `TopAppBar`-Signatur MMD spiegelt.)
* MMDs Trennlinie ist 1 dp, die des Originals 4 px = 3 dp — die Hauskonvention
  `dividerThicknessMedium`. Also `showDivider = false` und selbst gezogen. Dass die
  Parameternamen benutzbar sind, zeigt `../logbuch`, das genauso aufruft.
* Weil die Linie jetzt *unter* dem Balken steht statt in ihm, zählt sie zur
  Gesamthöhe — deshalb `expandedHeight = barHeight - 3.dp`.

Endstand gegen das Original: Titel y 80..108 gegen 81..112, x-Beginn 83 gegen 83,
Kopflinie y 135..138 gegen 135..138. Es bleiben 195 gegen 199 px Titelbreite (2 %) und
ein um 2 px schmalerer Zurück-Pfeil.

Ungeprüft und deshalb hier notiert: die drei Grauwerte (`colorGray_5/_7/_11`) führt MMD
nicht. Sie sind aus den Fundstellen erschlossen — `_5` und `_7` tragen Nebentext, `_11`
steht für „abgeschaltet" — und als 16er-Rampe gesetzt. Auf dem 1-Bit-Panel werden sie
ohnehin gerastert.

## Die Abhängigkeitsfalle

MMD zieht `androidx.activity:activity-compose:1.10.1` mit — in **allen** drei
veröffentlichten Fassungen, 1.0.0 bis 1.0.2. Dessen AAR-Metadaten verlangen
compileSdk 35, dieses Projekt steht auf 34, und mehr verträgt AGP 8.1.1 auch nicht:
`checkDebugAarMetadata` bricht mit drei Meldungen ab (`activity`, `activity-ktx`,
`activity-compose`).

Auf 35 zu gehen hieße AGP anheben, damit Gradle, damit das JDK — die halbe Toolchain
für eine Metadatenzeile. Stattdessen hält `build.gradle` die Gruppe `androidx.activity`
per `resolutionStrategy` auf **1.9.3** fest, der letzten Fassung, die gegen 34
kompiliert und zu Compose 1.7 passt. Die Gruppe ist atomar, deshalb als Ganzes.

Ausschließen wie in `../logbuch` ging hier nicht: die App selbst benutzt
activity-compose (`MapActivity.kt:12` `setContent`, dazu `BackHandler` in vier
Bildschirmen).

## Eigene applicationId

`de.karten.kompakt`, nicht `com.mudita.maps`. Der Build steht damit **neben** der
vorinstallierten Maps-App statt sie zu ersetzen: beide sind gleichzeitig benutzbar, und
ein kaputter Testbau kostet nicht die Navigation auf dem Gerät. Der Launcher zeigt
„Karten".

Der *namespace* bleibt `com.mudita.maps` — dort liegen `R` und `BuildConfig`, und
darauf zeigen die Importe im ganzen Baum. Das ist dieselbe Trennung wie in `../logbuch`
(`de.logbuch.kompakt` gegen `nodomain.freeyourgadget.gadgetbridge`).

Geprüft, dass nichts daran hängt: im Quelltext, im Manifest und in den Ressourcen gibt
es keine hartkodierte Zeichenkette `"com.mudita.maps"`; die FileProvider-Autorität
benutzt `${applicationId}`, und OsmAnds Paketnamensvergleiche in `Version.java`
(`net.osmand`, `net.osmand.plus`, `net.osmand.dev`) trafen vorher so wenig zu wie jetzt.

**Für einen PR an Mudita muss die Zeile zurück auf `com.mudita.maps`.** Sie steht
deshalb allein und kommentiert in `android/app/build.gradle`.

## Toolchain

Gradle 8.1.1 (Wrapper), AGP 8.1.1, Kotlin 2.0.10, **JDK 17 exakt**, compileSdk 34,
build-tools 34.0.0, minSdk 31, targetSdk 34.

```bash
bash scripts/bootstrap.sh                 # einmalig einrichten
bash scripts/build-app.sh                 # bauen, installieren, starten
bash scripts/build-app.sh --no-install    # nur bauen
ANDROID_SERIAL=<serial> bash scripts/build-app.sh
```

Die drei Skripte sind aus `../logbuch` übernommen, an zwei Stellen angepasst: das
Gradle-Projekt liegt hier unter `android/` statt im Wurzelverzeichnis (deshalb `ROOT`
und `GRADLE_ROOT` getrennt), und die APK wird im Ausgabeverzeichnis **gesucht** statt
benannt, weil `app/build.gradle` sie in `kompakt-<version>(<code>)-debug.apk` umbenennt.

JDK **17**, und das ist keine Vorliebe: Gradle 8.1.1 lernte Java 21 erst mit 8.5, und
auf dieser Maschine liegt nur ein 21er. `bootstrap.sh` holt Temurin 17 nach `vendor/`
(gitignoriert, zum Zurücksetzen löschen). Ein vorhandenes Android SDK und ein
vorhandenes `~/.gradle` werden benutzt statt gedoppelt; `android-34` fehlte und wird
nachinstalliert.

## Der Befund: warum die Suche nichts findet

Die Kartendaten sind nicht das Problem. `maps.mudita.com/download/regions_metadata.json`
liefert normale OsmAnd-Regionsdateien mit POI-Index.

**Die Kategoriesuche ist per Whitelist abgeschaltet.**
`SearchViewModel.kt:192` setzt `setSearchTypes(CITY, VILLAGE, POSTCODE, HOUSE,
STREET_INTERSECTION, STREET, LOCATION, POI)` — ohne `ObjectType.POI_TYPE`.
`SearchBaseAPI.isSearchAvailable()` (`MapJava/…/SearchCoreFactory.java:133`) filtert die
Such-APIs gegen genau diese Liste, und `SearchAmenityTypesAPI` ist mit
`super(ObjectType.POI_TYPE)` registriert (`:758`). Sie läuft also nie, und in der Folge
auch `SearchAmenityByTypeAPI` (`:1181`) nicht, die nur feuert, wenn vorher ein POI-Typ
in der Phrase selektiert wurde. Übrig bleibt `SearchAmenityByNameAPI` (`:585`) — reiner
Abgleich gegen das `name`-Tag. „Supermarkt" findet damit nur POIs, die wörtlich so
heißen.

**Der Kategorie-Code existiert, als toter Code.** `SearchCategoryRepositoryImpl` macht
mit `setSearchTypes(ObjectType.POI_TYPE)` (`:46`) das Richtige, aber
`getCategoriesImmediate()` (`:39`) und `getPois()` (`:70`) haben keinen Aufrufer — nur
`setupSearchCore()` wird benutzt. Beide verdrahten außerdem `setLang("en", false)`
fest, würden also nur „supermarket" matchen, nie „Supermarkt". `SearchTab` (mit
`CATEGORY`) wird nirgends verwendet, und `SearchItemType.CATEGORY` ist nur über die
History erreichbar, die nie geschrieben wird (`SearchViewModel.kt:76` nimmt genau diese
Typen vom Speichern aus).

**Zweibuchstabige Eingaben lösen gar keine POI-Suche aus.**
`SearchAmenityByNameAPI.getSearchPriority()` (`SearchCoreFactory.java:718`) gibt −1
zurück, solange `getUnknownWordToSearch().length() < FIRST_WORD_MIN_LENGTH` (war 3)
**und** das Wort nicht abgeschlossen ist. Abgeschlossen heißt: der Text endet auf
Leerzeichen, Komma, Semikolon oder Zeilenumbruch (`SearchPhrase.isTextComplete`,
`:934`). „dm" erfüllt beides nicht, die Namenssuche läuft also nie an — und die App
bietet stattdessen „Radius erhöhen: 20 km" an, was nichts helfen kann, weil gar keine
Suche stattfand.

Am Gerät nachgewiesen (2026-08-20, Rheinland-Pfalz + Köln geladen): bei „dm" blieb das
`logcat` **leer**, bei „dm " (mit Leerzeichen) erschienen die drei
`Whole poi by name search`-Zeilen und die Liste zeigte „Dm · Drogerie · 319 m".

Behoben durch `FIRST_WORD_MIN_LENGTH = 2`. Ein Leerzeichen im Aufrufer anzuhängen wäre
der falsche Ausweg gewesen: bei abgeschlossenem Wort prüft `NameStringMatcher` auf
ganze Wörter statt auf Wortanfänge, „Köl " fände „Köln" dann nicht mehr. Einbuchstabige
Eingaben bleiben draußen.

**Die Such-APIs werden mehrfach registriert.** `SearchUICore.apis` (`:70`) wird in
`init()` (`:391`) nur befüllt, nie geleert. `AppInitializer.java:456` ruft
`initSearchUICore()`, `MapActivity.kt:293` ruft es erneut **und** direkt danach
`core?.init()` (`:294`). Nach dem ersten Start stehen rund 35 statt 14 API-Instanzen in
der Liste, jede weitere `MapActivity`-Erzeugung legt 21 drauf; jede Suche iteriert über
alle.

Kleinkram, gefunden und nicht behoben:

* `MapActivity.kt:1174` — `settings?.resetSearchTypes()?.isEmptyQueryAllowed = false`
  schreibt auf eine Wegwerf-Kopie (alle `SearchSettings`-Setter geben neue Instanzen
  zurück, `SearchSettings.java:143-166`); übergeben wird danach `settings` ohne den
  Reset. Läuft außerdem async auf `Dispatchers.IO` aus dem Composable heraus.
* `SearchViewModel.kt:229` — `if (!it.hasSearchResults()) showSearchResults(…)`,
  invertierte Bedingung im `SEARCH_FINISHED`-Zweig.
* `SearchViewModel.kt:43` — 1000 ms Debounce.
* `SearchOnlineApi` (`QuickSearchHelper.java:368`) ist registriert, aber
  `ObjectType.ONLINE_SEARCH` fehlt in der Whitelist.
* `SearchSettings.java:41,47` — `System.out.println` im Copy-Konstruktor, der bei jedem
  Setter läuft. Teile von `MapJava` sind offenbar dekompiliert, nicht Originalquelle.

## Lizenz

OsmAnd ist GPLv3, dieser Fork also auch. MMD und die MapAPI stehen unter MIT.
