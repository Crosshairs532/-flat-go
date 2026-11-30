# Reproduce RentNear in your own folder

Follow one day at a time. Source paths below are relative to the root in either copy. Copy complete files when reproducing the initial setup so Gradle properties, resource IDs, and imports stay aligned.

## Module 1 · Day 1

1. Initialize Git with `git init -b main`. Copy `.gitignore` to exclude generated outputs, machine-specific SDK paths, and signing keys.
2. Copy `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, and `gradle/libs.versions.toml`. The settings file registers `:app`. The catalog gives Gradle plugin and library versions one home.
3. Copy `gradlew`, `gradlew.bat`, and both files in `gradle/wrapper/`. Copy the wrapper JAR as a binary file. Copy `app/build.gradle.kts` to configure package `com.rentnear.app`, min SDK 24, target SDK 36, compile SDK 37, and Compose dependencies.
4. Copy `app/src/main/AndroidManifest.xml` and the files under `app/src/main/res/`. The manifest starts `MainActivity` and uses the app label, icon, and window theme.
5. In `app/src/main/java/com/rentnear/app/MainActivity.kt`, reproduce `MainActivity.onCreate()`. It enables edge-to-edge and calls `setContent { RentNearTheme { RentNearApp() } }`.
6. Under that package, copy `ui/theme/Theme.kt` and `ui/RentNearApp.kt`. `RentNearTheme()` applies the mockups’ teal palette. In `RentNearApp()`, `RentNearTab` defines each route, title, label, and icon. The NavHost starts on Discover. `TabPlaceholder()` gives each tab a temporary screen. Copy the `noMap` source file from Day 2 if you are using the current versions of the Gradle and navigation files.
7. Run `.\gradlew.bat :app:assembleDebug :app:lintDebug`. Run the app and tap **Discover → Map → Add → Library → Discover**, checking the title and selected tab at each step.

## Module 1 · Day 2

### Sample JSON

1. Copy `data/sample-listings.json`. The root has a `schemaVersion` and a `listings` array. The sample uses a stable ID, decimal coordinates, monthly rent in BDT, and an ISO 8601 timestamp.
2. Copy `scripts/Test-SampleListings.ps1`. The script reads local JSON with `Get-Content` or retrieves an HTTPS feed with `Invoke-WebRequest`. It parses the body with `ConvertFrom-Json` and checks the feed version, listing IDs, title, area, rent, and coordinates.
3. Run the local check from the repository root. The expected result is one Dhanmondi listing at BDT 28,000/month.

   ```powershell
   .\scripts\Test-SampleListings.ps1
   ```

4. After the sample file has been published to the chosen public GitHub repository, copy its raw HTTPS URL and check that exact hosted file.

   ```powershell
   .\scripts\Test-SampleListings.ps1 -Url 'https://raw.githubusercontent.com/OWNER/REPO/main/data/sample-listings.json'
   ```

5. Copy `app/src/androidTest/java/com/rentnear/app/SampleFeedSmokeTest.kt` and use the current manifest and Gradle files. `readsAndParsesSampleListing()` checks the first listing on Android. `fetchHostedFeed()` performs an HTTPS request with timeouts when a raw URL is supplied. The Gradle asset source points to the same JSON fixture so both checks use one copy.
6. With an emulator or phone connected, run the Android test with the bundled fixture first. Then pass the raw URL to verify the hosted path from Android.

   ```powershell
   .\gradlew.bat :app:connectedDebugAndroidTest
   .\gradlew.bat :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.sampleJsonUrl=https://raw.githubusercontent.com/OWNER/REPO/main/data/sample-listings.json'
   ```

### Dhaka basemap

1. Copy the Day 2 Gradle files from the development log and both `MapDestination.kt` files from `app/src/mapbox/kotlin/` and `app/src/noMap/kotlin/`, preserving their full paths. Gradle includes one implementation. `RentNearApp()` delegates the Map route to `MapDestination()`.
2. With a public token from a card-free Mapbox trial, set `MAPBOX_PUBLIC_TOKEN` in the shell you use to build. The value goes into a generated Android resource. Keep the token out of source files and build logs.

   ```powershell
   $env:MAPBOX_PUBLIC_TOKEN = Read-Host 'Mapbox public trial token'
   .\gradlew.bat --no-daemon :app:installDebug
   Remove-Item Env:MAPBOX_PUBLIC_TOKEN
   ```

3. On Android, launch RentNear and tap **Map**. `MapDestination()` uses `rememberMapViewportState` to open at latitude 23.7461 and longitude 90.3742 at zoom 12. Check that Dhaka streets and attribution appear and that panning and zooming work.
4. Record the result in the development log. If the card-free trial cannot support the demo, evaluate MapLibre Compose with MapTiler Cloud Free. If service or connectivity is unavailable, run the local JSON check and the build without the environment variable, then resume from the pending external checks.

[Compose setup](https://developer.android.com/develop/ui/compose/setup) · [Navigation Compose](https://developer.android.com/develop/ui/compose/navigation) · [Gradle version catalogs](https://docs.gradle.org/current/userguide/version_catalogs.html) · [Mapbox Android setup](https://docs.mapbox.com/android/maps/guides/install/)

