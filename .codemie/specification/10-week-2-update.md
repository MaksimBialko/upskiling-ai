# Week 2 update: Child360 Chat PoC

Follows the recurring template in `10-weekly-progress-updates.md`. Scope: everything on branch `poc/concept` (commits `377069d` to `c435d89`, Dec 9 to 10, SDD steps 3 to 9).

The Jira comment is posted manually. Everything below is a draft to copy from.

## 1. Jira comment (draft)

**Week 2 Update — Child360 Chat PoC**

**Completed:**
- Repo structure, `.gitignore` and READMEs for a backend + frontend monorepo (SDD step 3).
- Backend written spec-first (steps 4, 5): students, history and behavior-log endpoints; H2 with seed data; prompt builder using the student's last 5 logs with every field cut to 150 characters; Claude called through DIAL.
- Frontend written spec-first (steps 6, 7): student selector, history with notes tags, submit form with loading, empty, submitting and error states.
- Full flow run locally with a real Claude recommendation (step 8).
- Polish and hardening (step 9): consistent `{error}` JSON for every failure, LLM timeout capped at 60 seconds with no retries, INFO logs with latency that never include child text, rewritten READMEs, and a written PostgreSQL migration plan (planned, not implemented).
- Checks: 24 automated backend tests pass, and every UI state was checked in a browser.

**Challenges:**
- H2 2.x treats `day` as a reserved word, so table creation failed. Fixed with a JDBC URL option, and recorded in the migration plan as an H2-only item.
- The default JDK on the machine (27) is not verified with Spring Boot 3.5. The build pins a Java 21 toolchain.
- A missing `DIAL_API_KEY` slipped through validation as the literal text `${DIAL_API_KEY}`. Fixed, so startup now stops with a clear message.
- SDK defaults allowed one LLM failure to hang for about 3 minutes. Replaced with a 60 second timeout and no retries, and the UI gives up at 90 seconds with a clear message.
- The SDK sends the DIAL key as a bearer token. A wrong key shows up as a `401` from DIAL and a `502` from our API, which is how a bad key looks in the logs.

**Next steps:** SDD step 10 recurring update. Proposed next milestone: a PostgreSQL spike following `09-db-migration-plan.md` (Flyway schema, `postgres` profile, Testcontainers test). Alternative if feedback asks for it: refine the prompt (the `// TODO: refine prompt` in `PromptBuilderService`).

> "Next steps" is a proposal. Change it if the team wants a different milestone.

## 2. Demo script (live, target 4 to 5 minutes)

| Time | What to show |
|---|---|
| 0:00 to 0:30 | One sentence on the goal: a teacher picks a student, describes a behavior, and gets a recommendation informed by that student's history. |
| 0:30 to 1:00 | Spec-driven: open `04-response-backend-specification.md` and `06-response-frontend-specification.md` and point at the "Implementation decisions" lists. Code followed the spec, and the spec was updated when reality differed. |
| 1:00 to 3:15 | Live example. Select Leo Parker (8): his two seeded entries appear, one with a note tag. Type "Crying over math homework", note "Math test tomorrow", submit. Point out the "Thinking…" state, then the recommendation at the top. Refresh the page: the entry is still there. Switch to Mia: her history has none of Leo's data. |
| 3:15 to 4:00 | Hardening: in the backend console show the INFO lines for the call (latency, no child text). Run one `curl` with a blank `behaviorRequest` to show a clean `400` JSON instead of a stack trace. |
| 4:00 to 4:45 | One sentence on `09-db-migration-plan.md`: data is in memory today, and the next milestone is persistent PostgreSQL. |
| 4:45 to 5:00 | Ask for feedback and name the single next milestone. |

The blank-request command for the hardening step:

```
curl -X POST http://localhost:8081/api/behavior-logs -H "Content-Type: application/json" -d "{\"studentId\":1,\"behaviorRequest\":\"\"}"
```

**Fallback if DIAL is slow or down:** the seeded history and the validation error still work, so show those, then play the screen recording of a successful run made during rehearsal (checklist item 6).

## 3. Pre-demo checklist

Re-run the Step 8 smoke test (`08-integrate-and-reun-end-to-end-locally.md`) as one continuous run. Record the date and result at the bottom.

- [ ] 1. Make sure port 8081 is free. As of the last check it was, but an old backend from an earlier check (PID 18028) was still on port 8080. It is harmless for the demo, and can be stopped with `! powershell -Command "Stop-Process -Id 18028"`. To re-check, run `Get-NetTCPConnection -LocalPort 8081 -State Listen`.
- [ ] 2. VPN connected and `DIAL_API_KEY` set (terminal, or a git-ignored `.env`).
- [ ] 3. Start the backend (`.\gradlew.bat bootRun` in `backend/`), then the frontend (`npm run dev` in `frontend/`), and open `http://localhost:5173`.
- [ ] 4. Walk the 10 smoke checks. Do item 9 (restart the backend and confirm it reseeds) last, because it resets data.
- [ ] 5. Restart the backend once more right before the call, so the demo starts from a clean seed.
- [ ] 6. Rehearse once with a timer, and record a short clip of a successful submit as the fallback.
- [ ] 7. Confirm `git status` is clean on `poc/concept`, and that `./gradlew test` and `npm run build` still pass. Both passed at commit `c435d89`.

Smoke test run: date `____`, result `____`, notes `____`.

## 4. Post-demo feedback capture

Write the spec update before any code for it is written next week. Add to the "Implementation decisions" lists in specs 04 and 06, or to a new spec if the feedback is a new area.

| Feedback | Affects (spec 04, spec 06, new) | Proposed spec change | Owner |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

## Definition of done (from spec 10)

- [ ] Jira comment posted.
- [ ] Demo delivered within 3 to 5 minutes.
- [ ] Feedback written into a spec update before new code is written next week.
