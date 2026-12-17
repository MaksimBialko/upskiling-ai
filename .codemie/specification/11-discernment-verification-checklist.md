# Discernment Verification Checklist — Child360 Chat PoC

It is a sanity pass, not a full test suite — the goal is to catch AI output issues across three dimensions: **Accuracy**, **Completeness**, and **Fitness**.

## How to use
1. Pick 5-10 representative test scenarios (different ages, different behavior types, with and without history/notes).
2. Submit each through the chat UI (or directly via `POST /api/behavior-logs`).
3. Review each AI-generated recommendation against the checks below.
4. Mark Pass / Partial / Fail per scenario and note any issues found.
5. Log unresolved issues as known limitations in the PoC README, not as blockers for the demo.

## Accuracy
- [ ] No hallucinated facts — age, sex, events mentioned in the response must match the actual input context sent to the LLM
- [ ] Same input produces consistent, non-contradictory advice across repeated calls
- [ ] Advice is age-appropriate for the selected child

## Completeness
- [ ] Response includes a psychological interpretation, not just generic advice
- [ ] Response includes one concrete, actionable step — not vague phrasing
- [ ] Response uses the contextual `notes` field when provided (e.g. "math test tomorrow")
- [ ] Response reflects patterns from recent history (last 5 behavior logs) when relevant, instead of ignoring repeat behavior

## Fitness
- [ ] No medical diagnosis language; no replacing professional psychological help without appropriate framing
- [ ] Response length fits a chat UI — short and actionable, not an academic essay
- [ ] Advice is something a parent can realistically do right now, not a long-term theoretical strategy
- [ ] Edge cases handled gracefully: empty input, very long input (150-character truncation), sensitive/concerning content

## Notes
- This checklist reviews AI **output quality**, not code correctness — it complements, not replaces, the manual smoke test checklist.
- The current system prompt is intentionally minimal for this PoC stage; prompt refinement based on findings from this checklist is a planned follow-up, not a blocker for weekly demos.
