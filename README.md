# Orbit — Habits & Focus 🪐

**Small habits. Steady orbit.**

Orbit is a native Android app that helps you keep small daily habits in a
steady loop. It does four things well instead of fifty things badly:
see today's habits, manage them, focus in gentle sprints, and watch your
progress grow.

🎨 **Figma design:** https://www.figma.com/design/AmamCDs3H7BAEPA2otr60n
(design system, onboarding, Today light/dark, Focus, Stats, habit editor)

📦 **Download the APK:** see the
[latest GitHub Release](https://github.com/MainSoheil/orbit-habits-android/releases/latest)
(`orbit-1.0.0-debug.apk`, Android 8.0 / API 26 or newer).

## Screenshots

Design previews from the Figma design system (the app implements these screens natively in Jetpack Compose):

| Today | Focus | Stats |
| --- | --- | --- |
| ![Today](docs/screenshots/today-light.svg) | ![Focus](docs/screenshots/focus.svg) | ![Stats](docs/screenshots/stats.svg) |

## Features

- **Today** — greeting, animated progress ring, current streak, and today's
  scheduled habits with one-tap completion and haptic feedback.
- **Habits** — create, edit, archive/restore and delete habits (with
  confirmation); emoji + colour identity, repeat days (daily / weekdays /
  custom), search, per-habit streak and last-7-days dots.
- **Focus** — 15/25/45/60-minute sprint timer with animated ring,
  pause/resume/reset, optional link to a habit, completion notification,
  and focus minutes logged to Stats.
- **Stats** — current and best streak, 30-day completion %, weekly focus
  time, 7-day completion chart, and achievements computed from your data.
- **Onboarding** — three-page introduction with optional name, shown once.
- **Settings** — profile name, light/dark/system theme, daily reminder
  (WorkManager + notification permission requested only when enabled),
  share sheet, and reset-all-data with confirmation.
- **Local-first** — Room database + DataStore preferences. No account,
  no tracking, works fully offline. Five sample habits are seeded on first
  launch so the app feels alive; delete or edit them freely.

## Technology

- Kotlin, Jetpack Compose, Material 3
- Navigation Compose, ViewModel + StateFlow, Kotlin Coroutines
- Room (habits, completions, focus sessions), DataStore (preferences)
- WorkManager (daily reminder), Android notifications, haptics
- Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`)
- No DI framework (manual container in `OrbitApplication` — the app is small
  enough that Hilt/Koin would add more complexity than they remove) and no
  image-loading library (Orbit has no remote images).

## Architecture

```
UI (Compose screens + components)
  │  StateFlow<OrbitData> / UiState
ViewModels (OrbitViewModel, FocusViewModel)
  │
OrbitRepository  ← single source of truth
  ├── Room database (habits / completions / focus_sessions)
  └── DataStore (name, theme, onboarding, reminder)
Domain: Habit, Completion, FocusSession, StreakCalculator, StatsCalculator (pure, unit-tested)
```

Business logic lives in the domain calculators and ViewModels, never in
composables. Because the UI only talks to `OrbitRepository`, a future
backend can replace the local implementation behind the same flows.
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) and
[docs/DESIGN.md](docs/DESIGN.md).

## Project structure

```
app/src/main/java/com/mainsoheil/orbit/
  MainActivity.kt          entry point + navigation graph
  OrbitApplication.kt      manual DI container
  data/                    Room entities/DAOs/database, repository, DataStore
  domain/                  models + streak/stats calculators
  ui/                      theme, components, screens, ViewModels
  notifications/           reminder worker, scheduler, notification helper
app/src/test/              unit tests for domain logic
docs/                      design + architecture notes, screenshots
.github/workflows/         CI: tests, APK build, GitHub Release
```

## Build and run

Requirements: Android Studio (recent) or JDK 17 + Android SDK 35.

1. Clone the repository and open it in Android Studio.
2. If the Gradle wrapper jar is missing, Android Studio will offer to
   generate it, or run `gradle wrapper --gradle-version 8.11.1` once.
3. Run the `app` configuration on an emulator or device (API 26+).

Command line:

```bash
./gradlew :app:testDebugUnitTest   # unit tests
./gradlew :app:assembleDebug       # debug APK
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Install on a connected phone:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Signing

Release builds from GitHub Actions are currently **debug-signed testing
builds**, clearly labelled as such. They install and run normally, but a
future production-signed build cannot upgrade over them (fresh install
required) because Android requires the same signing key for updates.

To configure production signing later:

1. Generate a keystore locally and keep it private — never commit it:
   `keytool -genkeypair -v -keystore orbit-release.jks -alias orbit -keyalg RSA -keysize 2048 -validity 10000`
2. Add GitHub Actions secrets: `KEYSTORE_BASE64` (base64 of the keystore),
   `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
3. Add a `signingConfigs.release` block reading those values from
   environment variables / `keystore.properties` (gitignored), and build
   `:app:assembleRelease` in CI.

## Future ideas

- Home-screen widget with today's progress
- Per-habit reminders and notification actions ("Done" from the shade)
- Focus sounds and break timer
- Data export/import (JSON) and optional backend sync
- Wear OS companion

## Licence

MIT — see [LICENSE](LICENSE).
