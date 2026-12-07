# Verification

Checked on 7 December 2026 using Android Studio, a Medium Phone emulator with Android 15 (API 35), a 1080 × 2400 display and 420 dpi.

## Build and source checks

- Debug application and Android test APKs build successfully.
- Android Lint reports **0 errors and 0 warnings**.
- The project is Java, named AssignmentOne, with minimum API 24 and app name CampusLife.
- Layouts use flexible dimensions. The welcome title is the specified 40sp; other text uses platform text appearances.
- Portrait has four image buttons in a 2×2 grid; landscape has one row of four.
- Normal and pressed colours are #1B5E20 and #66BB6A.
- All five provided PNGs retain their original bytes. They are stored in drawable-nodpi so layout scaling controls their display.
- The supplied arrays.xml is preserved. Java reads the matching title, content and image in onCreate(), without if statements or switch cases.
- Java names and comments are concise English. Template TODOs and unused template resources were removed.

## Device tests

CampusLifeTest passes **5 tests in portrait and 5 in landscape**, with an explicit expected-orientation argument and a runtime configuration assertion.

| Check | Result |
| --- | --- |
| Grid shape, visible buttons and click listeners | Pass |
| All four buttons open the correct topic, title, body and bitmap, then return home | Pass |
| Each topic survives Activity recreation and all content can be reached | Pass |
| Missing, negative and oversized topic identifiers stay within the arrays | Pass |
| All four selectors use the exact normal and pressed colours | Pass |

The home screen was also checked at 720 × 1280, 320 dpi and 130% system font size in both orientations. Display size, density and font size were restored afterwards.

To repeat the orientation tests with a connected emulator:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest --no-configuration-cache -Pandroid.testInstrumentationRunnerArguments.expectedOrientation=1
.\gradlew.bat :app:connectedDebugAndroidTest --no-configuration-cache -Pandroid.testInstrumentationRunnerArguments.expectedOrientation=2
```

The tests explicitly request the selected orientation before checking the Activity.

## Screenshots

| Screen | Screenshot |
| --- | --- |
| Portrait home | [Open](screenshots/home-portrait.png) |
| Landscape home | [Open](screenshots/home-landscape.png) |
| Facilities | [Open](screenshots/facilities.png) |
| Events | [Open](screenshots/events.png) |
| Clubs | [Open](screenshots/clubs.png) |
| Support | [Open](screenshots/support.png) |
