# Frontend specification (Step 6)

The frontend implementation follows this document literally. Anything not stated here is a decision for the implementer, and anything marked **Assumption** needs confirmation before coding starts.

Scope: React + Vite single-page app in `/frontend`. It talks only to the backend described in `04-response-backend-specification.md`. No routing, no auth, no state library.

## 0. Setup decisions

- **Assumption:** TypeScript, created with the Vite `react-ts` template. Plain JavaScript is fine if you prefer it, and nothing below depends on the choice.
- Dev server runs on Vite's default `http://localhost:5173`, which is the origin the backend allows for CORS.
- Backend base URL comes from `VITE_API_BASE_URL`, with the default `http://localhost:8081`. That matches `server.port` in the current `backend/src/main/resources/application.yml`. A `frontend/.env.example` documents the variable. The frontend never holds the DIAL key.
- Types mirror the backend DTOs:

```ts
interface Student     { id: number; name: string; surname: string; age: number; sex: string }
interface BehaviorLog { id: number; behaviorRequest: string; recommendation: string; day: string; notes: string | null }
interface NewBehavior { studentId: number; behaviorRequest: string; notes?: string }
```

`day` is an ISO-8601 UTC string, for example `2026-12-08T16:03:23.640225Z`.

## 1. Screens and components

One screen. Layout from top to bottom: title, `StudentSelector`, `ChatHistory`, `BehaviorInputForm`.

### StudentSelector

A dropdown filled from `fetchStudents()`. Each option reads `name surname (age)`, for example `Leo Parker (8)`. The first option is a disabled placeholder, "Select a student". It emits the selected `studentId` to `App` through a callback and holds no data of its own beyond what it is given. It is disabled while students load and while a submit is in flight.

### ChatHistory

Shows the past entries for the selected student, as returned by `fetchHistory(studentId)`. The backend already sorts newest first, and the component keeps that order. Each entry shows:

- `behaviorRequest` as the teacher's message
- `recommendation` as the reply
- `day` formatted for the viewer's locale, for example "8 Dec 2026, 17:03", via `Intl.DateTimeFormat`
- `notes`, when present, as a small tag under the entry. Nothing is rendered when `notes` is null or empty.

Text is rendered as plain text, never as HTML. Line breaks in the text are preserved with CSS `white-space: pre-wrap`.

### BehaviorInputForm

- A textarea for `behaviorRequest`. Required, and whitespace only counts as empty.
- A single-line text input for `notes`. Optional.
- A submit button labelled "Get recommendation".
- The button is disabled when no student is selected, when `behaviorRequest` is blank, or while a submit is in flight.
- Submitting through the Enter key in the notes input is allowed. Enter in the textarea inserts a new line.

### App

Composes the three components above and owns the state:

- `selectedStudentId: number | null`
- the students list and its load state
- the history list and its load state
- the submit state and its error message

After a successful submit it adds the returned entry to the top of the history and then re-fetches the history in the background, so the list matches the server. If that background re-fetch fails, the entry that was added stays and no error is shown for it.

## 2. API calls

All calls live in one module, `src/api.ts`. Each call uses `fetch`, sends and expects JSON, and maps 1:1 to the backend contract. The base URL comes from `VITE_API_BASE_URL`.

| Function | Request | Success | Used by |
|---|---|---|---|
| `fetchStudents()` | `GET /api/students` | `200` `Student[]` | `App` on load |
| `fetchHistory(studentId)` | `GET /api/students/{id}/logs` | `200` `BehaviorLog[]`, newest first | `App` when the selection changes, and after a submit |
| `submitBehavior({studentId, behaviorRequest, notes})` | `POST /api/behavior-logs` with a JSON body | `201` `BehaviorLog`, including the generated `recommendation` | `BehaviorInputForm` through `App` |

Error handling, shared by all three:

- A non-2xx response is turned into an `Error` whose message is the `error` field of the `{"error": "..."}` body. If the body is missing or not JSON, the message falls back to `Request failed (<status>)`.
- A network failure, where `fetch` itself rejects, becomes `Cannot reach the server. Check that the backend is running.`
- Every request aborts after 90 seconds, which is longer than the backend worst case of 60 seconds. An abort becomes `The request timed out. Please try again.`
- A `2xx` response whose body is not valid JSON becomes `Unexpected response from the server.`
- Empty `notes` is sent as an omitted field, not as an empty string.
- No retries, no caching, no request library.

## 3. States to handle explicitly

| State | What the user sees | Behavior |
|---|---|---|
| Initial load | "Loading students…" in place of the dropdown | The selector is disabled. The form is disabled. |
| Students failed to load | Inline error with a "Retry" button | Retry calls `fetchStudents()` again. |
| No student selected | Empty-state text in the history area: "Select a student to see their history." | The form is disabled. |
| History loading | "Loading history…" in the history area | Replaces the list. The form stays enabled. |
| History failed | Inline error in the history area with a "Retry" button | The form stays enabled. |
| History empty | "No entries yet for this student." | The form stays enabled. |
| Submitting | Button text becomes "Thinking…" with a spinner. The textarea, notes input, button and selector are disabled. | The real LLM call may take several seconds. The inputs keep their text. |
| Submit success | The new entry appears at the top of the history. The textarea and notes input are cleared. | Focus goes back to the textarea. |
| Submit or network error | Inline error message directly above the submit button, using the backend `error` text or the network message. | The form becomes usable again and the typed text is kept, so the user can retry. Nothing is silently dropped. |

Rules that apply across states:

- A response for a student that is no longer selected is ignored, so quickly switching students never shows another student's history.
- Switching students clears any submit error and the form text.
- A `502` from the backend means the recommendation failed and nothing was saved. The message is shown as is, and the user can resubmit.

## 4. Styling scope

Minimal and clean, with functional clarity over polish. Plain CSS in one file (`src/App.css`), no UI library and no design-system integration for the PoC.

- Single centered column, max width around 720px, readable on a phone width.
- Recommendation visually separated from the teacher's message, for example with a different background.
- Notes tag: small text with a light background and rounded corners.
- Error text in a clearly visible color, together with text, not color alone.
- Visible focus styles, and a label for every input.

## Out of scope

Routing, authentication, editing or deleting entries, pagination, streaming the LLM reply, dark mode, automated UI tests, and production build or hosting setup.

## Definition of Done

- This document covers all 4 sections: screens and components, API calls, states, styling scope.
- It is reviewed and confirmed before any frontend code is written.
- No frontend code is committed in this step.

## Open points to confirm

1. TypeScript versus plain JavaScript.
2. Backend base URL default. The current `application.yml` sets port 8081, while `backend/README.md` still says 8080. One of them needs updating, and the frontend default follows whichever stays.
3. The new entry is added to the top of the history and then re-fetched in the background, instead of only re-fetching.
