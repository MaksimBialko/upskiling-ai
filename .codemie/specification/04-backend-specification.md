Goal: Produce a concrete backend spec document that Step 5 implements against, literally. This is the core "specification-driven" artifact for the backend.

Spec snippet to write first — must include:

Data model (final):
students: id (Long, PK, auto), name (String), surname (String), age (Integer), sex (String)
behavior_logs: id (Long, PK, auto), student_id (Long, FK -> students.id),
behavior_request (Text), recommendation (Text),
day (Timestamp, default now), notes (Text, nullable)
API contract (REST, DTOs only, no entities exposed):
GET /api/students → List<StudentDto> {id, name, surname, age, sex}
GET /api/students/{id}/logs → List<BehaviorLogDto> {id, behaviorRequest, recommendation, day, notes}, ordered by day descending
POST /api/behavior-logs → request {studentId, behaviorRequest, notes?} → response BehaviorLogDto (includes generated recommendation)
Error responses: simple JSON {error: string} with appropriate HTTP status (400 for bad input, 404 unknown student, 502/500 for LLM failure)
Service responsibilities (one paragraph each):
PromptBuilderService: given a studentId and the new behaviorRequest/notes, loads student + last 5 behavior_logs for that student only (ordered by day desc, limit 5, no padding if fewer exist), truncates behavior_request/recommendation/notes fields to 150 chars each, assembles a minimal system + user prompt string. Marked with a // TODO: refine prompt in later iteration comment.
RecommendationProvider (interface) + AnthropicRecommendationService (impl): accepts a prompt string, calls Claude via DIAL using AnthropicOkHttpClient configured from application.yml/env vars (dial.base-url, dial.api-key, dial.model), returns the recommendation text. No static main methods — a Spring @Service with constructor-injected config.
BehaviorService: orchestrates PromptBuilderService → RecommendationProvider → persists new BehaviorLog → returns BehaviorLogDto.
Config keys to define in application.yml:
dial.base-url: https://ai-proxy.lab.epam.com/anthropic
dial.api-key: ${DIAL_API_KEY}
dial.model: ${DIAL_MODEL:anthropic.claude-sonnet-5-5}
Seed data spec: data.sql with 3–4 students (e.g., Leo/8, plus others with varied age/sex) and 2–3 sample behavior_logs referencing them, re-run on every startup (spring.sql.init.mode=always, or defer-datasource-initialization=true with spring.jpa.hibernate.ddl-auto=create-drop for H2 PoC simplicity).
Definition of Done:

A written spec (markdown file in upskiling-ai/codemie/specification/04-response-backend-specification.md or similar) containing all 5 sections above, reviewed/confirmed before any backend code is written.
No code committed in this step — spec only.