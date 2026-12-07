# CampusLife

COMPX202/Y05853 Assignment One — Student ID: 20243007027.

CampusLife presents Facilities, Events, Clubs and Support information using the supplied course images and text. The home screen uses a 2×2 grid in portrait and a single row in landscape. Each button opens `DetailActivity` with its topic index; the three supplied resource arrays provide its title, content and image.

## Run

Open the project root in Android Studio, sync Gradle, select `app`, and run it on an emulator or device with Android 7.0 (API 24) or later.

The project uses the generated Gradle wrapper (9.6.0), Android Gradle Plugin 9.4.1, SDK 37 and a JDK 25 daemon. Use an Android Studio installation that supports this plugin version. Java source compatibility is 11.

From a Windows terminal with the Android SDK and JDK configured:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest --no-configuration-cache
```

## Structure

- `MainActivity.java`: four click handlers and explicit intents.
- `DetailActivity.java`: topic selection and resource-array lookup in `onCreate()`.
- `res/layout` and `res/layout-land`: responsive XML layouts.
- `res/values/arrays.xml`: the supplied titles, content and image names.
- `res/drawable/button_selector.xml`: normal and pressed button colours.

The history contains a separate commit for each assignment part, A–I. Verification details and screenshots are in `docs/verification.md`.
