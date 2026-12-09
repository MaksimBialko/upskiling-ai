# Backend

Spring Boot 3.5 + Gradle backend with an in-memory H2 database. It stores students and behavior logs, and asks Claude (through EPAM DIAL) for a recommendation whenever a new behavior log is created.

The contract is in `.codemie/specification/04-response-backend-specification.md`.

## Requirements

- JDK 21 installed (Gradle picks it up through the Java 21 toolchain, so your default JDK can be newer).
- VPN access to `https://ai-proxy.lab.epam.com` and a DIAL API key.

## Configuration

| Variable | Required | Default |
|---|---|---|
| `DIAL_API_KEY` | yes | none, the app refuses to start without it |
| `DIAL_MODEL` | no | `anthropic.claude-sonnet-5-5` |

Set the key for the current shell:

```powershell
$env:DIAL_API_KEY = "<your key>"
```

```bash
export DIAL_API_KEY="<your key>"
```

Or put `DIAL_API_KEY=<your key>` in a `.env` file in `backend/` or the repo root. Both locations are read on startup, and `.env` is git-ignored. Never commit the key.

## Run

```
./gradlew bootRun
```

The API listens on `http://localhost:8080`. Data is reseeded from `src/main/resources/data.sql` on every start.

## Try it

```
curl http://localhost:8080/api/students
curl http://localhost:8080/api/students/1/logs
curl -X POST http://localhost:8080/api/behavior-logs \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"behaviorRequest":"Refused to join group work","notes":"Third time this week"}'
```

Errors come back as `{"error": "..."}` with 400, 404, 502 or 500.

## Test

```
./gradlew test
```

Tests replace the LLM provider with a mock, so they need neither the network nor a real key.

## Debugging the prompt

Set `logging.level.com.upskilling.ai.service.PromptBuilderService=DEBUG` to log each prompt before it is sent. The prompt contains student data, so turn it off again afterwards.
