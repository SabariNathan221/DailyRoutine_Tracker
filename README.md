# LEVEL UP 2027

Personal Android application for health, strength, stamina, nutrition, recovery and placement preparation. English UI, dark theme, offline-first. No account or subscription required.

## Start here — Windows / Android Studio

1. Extract the ZIP to a normal local folder, for example `D:\project\LEVEL-UP-2027`. Do not open it from inside the ZIP.
2. Double-click **SETUP-WINDOWS.bat**. This obtains Gradle 8.9 from the official Gradle distribution server, checks its published SHA-256 checksum, and generates the standard wrapper. Internet is required for this one-time setup. The wrapper JAR is not bundled because this generation environment had no network access.
3. Open Android Studio → Open → select the extracted `LEVEL-UP-2027` folder (the one containing `settings.gradle.kts`). Wait for Gradle sync. If Android Studio asks for the SDK location, select your installed Android SDK. Install Android SDK Platform 35 in SDK Manager if it is missing. Set Gradle JDK to the Android Studio embedded JDK (17 or 21). Use the project's Gradle wrapper, not a different local Gradle version.
4. Choose Build → Generate App Bundles or APKs → Generate APKs (wording may vary by Studio version). Alternatively double-click **BUILD-APK.bat** after setup and SDK configuration.
5. The debug APK should appear at `app\build\outputs\apk\debug\app-debug.apk` if compilation succeeds. Transfer it to your phone, open it, and allow installation from that specific trusted source if Android prompts you. Disable that permission afterwards if desired. Alternatively connect the phone via USB and press Run in Android Studio.

No Kotlin source needs to be copied or pasted. The first sync downloads the Android Gradle Plugin, Kotlin, Compose, Room, WorkManager and other libraries. If a build error occurs, save the first error message and share it for troubleshooting. Do not randomly change Gradle, Kotlin or SDK versions.

## Daily use

- **Today:** choose a date with the arrows; check off scheduled tasks. Career completion is recorded from the Career tab. Rest days do not require workouts.
- **Career:** all 90 dated topic titles from the existing Todoist plan (19 Dec 2026 to 18 Mar 2027), with learning links and completion criteria. Browse all days, enter minutes, independently solved problems and evidence. Completion requires nonempty evidence and positive study time. Existing Todoist tasks are not modified. This is a local snapshot, not a live sync. Some original task descriptions were returned only as previews; corresponding links and criteria were reconstructed from the topic and nearby tasks. Completion status starts blank in this app.
- **Fitness:** four strength days (Mon/Tue/Thu/Fri), three easy cardio days (Mon/Wed/Sat), Sunday recovery. Record individual sets, weights and reps or seconds; remove incorrect sets. Record total walking/jogging distance, comfortable continuous jogging distance, duration, effort and symptoms. Cardio is optional when unwell. Increase intensity only when comfortable.
- **Food:** daily meal checklist based on the discussed routine. Enter actual daily calories, protein, water and optional creatine; record weight and sleep. Values are manually entered, not automatically calculated from meals. The suggested dinner assumes the earlier "4g" meant eggs; portions are flexible.
- **Progress:** rolling 7-day and 30-day summaries; actual weight, comfortable jogging distance and bench-press history; study time bars. No simulated progress is inserted into the database.
- **Settings:** opt-in approximate reminders and JSON export of logged data. Reminders may be delayed by Android battery management. Notification permission is required on Android 13+. Export is a readable data copy, not an in-app restorable backup in this release. Uninstalling the app deletes the local database.

## Design decisions and limitations

- Kotlin 2.0.21, AGP 8.7.3, Gradle 8.9, compile/target SDK 35, minimum Android 8.0 (API 26), Java 17 bytecode, Jetpack Compose Material 3, Room 2.7.2 and WorkManager.
- Fixed example routine times: 06:10 cardio, 07:15 breakfast, 11:00 oats, 13:00 lunch, 16:00 snack, 17:00 gym, 18:15 post-workout nutrition, 19:30 dinner, 20:00 study, 22:00 wind down. College hours were not confirmed. Time customization is not included in this version.
- Monday cardio overlaps a gym day; Wednesday and Saturday are easy cardio days. Sunday is a workout rest day. This was chosen to keep three morning cardio sessions and four strength sessions.
- No live Todoist sync, Samsung Health / Health Connect import, GPS tracking, automatic calorie estimation, AI assistant, cloud sync, progress photos or backup import. Those are future features. All current tracking is manual and local. No Internet permission is requested by the app itself; resource links open in the browser.
- The development environment lacked Android SDK, Gradle and network access. Android compilation, device testing, notifications, Room persistence and UI behavior could not be verified here. This is a source project, not a tested APK. Pure Kotlin schedule checks and data/XML validation passed (see TEST-REPORT.txt).

## Source map

- `app/src/main/java/com/levelup/personal/MainActivity.kt`: Compose UI and navigation, date-based forms, charts and settings.
- `Data.kt`: Room entities/DAO/database, ViewModel, asset loading and JSON export.
- `Plan.kt`: weekly exercise and routine schedule, completion scoring.
- `Reminders.kt`: WorkManager reminders and notification channel.
- `app/src/main/assets/career_plan.json`: 90-day career roadmap snapshot.
- `app/src/test/.../PlanTest.kt`: unit tests for scheduling and scoring.
- `SETUP-WINDOWS.bat`, `setup-windows.ps1`, `BUILD-APK.bat`: setup and build helpers.

## Health note

This is a tracking tool, not medical advice or a medical device. Persistent or unusually severe exertional breathlessness warrants medical evaluation before increasing training intensity. Stop exercising and seek urgent care for severe breathing difficulty, chest pain or fainting. Rest, nutrition and adequate sleep matter more than a perfect checklist score.
