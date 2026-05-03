# Bible Clock

A smartwatch app that, every minute, shows a Bible verse whose chapter:verse
matches the current time. At 5:10 it might show **Mark 5:10**. At 7:23 it might
show **Matthew 7:23**. Each day the app rotates through different books that
contain the same chapter:verse, so the same minute on a different day shows a
different verse.

Two implementations:

- `watchos/` — SwiftUI app for Apple Watch (watchOS 10+)
- `wearos/`  — Kotlin + Compose for Wear OS app (Wear OS 3+)
- `data/`    — shared `verses.json` (KJV, public domain) and the Python script
               that generated it

> **Note on "watch faces":** Apple does not allow third-party watch faces, so
> the watchOS app is a full-screen *app* (not a face). Wear OS does support
> third-party watch faces, but the dynamic text required here is awkward in the
> Watch Face Format — so the Wear OS version is also a regular app. Both run
> full-screen and look like a face when launched.

## How verses are picked

For time `H:MM`:

1. `chapter = H` (12-hour by default; tap the screen twice on Apple Watch or
   tap once on Wear OS to toggle 24-hour, where chapter 24 = midnight).
2. `verse = MM`, with `MM = 00` falling back to verse 1.
3. Look up every book in the KJV that has chapter `H` and verse `MM`.
4. Pick one of those books deterministically using the day-of-era as the index,
   so the choice is stable for the entire day and rotates daily.
5. If no book has that exact verse (e.g. 4:55 — chapter 4 rarely has 55+
   verses), walk down to the nearest covered verse in the same chapter and
   show a small "(showing nearest)" note.

Coverage: 1347 of 1416 possible (chapter, verse) cells across chapters 1–24,
verses 1–59. The data set has 22,569 verse entries (~3.7 MB JSON).

## watchOS

Source: `watchos/BibleClock Watch App/`

```
BibleClockApp.swift   # @main entry point
ContentView.swift     # the watch face UI
VerseProvider.swift   # loads verses.json, picks verse for a time
```

### Build and run

I'm shipping source files, not a generated `.xcodeproj`, because Xcode project
files are brittle and best generated locally.

1. Open Xcode (15 or newer).
2. **File → New → Project → watchOS → App**. Name it `BibleClock`,
   interface SwiftUI, language Swift. Untick "Include Tests" if you don't want
   them.
3. Replace the auto-generated `BibleClockApp.swift` and `ContentView.swift`
   with the ones from `watchos/BibleClock Watch App/`.
4. Drag `VerseProvider.swift` into the project (target membership: the watch
   app target).
5. Drag `data/verses.json` into the project as well (target membership: watch
   app, "Copy items if needed" on).
6. Set the deployment target to watchOS 10.0+.
7. Run on the watch simulator or a paired Apple Watch.

Double-tap the screen to toggle 12/24-hour mode.

## Wear OS

Project: `wearos/` — a complete Gradle project.

```
wearos/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/bibleclock/
            ├── MainActivity.kt
            └── VerseProvider.kt
```

### Build and run

1. Install Android Studio (Hedgehog or newer) with the Wear OS SDK.
2. From `wearos/`, generate the Gradle wrapper if you don't have a system
   `gradle`:
   ```
   gradle wrapper --gradle-version=8.10
   ```
3. Open the `wearos/` folder in Android Studio. Let it sync.
4. The `preBuild` task copies `../data/verses.json` into `app/src/main/res/raw/`
   automatically. You can also run `./gradlew :app:copyVerses` manually.
5. Create a Wear OS AVD (or pair a watch) and run the `app` configuration.

Tap the screen to toggle 12/24-hour mode.

## Regenerating verse data

`data/build_verses.py` builds `verses.json` from a KJV source JSON in the
[thiagobodruk/bible](https://github.com/thiagobodruk/bible) format:

```
curl -L -o /tmp/kjv.json https://raw.githubusercontent.com/thiagobodruk/bible/master/json/en_kjv.json
python3 data/build_verses.py /tmp/kjv.json data/verses.json
```

Swap in BBE (`en_bbe.json`) for a more modern, simpler English. The script
filters to chapters 1–24 and verses 1–59 — everything a clock will ever show.

## Licensing

- Code: do whatever you want with it.
- KJV text: public domain.
