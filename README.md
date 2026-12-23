# FitGym

[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android API 24+](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)

FitGym is an Arabic-first Android fitness app built with **Kotlin** and **Jetpack Compose** (Material 3, dark theme, RTL). It has a 48-exercise library across 6 muscle groups, 5 ready-made training plans with their own training days, a customizable "today's workout" with sets/reps/weights and a rest timer, statistics, full session history, favorites, a profile/settings screen, workout reminders, and JSON backup export/import. Everything is stored locally on the device — no account and no server.

- **Version:** 3.0 (versionCode 3)
- **applicationId:** `com.ebrahemelmetwaly.fitgym`
- **Minimum Android version:** API 24 (target API 36)

## Download

📱 **[Download FitGym APK](https://github.com/ebrahemelmetwaly/FitGym/releases/latest/download/FitGym.apk)** — install it on an Android phone (API 24+) to try the app. If Android asks, allow installs from your browser.

## Demo

▶️ Watch the FitGym demo video — a one-minute walkthrough of the app: home and plans, muscle groups and exercises, today's workout with the rest timer, statistics, history, favorites, and profile.

https://github.com/user-attachments/assets/62c1d6e4-7923-4de5-b7fc-35fd0bda2d2d

## Screenshots

| Splash | Home | Muscle groups |
| --- | --- | --- |
| <img src="docs/screenshots/01-splash.png" width="220" alt="FitGym splash screen"> | <img src="docs/screenshots/02-home.png" width="220" alt="FitGym home screen with weekly summary and plans"> | <img src="docs/screenshots/03-muscles.png" width="220" alt="FitGym muscle groups screen"> |

| Exercise library | Today's workout | Profile |
| --- | --- | --- |
| <img src="docs/screenshots/04-exercises-chest.png" width="220" alt="FitGym chest exercises"> | <img src="docs/screenshots/05-workout-today.png" width="220" alt="FitGym today's workout screen"> | <img src="docs/screenshots/06-profile.png" width="220" alt="FitGym profile screen"> |

## Navigation

A seven-destination bottom bar is always visible on the main screens:

| Destination | Screen |
| --- | --- |
| الرئيسية (Home) | Weekly summary, the 5 plans, recent sessions |
| التمارين (Exercises) | The 6 muscle groups and the exercise library |
| اليوم (Today) | Today's workout for the selected plan and day |
| إحصائيات (Statistics) | Weekly volume, streak, average completion, best weights |
| السجل (History) | All saved sessions with details and deletion |
| المفضلة (Favorites) | Favorite exercises |
| الملف (Profile) | Profile, settings, reminders, and backup |

Exercise lists and exercise details open on top of these destinations.

## Exercise library and images

- **48 exercises**, 8 for each of the **6 muscle groups**: صدر (chest), ظهر (back), رجل (legs), كتف (shoulders), ذراع (arms), كور (core).
- Each exercise has an Arabic and English name, equipment, difficulty level, set count and rep range, performance steps, common mistakes, and a safety tip.
- Search matches Arabic name, English name, equipment, and muscle, with Arabic-aware normalization (ة/ه, ي/ى, hamza forms, diacritics and tatweel are unified), plus filters by muscle group, equipment, and difficulty, a favorites-only view, and a live result count.
- **Images:** every exercise and every muscle group uses realistic-style generated imagery. The two body figures on the muscles screen — labelled **«الجزء الأمامي»** (front) and **«الجزء الخلفي»** (back) — are realistic-style generated figures on a transparent background, so they blend directly into the app background. These are generated pictures in a realistic style, **not real photographs** of people.

## Training plans

Today's workout is generated from the selected plan and training day, using real library exercises with their own set counts and rep ranges. Switching plan or day produces a genuinely different workout.

| Plan | Days |
| --- | --- |
| جسم كامل — Full Body (3 days/week) | اليوم ١ (جسم كامل أ) · اليوم ٢ (جسم كامل ب) · اليوم ٣ (جسم كامل ج) |
| بوش بول ليج — Push Pull Legs (default; 3 day templates repeated twice a week, 6 days/week) | يوم الدفع (صدر وكتف وترايسبس) · يوم السحب (ظهر وكتف خلفي وبايسبس) · يوم الرجل (رجل وكور) |
| أرنولد سبليت — Arnold Split (3 day templates repeated twice a week, 6 days/week) | صدر + ظهر · كتف + ذراع · يوم الرجل |
| كل عضلة يوم — Bro Split (5 days/week) | يوم الصدر · يوم الظهر · يوم الكتف · يوم الذراع · يوم الرجل |
| علوي / سفلي — Upper / Lower (4 days/week) | علوي ١ · سفلي ١ · علوي ٢ · سفلي ٢ |

## Today's workout

- Sets are grouped in one card per exercise: numbered set rows with editable **actual reps** and **weight** and a done check. Weights are stored in kilograms internally and can be displayed in pounds from settings.
- **Training volume** is weight (kg) × actual reps, summed over completed sets only.
- **Customization:** add or remove sets, replace an exercise with another exercise for the same muscle, and move exercises up or down.
- Progress (sets, weights, reps, done state, selected plan and day) is saved on the device and survives closing the app. Switching plan or day while there is unsaved progress asks for confirmation first.
- Finishing with **zero completed sets is refused** — an empty session is never saved. After a successful save the session goes to history, the plan advances to its next day, and today's workout resets, so the same workout cannot be saved twice.
- **Rest timer** with the default duration from settings; it beeps and vibrates when it finishes and can post a rest-finished notification.
- Numbers are shown with Western digits, and Arabic-digit input (١٢٫٥, 12,5, …) is accepted in numeric fields.

## Statistics, history, and favorites

- **Statistics:** total sessions, current day streak, average completion percentage, this week's training volume, a weekly-volume chart for the last 8 weeks (weeks start on Saturday), and the best weight per exercise.
- **History:** every saved session with its date, plan and day, completed/total sets, completion percentage, and volume; single sessions or the whole history can be deleted after confirmation.
- **Favorites:** mark exercises from the library cards or the details screen; they are collected on their own screen and saved on the device.

## Profile, settings, and reminders

- **Profile/settings:** name, body weight, height, goal, kg/lb display unit, and default rest duration.
- **Workout reminders:** scheduled notifications on chosen weekdays at a chosen time. The notification permission is requested in the app when reminders are enabled.

## Backup and data migration

- **JSON backup:** export and import sessions, favorites, settings, selected plan/day, and the in-progress workout as a versioned (v3) JSON file from the profile screen. Android backup rules also include the app's preferences.
- **Migration:** data saved by the older format (sessions, favorites, selected plan/day in SharedPreferences) is migrated to the versioned JSON state without losing sessions or favorites, and the legacy keys are kept mirrored as a fallback.
- Because the applicationId changed in v3, Android installs v3 as a new app next to an older build instead of upgrading it in place; use backup export/import to move data across if needed.

## Design

- Arabic-first RTL interface in the embedded **IBM Plex Sans Arabic** font (SIL Open Font License 1.1), Material 3 dark theme, and the FitGym dumbbell app icon at all densities.
- 48dp touch targets and accessibility semantics on interactive elements.

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- ViewModel (`AndroidViewModel`) with StateFlow
- SharedPreferences with a versioned JSON state document (Android's built-in `org.json`, no extra libraries)
- Gradle wrapper / Android Studio

## Building and running

1. Open this project folder in Android Studio.
2. Let Gradle sync finish.
3. Run the `app` configuration on an emulator or a connected Android device (API 24+).

From the command line (with a JDK and the Android SDK installed):

```bash
./gradlew assembleDebug          # debug APK
./gradlew installDebug           # build and install on a connected device/emulator
```

### Release builds and signing

Release code shrinking/optimization is enabled, but **no signing key is configured yet** — that is deliberately left to the app owner. `./gradlew assembleRelease` therefore produces an **unsigned** release APK that cannot be installed or distributed as-is. Before shipping a release build, the owner needs to create a keystore and add a `signingConfigs` block in `app/build.gradle.kts`.

## Tests

```bash
./gradlew testDebugUnitTest            # JVM unit tests (37 tests)
./gradlew connectedDebugAndroidTest    # instrumented tests on a device/emulator (4 tests)
```

- **Unit tests** (`app/src/test/`) cover the exercise library and plan days, workout generation, volume math, zero-progress session rejection, workout customization (add/remove sets, add exercise block, replace, move), weekly summary/volumes and day streak, Arabic text normalization and localized number parsing, and reading the legacy (pre-v3) saved-data format.
- **Instrumented tests** (`app/src/androidTest/`) verify the installed package name (`com.ebrahemelmetwaly.fitgym`) and the backup JSON encode/decode round-trip, which needs Android's real `org.json`.

## Project structure

```text
app/src/main/java/com/example/fitgym/
├── data/        # Models, exercise/plan/muscle data, exercise image mapping
├── navigation/  # Routes and tab navigation
├── ui/          # Compose screens, components, and theme
├── util/        # Workout logic, Arabic text, backup JSON, legacy parsing, reminders
└── viewmodel/   # Workout state, favorites, history, settings, persistence
app/src/main/res/
├── drawable-nodpi/  # Generated exercise, muscle, and body-figure images
└── font/            # IBM Plex Sans Arabic
app/src/test/        # JVM unit tests
app/src/androidTest/ # Instrumented tests
```

## Author

Built by **Ebrahem Elmetwaly**.

- GitHub: [github.com/ebrahemelmetwaly](https://github.com/ebrahemelmetwaly)
- LinkedIn: [linkedin.com/in/ebrahem-elmetwaly-27999132a](https://www.linkedin.com/in/ebrahem-elmetwaly-27999132a/)
