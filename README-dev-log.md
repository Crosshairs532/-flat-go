# RentNear development log

## Module 1 · Foundation

### Day 1 · Project setup and navigation

| Files | Work |
|---|---|
| `.gitignore`, `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` | Initialized Git on `main`, registered the Android app module, and set repository and Gradle defaults. |
| `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`, `gradle/wrapper/`, `app/build.gradle.kts` | Pinned tool and library versions, generated the Gradle 9.6.0 Wrapper, and configured the app. |
| `app/src/main/AndroidManifest.xml`, `app/src/main/res/` | Declared the launch activity and added screen labels, the launcher icon, and the window theme. |
| `app/src/main/java/com/rentnear/app/MainActivity.kt`, `ui/theme/Theme.kt`, `ui/RentNearApp.kt` under that package | Applied the teal Material 3 palette and wired up the Discover, Map, Add, and Library routes. |

The launcher calls `MainActivity.onCreate()`. `RentNearTheme()` wraps `RentNearApp()`, whose NavHost resolves the active destination. The back stack supplies the selected tab and saves each tab’s state when switching.

### Day 2 · JSON and map checks

| Files | Work |
|---|---|
| `data/sample-listings.json`, `scripts/Test-SampleListings.ps1` | Added a synthetic Dhanmondi listing and a PowerShell check that reads a local file or fetches hosted HTTPS JSON. |
| `app/src/androidTest/java/com/rentnear/app/SampleFeedSmokeTest.kt`, `app/src/main/AndroidManifest.xml` | Added an Android JSON smoke test and the internet permission needed for the hosted feed and map. |
| `settings.gradle.kts`, `gradle/libs.versions.toml`, `app/build.gradle.kts` | Added opt-in Mapbox configuration based on `MAPBOX_PUBLIC_TOKEN` and configured the Android test runner and fixture assets. |
| `app/src/mapbox/kotlin/com/rentnear/app/ui/MapDestination.kt`, `app/src/noMap/kotlin/com/rentnear/app/ui/MapDestination.kt`, `app/src/main/java/com/rentnear/app/ui/RentNearApp.kt` | Connected the Map route to a Dhaka basemap in the opt-in build and to a placeholder otherwise. |

The PowerShell check validates the schema version and basic listing fields. The Android smoke test verifies that the device can parse a bundled fixture and can also fetch and parse an HTTPS feed when given its raw URL. The default app can be built without map credentials. The optional SDK build starts its camera over Dhanmondi. Module 3 will add the production feed import and listing repository.

### Checkpoint · November 30, 2026

- Passed locally. The fixture parsed one sample listing at BDT 28,000/month.
- Passed on the API 37 emulator. The debug APK installed and opened on Discover. The Map, Add, and Library tabs each showed their expected screen, and Discover opened again.
- Passed `assembleDebug`, `lintDebug`, and `connectedDebugAndroidTest` for the default build. The Android test parsed the bundled fixture. Lint reported zero errors and seven warnings for tool versions, target SDK, and a dependency’s lint checks.
- Passed `compileDebugKotlin` for the opt-in Mapbox build using a compile-only placeholder. Live style and tile loading still need a trial token.
- Passed `--offline :app:assembleDebug` with cached dependencies. The default APK is at `app/build/outputs/apk/debug/app-debug.apk`.
- Confirmed in provider documentation. The Mapbox trial requires no card and documents a limit of 100 monthly active users for mobile Maps SDKs. MapLibre Compose with MapTiler Cloud Free remains the fallback. [Mapbox trial](https://docs.mapbox.com/accounts/guides/signup/) · [MapTiler Cloud pricing](https://www.maptiler.com/cloud/pricing/) · [MapLibre Compose](https://maplibre.org/maplibre-compose/)
- Pending external checks. A card-free trial token is needed to render the map. A public raw HTTPS URL is needed to run the hosted JSON check. The definitive map provider choice remains open. If connectivity drops, the default build can use Gradle’s `--offline` mode after dependencies are cached, and both JSON checks can read the local fixture.

