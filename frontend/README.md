# AI Code Assistant: Frontend

Angular 21 single-page application for the AI Code Assistant.

- Pages: dashboard, submit code, history and submission details with AI results
- Talks to the Spring Boot API at `http://localhost:8080/api` (see `src/app/services/api.service.ts`)

See the [main README](../README.md) for the full description, screenshots and setup instructions.

## Run

```bash
npm install
npm start
```

The app runs on `http://localhost:4200`. The backend must be running for data to load.