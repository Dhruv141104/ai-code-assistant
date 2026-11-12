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

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.1, Spring MVC, Spring Data JPA, Hibernate, Bean Validation, Maven |
| Frontend | Angular 21, TypeScript, HTML, CSS |
| Database | MySQL 8 |
| AI | Google Gemini API, called over HTTP from Spring Boot |

## Status

Authentication and user-specific history are planned. The application currently has no login.