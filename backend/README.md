# Backend

Spring Boot 3.5 + Gradle backend with an in-memory H2 database. It stores students and behavior logs, and asks Claude (through EPAM DIAL) for a recommendation whenever a new behavior log is created.

The contract is in `.codemie/specification/04-response-backend-specification.md`.

## Requirements

- JDK 21 installed. Gradle finds it through the Java 21 toolchain, so your default JDK can be newer.
- VPN access to `https://ai-proxy.lab.epam.com`.
- A DIAL API key.

## Configuration

| Variable | Required | Default |
|---|---|---|
| `DIAL_API_KEY` | yes | none, the app refuses to start without it |
| `DIAL_MODEL` | no | `anthropic.claude-sonnet-5-5` |

Set the key for the current terminal:

```powershell
$env:DIAL_API_KEY = "<your key>"
```

```bash
export DIAL_API_KEY="<your key>"
```

Or create a file named `.env` in `backend/` (or in the repo root) with one line, no quotes and no spaces around `=`:

```
DIAL_API_KEY=<your key>
```

`.env` is git-ignored. Never commit the key. `DIAL_MODEL` can be set the same way.

## Run

From the `backend/` folder:

```powershell
.\gradlew.bat bootRun
```

```bash
./gradlew bootRun
```

The API listens on `http://localhost:8081`. The in-memory database is created and reseeded from `src/main/resources/data.sql` on every start, so data added through the API is lost on restart.

The H2 console is on at `http://localhost:8081/h2-console` for local debugging (JDBC URL `jdbc:h2:mem:upskilling;NON_KEYWORDS=DAY`, user `sa`, empty password). It is meant for local use only.

## API

| Method | Path | Result |
|---|---|---|
| GET | `/api/students` | `200` list of students |
| GET | `/api/students/{id}/logs` | `200` logs for that student, newest first |
| POST | `/api/behavior-logs` | `201` new log including the generated recommendation |

```
curl http://localhost:8081/api/students
curl http://localhost:8081/api/students/1/logs
curl -X POST http://localhost:8081/api/behavior-logs \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"behaviorRequest":"Refused to join group work","notes":"Third time this week"}'
```

Errors always come back as `{"error": "..."}`:

| Status | Meaning |
|---|---|
| 400 | Missing or blank field, malformed JSON, or a non-numeric id |
| 404 | Unknown student |
| 405 | Wrong HTTP method |
| 415 | Wrong or missing `Content-Type` (use `application/json`) |
| 502 | The Claude call failed or timed out (60 second limit, no retries). Nothing is saved. |
| 500 | Anything else |

## Logging

At INFO the app logs each LLM call (start, then success or failure with the latency in ms) and each saved log (ids only). Child behavior text is not logged at INFO.

To see full prompts and replies, set these levels and turn them off again afterwards, because the prompt contains student data:

```
LOGGING_LEVEL_COM_UPSKILLING_AI_SERVICE=DEBUG
```

## Test

```
./gradlew test
```

Tests replace the LLM provider with a mock or a fake local HTTP server, so they need neither the network nor a real key.

## Troubleshooting

| Symptom | Likely cause |
|---|---|
| `Missing required configuration: dial.api-key` on start | `DIAL_API_KEY` is not set in the terminal or in a `.env` file |
| `Port 8081 was already in use` | Another copy of the backend is running. Stop it or set `SERVER_PORT=8082` (the frontend then needs `VITE_API_BASE_URL`). |
| `502` with `401 Bad Authorization header` in the log | The DIAL key is wrong or expired |
| `502` and a connection error in the log | VPN is not connected, or DIAL is unreachable |
| `502` after about 60 seconds | DIAL answered too slowly. Try again. |
