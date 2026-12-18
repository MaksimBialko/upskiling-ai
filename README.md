# upskiling-ai

Proof-of-concept monorepo for the AI upskilling programme. A teacher picks a student, describes a behavior, and gets a short recommendation from Claude, informed by that student's recent history.

- [Backend](backend/README.md) (Spring Boot + Gradle)
- [Frontend](frontend/README.md) (React + Vite)

## Architecture

```
Browser (React SPA, :5173)
   |  JSON over HTTP (CORS allows :5173)
   v
Spring Boot REST API (:8081)
   StudentController, BehaviorLogController     DTOs in and out, entities never leave the service layer
   -> BehaviorService                            orchestrates the create flow
        -> PromptBuilderService                  student + last 5 logs, each field cut to 150 chars
        -> RecommendationProvider (interface)
             AnthropicRecommendationService      Claude through EPAM DIAL, 60 second timeout, no retries
        -> JPA repositories -> in-memory H2      reseeded from data.sql on every start
```

Key points:
- Only the backend holds the DIAL key. The frontend never sees it.
- The recommendation is generated before anything is saved. If the Claude call fails, the API returns `502` and no log is stored.
- All errors are JSON: `{"error": "..."}`.

## Quick start

You need JDK 21, Node.js LTS, VPN access to EPAM DIAL and a DIAL API key.

1. Backend, in the first terminal:

   ```powershell
   cd backend
   $env:DIAL_API_KEY = "<your key>"
   .\gradlew.bat bootRun
   ```

   On macOS, Linux or Git Bash use `export DIAL_API_KEY="<your key>"` and `./gradlew bootRun`. The key can also live in a git-ignored `.env` file, see `backend/README.md`.

2. Frontend, in a second terminal:

   ```
   cd frontend
   npm install
   npm run dev
   ```

3. Open `http://localhost:5173`.

## Demo

A 5 minute demo shows the app end to end:

1. Start the backend and the frontend as in the quick start, then open `http://localhost:5173`.
2. Select Leo Parker (8) and read his two earlier entries. Submit a new behavior with a note and watch the "Thinking…" state turn into a recommendation.
3. Refresh to see the entry persisted, switch to Mia Chen (7) to see her separate history, and send a blank request with `curl` to see a clean `400` error.

The full timed script, console lines to point at, a fallback plan and likely questions are in [`docs/demo.md`](docs/demo.md).

## Status

As of 2026-12-10:

- Backend: students, history and recommendation endpoints implemented. Automated tests pass, including error handling and the real Claude client path against a fake local server.
- Frontend: student selector, history and submit form implemented. All loading, empty, submitting and error states were checked in a browser.
- End to end: the full flow with a real Claude reply through DIAL was run locally and works.
- Data is in memory only and resets on every backend restart. A plan to move to PostgreSQL is in `.codemie/specification/09-db-migration-plan.md` and is not implemented.

## Specs

The project is spec-driven. The specs in `.codemie/specification/` come first and code follows them. They are tracked in git. The rest of `.codemie/` (the CLI config) stays ignored.

- `04-response-backend-specification.md`
- `06-response-frontend-specification.md`
- `09-db-migration-plan.md`

## Secrets

The DIAL API key goes in the environment or a local `.env` file, which is git-ignored. Never commit it.
