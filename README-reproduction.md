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

## Before Module 2 · Profile navigation

1. Copy `profile_title`, `open_profile`, `back`, `profile_demo_name`, and `profile_demo_email` from `app/src/main/res/values/strings.xml`. Remove `profile_placeholder` if you copied the earlier version.
2. Copy `app/src/main/java/com/rentnear/app/ui/ProfileScreen.kt`. `ProfileScreen(onBack)` uses a separate scaffold so the tab bar is out of view while Profile is open. Its scrollable column shows a teal avatar and the two static demo values.
3. Replace `app/src/main/java/com/rentnear/app/ui/RentNearApp.kt` with the updated file. `RentNearTabScreen()` draws the shared toolbar and bottom bar. `RentNearApp()` pushes the `profile` route onto the current tab’s back stack and sets the opening and closing slide animations there.
4. Build and run. Open Profile from a tab, check that the tab bar is hidden, and use the toolbar arrow to return. Open Profile again and use Android Back. Repeat from another tab to confirm it returns to the correct screen.

[Navigation Compose](https://developer.android.com/develop/ui/compose/navigation)

## Module 2 · Day 3

The Kotlin paths below start at `app/src/main/java/com/rentnear/app/`. Begin with the Module 1 tabs and dummy Profile described above.

1. Copy `gradle/libs.versions.toml`, `build.gradle.kts`, and `app/build.gradle.kts`. These enable Hilt, Room, and KSP, declare the storage and lifecycle dependencies, and export the database schema to `app/schemas/`. Keep the existing Mapbox options in the Gradle files.
2. Copy `RentNearApplication.kt` and the changes in `app/src/main/AndroidManifest.xml` to initialize Hilt. Copy `app/src/main/res/xml/data_extraction_rules.xml` to exclude the local account data from backup and device transfer. Copy `data/local/AccountDao.kt`, `data/local/RentNearDatabase.kt`, `di/StorageModule.kt`, and the versioned schema under `app/schemas/`. `AccountDao.insert()` ignores an insert that would duplicate an email. `StorageModule.database()` opens a single Room database.
3. Copy `data/auth/PasswordHasher.kt` and `data/auth/AuthRepository.kt`. `PasswordHasher.create()` generates a random salt and a PBKDF2 digest off the UI thread. `matches()` verifies a supplied password using the saved parameters. `AuthRepository.register()` inserts the account. `signIn()` looks up that account and verifies the password.
4. Copy `ui/auth/AuthViewModel.kt`, `ui/auth/AuthScreens.kt`, and the current `app/src/main/res/values/strings.xml`. `AuthViewModel.register()` checks the name, email, password and confirmation. `signIn()` validates credentials. `AuthScreen()` renders both forms and passes their values to the ViewModel.
5. Copy `MainActivity.kt`. It shows `AuthScreen()` on launch and switches to the existing `RentNearApp()` when `AuthViewModel.signIn()` validates the credentials. The sign-in flag lives in the Activity’s ViewModel. Keep the Module 1 versions of `ui/RentNearApp.kt` and `ui/ProfileScreen.kt` from the preceding section.
6. Build with `.\gradlew.bat :app:assembleDebug :app:lintDebug`. Enable airplane mode on a test device and create an account with a made-up email. Check that registration rejects a mismatched password and a duplicate email. Try signing in with the wrong password and then the correct one. Open the dummy Profile from Discover and use Back to return.
7. Copy `app/src/androidTest/java/com/rentnear/app/LocalAuthSmokeTest.kt` and `app/src/androidTest/java/com/rentnear/app/ComposeAuthVerification.kt`. Run `.\gradlew.bat :app:connectedDebugAndroidTest` on a separate test device. `registerAndSignInLocally()` covers the Room account and credential checks. `createAccountSignInAndOpenModuleOneProfile()` covers the actual forms and dummy Profile using a synthetic account.

[Room](https://developer.android.com/training/data-storage/room) · [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)

