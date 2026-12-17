Polish & Harden
## Goal: Tighten the PoC without expanding scope, and plan (not necessarily execute) the DB migration.

### Sub-tasks:

1. Review error handling end-to-end: backend returns clean error JSON for all known failure modes (invalid student, LLM timeout/failure, validation errors); frontend surfaces each without crashing
2. Confirm the 150-char truncation logic has a small dedicated helper/method (not inlined ad hoc) and is easy to point to during a demo
3. Logging pass: INFO-level logs around LLM call start/success/failure with latency, without dumping full raw child behavior text at INFO (use DEBUG for full payloads if needed)
4. Finalize /backend/README.md and /frontend/README.md with exact run commands and required env vars (DIAL_API_KEY, optionally DIAL_MODEL)
5. Root README.md updated with a short architecture summary and current status
6. Confirm entities have no H2-specific annotations/types

### Definition of Done:

[ ] Error handling and logging verified manually.
[ ] READMEs are accurate and sufficient for someone else to run the project cold.
