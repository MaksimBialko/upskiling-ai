Implement Frontend (Strictly Against Step 6 Spec)
Sub-tasks:

npm create vite@latest frontend -- --template react under repo root (or inside /frontend if root already exists)
API client module (api.js/api.ts) with fetchStudents, fetchHistory, submitBehavior, base URL pointing at backend (http://localhost:8081 or via Vite proxy config)
StudentSelector component per spec
ChatHistory component per spec
BehaviorInputForm component per spec
App component wiring state + all five states from the spec (loading, empty, history-loading, submitting, success, error)
Vite dev proxy or CORS reliance configured so npm run dev talks to the backend cleanly
/frontend/README.md: npm install && npm run dev, note that backend must be running first
Validation against spec (exit checklist):

Selecting a student loads their (and only their) history
Submitting a behavior with no notes works
Submitting with notes shows the note as a tag in the resulting history entry
Network/LLM failure (temporarily stop backend to test) shows the error state, not a blank screen or crash
All states from the Step 6 spec are visibly reachable during manual testing
Definition of Done:

Frontend runs standalone via npm run dev, fully matches .codemie/specification/06-response-frontend-specification.md.
Committed: feat: implement frontend per SPEC.md (student selector, chat, history).