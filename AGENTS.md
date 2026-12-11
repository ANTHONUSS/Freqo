# AGENTS.md

Guidance for AI coding agents working on this repository.

## Project

Freqo is an Android app for managing recurring tasks.

The user creates a task with a recurrence rule (every day, every month, every 1st of the month,
every 3rd of the month, the last Friday of the month, etc.). The app displays upcoming occurrences
and sends a notification when a task is due.

Tasks are grouped into spaces. The calendar also shows French public holidays.

## Rules for agents

- Do not modify any file without explicit permission from the maintainer.
- Everything in the repository is written in English: README, comments, identifiers, docs.
- Do not run git commands that change state (commit, branch, push, stash, reset, etc.).
- This repository is public. Keep all content suitable for a broad GitHub audience, with no personal data or secrets.

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Navigation 3 (`androidx.navigation3`) with serializable route keys
- Retrofit + OkHttp + kotlinx.serialization for network calls
- `java.time` for all date handling
- minSdk 27, Java 11 target
- Dependencies are declared in `gradle/libs.versions.toml`

## Architecture

The app follows MVVM with the Repository pattern.

```
app/src/main/java/fr/anthonus/freqo/
├── MainActivity.kt          Entry point, scaffold and navigation host
├── data/
│   ├── model/               Plain data classes (Task, Space, RecurrenceRule, Settings, PublicHoliday)
│   ├── datasource/          Remote data sources (Retrofit)
│   └── repository/          Repositories exposing data to ViewModels
├── domain/
│   └── recurrence/          Recurrence computation (pure Kotlin, no Android dependency)
└── ui/
    ├── navigation/          Routes and entry provider
    ├── view/                Composable pages
    ├── viewmodel/           ViewModels and their UiState classes
    └── theme/               Compose theme
```

Data flow: `View` → `ViewModel` → `Repository` → `DataSource`.

- ViewModels expose a `StateFlow<XxxUiState>` and update it with `copy`.
- Repositories return `Result<T>`. ViewModels handle success and failure with `fold`.
- Repositories are defined behind an interface when several implementations exist
  (example: `SettingsRepositoryInterface` with `SettingsRepositoryMock`).

## Recurrence (`domain/recurrence/`)

The core of the app. A recurrence is described by `RecurrenceRule` (`data/model/RecurrenceRule.kt`),
inspired by the iCalendar RRULE format. Its KDoc lists every field, the valid combinations
per frequency, and examples. Read it before touching recurrence code.

- `RecurrenceEngine` (object): `getOccurrences(rule, from, to)` returns all occurrences in a time window.
  It validates the rule, picks the frequency implementation, then walks period by period.
- `RecurrenceRuleValidator.kt`: `RecurrenceRule.validate()` returns a list of `RuleError`.
  An invalid rule produces no occurrence.
- `DateUtils.kt`: ISO date parsing helpers.
- `frequency/`: one class per frequency (`HourlyFrequency`, `DailyFrequency`, `WeeklyFrequency`,
  `MonthlyFrequency`, `YearlyFrequency`), all implementing `FrequencyInterface`:
  - `firstPeriod`: first period to inspect for a given window
  - `nextPeriod`: period after the current one, respecting `interval`
  - `getCandidates`: candidate dates inside one period

The engine only uses `FrequencyInterface`, so it works by polymorphism.
To add a frequency: add a value to the `Frequency` enum, add a class implementing
`FrequencyInterface`, map it in `RecurrenceEngine`, and add its validation rules
in `RecurrenceRuleValidator.kt`.

## Navigation (`ui/navigation/`)

- `NavigationKeys.kt`: the `Tab` enum (bottom navigation: Home, Spaces, Calendar, Settings)
  and the `AppRoute` sealed interface. Each route is a `@Serializable` `NavKey`.
  Routes with arguments are data classes (`Space(id)`, `Task(id)`).
- `EntryProvider.kt`: `appEntryProvider` maps each route to its composable page.

To add a page: add a route in `NavigationKeys.kt`, add an `entry` in `EntryProvider.kt`,
and add the page in `ui/view/`.

## Public holidays (`data/datasource/publicholiday/`)

French public holidays only, fetched from the French government API
(`https://calendrier.api.gouv.fr/jours-feries/`).

- `PublicHolidayService`: Retrofit interface, `GET {zone}/{year}.json`
  (default zone: `metropole`). Returns a map of ISO date to holiday name.
- `PublicHolidayDataSource`: Retrofit and OkHttp setup.
- `PublicHolidayRepository`: converts the raw map into `List<PublicHoliday>` wrapped in a `Result`.

## Project status

Done:
- Recurrence data model and engine
- Navigation adapted to the app (bottom tabs, space and task pages)
- Settings system (MVVM) and settings page
- Public holidays through Retrofit

Planned:
- Home page: layout, then sections by priority, hour, week, month and year
- Task creation modal
- Calendar page (a library first, a custom one if time allows)
- Notification system for due tasks
- Login page
- Firebase integration (Firebase Auth, Firestore, DataStore) for login, settings and task/recurrence storage.
  Mock repositories such as `SettingsRepositoryMock` will be replaced by Firebase-backed implementations
  of the same interfaces.
- Documentation

## Build

```bash
./gradlew assembleDebug
```
