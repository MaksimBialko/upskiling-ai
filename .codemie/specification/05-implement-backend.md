Goal: Implement exactly what Step 4 specifies — no more, no less. Any deviation found necessary must update the spec file first, then the code.

Sub-tasks:

./gradlew init or manual build.gradle/settings.gradle setup under /backend, Spring Boot starter deps: spring-boot-starter-web, spring-boot-starter-data-jpa, com.h2database:h2, com.anthropic:anthropic-java:3.17.0
Student and BehaviorLog JPA entities matching the spec's data model exactly (field names, types)
StudentRepository, BehaviorLogRepository (Spring Data JPA), with a derived query method for "last 5 logs by student ordered by day desc" (e.g., findTop5ByStudentIdOrderByDayDesc)
data.sql with seed students + sample logs, spring.sql.init.mode=always configured
DTOs: StudentDto, BehaviorLogDto, NewBehaviorLogRequest
StudentController (GET /api/students, GET /api/students/{id}/logs)
BehaviorLogController (POST /api/behavior-logs)
RecommendationProvider interface + AnthropicRecommendationService implementation wired via AnthropicOkHttpClient, config bound from application.yml
PromptBuilderService with the 150-char truncation helper and last-5-logs-per-student query, minimal system prompt constant clearly marked as placeholder
BehaviorService orchestration class
Global exception handler (@ControllerAdvice) for validation errors and LLM call failures → consistent {error: string} JSON
CORS config allowing http://localhost:5173 (Vite default)
/backend/README.md: how to set DIAL_API_KEY env var and run ./gradlew bootRun
Validation against spec (exit checklist):

GET /api/students returns exactly the seeded students, matching StudentDto shape
GET /api/students/{id}/logs returns logs ordered newest-first, only for that student
POST /api/behavior-logs with a valid studentId triggers a real Claude call via DIAL and persists + returns a recommendation
Manually verify truncation: insert/seed a log with a 200+ character field, confirm the prompt sent to Claude contains ≤150 chars for that field (log the built prompt at DEBUG level temporarily to check)
Manually verify "last 5 only, no padding": a student with 2 logs produces a prompt referencing only those 2, not 5 placeholder entries
Restart the app twice, confirm data.sql reseeds both times without duplicate-key errors
Definition of Done:

All endpoints work via curl/Postman against the running H2-backed app.
Implementation matches /backend/SPEC.md with no undocumented deviations.
Committed with message like feat: implement backend per SPEC.md (students, behavior logs, DIAL integration).