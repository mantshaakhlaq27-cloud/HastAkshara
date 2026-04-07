# HastAkshara

HastAkshara is a Java-based sign learning and quiz application built with Spring Boot. It helps learners practice Indian Sign Language through guided lessons, multiple-choice quizzes, score tracking, and a simple leaderboard.

## Features

- Learn sign content before starting a quiz
- Three difficulty levels: `EASY`, `MEDIUM`, and `HARD`
- Covers alphabet signs, useful sentences, and advanced daily phrases
- Session-based quiz flow with timer, score tracking, and result summary
- SQLite-backed persistence for players, gestures, and completed game sessions
- Built-in frontend using static HTML, CSS, and JavaScript

## Tech Stack

- Java 21
- Spring Boot 3.3.4
- Maven
- SQLite
- Vanilla HTML, CSS, and JavaScript

## Project Structure

```text
src/
  main/
    java/com/hastakshara/
      db/          Database setup and persistence
      game/        Quiz engine
      model/       Domain models
      ui/          REST API controller
      util/        Session constants
    resources/
      static/      Frontend files and sign assets
      application.properties
```

## Requirements

- Java 21 or newer
- Maven 3.9+ recommended

## Run Locally

### Using Maven

```bash
mvn spring-boot:run
```

### Using the packaged JAR

If the project has already been built:

```bash
java -jar target/HastAkshara-1.0.0.jar
```

The application runs on:

```text
http://localhost:8080
```

## Build

```bash
mvn clean package
```

## How It Works

1. Enter a player name on the landing screen.
2. Choose a learning path: `EASY`, `MEDIUM`, or `HARD`.
3. Review lesson cards with sign descriptions, hints, and practice steps.
4. Start the quiz and answer each question before the timer expires.
5. View the final score, accuracy, and updated leaderboard progress.

## Data Storage

The app uses a local SQLite database file:

```text
hastakshara.db
```

It stores:

- Gesture definitions
- Player profiles
- Completed game sessions

Default gesture data is seeded automatically at startup.

## Main API Endpoints

All backend routes are under `/api`.

- `POST /api/player/login` - create or load a player
- `GET /api/player/home` - fetch player dashboard data
- `GET /api/learn/content?difficulty=EASY|MEDIUM|HARD` - fetch lesson cards
- `POST /api/game/start` - start a quiz for a difficulty level
- `GET /api/game/current` - get the current question
- `POST /api/game/answer` - submit an answer
- `POST /api/game/timeout` - mark a timed-out question
- `GET /api/game/result` - fetch the last completed result

## Notes

- The frontend is served directly from Spring Boot static resources.
- Player and game progress depend on the HTTP session.
- The app seeds sign content automatically, so no manual database setup is required.

## Future Improvements

- Add automated tests
- Add admin support for managing sign content
- Support audio or animation-based sign guidance
- Add exportable player progress reports
