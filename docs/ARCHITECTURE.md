# Architecture

This document explains how Momentum Calendar is put together and why. For setup and usage, see the [README](../README.md).

## Overview

The app is a single screen built with **MVVM + Repository** and a **unidirectional data flow**:

```mermaid
sequenceDiagram
    participant U as User
    participant A as MainActivity
    participant VM as MainViewModel
    participant R as TaskRepository
    participant DB as Room (SQLite)

    U->>A: taps score chip, enters "6"
    A->>VM: updateScore(task, "6")
    VM->>VM: TaskRules.parseScore() validates
    VM->>R: updateTask(task.withScore(6))
    R->>DB: UPDATE (on I/O executor)
    DB-->>R: invalidation: tasks + daily totals re-queried
    R-->>VM: LiveData<List<Task>>, LiveData<List<DailyScore>>
    VM->>VM: MomentumCalculator.calculate(...)
    VM-->>A: tasks, momentum map, summary
    A->>A: re-render list and calendar colors
```

Writes are fire-and-forget. The UI never refreshes itself after a write. Instead, Room notices that the `tasks` table changed and re-emits the queries that depend on it, and everything downstream recomputes. This removed a whole class of bugs from the original version, which used a `Handler.postDelayed(100ms)` to "wait" for a write before re-reading.

## Layers

| Layer | Package | Responsibility | Android dependencies |
|---|---|---|---|
| UI | `ui.main` | Render state, forward events, calendar decoration | Yes |
| State | `ui.main.MainViewModel` | Combine streams into screen state, apply rules | Lifecycle only |
| Domain | `domain` | Momentum algorithm, input validation | **None** |
| Data | `data.repository`, `data.local` | Persistence and querying | Room |

### UI: `MainActivity`, `TaskAdapter`, `MomentumDayDecorator`

- `MainActivity` binds views, observes `LiveData` and translates clicks into ViewModel calls. It has no business logic.
- `TaskAdapter` is a `ListAdapter` with `DiffUtil` and stable IDs, so edits animate in place instead of redrawing the whole list.
- `MomentumDayDecorator` plugs into the calendar widget's `DayDecorator` extension point and tints each day using `MomentumColors`.
- Swipe-to-delete draws its own background and icon on the canvas (`ItemTouchHelper.onChildDraw`), and offers **Undo**, which re-inserts the task with its original id.
- Edge-to-edge layout with explicit window-inset handling, as required for target SDK 35 and above.

### State: `MainViewModel`

All screen state is derived from one input, the **selected date**:

```text
selectedDate ──switchMap──▶ repository.observeTasks(date) ──▶ tasks
repository.observeDailyScores() ──map(MomentumCalculator)──▶ momentum
selectedDate ──map(date ≤ today)──▶ canAddTasks
(selectedDate, tasks, momentum) ──MediatorLiveData──▶ summary
```

The ViewModel takes its dependencies in the constructor (`TaskRepository`, `java.time.Clock`). It's created through a `ViewModelInitializer` that pulls them from `AppContainer`. Because "today" comes from the injected `Clock`, it's re-evaluated on each selection, which fixes the original bug where "today" froze at app start and broke after midnight. It also makes tests deterministic.

### Domain: `MomentumCalculator`, `TaskRules`

Plain Java with no Android imports:

- **`MomentumCalculator.calculate(List<DailyScore>)`** walks from the first logged day, day by day, applying *decay → add → clamp*. Days with no tasks are filled **in memory**, so no placeholder rows are written to the database. It keeps going past the last logged day until momentum reaches zero, which is what makes a streak visibly fade into the following days.
- **`TaskRules`** handles score parsing (`-10..10`, optional `+`, rejects decimals and overflow) and name validation (trimmed, 1–40 characters).

### Data: `TaskRepository`, Room

```text
tasks
├── id     INTEGER PRIMARY KEY AUTOINCREMENT
├── date   TEXT NOT NULL      -- ISO-8601, e.g. "2026-10-22" (indexed)
├── name   TEXT NOT NULL
└── score  INTEGER NOT NULL
```

- `TaskDao.observeDailyScores()` is a SQL aggregate, `SELECT date, SUM(score) AS total FROM tasks GROUP BY date ORDER BY date`, so the database does the summing.
- The schema is exported to `app/schemas/` and checked into git, so future migrations can be reviewed and tested.
- `RoomTaskRepository` runs writes on a single serial executor, so they're applied in order and never touch the main thread.

## Key decisions

| Decision | Why |
|---|---|
| **One row per task** instead of a JSON map per day | The original stored `HashMap<name, score>` as JSON in one column. That forced task names to be unique (it appended " 1", " 2", …), corrupted a task named "5" when its score was set to 5, and made aggregation impossible in SQL. A real table with an id fixes all three. |
| **ISO-8601 date strings** (`yyyy-MM-dd`) | They're locale-independent and sort chronologically as plain strings, so `ORDER BY date` just works. The old `dd.MM.yyyy` format sorted incorrectly (`01.02` < `31.01`). |
| **`minSdk 26`** | `java.time` is available natively, so there's no desugaring and none of the `if (SDK_INT >= O)` branches that previously left variables `null` on older devices. It covers the vast majority of active devices. |
| **Manual DI** (`AppContainer`) instead of Hilt/Dagger | One screen and two dependencies don't justify an annotation-processing framework. The container still gives tests a seam to inject an in-memory database and a fixed clock. |
| **LiveData** rather than Kotlin Flow | The project is Java. LiveData is lifecycle-aware, integrates directly with Room, and composes with `switchMap`, `map` and `MediatorLiveData`. |
| **Calendar widget vendored as source** | The upstream library is unmaintained, and the Hebrew weekday workaround added in v1 (`split(" ")[1]`) crashed for languages whose short weekday names are longer than three characters and have no space (e.g. French "dim."). Vendoring allowed a proper fix, with the changes marked per Apache-2.0. |
| **Screenshots from a real emulator, plus rendered by tests** | The README images and GIF come from the app running on an emulator with seeded data ([`scripts/capture_screenshots.sh`](../scripts/capture_screenshots.sh)), so they show exactly what a user sees, including the system bars, keyboard and menus. Robolectric's native graphics mode also renders every screen in CI, catching layout crashes without an emulator. |

## Testing strategy

| Level | Tool | Example |
|---|---|---|
| Pure logic | JUnit + Truth | `MomentumCalculatorTest`: gaps, clamping, ordering |
| ViewModel | `InstantTaskExecutorRule` + `FakeTaskRepository` | add → edit → delete → undo |
| Database | Robolectric + in-memory Room | `SUM ... GROUP BY` ordering across a year boundary |
| UI rendering | Robolectric `GraphicsMode.NATIVE` | every screen in English and Hebrew RTL, light and dark, plus the dialog |
| Older Android | Robolectric on API 26 and 28 | full add → rename → score flow on Android 8.0 and 9 |
| Real device | Android 9 emulator in CI | install, launch, add a task, fail on any crash |

CI runs lint, all tests, an APK build and a smoke test on a real **Android 9 emulator** on every pull request ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)).

### Branches, versions and releases

Work happens on feature branches cut from `develop`. Nobody commits to `develop` or `master` directly. The version lives in [`version.properties`](../version.properties) and is bumped only by CI, through [`scripts/bump_version.sh`](../scripts/bump_version.sh). `VERSION_CODE` goes up by one on every bump, so each APK installs over the previous one.

| When | Workflow | What happens |
|---|---|---|
| Push to `develop` | [`develop.yml`](../.github/workflows/develop.yml) | Full CI suite → patch bump on `develop` (2.1.3 → 2.1.4) → APK published as the rolling **develop-latest** pre-release |
| Sundays 05:00 UTC, or run by hand | [`weekly-release.yml`](../.github/workflows/weekly-release.yml) | Skipped if `develop` has no changes. Otherwise: full CI suite on the `develop` commit → `master` fast-forwarded to it → minor bump (2.1.4 → 2.2.0) and `v2.2.0` tag → release APK on the Releases page → `develop` synced back to `master` |
| Push a `v*` tag by hand | [`release.yml`](../.github/workflows/release.yml) | Builds a minified release APK and attaches it to a GitHub Release |

## What changed from v1

| Area | v1 | v2 |
|---|---|---|
| Build | AGP 8.1, Gradle 8.5, Windows-only JDK path | AGP 9.5, Gradle 9.6, Kotlin DSL, version catalog |
| SDK | compile 34, target 33, min 14 | compile/target 37, min 26 |
| Storage | JSON map per day, placeholder rows for empty days | Normalized `tasks` table, gaps computed in memory |
| Data flow | Manual re-reads with a 100 ms delay | Room `LiveData` re-emits after writes |
| Bugs fixed | Crash below API 26, race on color refresh, `REPLACE` overwriting days, stale "today", calendar jumping back to the current month, locale crash in weekday labels | — |
| UX | Hebrew only, no undo | English + Hebrew (RTL), working undo, validation messages, summary header, empty states |
| Tests | 1 upstream test class | 65 tests across 8 suites, including Android 8.0/9 |
| CI/CD | None | GitHub Actions CI and release pipeline |

> **Note:** v2 uses a new application ID (`com.adidimri.momentum`) and a new database, so it installs alongside v1 rather than upgrading it.
