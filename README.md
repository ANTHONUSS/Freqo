# Freqo

Freqo is an Android app for managing recurring tasks.

Create a task, give it a recurrence (every day, every month, every 1st of the month,
the last Friday of the month, every other week...), and Freqo shows its upcoming occurrences
and notifies you when it is due.

## Features

- Tasks grouped into spaces, with a priority level
- Flexible recurrence rules inspired by the iCalendar RRULE format:
  - hourly, daily, weekly, monthly and yearly frequencies
  - intervals ("every 3 days", "every other week")
  - specific weekdays ("Monday and Thursday")
  - positions in the month ("1st Saturday", "last Friday")
  - specific days of the month, including the last day
  - optional time of day, end date or number of occurrences
- Calendar view with French public holidays
- Notifications when a task is due

## Project status

Work in progress.

| Feature                                                    | Status     |
|------------------------------------------------------------|------------|
| Recurrence data model and engine                           | ✅ Done    |
| Navigation between the main pages                          | ✅ Done    |
| Settings                                                   | ✅ Done    |
| Public holidays                                            | ✅ Done    |
| Home page with tasks sorted by priority, hour, week, month and year | 📅 Planned |
| Task creation                                              | 📅 Planned |
| Calendar page                                              | 📅 Planned |
| Notifications                                              | 📅 Planned |
| Login and cloud storage with Firebase                      | 📅 Planned |

## Tech stack

- [Kotlin](https://kotlinlang.org/)
- [Jetpack Compose](https://developer.android.com/compose) and Material 3
- [Navigation 3](https://developer.android.com/guide/navigation/navigation-3)
- [Retrofit](https://square.github.io/retrofit/), OkHttp and kotlinx.serialization
- MVVM architecture with the Repository pattern

## Getting started

Requirements:
- Android Studio
- An Android device or emulator running Android 8.1 (API 27) or later

Build a debug APK:

```bash
./gradlew assembleDebug
```

Or open the project in Android Studio and run the `app` configuration.

## Data sources

French public holidays come from the official French government API:
[calendrier.api.gouv.fr](https://calendrier.api.gouv.fr/).

## License

Copyright (C) 2026 ANTHONUSS

This project is licensed under the [GNU General Public License v3.0](https://www.gnu.org/licenses/gpl-3.0.html) (GPL-3.0).

You are free to use, study, modify and share this project, as long as:
- you keep the original copyright and license notices
- any distributed version, modified or not, stays under the GPL-3.0 with its source code available

See [LICENSE](LICENSE) for the full text.
