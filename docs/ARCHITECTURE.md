# Orbit architecture

Orbit follows the modern Android architecture guidance in a deliberately
small form: a single Activity, Compose UI, ViewModels exposing
`StateFlow`, and a repository as the single source of truth.

## Layers

- **UI** (`ui/`) — Compose screens and reusable components. Composables
  render state and forward events; they contain no business logic and no
  data access.
- **ViewModels** (`ui/ViewModels.kt`) — `OrbitViewModel` exposes
  `StateFlow<OrbitData>` (habits, completions, focus sessions, preferences)
  and handles user actions. `FocusViewModel` owns the timer so rotation
  does not lose a sprint.
- **Domain** (`domain/`) — plain Kotlin models plus pure
  `StreakCalculator` / `StatsCalculator`. No Android dependencies, so the
  logic is covered by fast JVM unit tests.
- **Data** (`data/`) — Room entities/DAOs/database and
  `OrbitRepository`, which combines Room flows with DataStore preferences
  and maps entities to domain models.
- **Notifications** (`notifications/`) — WorkManager daily reminder,
  scheduler, and notification helper. Permission is requested only when
  the user enables reminders in Settings.

## Decisions

- **Manual DI instead of Hilt/Koin.** One repository, two ViewModels.
  `OrbitApplication` creates the database and repository and passes them
  through ViewModel factories. If Orbit grows (backend, sync, widgets),
  introducing Hilt later is a contained change.
- **No Coil.** Orbit loads no remote or user images; emoji avatars keep it
  fully offline and dependency-light.
- **Local-first.** Room + DataStore only. The repository boundary is where
  a future backend would slot in: same flows, remote-backed implementation.
- **Seed data** is created once on first launch and is ordinary user data
  afterwards — editable and deletable, never re-seeded after a reset.
- **Focus logging.** A finished sprint logs its full minutes; resetting
  logs whole minutes already focused (≥1), so effort is never discarded.

## Testing

`app/src/test` covers streaks (including the "unfinished today" grace
rule), weekly bucketing, completion percentage, repeat-day scheduling and
timer formatting. CI runs these tests and builds the APK on every push.
