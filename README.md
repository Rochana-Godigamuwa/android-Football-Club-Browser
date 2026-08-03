# Football Club Browser

A native Android application built in Kotlin that retrieves live football club and league data from [TheSportsDB](https://www.thesportsdb.com/) REST API, with local Room (SQLite) caching and a Jetpack Compose UI.

## Features

- **Browse Leagues** — Loads a bundled dataset of football leagues into a local Room database on first launch.
- **Search Clubs by League** — Queries TheSportsDB API live for all clubs in a given league, displays formatted club details, and allows saving results to the local database for offline access.
- **Search for Clubs** — Case-insensitive search across the locally cached database, matching by club name or league name, with club logos loaded from remote URLs.
- **Search Clubs with Jerseys** — Live search against the API (Premier League & Spanish clubs) that filters matching teams and displays their jersey images.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Local Persistence:** Room (SQLite)
- **Networking:** `HttpURLConnection` with manual JSON parsing (`org.json`)
- **API:** [TheSportsDB REST API](https://www.thesportsdb.com/api.php)
- **Concurrency:** Kotlin Coroutines

## Project Structure

```
app/src/main/java/com/example/mdfb/
├── AppDatabase.kt                     # Room database definition
├── Club.kt                            # Club entity
├── ClubDao.kt                         # DAO for club queries/inserts
├── Leagues.kt                         # League entity
├── LeagueDao.kt                       # DAO for league inserts
├── TeamJersey.kt                      # Team jersey entity
├── MainActivity.kt                    # Entry point & navigation hub
├── SearchClubsByLeagueActivity.kt     # Search clubs by league (API + save to DB)
├── SearchForClubs.kt                  # Search cached clubs by name/league
└── SearchClubsWithJerseys.kt          # Search clubs with jersey images (live API)
```

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/Rochana-Godigamuwa/android-Football-Club-Browser.git
   ```
2. Open the project in **Android Studio** (Giraffe or later recommended).
3. Let Gradle sync and download dependencies.
4. Run the app on an emulator or physical device (min SDK as configured in `build.gradle.kts`).

## Notes

- Internet permission is required in `AndroidManifest.xml` for API calls to succeed.
- The database is created with `fallbackToDestructiveMigration()`, so schema changes will wipe local data during development.

## Author

**Rochana Godigamuwa**
