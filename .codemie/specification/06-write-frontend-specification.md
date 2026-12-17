Write Frontend Specification (BEFORE Coding Frontend)
Spec snippet to write first — must include:

Screens/components:
StudentSelector — dropdown populated from GET /api/students, shows name surname (age), emits selected studentId
ChatHistory — list of past entries for the selected student from GET /api/students/{id}/logs, each entry shows behaviorRequest, recommendation, formatted day, and notes as a small tag
BehaviorInputForm — textarea for behaviorRequest (required), text input for notes (optional), submit button
App — composes the above, holds selectedStudentId state, re-fetches history after a successful submit
API calls (map 1:1 to backend contract from Step 4):
fetchStudents() → GET /api/students
fetchHistory(studentId) → GET /api/students/{id}/logs
submitBehavior({studentId, behaviorRequest, notes}) → POST /api/behavior-logs
States to handle explicitly:
Initial load (students list loading)
No student selected yet (empty state prompt)
History loading for selected student
Submitting (disable form, show spinner/"thinking…" indicator — this call hits a real LLM and may take a few seconds)
Submit success (clear input, prepend/append new entry to history)
Submit/network error (inline error message, form remains usable, no silent failure)
Styling scope: minimal/clean, no design system integration required for PoC — functional clarity over polish.
Definition of Done:

A written spec (upskiling-ai/codemie/specification/06-response-frontent-specification.md) covering all 4 sections, confirmed before coding.
No frontend code committed yet.