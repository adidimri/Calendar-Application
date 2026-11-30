<div align="center">

# Momentum Calendar

**A habit calendar that remembers your streaks.** Score what you do each day, and watch the calendar turn green as good days build on each other or red when a rough patch takes hold.

[![CI](https://github.com/adidimri/Calendar-Application/actions/workflows/ci.yml/badge.svg)](https://github.com/adidimri/Calendar-Application/actions/workflows/ci.yml)
![Min SDK](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![License](https://img.shields.io/badge/license-Apache--2.0-blue)

<img src="docs/demo.gif" width="300" alt="Demo: browsing days, adding and scoring a task turns the calendar green, then switching to dark mode from the menu">

</div>

## Screenshots

| Month overview | Hebrew (RTL) | Editing a score | A future day |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/main_en.png" width="200"> | <img src="docs/screenshots/main_he.png" width="200"> | <img src="docs/screenshots/edit_score_en.png" width="200"> | <img src="docs/screenshots/future_day_en.png" width="200"> |

| Dark mode | Dark mode, Hebrew | Dark mode, editing | The ⋮ menu |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/main_en_dark.png" width="200"> | <img src="docs/screenshots/main_he_dark.png" width="200"> | <img src="docs/screenshots/edit_score_en_dark.png" width="200"> | <img src="docs/screenshots/menu_en.png" width="200"> |

> The screenshots and the GIF are captured from the app running on an Android emulator, with a month of seeded demo data, by [`scripts/capture_screenshots.sh`](scripts/capture_screenshots.sh). See [Testing](#testing).

## Why

Most habit trackers treat every day in isolation: you either did the thing or you didn't. Real life has **momentum**. A week of good sleep makes the next good day easier, and a few bad days in a row are harder to recover from than one. Momentum Calendar makes that visible: each day's color reflects not just that day, but the trend leading up to it.

## Features

- **Score your day.** Log anything you did, good or bad, and give it a score from −10 to +10.
- **Momentum coloring.** Every calendar day is tinted green or red, with intensity based on your running momentum, so streaks stand out at a glance.
- **Trends fade naturally.** Momentum decays a step each day, so the calendar shows a streak fading out into the coming days.
- **Fast editing.** Tap a name or score to edit it with inline validation. Swipe a task either way to delete it, with **Undo**.
- **Honest history.** Today and past days can be scored, but future days can't.
- **Light and dark mode.** Follows the system theme by default. Switch with **Dark mode** in the ⋮ menu, and the app remembers your choice.
- **English and Hebrew**, with a full right-to-left layout and per-app language selection on Android 13+.
- **Offline and private.** Everything is stored locally in a Room (SQLite) database.

## How momentum works

For each day in order, starting from `m = 0`:

```text
m = m - sign(m)                 # 1. decay one step towards zero
m = m + (sum of today's scores) # 2. add the day's score
m = clamp(m, -10, +10)          # 3. keep it in range
```

The color's opacity is `|m| / 10`: green when `m > 0`, red when `m < 0`, and no tint at zero.

| Day | Tasks | Day score | Momentum | Why |
|---|---|---:|---:|---|
| Mon | Morning run +3 | +3 | **+3** | 0 → +3 |
| Tue | Read +3 | +3 | **+5** | decays to +2, then +3 |
| Wed | *(nothing logged)* | 0 | **+4** | decays only |
| Thu | Junk food −2, Late night −4 | −6 | **−3** | +3 after decay, then −6 |

The algorithm lives in a single pure-Java class, [`MomentumCalculator`](app/src/main/java/com/adidimri/momentum/domain/MomentumCalculator.java), with [11 unit tests](app/src/test/java/com/adidimri/momentum/domain/MomentumCalculatorTest.java).

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 17 |
| UI | Android Views, Material 3, RecyclerView `ListAdapter` + `DiffUtil` |
| Architecture | MVVM + Repository, unidirectional data flow with `LiveData` |
| Persistence | Room 2.8 (SQLite) with an exported, versioned schema |
| Dependency injection | Small hand-written container ([`AppContainer`](app/src/main/java/com/adidimri/momentum/AppContainer.java)) |
| Testing | JUnit 4, Truth, Robolectric (Room + UI rendering), `InstantTaskExecutorRule` |
| Build | Gradle 9.6 (Kotlin DSL), AGP 9.5, version catalog, R8 minification |
| CI/CD | GitHub Actions: lint, tests, APK and an Android 9 emulator smoke test on every PR and every push to `develop`; automatic version bumps; weekly `develop` → `master` releases publish an APK |

## Architecture

```mermaid
flowchart LR
    subgraph UI
        A[MainActivity] -- events --> VM[MainViewModel]
        VM -- LiveData state --> A
    end
    subgraph Domain
        MC[MomentumCalculator]
        TR[TaskRules]
    end
    subgraph Data
        R[(TaskRepository)] --> RR[RoomTaskRepository]
        RR --> DAO[TaskDao] --> DB[(Room / SQLite)]
    end
    VM --> R
    VM --> MC
    VM --> TR
```

- **The UI only renders state.** `MainActivity` observes `LiveData` and forwards user events. It holds no business logic.
- **The selected date drives everything.** The task list is a `switchMap` over the repository, and the momentum map is derived from a SQL aggregate (`SUM(score) GROUP BY date`) that Room re-emits after every write. Nothing has to be refreshed manually.
- **The domain logic is pure Java.** The momentum and validation rules have no Android dependencies, so they're trivial to test.
- **Testable by design.** The ViewModel depends on a `TaskRepository` interface and a `java.time.Clock`, so tests use an in-memory fake and a fixed "today".

More detail, including the data model and key design decisions, is in **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**.

## Getting started

### Download

Grab the latest APK from the **[Releases](https://github.com/adidimri/Calendar-Application/releases)** page and install it on any device running Android 8.0 (API 26) or newer. Every pull request is also smoke-tested on an **Android 9 emulator** in CI.

Want to try what's coming next? The **develop-latest** pre-release on the same page always holds the newest build of the `develop` branch.

### Build from source

**Prerequisites**

- [Android Studio](https://developer.android.com/studio) (a recent stable version that supports AGP 9.5), or the command-line tools
- JDK 17 or newer (Android Studio ships one)
- Android SDK Platform 37 (Android Studio installs it automatically on first sync)

**Steps**

```bash
git clone https://github.com/adidimri/Calendar-Application.git
cd Calendar-Application
./gradlew assembleDebug        # APK in app/build/outputs/apk/debug/
./gradlew installDebug         # or install straight to a connected device / emulator
```

Or open the folder in Android Studio and press **Run**.

## Using the app

1. The app opens on **today**. Tap **+** to add a task.
2. **Tap the task name** to rename it, for example "Morning run".
3. **Tap the score chip** to set a score from −10 (really bad) to +10 (really good).
4. Watch the calendar: today, and the days after it, pick up the new momentum color.
5. **Tap any past day** to review or edit it. Use the arrows to move between months.
6. **Swipe a task** left or right to delete it, and tap **Undo** if that was a mistake.

## Testing

```bash
./gradlew testDebugUnitTest    # 65 tests: domain, ViewModel, Room DAO, library, UI on Android 8/9/15
./gradlew lintDebug
```

| Suite | What it covers |
|---|---|
| `MomentumCalculatorTest` | decay, accumulation, clamping, gaps between days, ordering |
| `TaskRulesTest` | score parsing and name validation edge cases |
| `MainViewModelTest` | screen state, add/edit/delete/undo, future-day rule, summary |
| `TaskDaoTest` | real SQL on an in-memory Room database (Android 9 and 15), including chronological ordering |
| `ScreenshotTest` | renders every screen in English and Hebrew, light and dark, to catch layout crashes |
| `DarkModeTest` | the saved light/dark choice, the ⋮ menu toggle, and that switching happens in place without recreating the screen |
| `OlderAndroidVersionsTest` | the full add → rename → score flow on Android 8.0 (API 26) and Android 9 (API 28) |
| `WeekdayLabelTest` | regression test for a crash in the calendar widget, across all locales |

**Regenerating the README screenshots and GIF** on a running emulator (needs `adb`, Python 3 and `ffmpeg`). This replaces the app's data on that device with demo data, so use an emulator, not your phone:

```bash
./gradlew :app:assembleDebug
scripts/capture_screenshots.sh
```

`./gradlew :app:testDebugUnitTest -PrecordScreenshots` also saves the test-rendered screens to `app/build/screenshots/` for a quick look without an emulator.

## Project structure

```text
app/src/main/java/com/adidimri/momentum/
├── MomentumApp.java, AppContainer.java   # app entry point and manual DI
├── data/
│   ├── local/        # Room: Task entity, TaskDao, AppDatabase, converters
│   └── repository/   # TaskRepository interface + Room implementation
├── domain/           # MomentumCalculator, TaskRules (pure Java)
├── ui/main/          # MainActivity, MainViewModel, TaskAdapter, calendar decorator
└── util/             # Date conversions
library/              # Calendar widget (third-party, see Credits)
docs/                 # Architecture notes, screenshots, demo GIF
.github/workflows/    # CI and release pipelines
```

## Roadmap

- Weekly and monthly statistics screen (best streak, average score)
- Reusable task templates for habits you log every day
- Home-screen widget showing today's momentum
- Export and import (CSV/JSON)
- Dark theme

## Credits

The month-grid widget in [`library/`](library) is based on **[Custom-Calendar-View](https://github.com/StackTipsLab/custom-calendar-view)** by Nilanchala Panigrahy (StackTips), licensed under Apache-2.0. It's included as source with small fixes (a locale crash and an icon attribute bug), which are marked in the file headers. Everything in `app/`, including the task scoring, momentum algorithm, persistence, architecture, tests and CI, was built for this project. See [NOTICE](NOTICE).

## License

[Apache License 2.0](LICENSE)
