# Backend specification (Step 4)

Step 5 implements this document literally. Anything not stated here is a decision for the implementer, and anything marked **Assumption** needs confirmation before coding starts.

Scope: Spring Boot + Gradle backend in `/backend`. In-memory H2 database. One LLM call per new behavior log, made through EPAM DIAL.

## 1. Data model

### `students`

| Column | Type | Constraints |
|---|---|---|
| `id` | Long | PK, auto-generated |
| `name` | String | not null |
| `surname` | String | not null |
| `age` | Integer | not null |
| `sex` | String | not null |

### `behavior_logs`

| Column | Type | Constraints |
|---|---|---|
| `id` | Long | PK, auto-generated |
| `student_id` | Long | FK to `students.id`, not null |
| `behavior_request` | Text | not null |
| `recommendation` | Text | not null |
| `day` | Timestamp | not null, default now |
| `notes` | Text | nullable |

Relationship: one student has many behavior logs. Entities stay inside the persistence layer and are never returned from controllers.

**Assumption:** `sex` holds the plain strings `male` or `female`, with no enum and no DB check constraint.

## 2. API contract

REST over JSON, base path `/api`. Controllers take and return DTOs only.

### DTOs

```
StudentDto      { id: Long, name: String, surname: String, age: Integer, sex: String }
BehaviorLogDto  { id: Long, behaviorRequest: String, recommendation: String, day: String (ISO-8601), notes: String | null }
CreateBehaviorLogRequest { studentId: Long, behaviorRequest: String, notes: String | null }
ErrorDto        { error: String }
```

### Endpoints

| Method | Path | Request | Success response |
|---|---|---|---|
| GET | `/api/students` | none | `200` `List<StudentDto>` |
| GET | `/api/students/{id}/logs` | none | `200` `List<BehaviorLogDto>`, ordered by `day` descending |
| POST | `/api/behavior-logs` | `CreateBehaviorLogRequest` | `201` `BehaviorLogDto`, including the generated `recommendation` |

Notes:
- `GET /api/students/{id}/logs` returns `[]` for a student with no logs and `404` for an unknown student.
- When two logs share the same `day`, the one with the higher `id` comes first.
- `notes` is optional on the request. `studentId` and `behaviorRequest` are required, and `behaviorRequest` must not be blank.
- **Assumption:** the POST returns `201`. Use `200` instead if the frontend prefers it.

### Error responses

Body is always `{"error": "<message>"}`.

| Status | When |
|---|---|
| 400 | Missing or blank `studentId` or `behaviorRequest`, malformed JSON, non-numeric path id |
| 404 | `studentId` or path `{id}` does not match a student |
| 502 | The LLM call failed (network error, non-2xx from DIAL, empty response) |
| 500 | Any other unexpected failure |

**Assumption:** when the LLM call fails, nothing is persisted. A log row exists only if it has a recommendation.

The error message must not contain the API key, the full prompt or any upstream stack trace. Log details server-side only.

## 3. Service responsibilities

### PromptBuilderService

Given a `studentId` and the new `behaviorRequest` and `notes`, it loads the student and that student's last 5 behavior logs only, ordered by `day` descending with a limit of 5. It does not pad when fewer than 5 exist, and a student with no logs gets a prompt with no history section. Before assembly it truncates each log's `behavior_request`, `recommendation` and `notes` to 150 characters, and it applies the same cut to the new request's `behaviorRequest` and `notes`. It then assembles a minimal system part and user part into one prompt string containing the student's name, age and sex, the history, and the new request. It throws a not-found error if the student does not exist. The class carries a `// TODO: refine prompt in later iteration` comment.

### RecommendationProvider and AnthropicRecommendationService

`RecommendationProvider` is an interface with one method: take a prompt string, return the recommendation text. `AnthropicRecommendationService` is the implementation, a Spring `@Service` with constructor-injected config and no static `main` methods. It calls Claude through DIAL using `AnthropicOkHttpClient`, configured from `dial.base-url`, `dial.api-key` and `dial.model`. It returns the text of the model reply and throws a dedicated exception on any failure or empty reply, which the error handler maps to `502`. Keeping the interface lets tests swap in a fake provider without touching the network.

### BehaviorService

Orchestrates the create flow: validate that the student exists, call `PromptBuilderService`, pass the prompt to `RecommendationProvider`, persist a new `BehaviorLog` with the returned recommendation and `day` set to now, and return a `BehaviorLogDto`. It also serves the two read endpoints: listing students, and listing a student's logs in descending order. Mapping between entities and DTOs happens here or in a small mapper class, never in controllers.

## 4. Configuration

`application.yml`:

```yaml
dial:
  base-url: https://ai-proxy.lab.epam.com/anthropic
  api-key: ${DIAL_API_KEY}
  model: ${DIAL_MODEL:anthropic.claude-sonnet-5-5}
```

- `DIAL_API_KEY` has no default. It comes from the environment or a git-ignored `.env`, and the key is never written into any committed file.
- The app should fail fast with a clear message at startup if `dial.api-key` is empty.
- `DIAL_MODEL` is optional and defaults to the value above.

## 5. Seed data

`data.sql` runs on every startup against an in-memory H2 database.

Settings (H2 PoC):

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:upskilling;NON_KEYWORDS=DAY
  jpa:
    hibernate:
      ddl-auto: create-drop
    defer-datasource-initialization: true
  sql:
    init:
      mode: always
```

`ddl-auto: create-drop` builds the schema from the entities, and `defer-datasource-initialization: true` makes `data.sql` run after that.

Students (3 to 4):

| Name | Surname | Age | Sex |
|---|---|---|---|
| Leo | (choose) | 8 | male |
| (choose) | (choose) | varied | varied |
| (choose) | (choose) | varied | varied |

Include at least one girl and at least one age outside 7 to 9, so the prompt gets varied input.

Behavior logs (2 to 3), referencing the seeded students. At least one student has 2 logs with different `day` values, so the descending order is visible, and at least one student has none, so the empty history case is covered. Each log has a realistic `behavior_request` and `recommendation`, and `notes` filled on at least one and null on at least one.

Seed data is fictional. Do not use real children's names.

## Definition of Done

- This document covers all 5 sections: data model, API contract, service responsibilities, config keys, seed data.
- It is reviewed and confirmed before any backend code is written.
- No code is committed in this step.

## Implementation decisions (added in Step 5)

These close the open points and record the small additions the implementation needed.

1. `sex` values (`male` / `female`) and the POST status code (`201`) are kept as assumed.
2. Nothing is persisted when the LLM call fails, as assumed.
3. Java base package is `com.upskilling.ai`. Spring Boot is 3.5.16 and the build uses a Gradle toolchain for Java 21. Gradle is 9.9.3 through the wrapper. The local default JDK (27) is not used, because Boot 3.5 is not verified on it.
4. The Anthropic SDK is `com.anthropic:anthropic-java:3.17.0`, called with the prompt as a single user message.
5. `spring-boot-starter-validation` is added so `@Valid` on `CreateBehaviorLogRequest` produces the `400` responses. Config is bound with a `@ConfigurationProperties` record whose constructor rejects blank values and unresolved `${...}` placeholders, so a missing `dial.api-key` stops startup with a clear message.
6. `spring.config.import` loads an optional `.env` file from the working directory or its parent, so a git-ignored `.env` can supply `DIAL_API_KEY`.
7. `spring.jpa.open-in-view` is `false`, so no database connection is held during the LLM call.
8. The error handler also maps unknown routes to `404` and wrong HTTP methods to `405`, still with the `{"error": ...}` body.
9. CORS allows `http://localhost:5173` for `/api/**`.
10. `day` is a reserved word in H2 2.x, so the JDBC URL carries `;NON_KEYWORDS=DAY`. This keeps the column name `day` from the data model without quoting it everywhere.

### Added in Step 9 (polish and harden)

11. `server.port` is `8081`. The H2 console is enabled at `/h2-console` for local use only.
12. A request with a wrong or missing `Content-Type` returns `415` with `{"error": "Unsupported content type"}`. It must not fall through to the `500` handler.
13. The LLM call has a 60 second timeout and no retries, so a failure costs at most 60 seconds and is reported as `502`. The frontend request timeout (see the frontend spec) is longer than this.
14. Logging contract: INFO lines for LLM call start, success and failure, each with the latency in milliseconds, plus one INFO line when a log is saved (log id and student id only). Child behavior text, notes and recommendations never appear at INFO. Full prompt and reply are logged at DEBUG only.
15. Text columns use `@JdbcTypeCode(SqlTypes.LONGVARCHAR)` instead of `columnDefinition = "TEXT"`, so the mapping is not tied to one database. See `09-db-migration-plan.md` for the remaining H2-specific items (`data.sql`, the JDBC URL).
