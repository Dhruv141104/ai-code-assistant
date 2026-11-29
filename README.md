# AI Code Assistant

An AI-powered code debugging and optimization assistant. Paste your code, then get an analysis, a debugging explanation or an optimized version, powered by Google's Gemini API through a Spring Boot backend.

## Features

- **Code submission**: save code with its language, an optional problem description and an optional error message
- **AI analysis**: quality score (0-100), time and space complexity, bugs, code-quality, performance and security issues, and improvement suggestions
- **Debugging assistant**: error explanation, likely cause, the problematic section, a suggested fix, corrected code and why the fix works
- **Code optimization**: the identified problem, an optimized approach, optimized code next to the original, and a before/after complexity comparison
- **History**: all past submissions and their results, with a language filter and delete
- **Dashboard**: total submissions and analyses, average quality score, analyses by type, submissions by language and a time-complexity distribution
- **Robust API**: input validation, consistent JSON error responses, timeouts and friendly messages for AI failures such as rate limits

## Screenshots

### Dashboard
Totals, average quality score, and breakdowns by analysis type, language and time complexity.

![Dashboard](docs/screenshots/01-dashboard.png)

### Submit code
Paste code with its language, an optional description and an optional error message.

![Submit form, top](docs/screenshots/02-submit-part1.png)
![Submit form, bottom](docs/screenshots/02-submit-part2.png)

### History
All past submissions, filterable by language.

![History](docs/screenshots/03-history.png)

### AI analysis
Quality score, complexity, and issues grouped by bugs, quality, performance and security.

![AI analysis result](docs/screenshots/04-analysis.png)

### Debugging assistant
Error explanation, likely cause, the problematic section and a corrected version.

![Debug result, top](docs/screenshots/05-debug-part1.png)
![Debug result, bottom](docs/screenshots/05-debug-part2.png)

### Code optimization
Before and after complexity, with the original and optimized code side by side.

![Optimization result, top](docs/screenshots/06-optimize-part1.png)
![Optimization result, bottom](docs/screenshots/06-optimize-part2.png)

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.1, Spring MVC, Spring Data JPA, Hibernate, Bean Validation, Maven |
| Frontend | Angular 21, TypeScript, HTML, CSS |
| Database | MySQL 8 |
| AI | Google Gemini API, called over HTTP from Spring Boot |

## Architecture

```
Angular (port 4200)  ->  Spring Boot REST API (port 8080)  ->  MySQL
                                    |
                                    +->  Gemini API (over HTTPS)
```

The backend follows a layered design:

```
Controller  ->  Service  ->  Repository  ->  MySQL
   (HTTP)    (business logic,   (Spring Data
              AI calls, mapping)    JPA)
```

- **Controllers** only handle HTTP: they receive requests and return responses.
- **Services** hold the logic, including building prompts and parsing the AI's JSON answer.
- **Repositories** are Spring Data JPA interfaces.
- **DTOs** separate the API's JSON from the database entities, so entities are never exposed directly.
- **`GeminiClient`** is the only class that knows about the Gemini API, so the provider can be swapped by changing one class.
- A **global exception handler** turns every failure into a consistent JSON error with the right HTTP status.

### Database

- `code_submissions`: the submitted code, language, description and error message
- `analysis_results`: one row per AI run (ANALYSIS, DEBUG or OPTIMIZATION), linked to a submission (one-to-many)

## API endpoints

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/health` | Health check |
| POST | `/api/submissions` | Create a submission |
| GET | `/api/submissions?language=Java` | List submissions (summaries), optionally filtered |
| GET | `/api/submissions/{id}` | One submission with its results |
| DELETE | `/api/submissions/{id}` | Delete a submission and its results |
| POST | `/api/submissions/{id}/analyze` | Run an AI code analysis |
| POST | `/api/submissions/{id}/debug` | Run AI debugging |
| POST | `/api/submissions/{id}/optimize` | Run AI optimization |
| GET | `/api/stats` | Dashboard statistics |

Errors use a consistent shape: `{ "timestamp", "status", "error", "message", "fieldErrors" }`.

## Getting started

### Prerequisites

- Java 17
- Node.js and npm (developed with Node 24; the Angular CLI is used through npm)
- MySQL 8
- A free Gemini API key from [Google AI Studio](https://aistudio.google.com)

### 1. Create the database

In MySQL (Workbench or the command line):

```sql
CREATE DATABASE ai_code_assistant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The tables are created automatically on the first start (`spring.jpa.hibernate.ddl-auto=update`, intended for development).

### 2. Set the environment variables

The application reads its secrets from environment variables, so nothing sensitive is stored in the repository.

| Variable | Meaning |
|---|---|
| `DB_USERNAME` | MySQL user (defaults to `root`) |
| `DB_PASSWORD` | MySQL password |
| `GEMINI_API_KEY` | Your Gemini API key |

Windows PowerShell (applies to the current terminal only):

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
$env:GEMINI_API_KEY="your-gemini-key"
```

macOS / Linux:

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-mysql-password
export GEMINI_API_KEY=your-gemini-key
```

### 3. Run the backend

In the project root, in the same terminal where you set the variables:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell use `.\mvnw.cmd spring-boot:run`. The API starts on `http://localhost:8080`. Check `http://localhost:8080/api/health`.

### 4. Run the frontend

In a second terminal:

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200`.

### Configuration notes

- The AI model name is `gemini.model` in `src/main/resources/application.properties`. Google retires models from time to time, so if the AI buttons fail with a "service rejected the request" error, check that the model is still available and update the setting.
- The Gemini free tier has rate limits. When they are reached, the app shows a message and the other pages keep working.
- The frontend calls the API at `http://localhost:8080/api`, set in `frontend/src/app/services/api.service.ts`. The backend allows requests from `http://localhost:4200` through `app.cors.allowed-origins`. Change both if you use different ports.

## Status

Authentication and user-specific history are planned. The application currently has no login.