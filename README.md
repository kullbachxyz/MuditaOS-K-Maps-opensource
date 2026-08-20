# Changes in this branch

This text is in ASD-STE100 Simplified Technical English.

The branch `fork/standalone-build-und-suche` changes the Maps application of the
Mudita Kompakt. It has two purposes:

- The application must build without the private Mudita servers.
- The search must find shops, fuel stations and other places.

The application id in this branch is `de.karten.kompakt`. The application id of
the released application is `com.mudita.maps`. Thus you can install the two
applications together. The Java namespace stays `com.mudita.maps`, because the
`R` class and the `BuildConfig` class are in that namespace.

## Changes to the search

### The search finds categories

The file `SearchViewModel.kt` gives a list of object types to the search core.
The list did not contain `ObjectType.POI_TYPE`. Thus the core removed the
`SearchAmenityTypesAPI` from the search. The search compared only the names of
the places. A search for "Supermarkt" found only a place with that name.

The list now contains `ObjectType.POI_TYPE`. The search shows the categories at
the top of the result list. If you touch a category, the search selects it and
shows the places of that category. Example: "Superm" shows the category
"Supermarkt". If you touch it, the list shows ALDI Sued at 2,45 km, Reformhaus
Lichius at 2,91 km and more.

The categories stay in the same list. There is no new screen.

### The search finds names of two letters

The constant `FIRST_WORD_MIN_LENGTH` in `SearchCoreFactory.java` was 3. The
search of place names did not start for a shorter word. A search for "dm" gave
no result. The application showed the button "Radius erhoehen". That button
cannot help, because the search did not start.

The constant is now 2. A search for "dm" finds the dm shops. A search for one
letter does not start.

### The search does not use English names

The function `checkPoiType` compared the input with three fields: the
translation, the English name and the OSM key. It did this for all languages. In
a German interface, "Tank" found "Tankstelle" and also "Historischer Panzer",
because the English name of that category is "Historic tank".

The search uses the English name and the OSM key only if the interface language
is English. In a German interface, "Tank" now finds "Tanklager", "Tankstelle"
and "Tankstelle (alle Typen)".

### The search registers the APIs one time

The function `SearchUICore.init()` added the search APIs to a list, but it did
not clear the list. Two functions call `init()`: `AppInitializer` and
`MapActivity.onCreate()`. After the first start, the list had approximately 35
APIs. The correct number is 14. Each new `MapActivity` added 21 more APIs. Each
search used all of the APIs in the list.

The function `init()` now clears the list first. The second call in
`MapActivity` is removed. A test on the device shows 6 log lines for one search.
Before the change, the same search made 9 log lines.

### You can delete the search history

If the search field is empty, the list shows the search history. Below the list,
there is the button "VERLAUF LOESCHEN". A dialog asks you before it deletes the history.

The screen for the search history is not used, because it does not obey
the design rules of Mudita. The menu item for that screen is not active in
`MapActivity`.

## Changes to the location permission

The application did not ask for the Android location permission. It showed a
dialog and opened the system settings. This is enough for the released
application, because it is a system application and has the permission. A usual
application does not have the permission. The location page of MuditaOS shows
only the applications of the system. Thus you could not give the permission.

The application now asks for the permission directly at the first touch on the
location button. It also asks after the welcome screen. There is no dialog
before the question.

The function `onRequestPermissionsResult` does these operations:

- If you give the permission, the application starts the location updates.
- If the location of the system is off, the application opens the system
  settings.
- If you refuse the permission permanently, the application opens its page in
  the system settings.

## Changes to the build

The build used four items from a private Mudita server. There is no public user name and no public
password for that server. Gradle stopped before the build, because the
address of the server was the text "null".

| Item | Replacement |
|---|---|
| `com.mudita:kompakt-ui` | The new module `:kompakt-ui`. It uses `com.mudita:MMD` from Maven Central. |
| Sentry plugin and Sentry SDK | Removed. Two lines in `OsmandApplication.kt` are removed. |
| `com.mudita.kompakt:about-libraries` | Removed. No source file used it. |
| `com.mudita:kompakt-sdk-android` | Removed from the version catalog. No module used it. |

The module `:kompakt-ui` supplies the 22 items that the other modules use from
the initial library. The namespace is `com.mudita.kompakt.commonUi`, because one
source file uses the `R` class in that namespace.

MMD needs `androidx.activity` 1.10.1. That version needs compileSdk 35. The
Android Gradle Plugin 8.1.1 permits a maximum of compileSdk 34. Thus the build
holds the group `androidx.activity` at version 1.9.3.

The build does not need the NDK. The native libraries are in the repository.

### Scripts

Three scripts prepare the tools and build the application:

- `scripts/bootstrap.sh` installs the tools that are not on the computer. It puts them in `vendor/`.
- `scripts/build-app.sh` builds the application. It also installs and starts it.
- `scripts/toolchain.sh` finds the tools. The other two scripts include it.

The build needs JDK 17. Gradle 8.1.1 does not operate with JDK 21.

## Changes to the text sizes

The module `:kompakt-ui` uses the type scale of MMD. That scale is smaller than
the scale of the initial library. The factors in `Theme.kt` correct the
difference. Each factor is a measurement from a screen of the released
application.

| Style | Text | Released application | Fork before | Factor |
|---|---|---|---|---|
| `titleMedium` | "Einstellungen" | 199 px | 156 px | 1,21 |
| `labelMedium` | "Speicher" | 108 px | 73 px | 1,38 |
| `bodyMedium` | "Regierungsbezirk Koeln" | 278 px | 240 px | 1,16 |
| `labelSmall` | second line of a map row | 338 px | 373 px | 1,32 |
| `labelLarge` | "Daten werden geladen" | not measured | not measured | 1,16 |

Two of the factors are not accurate enough:

- The factor for `labelSmall` comes from a measurement with an error. The second
  measurement compared different text.
- The factor for `labelLarge` is not a measurement. It is equal to the factor
  for `bodyMedium`.

All other styles use the factor 1,46. There is no measurement for them.

The header of a screen also changed:

- The height goes to the parameter `expandedHeight` of MMD. Before, the title
  was 27 px too high.
- MMD makes a divider of 1 dp. The released application makes a divider of 3 dp.
  Thus the module makes the divider.

## No change to the renderer

OsmAnd has three renderers. This application uses the slowest one. The two
other renderers are not applicable:

- The OpenGL renderer does not start. The libraries `libQt5Core.so`,
  `libQt5Network.so` and `libQt5Sql.so` are not in the repository. They are also
  not in the released application.
- The native C++ renderer makes black dots on the map in place of the symbols.
  It is also not faster.

Refer to `TODO.md` for the measurements and the decision.

---

# License and Acknowledgements:

## Source

This application is based on [OsmAnd](https://github.com/osmandapp/OsmAnd) and is integrated with MapAPI for additional mapping features.

## License

This project is licensed under the terms of the GNU General Public License version 3 [GPLv3](https://www.gnu.org/licenses/gpl-3.0.html).
MapAPI in licensed under the terms of MIT License.

## Credits

This application incorporates and builds upon components of the OsmAnd project.
OsmAnd is © OsmAnd B.V. and contributors, licensed under GPLv3.

# Github flow:
- Two approvals (at least 1 from Mudita side)
- Merge commit has to start with one of the prefixes:
    - `fi:` for bug fixes
    - `ft:` for  features
    - `im:` for improvements
- Each **merge commit** (`develop` <- `feature_branch`) should contain corresponding Jira ticket number and short explanation

  i.e.: `ft:XY-123_board_pieces_movement_implementation`.
- Each branch should contain corresponding Jira ticket number and short explanation

  i.e.: `feature/XY-123_board_pieces_movement_implementation`
- Each PR should contain corresponding Jira ticket number and short explanation

  i.e.: `feature/XY-123 Implemented board pieces movement`

# CI/CD & release

## Release flow:

* version name is bumped, i.e.: 1.2.3
* tag is created based on the build type: development / release, i.e.: development.1.2.3
* CI/CD is triggered

## CI/CD flow

* Version check (if the version name was bumped)
* APK is generated based on the tag prefix - development / release
* Changelog is generated - collects commits with specified prefixes (fi:, ft:, im:)
* Upload to Nexus - APK + Changelog

## Local configuration
- [Local configuration](./android/README.md)
