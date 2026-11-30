# RentNear

RentNear is a native Android demo for finding sample rentals in Dhaka. You’ll be able to discover listings by location, compare costs, save favorites, and manage your own listings and drafts on your device.

## Run the foundation app

Open the repository root in Android Studio, configure a Gradle JDK (JDK 22 was used for setup), and install Android SDK Platform 37 and any build tools Gradle requests. Select an Android API 24 or newer device and run the app. On Windows, you can also build and lint it from the root:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

Discover, Map, Add, and Library have placeholder screens. The optional Mapbox build adds a Dhaka basemap to the Map tab. See the reproduction guide for configuration and checks.

## Architecture and services

Compose and Material 3 render the UI. Navigation Compose manages screen routes. Later modules add ViewModels, Hilt, Coroutines, and Flow. Room will supply listing data through `PropertyRepository`. `AuthRepository` will manage local accounts and sessions with Room and Preferences DataStore. Retrofit, OkHttp, and Kotlinx Serialization will import the hosted sample JSON. Coil will load photos, and WorkManager will refresh sample data.

The demo budget is **৳0**. The first map candidate is Mapbox’s card-free trial, with MapLibre Compose and MapTiler Cloud Free as the fallback. The sample feed is intended for static hosting on GitHub over HTTPS. Photos are in scope. Video walkthroughs are pending confirmation.

- [Daily development log](README-dev-log.md) for complete and pending checks.
- [Reproduction guide](README-reproduction.md) for rebuilding each day in another folder.

